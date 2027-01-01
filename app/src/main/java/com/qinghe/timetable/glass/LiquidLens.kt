package com.qinghe.timetable.glass

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtMost
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.effect
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.runtimeShaderEffect
import java.util.WeakHashMap

/** BiliPai LiquidLens 效果缓存：按参数缓存 RenderEffect，避免每帧重编译 AGSL */
class BackdropRenderEffectCache(parameterCount: Int) {
    private val parameters = FloatArray(parameterCount) { Float.NaN }
    private var changed = true
    private var lensEffect: RenderEffect? = null
    private var chainInput: RenderEffect? = null
    private var chainResult: RenderEffect? = null

    val needsUpdate: Boolean get() = changed || lensEffect == null

    operator fun set(index: Int, value: Float) {
        if (parameters[index] != value) {
            parameters[index] = value
            changed = true
        }
    }

    fun store(effect: RenderEffect?) {
        lensEffect = effect
        changed = false
        chainInput = null
        chainResult = null
    }

    fun applyTo(scope: BackdropEffectScope, effect: (androidx.compose.ui.graphics.RenderEffect) -> Unit) {
        val lens = lensEffect ?: return
        val input = scope.renderEffect
        if (chainResult == null || chainInput !== input) {
            effect(lens)
            chainInput = input
            chainResult = scope.renderEffect
        } else {
            scope.renderEffect = chainResult
        }
    }
}

private val lensEffectCaches = ThreadLocal.withInitial {
    WeakHashMap<BackdropEffectScope, MutableMap<Float, BackdropRenderEffectCache>>()
}

private fun BackdropEffectScope.lensEffectCache(): BackdropRenderEffectCache {
    val levels = lensEffectCaches.get().getOrPut(this) { mutableMapOf() }
    return levels.getOrPut(downscaleFactor.toFloat()) { BackdropRenderEffectCache(19) }
}

fun BackdropEffectScope.vibrancy(saturation: Float = 1.5f) {
    // 0.9.1 的 colorControls 用 Kotlin 2.4 元数据编译，Kotlin 2.2 无法解析；
    // 用相同的 AGSL 饱和度着色器直接走 runtimeShaderEffect，效果一致。
    runtimeShaderEffect(
        key = "QhVibrancy",
        shaderString = VIBRANCY_SHADER,
        uniformShaderName = "content",
    ) {
        setFloatUniform("saturation", saturation.coerceIn(0f, 2f))
    }
}

private const val VIBRANCY_SHADER = """
uniform shader content;
uniform float saturation;
half4 main(float2 coord) {
    half4 c = content.eval(coord);
    half lum = dot(c.rgb, half3(0.2126, 0.7152, 0.0722));
    c.rgb = mix(half3(lum), c.rgb, saturation);
    return c;
}
"""

/**
 * BiliPai / HyperIsland 同款圆角矩形光谱折射透镜（AGSL 7-tap 色散）。
 * 参数单位均为像素；[chromaticAberration] 0.1 轻微、0.2 苹果胶囊、0.5 强彩虹边。
 */
fun BackdropEffectScope.lens(
    refractionHeight: Float,
    refractionAmount: Float,
    depthEffect: Boolean = false,
    chromaticAberration: Float = 0f,
    chromaticEdgeBand: Float? = null,
    preferFastDispersion: Boolean = false,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (!isRuntimeShaderSupported()) return
    if (refractionHeight <= 0f || refractionAmount <= 0f || refractionAmount > 80f) return
    val cornerShape = shape as? CornerBasedShape ?: return
    val effectiveHeight = refractionHeight.coerceAtMost(size.minDimension * 0.45f)
    if (effectiveHeight <= 0f) return
    if (padding < refractionAmount) padding = refractionAmount
    val maxRadius = size.minDimension / 2f
    val isLtr = layoutDirection == LayoutDirection.Ltr
    val tl = (if (isLtr) cornerShape.topStart else cornerShape.topEnd).toPx(size, this).fastCoerceAtMost(maxRadius)
    val tr = (if (isLtr) cornerShape.topEnd else cornerShape.topStart).toPx(size, this).fastCoerceAtMost(maxRadius)
    val br = (if (isLtr) cornerShape.bottomEnd else cornerShape.bottomStart).toPx(size, this).fastCoerceAtMost(maxRadius)
    val bl = (if (isLtr) cornerShape.bottomStart else cornerShape.bottomEnd).toPx(size, this).fastCoerceAtMost(maxRadius)

    val dispersionEnabled = chromaticAberration > 0.01f
    val useFast = dispersionEnabled && preferFastDispersion
    val shaderString = when {
        !dispersionEnabled -> ROUNDED_RECT_REFRACTION_SHADER
        useFast -> ROUNDED_RECT_REFRACTION_WITH_FAST_DISPERSION_SHADER
        else -> ROUNDED_RECT_REFRACTION_WITH_DISPERSION_SHADER
    }
    val key = when {
        !dispersionEnabled -> "QhLiquidGlassLens"
        useFast -> "QhLiquidGlassLensFastDispersion"
        else -> "QhLiquidGlassLensDispersion"
    }

    val sf = downscaleFactor
    val scaledW = size.width / sf
    val scaledH = size.height / sf
    val scaledPad = padding / sf
    val scaledHeight = effectiveHeight / sf
    val scaledAmount = refractionAmount / sf
    val offset = -scaledPad
    val depth = if (depthEffect) 1f else 0f
    val edgeBand = chromaticEdgeBand?.coerceAtLeast(0f)?.div(sf) ?: -1f

    val cache = lensEffectCache()
    cache[0] = scaledW; cache[1] = scaledH; cache[2] = offset; cache[3] = offset
    cache[4] = tl / sf; cache[5] = tr / sf; cache[6] = br / sf; cache[7] = bl / sf
    cache[8] = scaledHeight; cache[9] = scaledAmount; cache[10] = depth
    cache[11] = 0f; cache[12] = chromaticAberration; cache[13] = edgeBand
    cache[14] = if (!dispersionEnabled) 0f else if (useFast) 2f else 1f
    if (cache.needsUpdate) {
        val input = renderEffect
        try {
            renderEffect = null
            runtimeShaderEffect(key, shaderString, "content") {
                setFloatUniform("size", scaledW, scaledH)
                setFloatUniform("offset", offset, offset)
                setFloatUniform("cornerRadii", tl / sf, tr / sf, br / sf, bl / sf)
                setFloatUniform("refractionHeight", scaledHeight)
                setFloatUniform("refractionAmount", -scaledAmount)
                setFloatUniform("depthEffect", depth)
                if (dispersionEnabled) {
                    setFloatUniform("chromaticBandHorizontal", 0f)
                    setFloatUniform("chromaticAberration", chromaticAberration)
                    setFloatUniform("chromaticEdgeBand", edgeBand)
                }
            }
            cache.store(renderEffect)
        } finally {
            renderEffect = input
        }
    }
    cache.applyTo(this) { effect(it) }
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

private const val LENS_DISTANCE = """
    float radius = radiusAt(centeredCoord, cornerRadii);
    float sd = min(sdRoundedRect(centeredCoord, halfSize, radius), 0.0);
    if (-sd >= refractionHeight) return content.eval(coord);
    float d = circleMap(1.0 - -sd / refractionHeight) * refractionAmount;
    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 grad = refractionGradient(centeredCoord, halfSize, gradRadius, depthEffect);
"""

private const val ROUNDED_RECT_REFRACTION_SHADER = """
$LENS_HEADER
half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
$LENS_DISTANCE
    float2 refractedCoord = coord + d * grad;
    return content.eval(refractedCoord);
}
"""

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

float circleMap(float x) { return 1.0 - sqrt(1.0 - x * x); }

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
$LENS_DISTANCE
    float2 refractedCoord = coord + d * grad;
    float dispersionWeight = (centeredCoord.x * centeredCoord.y) / (halfSize.x * halfSize.y);
    if (chromaticEdgeBand >= 0.0) {
        float edgeDistance = halfSize.y - abs(centeredCoord.y);
        dispersionWeight = 1.0 - smoothstep(chromaticEdgeBand - 1.0, chromaticEdgeBand, edgeDistance);
        if (dispersionWeight <= 0.0) return content.eval(refractedCoord);
    }
    float2 dispersedCoord = d * grad * (chromaticAberration * dispersionWeight);
    if (length(dispersedCoord) <= 0.15) return content.eval(refractedCoord);

    half4 color = half4(0.0);
    half4 red = content.eval(refractedCoord + dispersedCoord);
    color.r += red.r / 3.5; color.a += red.a / 7.0;
    half4 orange = content.eval(refractedCoord + dispersedCoord * (2.0 / 3.0));
    color.r += orange.r / 3.5; color.g += orange.g / 7.0; color.a += orange.a / 7.0;
    half4 yellow = content.eval(refractedCoord + dispersedCoord * (1.0 / 3.0));
    color.r += yellow.r / 3.5; color.g += yellow.g / 3.5; color.a += yellow.a / 7.0;
    half4 green = content.eval(refractedCoord);
    color.g += green.g / 3.5; color.a += green.a / 7.0;
    half4 cyan = content.eval(refractedCoord - dispersedCoord * (1.0 / 3.0));
    color.g += cyan.g / 3.5; color.b += cyan.b / 3.0; color.a += cyan.a / 7.0;
    half4 blue = content.eval(refractedCoord - dispersedCoord * (2.0 / 3.0));
    color.b += blue.b / 3.0; color.a += blue.a / 7.0;
    half4 purple = content.eval(refractedCoord - dispersedCoord);
    color.r += purple.r / 7.0; color.b += purple.b / 3.0; color.a += purple.a / 7.0;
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

float circleMap(float x) { return 1.0 - sqrt(1.0 - x * x); }

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centeredCoord = (coord + offset) - halfSize;
$LENS_DISTANCE
    float2 refractedCoord = coord + d * grad;
    float dispersionWeight = (centeredCoord.x * centeredCoord.y) / (halfSize.x * halfSize.y);
    if (chromaticEdgeBand >= 0.0) {
        float edgeDistance = halfSize.y - abs(centeredCoord.y);
        dispersionWeight = 1.0 - smoothstep(chromaticEdgeBand - 1.0, chromaticEdgeBand, edgeDistance);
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
