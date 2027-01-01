package com.qinghe.timetable.ui

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
 * 两种界面风格，在「我的」里切换：
 * - standard：暖中性实色（纸张底 + 白卡片 + 1dp 细边），无光晕无渐变
 * - liquid：液态玻璃（背景光斑 + 模糊 + 折射 + 色散），沿用 BiliPai/miuix-blur 引擎
 */
object Glass {
    /** 由 AppShell 根据 settings.glassUi 写入 */
    @Volatile var mode: String = "off"
    val enabled: Boolean get() = mode != "off"
    val liquid: Boolean get() = mode == "liquid"
}

/** 0 = 标准实色，1 = 液态玻璃；切换时用动画平滑过渡 */
val LocalGlassAmount = compositionLocalOf { 0f }
val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
fun rememberGlassAmount(enabled: Boolean): Float = animateFloatAsState(
    targetValue = if (enabled) 1f else 0f,
    animationSpec = androidx.compose.animation.core.tween(420),
    label = "glassAmount"
).value

/** 只录背景光斑，不录任何界面控件：所有玻璃消费者共享采样、互不递归 */
@Composable
fun rememberAppBackdrop(dark: Boolean): LayerBackdrop {
    val onDraw: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit = {
        drawRect(if (dark) Color(0xFF08080C) else Color(0xFFECECF3))
        drawContent()
    }
    return rememberLayerBackdrop(onDraw = onDraw)
}

fun Modifier.captureBackdrop(backdrop: LayerBackdrop): Modifier = this.layerBackdrop(backdrop)

/** 统一按压回弹 */
@Composable
fun Modifier.pressSpring(
    enabled: Boolean = true,
    scale: Float = 0.98f,
    interactionSource: MutableInteractionSource? = null
): Modifier {
    val src = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (enabled && pressed) scale else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 700f),
        label = "press"
    )
    return this.graphicsLayer { scaleX = s; scaleY = s }
}

/**
 * 统一表面：
 * - 标准风格：实色底 + 1dp 细边
 * - 玻璃风格：半透明底 + 顶部高光 + 细亮边；[backdrop] 为 true 时（仅底栏等少数位置）
 *   走真实 backdrop 模糊 + 透镜折射，列表卡片不开启以避免滑动掉帧
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(12.dp),
    opaqueColor: Color? = null,
    tintColor: Color? = null,
    interactive: Boolean = true,
    pressedScale: Float = 0.98f,
    rimWidth: Dp = 1.dp,
    interactionSource: MutableInteractionSource? = null,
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
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 700f),
        label = "surfacePress"
    )
    val opaque = opaqueColor ?: MaterialTheme.colorScheme.surfaceContainerLow
    val liquidPart = ((amount - 0.45f) / 0.55f).coerceIn(0f, 1f)
    val rim = if (dark) Color.White.copy(0.34f) else Color.White.copy(0.90f)
    val tint = tintColor ?: if (dark) Color.White.copy(0.11f) else Color.White.copy(0.34f)

    val decoration: Modifier = when {
        amount <= 0.01f -> Modifier
            .background(opaque, shape)
            .border(rimWidth, MaterialTheme.colorScheme.outlineVariant, shape)
        backdrop && layerBackdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> Modifier
            .drawBackdrop(
                backdrop = layerBackdrop,
                shape = { shape },
                effects = {
                    vibrancy(1f + 0.5f * amount)
                    blur(with(density) { 4.dp.toPx() * amount })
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
                    drawRect(tint.copy(alpha = tint.alpha * amount))
                }
            )
            .border(rimWidth * amount, rim.copy(alpha = rim.alpha * amount), shape)
        else -> Modifier
            .background(opaque.copy(alpha = (1f - amount * 0.30f).coerceIn(0.45f, 1f)), shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        tint.copy(alpha = (tint.alpha * 1.2f * amount).coerceIn(0f, 1f)),
                        Color.Transparent
                    )
                ),
                shape
            )
            .border(rimWidth * amount, rim.copy(alpha = rim.alpha * amount), shape)
    }
    return this.then(decoration).graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * 全应用统一的基础卡片：标准风格是 12dp 实色卡片，玻璃风格自动变成 20dp 毛玻璃卡片。
 */
@Composable
fun QhCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(if (LocalGlassAmount.current > 0.01f) 20.dp else 12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val built = if (onClick != null) {
        val src = remember { MutableInteractionSource() }
        modifier
            .glassSurface(shape = shape, interactionSource = src)
            .pressSpring(true, 0.99f, src)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
    } else {
        modifier.glassSurface(shape = shape, interactive = false)
    }
    Box(built.clip(shape)) { Column(content = content) }
}

/** 兼容旧名：分组卡片即 QhCard */
@Composable
fun IosGroupCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) = QhCard(modifier, onClick, content = content)

/** 列表行之间的分隔线：玻璃风格用半透明白细线，标准风格用主题细线 */
@Composable
fun GlassRowDivider() {
    val amount = LocalGlassAmount.current
    val color = if (amount > 0.01f) Color.White.copy(alpha = 0.35f)
    else MaterialTheme.colorScheme.outlineVariant
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(color)
    )
}

/** 统一图标按钮：40dp 可点区域 */
@Composable
fun QhIconButton(
    onClick: () -> Unit,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val src = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressSpring(true, 0.92f, src)
            .clip(RoundedCornerShape(10.dp))
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .size(40.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

internal fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

@Composable
fun isDarkSurface(): Boolean {
    val c = MaterialTheme.colorScheme.surface
    return c.luminance() < 0.25f
}
