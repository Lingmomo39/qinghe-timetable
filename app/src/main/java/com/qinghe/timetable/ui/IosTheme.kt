package com.qinghe.timetable.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
 * 两套界面配色：
 * - 标准风格：克制的暖中性（纸张底色 + 白色卡片 + 1dp 细线），无渐变无光晕
 * - 液态玻璃风格：恢复 v6.5.8 的 iOS 冷灰，给光斑与玻璃卡片当底
 * 强调色仍随种子色变化。
 */
fun iosColorScheme(scheme: Scheme, dark: Boolean, glass: Boolean = false): ColorScheme {
    val accent = Color(scheme.primary.toInt())
    val onAccent = Color(scheme.onPrimary.toInt())
    val tertiary = Color(scheme.tertiary.toInt())

    val bg = if (glass) {
        if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
    } else {
        if (dark) Color(0xFF191816) else Color(0xFFF5F3EE)
    }
    val card = if (glass) {
        if (dark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    } else {
        if (dark) Color(0xFF22211E) else Color(0xFFFFFFFF)
    }
    val fill = if (glass) {
        if (dark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    } else {
        if (dark) Color(0xFF2A2825) else Color(0xFFEFECE4)
    }
    val high = if (glass) fill else if (dark) Color(0xFF33312D) else Color(0xFFE7E3D9)
    val text = if (glass) {
        if (dark) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    } else {
        if (dark) Color(0xFFF2EFE7) else Color(0xFF1F1D19)
    }
    val muted = if (glass) {
        if (dark) Color(0xFFAEAEB2) else Color(0xFF636366)
    } else {
        if (dark) Color(0xFFB0AA9D) else Color(0xFF6E695F)
    }
    val line = if (glass) {
        if (dark) Color(0xFF38383A) else Color(0xFFE5E5EA)
    } else {
        if (dark) Color(0xFF3A3732) else Color(0xFFDCD7CC)
    }
    val error = if (glass) {
        if (dark) Color(0xFFFF453A) else Color(0xFFFF3B30)
    } else {
        if (dark) Color(0xFFF2B8B5) else Color(0xFFB3261E)
    }

    val primaryContainer = if (glass) {
        mix(if (dark) fill else card, accent, if (dark) 0.30f else 0.16f)
    } else {
        mix(card, accent, if (dark) 0.28f else 0.14f)
    }
    val secondaryContainer = if (glass) fill
        else mix(card, muted, if (dark) 0.22f else 0.12f)
    val tertiaryContainer = if (glass) {
        mix(if (dark) fill else card, tertiary, if (dark) 0.26f else 0.14f)
    } else {
        mix(card, tertiary, if (dark) 0.24f else 0.12f)
    }
    val onError = if (dark && !glass) Color(0xFF3B0907) else Color.White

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
            error = error, onError = onError,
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

/**
 * 液态玻璃风格的背景：在底层铺几团柔和彩色光斑。
 * 玻璃需要背后有可采样的颜色与明暗变化，纯色背景下折射几乎看不出来。
 * [animate] 为 true 时光斑缓慢漂移（会每帧重录 backdrop，默认的应用壳传入 false）。
 */
@Composable
fun AmbientBackdrop(dark: Boolean, primary: Color, modifier: Modifier = Modifier, animate: Boolean = true) {
    val phase: Float by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(9000),
            androidx.compose.animation.core.RepeatMode.Reverse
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
