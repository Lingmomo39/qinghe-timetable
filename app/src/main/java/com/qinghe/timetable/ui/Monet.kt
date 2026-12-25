package com.qinghe.timetable.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.*
import java.util.Calendar

/** 莫奈取色：种子色 → OKLCH 色调板（与网页版 monet.js 算法一致） */
object Monet {
    data class Scheme(
        val primary: Long, val onPrimary: Long, val primaryContainer: Long, val onPrimaryContainer: Long,
        val secondary: Long, val secondaryContainer: Long, val onSecondaryContainer: Long,
        val tertiary: Long, val tertiaryContainer: Long, val onTertiaryContainer: Long,
        val surface: Long, val surfaceDim: Long, val surfaceContainerLow: Long, val surfaceContainer: Long,
        val surfaceContainerHigh: Long, val onSurface: Long, val onSurfaceVariant: Long,
        val outline: Long, val outlineVariant: Long, val error: Long, val onError: Long
    )

    private fun srgbToLin(c: Double): Double = if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    private fun linToSrgb(c: Double): Double = if (c <= 0.0031308) 12.92 * c else 1.055 * Math.pow(c, 1 / 2.4) - 0.055

    private fun hexToRgb(hex: String): DoubleArray {
        var h = hex.replace("#", "")
        if (h.length == 3) h = "${h[0]}${h[0]}${h[1]}${h[1]}${h[2]}${h[2]}"
        return doubleArrayOf(
            h.substring(0, 2).toInt(16).toDouble(),
            h.substring(2, 4).toInt(16).toDouble(),
            h.substring(4, 6).toInt(16).toDouble()
        )
    }

    private fun toHex(rgb: DoubleArray): Long {
        var r = Math.round(rgb[0]).toInt().coerceIn(0, 255)
        var g = Math.round(rgb[1]).toInt().coerceIn(0, 255)
        var b = Math.round(rgb[2]).toInt().coerceIn(0, 255)
        return 0xFF000000L or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
    }

    private fun rgbToOklch(rgb: DoubleArray): DoubleArray {
        val r = srgbToLin(rgb[0] / 255); val g = srgbToLin(rgb[1] / 255); val b = srgbToLin(rgb[2] / 255)
        val l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
        val m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
        val s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b
        val l_ = Math.cbrt(l); val m_ = Math.cbrt(m); val s_ = Math.cbrt(s)
        val L = 0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_
        val A = 1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_
        val B = 0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_
        val C = Math.sqrt(A * A + B * B)
        var H = Math.atan2(B, A) * 180 / Math.PI
        if (H < 0) H += 360
        return doubleArrayOf(L, C, H)
    }

    private fun oklchToRgb(L: Double, C: Double, H: Double): DoubleArray {
        val h = H * Math.PI / 180
        val a = C * Math.cos(h); val b = C * Math.sin(h)
        val l_ = L + 0.3963377774 * a + 0.2158037573 * b
        val m_ = L - 0.1055613458 * a - 0.0638541728 * b
        val s_ = L - 0.0894841775 * a - 1.2914855480 * b
        val l = l_ * l_ * l_; val m = m_ * m_ * m_; val s = s_ * s_ * s_
        val r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s
        val g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s
        val bb = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
        return doubleArrayOf(linToSrgb(r) * 255, linToSrgb(g) * 255, linToSrgb(bb) * 255)
    }

    private fun tone(hue: Double, chroma: Double, t: Int): Long {
        val L = t / 100.0
        val c = chroma * if (t < 15 || t > 95) 0.45 else 1.0
        return toHex(oklchToRgb(L, c, hue))
    }

    fun scheme(seedHex: String, dark: Boolean): Scheme {
        val seed = hexToRgb(seedHex)
        val o = rgbToOklch(seed)
        val hue = o[2]
        val baseC = Math.max(0.03, Math.min(o[1], 0.17))
        fun P(t: Int) = tone(hue, baseC, t)
        fun S(t: Int) = tone(hue, baseC * 0.42, t)
        fun T(t: Int) = tone((hue + 55) % 360, baseC * 0.62, t)
        fun N(t: Int) = tone(hue, baseC * 0.06, t)

        return if (!dark) {
            Scheme(
                primary = P(38), onPrimary = N(99), primaryContainer = P(90), onPrimaryContainer = P(12),
                secondary = S(40), secondaryContainer = S(92), onSecondaryContainer = S(14),
                tertiary = T(40), tertiaryContainer = T(92), onTertiaryContainer = T(14),
                surface = N(99), surfaceDim = N(96), surfaceContainerLow = N(97), surfaceContainer = N(95),
                surfaceContainerHigh = N(92), onSurface = N(12), onSurfaceVariant = N(38),
                outline = N(64), outlineVariant = N(86), error = 0xFFB3261E, onError = 0xFFFFFFFF
            )
        } else {
            Scheme(
                primary = P(80), onPrimary = P(16), primaryContainer = P(28), onPrimaryContainer = P(92),
                secondary = S(80), secondaryContainer = S(26), onSecondaryContainer = S(90),
                tertiary = T(80), tertiaryContainer = T(26), onTertiaryContainer = T(90),
                surface = N(8), surfaceDim = N(6), surfaceContainerLow = N(11), surfaceContainer = N(13),
                surfaceContainerHigh = N(17), onSurface = N(92), onSurfaceVariant = N(78),
                outline = N(58), outlineVariant = N(28), error = 0xFFF2B8B5, onError = 0xFF601410
            )
        }
    }

    val PRESETS = listOf(
        "莫奈·睡莲" to "#7a8fd8", "莫奈·日出" to "#e07a5f", "莫奈·草甸" to "#6f9e6b",
        "莫奈·睡莲池" to "#8e7cc3", "莫奈·罂粟" to "#d94f4f", "莫奈·晨雾" to "#7f9aa6",
        "樱花" to "#e79aab", "海盐" to "#4fa8b8"
    )

    val DARK_PRESETS = listOf(
        "夜蓝" to "#4a63c8", "墨绿" to "#3f8f6e", "暗紫" to "#7c5bb8",
        "酒红" to "#a8495a", "石墨" to "#6b7280"
    )
}

fun argb(v: Long): Color = Color(v.toInt())

/** 主题调色板（提供给 Compose 各页使用） */
data class QhPalette(
    val scheme: Monet.Scheme,
    val dark: Boolean
) {
    val bg = argb(scheme.surface)
    val card = argb(scheme.surfaceContainerLow)
    val cardHigh = argb(scheme.surfaceContainer)
    val text = argb(scheme.onSurface)
    val muted = argb(scheme.onSurfaceVariant)
    val primary = argb(scheme.primary)
    val onPrimary = argb(scheme.onPrimary)
    val primaryContainer = argb(scheme.primaryContainer)
    val onPrimaryContainer = argb(scheme.onPrimaryContainer)
    val tertiaryContainer = argb(scheme.tertiaryContainer)
    val outline = argb(scheme.outline)
    val outlineVariant = argb(scheme.outlineVariant)
    val error = argb(scheme.error)
    val secondaryContainer = argb(scheme.secondaryContainer)
    val onSecondaryContainer = argb(scheme.onSecondaryContainer)
}

@Composable
fun rememberPalette(seed: String, darkSeed: String, dark: Boolean): QhPalette =
    remember(seed, darkSeed, dark) {
        QhPalette(Monet.scheme(if (dark) darkSeed else seed, dark), dark)
    }
