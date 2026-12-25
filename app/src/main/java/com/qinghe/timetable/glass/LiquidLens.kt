package com.qinghe.timetable.glass

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtMost
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.runtimeShaderEffect
import java.util.WeakHashMap


internal fun shouldRunLiquidLens(
    refractionHeight: Float,
    refractionAmount: Float,
): Boolean = refractionHeight > 0f && refractionAmount > 0f &&
    refractionAmount <= 64f

internal const val LIQUID_LENS_DISPERSION_DEADZONE = 0.01f

internal fun isLiquidLensDispersionEnabled(chromaticAberration: Float): Boolean =
    chromaticAberration.isFinite() && chromaticAberration > LIQUID_LENS_DISPERSION_DEADZONE

private val lensEffectCaches = ThreadLocal.withInitial {
    WeakHashMap<BackdropEffectScope, MutableMap<Float, BackdropRenderEffectCache>>()
}

private fun BackdropEffectScope.lensEffectCache(): BackdropRenderEffectCache {
    val levels = lensEffectCaches.get().getOrPut(this) { mutableMapOf() }
    return levels.getOrPut(downscaleFactor) { BackdropRenderEffectCache(19) }
}

/**
 * Rounded-rect refraction lens with optional chromatic dispersion.
 *
 * @param chromaticAberration Strength of the rim chromatic dispersion. `0` disables the
 *  effect (cheaper non-dispersion shader is used). Typical values: `0.1` for subtle,
 *  `0.2` for Apple-pill-like, `0.3+` for pronounced rainbow halo. The dispersion offset
 *  scales with the refraction depth so it concentrates at the rim band's outer edge.
 */
fun BackdropEffectScope.lens(
    refractionHeight: Float,
    refractionAmount: Float,
    depthEffect: Boolean = false,
    chromaticAberration: Float = 0f,
    /** Optional top/bottom overflow band in local pixels; zero disables gap dispersion. */
    chromaticEdgeBand: Float? = null,
    preferFastDispersion: Boolean = false,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (!isRuntimeShaderSupported()) return
    if (!shouldRunLiquidLens(refractionHeight, refractionAmount)) return
    val cornerShape = shape as? CornerBasedShape ?: return
    val effectiveRefractionHeight = refractionHeight.coerceAtMost(size.minDimension * 0.45f)
    if (effectiveRefractionHeight <= 0f) return
    if (padding < refractionAmount) padding = refractionAmount
    val maxRadius = size.minDimension / 2f
    val isLtr = layoutDirection == LayoutDirection.Ltr
    val topLeft = (if (isLtr) cornerShape.topStart else cornerShape.topEnd).toPx(size, this).fastCoerceAtMost(maxRadius)
    val topRight = (if (isLtr) cornerShape.topEnd else cornerShape.topStart).toPx(size, this).fastCoerceAtMost(maxRadius)
    val bottomRight = (if (isLtr) cornerShape.bottomEnd else cornerShape.bottomStart).toPx(size, this).fastCoerceAtMost(maxRadius)
    val bottomLeft = (if (isLtr) cornerShape.bottomStart else cornerShape.bottomEnd).toPx(size, this).fastCoerceAtMost(maxRadius)

    // A moving overflow band can cross zero on every spring/velocity reversal.
    // Keep the same shader and let its mask reach zero continuously instead of
    // replacing the whole effect chain at the track boundary.
    // 设备温热、省电或背景高速滚动期自动将 7-tap 光谱色散降阶为 3-tap RGB 色散，纹理带宽直降 57%。
    // 微小浮点误差（<= 0.01）肉眼不可见，避免静默把外壳从 1-tap 折射推入 7-tap 色散。
    val dispersionEnabled = isLiquidLensDispersionEnabled(chromaticAberration)
    val useFastDispersion = dispersionEnabled && preferFastDispersion
    val shaderString = when {
        !dispersionEnabled -> ROUNDED_RECT_REFRACTION_SHADER
        useFastDispersion -> ROUNDED_RECT_REFRACTION_WITH_FAST_DISPERSION_SHADER
        else -> ROUNDED_RECT_REFRACTION_WITH_DISPERSION_SHADER
    }
    val key = when {
        !dispersionEnabled -> "LiquidGlassLens"
        useFastDispersion -> "LiquidGlassLensFastDispersion"
        else -> "LiquidGlassLensDispersion"
    }
    val dispersionMode = when {
        !dispersionEnabled -> 0f
        useFastDispersion -> 2f
        else -> 1f
    }

    val sf = downscaleFactor
    val scaledSizeW = size.width / sf
    val scaledSizeH = size.height / sf
    val scaledPadding = padding / sf
    val scaledRefractionHeight = effectiveRefractionHeight / sf
    val scaledRefractionAmount = refractionAmount / sf
    val offsetX = -scaledPadding
    val offsetY = -scaledPadding
    val scaledTopLeft = topLeft / sf
    val scaledTopRight = topRight / sf
    val scaledBottomRight = bottomRight / sf
    val scaledBottomLeft = bottomLeft / sf
    val depth = if (depthEffect) 1f else 0f
    val horizontalBand = 0f
    val edgeBand = chromaticEdgeBand?.coerceAtLeast(0f)?.div(sf) ?: -1f

    // 完整记录 shader 类型及 uniform；背景移动不改变局部光学参数时直接复用效果。
    val cache = lensEffectCache()
    cache[0] = scaledSizeW
    cache[1] = scaledSizeH
    cache[2] = offsetX
    cache[3] = offsetY
    cache[4] = scaledTopLeft
    cache[5] = scaledTopRight
    cache[6] = scaledBottomRight
    cache[7] = scaledBottomLeft
    cache[8] = scaledRefractionHeight
    cache[9] = scaledRefractionAmount
    cache[10] = depth
    cache[11] = horizontalBand
    cache[12] = chromaticAberration
    cache[13] = edgeBand
    cache[14] = dispersionMode
    if (cache.needsUpdate) {
        val input = renderEffect
        try {
            renderEffect = null
            runtimeShaderEffect(
                key = key,
                shaderString = shaderString,
                uniformShaderName = "content",
            ) {
                setFloatUniform("glassTL", 0f, 0f, 0f, 0f)
                setFloatUniform("size", scaledSizeW, scaledSizeH)
                setFloatUniform("offset", offsetX, offsetY)
                setFloatUniform("cornerRadii", scaledTopLeft, scaledTopRight, scaledBottomRight, scaledBottomLeft)
                setFloatUniform("refractionHeight", scaledRefractionHeight)
                setFloatUniform("refractionAmount", -scaledRefractionAmount)
                setFloatUniform("depthEffect", depth)
                if (dispersionEnabled) {
                    setFloatUniform("chromaticBandHorizontal", horizontalBand)
                    setFloatUniform("chromaticAberration", chromaticAberration)
                    setFloatUniform("chromaticEdgeBand", edgeBand)
                }
            }
            cache.store(renderEffect)
        } finally {
            renderEffect = input
        }
    }
    cache.applyTo(this)
}

private const val ROUNDED_RECT_SDF = """

float radiusAt(float2 coord, float4 radii) {
    if (coord.x >= 0.0) {
        if (coord.y <= 0.0) return radii.y;
        else return radii.z;
    } else {
        if (coord.y <= 0.0) return radii.x;
        else return radii.w;
    }
}

float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    if (min(cornerCoord.x, cornerCoord.y) <= 0.0) {
        return max(cornerCoord.x, cornerCoord.y) - radius;
    }
    return length(cornerCoord) - radius;
}

float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {
    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
    if (cornerCoord.x > 0.0 || cornerCoord.y > 0.0) {
        return sign(coord) * normalize(max(cornerCoord, 0.0));
    } else {
        float blend = smoothstep(-1.0, 1.0, cornerCoord.x - cornerCoord.y);
        return sign(coord) * normalize(float2(blend, 1.0 - blend));
    }
}

float2 refractionGradient(float2 coord, float2 halfSize, float radius, float depth) {
    float2 grad = gradSdRoundedRect(coord, halfSize, radius);
    if (depth > 0.0) {
        float centerLength = length(coord);
        if (centerLength > 0.0) grad += depth * coord / centerLength;
    }
    float gradLength = length(grad);
    // 中心及轮廓连接点的零梯度保持原位采样，不能归一化为无效坐标。
    if (gradLength == 0.0) return float2(0.0);
    return grad / gradLength;
}
"""

private const val LENS_HEADER = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;

$ROUNDED_RECT_SDF

float circleMap(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

"""

private const val LENS_MAIN = """
half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
"""

private const val LENS_DISTANCE = """
    float radius = radiusAt(centeredCoord, cornerRadii);
    float sd = min(sdRoundedRect(centeredCoord, halfSize, radius), 0.0);
    if (-sd >= refractionHeight) return content.eval(coord);
    float d = circleMap(1.0 - -sd / refractionHeight) * refractionAmount;
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = refractionGradient(centeredCoord, halfSize, gradRadius, depthEffect);

"""

private const val LENS_SAMPLE = """
    float2 refractedCoord = coord + d * grad;
    return content.eval(refractedCoord);
}
"""

private const val ROUNDED_RECT_REFRACTION_SHADER = LENS_HEADER + LENS_MAIN + LENS_DISTANCE + LENS_SAMPLE

private const val ROUNDED_RECT_REFRACTION_WITH_DISPERSION_SHADER = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;
uniform float chromaticAberration;
uniform float chromaticEdgeBand;
uniform float chromaticBandHorizontal;

$ROUNDED_RECT_SDF

float circleMap(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
$LENS_DISTANCE

    float2 refractedCoord = coord + d * grad;
    // 普通透镜保留原光谱权重；dock 指示器只在选定轴超出轨道的区域色散。
    float dispersionWeight = (centeredCoord.x * centeredCoord.y) / (halfSize.x * halfSize.y);
    if (chromaticEdgeBand >= 0.0) {
        float edgeDistance = chromaticBandHorizontal > 0.5
            ? halfSize.x - abs(centeredCoord.x)
            : halfSize.y - abs(centeredCoord.y);
        // A fixed local-pixel feather makes subpixel bands fade in from zero.
        // Shrinking feather with the band made the outermost pixel jump straight
        // to full dispersion for any positive band (and degenerate at zero).
        float feather = 1.0;
        dispersionWeight = 1.0 - smoothstep(chromaticEdgeBand - feather, chromaticEdgeBand, edgeDistance);
        if (dispersionWeight <= 0.0) return content.eval(refractedCoord);
    }
    float dispersionIntensity = chromaticAberration * dispersionWeight;
    float2 dispersedCoord = d * grad * dispersionIntensity;
    if (length(dispersedCoord) <= 0.15) return content.eval(refractedCoord);

    half4 color = half4(0.0);

    half4 red = content.eval(refractedCoord + dispersedCoord);
    color.r += red.r / 3.5;
    color.a += red.a / 7.0;

    half4 orange = content.eval(refractedCoord + dispersedCoord * (2.0 / 3.0));
    color.r += orange.r / 3.5;
    color.g += orange.g / 7.0;
    color.a += orange.a / 7.0;

    half4 yellow = content.eval(refractedCoord + dispersedCoord * (1.0 / 3.0));
    color.r += yellow.r / 3.5;
    color.g += yellow.g / 3.5;
    color.a += yellow.a / 7.0;

    half4 green = content.eval(refractedCoord);
    color.g += green.g / 3.5;
    color.a += green.a / 7.0;

    half4 cyan = content.eval(refractedCoord - dispersedCoord * (1.0 / 3.0));
    color.g += cyan.g / 3.5;
    color.b += cyan.b / 3.0;
    color.a += cyan.a / 7.0;

    half4 blue = content.eval(refractedCoord - dispersedCoord * (2.0 / 3.0));
    color.b += blue.b / 3.0;
    color.a += blue.a / 7.0;

    half4 purple = content.eval(refractedCoord - dispersedCoord);
    color.r += purple.r / 7.0;
    color.b += purple.b / 3.0;
    color.a += purple.a / 7.0;

    return color;
}
"""

private const val ROUNDED_RECT_REFRACTION_WITH_FAST_DISPERSION_SHADER = """
uniform shader content;

uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;
uniform float chromaticAberration;
uniform float chromaticEdgeBand;
uniform float chromaticBandHorizontal;

$ROUNDED_RECT_SDF

float circleMap(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
$LENS_DISTANCE

    float2 refractedCoord = coord + d * grad;
    float dispersionWeight = (centeredCoord.x * centeredCoord.y) / (halfSize.x * halfSize.y);
    if (chromaticEdgeBand >= 0.0) {
        float edgeDistance = chromaticBandHorizontal > 0.5
            ? halfSize.x - abs(centeredCoord.x)
            : halfSize.y - abs(centeredCoord.y);
        float feather = 1.0;
        dispersionWeight = 1.0 - smoothstep(chromaticEdgeBand - feather, chromaticEdgeBand, edgeDistance);
        if (dispersionWeight <= 0.0) return content.eval(refractedCoord);
    }
    float2 dispersedCoord = d * grad * (chromaticAberration * dispersionWeight);
    if (length(dispersedCoord) <= 0.15) return content.eval(refractedCoord);

    half4 red = content.eval(refractedCoord + dispersedCoord);
    half4 green = content.eval(refractedCoord);
    half4 blue = content.eval(refractedCoord - dispersedCoord);
    return half4(red.r, green.g, blue.b, (red.a + green.a + blue.a) / 3.0);
}
"""
