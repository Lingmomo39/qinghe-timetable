package com.qinghe.timetable.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.qinghe.timetable.ui.Monet.Scheme

/**
 * iOS 风格配色：系统分组灰 / 纯白卡片 / 细灰分隔线，强调色沿用莫奈取色。
 * 相比 Material 的表面层级，iOS 更克制：背景一整片冷灰，内容以白色圆角分组容器呈现。
 */
fun iosColorScheme(scheme: Scheme, dark: Boolean): ColorScheme {
    val primary = Color(scheme.primary.toInt())
    val onPrimary = Color(scheme.onPrimary.toInt())
    val tertiary = Color(scheme.tertiary.toInt())
    val label = if (dark) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val secondaryLabel = if (dark) Color(0xFFAEAEB2) else Color(0xFF636366)
    val bg = if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    val fill = if (dark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val separator = if (dark) Color(0xFF38383A) else Color(0xFFE5E5EA)
    val error = if (dark) Color(0xFFFF453A) else Color(0xFFFF3B30)
    // 容器色用「卡片色 + 主色」混成不透明色：半透明容器叠在玻璃背景上会发暗，导致深底黑字看不清
    fun mix(base: Color, tint: Color, ratio: Float) = Color(
        red = base.red + (tint.red - base.red) * ratio,
        green = base.green + (tint.green - base.green) * ratio,
        blue = base.blue + (tint.blue - base.blue) * ratio,
        alpha = 1f
    )
    val surfaceBase = if (dark) fill else card
    val primaryContainer = mix(surfaceBase, primary, if (dark) 0.30f else 0.16f)
    val tertiaryContainer = mix(surfaceBase, tertiary, if (dark) 0.26f else 0.14f)

    return if (dark) {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = label,
            secondary = secondaryLabel, secondaryContainer = fill, onSecondaryContainer = label,
            tertiary = tertiary, tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = label,
            surface = bg, surfaceVariant = fill,
            surfaceContainerLowest = bg, surfaceContainerLow = card,
            surfaceContainer = fill, surfaceContainerHigh = fill, surfaceContainerHighest = fill,
            onSurface = label, onSurfaceVariant = secondaryLabel,
            outline = separator, outlineVariant = separator,
            error = error, onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = label,
            secondary = secondaryLabel, secondaryContainer = fill, onSecondaryContainer = label,
            tertiary = tertiary, tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = label,
            surface = bg, surfaceVariant = fill,
            surfaceContainerLowest = card, surfaceContainerLow = card,
            surfaceContainer = fill, surfaceContainerHigh = fill, surfaceContainerHighest = fill,
            onSurface = label, onSurfaceVariant = secondaryLabel,
            outline = separator, outlineVariant = separator,
            error = error, onError = Color.White
        )
    }
}

/**
 * iOS 26 Liquid Glass 的氛围背景：在底层铺几团柔和的彩色光斑。
 * 玻璃要显出质感，背后必须有可采样的颜色与明暗变化；纯色背景下折射几乎看不出来。
 */
@Composable
fun AmbientBackdrop(dark: Boolean, primary: Color, modifier: Modifier = Modifier, animate: Boolean = true) {
    val phase: Float by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = infiniteRepeatable(
            tween(9000),
            RepeatMode.Reverse
        ),
        label = "ambientDrift"
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // 必须是不透明底色：glass 库录制 layerBackdrop 时透明像素会因 premultiplied alpha 变黑
        drawRect(if (dark) Color(0xFF08080C) else Color(0xFFECECF3))
        val d = (phase - 0.5f) * 0.06f
        val blobs = listOf(
            Triple(Offset(w * (0.12f + d), h * (0.10f - d)), w * 0.78f,
                primary.copy(alpha = if (dark) 0.34f else 0.30f)),
            Triple(Offset(w * (0.92f - d), h * (0.28f + d)), w * 0.72f,
                if (dark) Color(0xFF4B3596).copy(alpha = 0.42f) else Color(0xFF9FCBFF).copy(alpha = 0.68f)),
            Triple(Offset(w * (0.22f + d), h * (0.78f + d)), w * 0.82f,
                if (dark) Color(0xFF14627A).copy(alpha = 0.38f) else Color(0xFFFFB8D9).copy(alpha = 0.62f)),
            // 底部导航正后方：高对比彩色光团，让透镜折射与色散肉眼可见
            Triple(Offset(w * 0.20f, h * 0.94f), w * 0.44f,
                if (dark) Color(0xFF2A6BFF).copy(alpha = 0.55f) else Color(0xFF7FB3FF).copy(alpha = 0.80f)),
            Triple(Offset(w * 0.54f, h * 0.97f), w * 0.42f,
                if (dark) Color(0xFFC2469B).copy(alpha = 0.52f) else Color(0xFFFF9EC4).copy(alpha = 0.78f)),
            Triple(Offset(w * 0.86f, h * 0.93f), w * 0.44f,
                if (dark) Color(0xFF2FA6A0).copy(alpha = 0.48f) else Color(0xFFFFD07A).copy(alpha = 0.78f))
        )
        blobs.forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                    center = center,
                    radius = radius
                ),
                center = center,
                radius = radius
            )
        }
    }
}
