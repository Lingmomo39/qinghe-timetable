package com.qinghe.timetable.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
    val primary = androidx.compose.ui.graphics.Color(android.graphics.Color.argb(
        255,
        (scheme.primary shr 16 and 0xFF).toInt(),
        (scheme.primary shr 8 and 0xFF).toInt(),
        (scheme.primary and 0xFF).toInt()
    ))
    val onPrimary = Color.White
    val label = if (dark) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val secondaryLabel = if (dark) Color(0xFF98989F) else Color(0xFF8E8E93)
    val bg = if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    val fill = if (dark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val separator = if (dark) Color(0xFF38383A) else Color(0xFFE5E5EA)
    val error = if (dark) Color(0xFFFF453A) else Color(0xFFFF3B30)

    return if (dark) {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.22f), onPrimaryContainer = label,
            secondary = secondaryLabel, secondaryContainer = fill, onSecondaryContainer = label,
            tertiary = primary, tertiaryContainer = primary.copy(alpha = 0.18f),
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
            primaryContainer = primary.copy(alpha = 0.12f), onPrimaryContainer = label,
            secondary = secondaryLabel, secondaryContainer = fill, onSecondaryContainer = label,
            tertiary = primary, tertiaryContainer = primary.copy(alpha = 0.10f),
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
fun AmbientBackdrop(dark: Boolean, primary: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(if (dark) Color(0xFF08080C) else Color(0xFFF2F2F7))
        val blobs = listOf(
            Triple(Offset(w * 0.12f, h * 0.10f), w * 0.72f, primary.copy(alpha = if (dark) 0.24f else 0.20f)),
            Triple(Offset(w * 0.92f, h * 0.28f), w * 0.68f,
                if (dark) Color(0xFF3A2A6B).copy(alpha = 0.32f) else Color(0xFFC7DBFF).copy(alpha = 0.55f)),
            Triple(Offset(w * 0.22f, h * 0.78f), w * 0.78f,
                if (dark) Color(0xFF164A5A).copy(alpha = 0.30f) else Color(0xFFFFD9E8).copy(alpha = 0.45f)),
            Triple(Offset(w * 0.88f, h * 0.92f), w * 0.62f,
                if (dark) Color(0xFF5B3320).copy(alpha = 0.24f) else Color(0xFFFFE7B8).copy(alpha = 0.42f))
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
