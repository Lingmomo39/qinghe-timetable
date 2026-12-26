package com.qinghe.timetable.ui

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.glass.lens
import com.qinghe.timetable.glass.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

/**
 * iOS 26 Liquid Glass 质感（全局统一）：
 * - 底层只有一个 AmbientBackdrop capture 层，只录背景光斑，不录任何 UI 控件；
 *   所有玻璃消费者都从这一层采样，因此按钮/卡片之间不会互相递归录制。
 * - [LocalGlassAmount] 用 spring 在 0（不透明）→ 0.5（毛玻璃）→ 1（液态玻璃）之间连续动画，
 *   不透明度、饱和度、模糊半径、折射与色散强度都跟着插值，切换模式不再硬切。
 */
object Glass {
    var mode: String = "liquid"   // off / glass / liquid
    val enabled: Boolean get() = mode != "off"
    val liquid: Boolean get() = mode == "liquid"
}

val LocalGlassAmount = compositionLocalOf { 0f }
val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }

/** 玻璃模式 → 连续强度动画值；切换 off / glass / liquid 时所有控件同步过渡 */
@Composable
fun rememberGlassAmount(mode: String): Float = animateFloatAsState(
    targetValue = when (mode) {
        "off" -> 0f
        "glass" -> 0.5f
        else -> 1f
    },
    animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f, visibilityThreshold = 0.001f),
    label = "glassAmount"
).value

@Composable
fun rememberAppBackdrop(dark: Boolean): LayerBackdrop {
    val onDraw: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit = {
        drawRect(if (dark) Color(0xFF08080C) else Color(0xFFECECF3))
        drawContent()
    }
    return rememberLayerBackdrop(onDraw = onDraw)
}

fun Modifier.captureBackdrop(backdrop: LayerBackdrop): Modifier = this.layerBackdrop(backdrop)

/** 主题当前是否深色 */
@Composable
fun isDarkSurface(): Boolean {
    val c = MaterialTheme.colorScheme.surface
    return c == Color(0xFF000000) || c.luminance() < 0.25f
}

/**
 * 统一按压回弹动画（与底栏页签一致：spring 0.45 / 900，按下缩到 [scale]）。
 * 可单独叠加在任意已有外观的控件上。
 */
@Composable
fun Modifier.pressSpring(
    enabled: Boolean = true,
    scale: Float = 0.94f,
    interactionSource: MutableInteractionSource? = null
): Modifier {
    val src = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (enabled && pressed) scale else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "glassPress"
    )
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

/**
 * 全 App 统一的玻璃表面 Modifier：
 * 按压回弹 + 三档玻璃连续动画 + 顶部高光细边。
 * 当不在 backdrop 作用域内（如弹层窗口）时自动退化为「按压回弹 + 实色」，绝不闪烁或崩溃。
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    opaqueColor: Color? = null,
    tintColor: Color? = null,
    interactive: Boolean = true,
    pressedScale: Float = 0.95f,
    rimWidth: Dp = 0.85.dp,
    interactionSource: MutableInteractionSource? = null,
    /** 是否使用真实 backdrop 折射。列表行/卡片默认关闭以免一屏几十次采样导致卡顿 */
    backdrop: Boolean = false
): Modifier {
    val amount = LocalGlassAmount.current
    val layerBackdrop = LocalGlassBackdrop.current
    val density = LocalDensity.current
    val dark = isDarkSurface()
    val src = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (interactive && pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "glassSurfacePress"
    )
    val opaque = opaqueColor ?: MaterialTheme.colorScheme.surfaceContainerLow
    val tint = tintColor ?: if (dark) Color.White.copy(0.11f) else Color.White.copy(0.34f)
    val rim = if (dark) Color.White.copy(0.34f) else Color.White.copy(0.90f)
    val liquidPart = ((amount - 0.45f) / 0.55f).coerceIn(0f, 1f)

    val useRealBackdrop = backdrop && amount > 0.01f && layerBackdrop != null &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val surface = if (!useRealBackdrop) {
        // 轻量毛玻璃：不录制 backdrop，用渐变 + 亮边随玻璃强度连续过渡，保证列表滑动流畅
        Modifier
            .background(
                if (amount <= 0.01f) opaque
                else opaque.copy(alpha = (1f - amount * 0.30f).coerceIn(0.45f, 1f)),
                shape
            )
            .then(
                if (amount > 0.01f) Modifier.background(
                    Brush.verticalGradient(
                        listOf(
                            tint.copy(alpha = (tint.alpha * 1.2f * amount).coerceIn(0f, 1f)),
                            Color.Transparent
                        )
                    ),
                    shape
                ) else Modifier
            )
            .border(rimWidth * amount, rim.copy(alpha = rim.alpha * amount), shape)
    } else {
        Modifier
            .drawBackdrop(
                backdrop = layerBackdrop!!,
                shape = { shape },
                effects = {
                    if (amount > 0.02f) vibrancy(1f + 0.5f * amount)
                    if (amount > 0.02f) blur(with(density) { 4.dp.toPx() * amount })
                    if (liquidPart > 0.02f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        lens(
                            refractionHeight = with(density) { 24.dp.toPx() * liquidPart },
                            refractionAmount = with(density) { 24.dp.toPx() * liquidPart },
                            depthEffect = true,
                            chromaticAberration = 0.3f * liquidPart
                        )
                    }
                },
                onDrawSurface = {
                    val solid = 1f - amount
                    if (solid > 0.01f) drawRect(opaque.copy(alpha = solid))
                    if (amount > 0.01f) drawRect(tint.copy(alpha = tint.alpha * amount))
                }
            )
            .border(rimWidth * amount, rim.copy(alpha = rim.alpha * amount), shape)
    }
    return this.graphicsLayer { scaleX = scale; scaleY = scale }.then(surface)
}

/** iOS 风格玻璃容器：用于底部导航、分组卡片、分段控件 */
@Composable
fun LiquidGlassBox(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    tint: Color = Color.Unspecified,
    interactive: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = isDarkSurface()
    val surfaceColor = if (tint != Color.Unspecified) tint
    else if (dark) Color.White.copy(0.08f) else Color.White.copy(0.22f)
    val baseModifier = modifier.glassSurface(
        shape = shape, tintColor = surfaceColor, interactive = interactive, backdrop = true
    )
    Box(baseModifier, contentAlignment = Alignment.Center, content = content)
}

internal fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** iOS 分组卡片容器：半透明白底 + 细亮边，轻盈通透；不参与 backdrop 录制避免递归崩溃 */
@Composable
fun IosGroupCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val dark = isDarkSurface()
    val shape = RoundedCornerShape(20.dp)
    val opaque = if (dark) Color.White.copy(0.10f) else Color.White.copy(0.72f)
    val cardModifier = modifier.fillMaxWidth().then(
        Modifier.background(
            Brush.verticalGradient(
                listOf(
                    if (dark) Color.White.copy(0.13f + 0.03f * amount) else Color.White.copy(0.82f - 0.15f * amount),
                    if (dark) Color.White.copy(0.06f) else Color.White.copy(0.62f - 0.20f * amount)
                )
            ),
            shape
        ).border(0.9.dp, if (dark) Color.White.copy(0.24f + 0.10f * amount) else Color.White.copy(0.95f), shape)
    )
    Box(cardModifier.clip(shape)) {
        Column(content = content)
    }
}

@Composable
fun LiquidGlassDivider() {
    Box(Modifier.fillMaxWidth().height(0.75.dp).background(
        Brush.verticalGradient(listOf(Color.White.copy(0.55f), Color.Transparent))
    ))
}
