package com.qinghe.timetable.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.R
import com.qinghe.timetable.ui.Monet.Scheme

/** 界面无衬线字体：Geist（SIL OFL），中文回退到系统字体 */
val QhSans = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold)
)

/** 标题与引文衬线字体：Newsreader（SIL OFL） */
val QhSerif = FontFamily(
    Font(R.font.newsreader_regular, FontWeight.Normal),
    Font(R.font.newsreader_medium, FontWeight.Medium)
)

private fun mix(base: Color, tint: Color, ratio: Float) = Color(
    red = base.red + (tint.red - base.red) * ratio,
    green = base.green + (tint.green - base.green) * ratio,
    blue = base.blue + (tint.blue - base.blue) * ratio,
    alpha = 1f
)

/**
 * 克制的暖中性配色：纸张底色 + 白色卡片 + 1dp 细线，强调色仍随种子色变化。
 * 不使用任何渐变或光晕，所有容器都是实色。
 */
fun iosColorScheme(scheme: Scheme, dark: Boolean): ColorScheme {
    val accent = Color(scheme.primary.toInt())
    val onAccent = Color(scheme.onPrimary.toInt())
    val tertiary = Color(scheme.tertiary.toInt())

    val bg = if (dark) Color(0xFF191816) else Color(0xFFF5F3EE)
    val card = if (dark) Color(0xFF22211E) else Color(0xFFFFFFFF)
    val fill = if (dark) Color(0xFF2A2825) else Color(0xFFEFECE4)
    val high = if (dark) Color(0xFF33312D) else Color(0xFFE7E3D9)
    val text = if (dark) Color(0xFFF2EFE7) else Color(0xFF1F1D19)
    val muted = if (dark) Color(0xFFB0AA9D) else Color(0xFF6E695F)
    val line = if (dark) Color(0xFF3A3732) else Color(0xFFDCD7CC)
    val error = if (dark) Color(0xFFF2B8B5) else Color(0xFFB3261E)

    val primaryContainer = mix(card, accent, if (dark) 0.28f else 0.14f)
    val secondaryContainer = mix(card, muted, if (dark) 0.22f else 0.12f)
    val tertiaryContainer = mix(card, tertiary, if (dark) 0.24f else 0.12f)

    return if (dark) {
        darkColorScheme(
            primary = accent, onPrimary = onAccent,
            primaryContainer = primaryContainer, onPrimaryContainer = text,
            secondary = muted, secondaryContainer = secondaryContainer, onSecondaryContainer = text,
            tertiary = tertiary, tertiaryContainer = tertiaryContainer, onTertiaryContainer = text,
            background = bg, onBackground = text,
            surface = bg, onSurface = text, surfaceVariant = fill, onSurfaceVariant = muted,
            surfaceContainerLowest = bg, surfaceContainerLow = card,
            surfaceContainer = fill, surfaceContainerHigh = high, surfaceContainerHighest = high,
            outline = line, outlineVariant = line,
            error = error, onError = Color(0xFF3B0907),
            inverseSurface = text, inverseOnSurface = bg
        )
    } else {
        lightColorScheme(
            primary = accent, onPrimary = onAccent,
            primaryContainer = primaryContainer, onPrimaryContainer = text,
            secondary = muted, secondaryContainer = secondaryContainer, onSecondaryContainer = text,
            tertiary = tertiary, tertiaryContainer = tertiaryContainer, onTertiaryContainer = text,
            background = bg, onBackground = text,
            surface = bg, onSurface = text, surfaceVariant = fill, onSurfaceVariant = muted,
            surfaceContainerLowest = card, surfaceContainerLow = card,
            surfaceContainer = fill, surfaceContainerHigh = high, surfaceContainerHighest = high,
            outline = line, outlineVariant = line,
            error = error, onError = Color.White,
            inverseSurface = text, inverseOnSurface = bg
        )
    }
}

/** 全应用只用这一套字号：标题衬线、正文无衬线、说明文字 12sp */
val QhTypography = Typography(
    headlineLarge = TextStyle(fontFamily = QhSerif, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontFamily = QhSerif, fontWeight = FontWeight.Normal, fontSize = 24.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = QhSerif, fontWeight = FontWeight.Normal, fontSize = 20.sp, lineHeight = 26.sp),
    displayMedium = TextStyle(fontFamily = QhSerif, fontWeight = FontWeight.Normal, fontSize = 40.sp, lineHeight = 46.sp),
    titleLarge = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = QhSans, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

val QhShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)
