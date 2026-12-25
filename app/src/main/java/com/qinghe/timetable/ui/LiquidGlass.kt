package com.qinghe.timetable.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/**
 * iOS 26 Liquid Glass 质感：
 * - 底层 AmbientBackdrop 提供可折射的彩色光斑
 * - 强模糊 + 透镜折射(Android 13+) + 饱和度增强 + 镜面高光细边 + 内阴影 + 外投影
 * - Android 12 以下用半透明渐变 + 亮边模拟，不崩溃
 */
object Glass {
    var mode: String = "liquid"   // off / glass / liquid
    val enabled: Boolean get() = mode != "off"
    val liquid: Boolean get() = mode == "liquid"
}

@Composable
fun rememberAppBackdrop(dark: Boolean): LayerBackdrop {
    val bg = if (dark) Color(0xFF08080C) else Color(0xFFECECF3)
    val onDraw: androidx.compose.ui.graphics.drawscope.ContentDrawScope.() -> Unit = {
        drawRect(bg)
        drawContent()
    }
    return rememberLayerBackdrop(onDraw = onDraw)
}

fun Modifier.captureBackdrop(backdrop: LayerBackdrop): Modifier = this.layerBackdrop(backdrop)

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
    val dark = MaterialTheme.colorScheme.surface == Color(0xFF000000) ||
        MaterialTheme.colorScheme.surface.luminance() < 0.25f
    val surfaceColor = if (tint != Color.Unspecified) tint
    else if (dark) Color.White.copy(0.08f) else Color.White.copy(0.22f)
    val rim = if (dark) Color.White.copy(0.36f) else Color.White.copy(0.88f)

    val baseModifier = if (!Glass.enabled) {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
    } else if (!Glass.liquid || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        // 玻璃档 / 低版本：半透明渐变 + 顶部亮边
        Modifier
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (dark) Color.White.copy(0.22f) else Color.White.copy(0.62f),
                        if (dark) Color.White.copy(0.06f) else Color.White.copy(0.28f)
                    )
                ),
                shape
            )
            .border(0.75.dp, rim, shape)
    } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        // Android 12：有 RenderEffect 模糊与高光，但没有 AGSL 透镜折射
        Modifier.drawPlainBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(16.dp.toPx())
            },
            onDrawSurface = { drawRect(surfaceColor) }
        ).border(0.8.dp, rim, shape)
    } else {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                blur(10.dp.toPx())
                lens(20.dp.toPx(), 40.dp.toPx(), depthEffect = true, chromaticAberration = true)
            },
            highlight = {
                Highlight(
                    width = 1.2.dp,
                    blurRadius = 0.6.dp,
                    alpha = 1f,
                    style = HighlightStyle.Default(intensity = 0.85f, angle = 45f, falloff = 0.8f)
                )
            },
            shadow = { Shadow(radius = 20.dp, alpha = 0.26f) },
            innerShadow = { InnerShadow(radius = 8.dp, alpha = 0.16f) },
            onDrawSurface = { drawRect(surfaceColor) }
        )
    }
    Box(modifier.then(baseModifier), contentAlignment = Alignment.Center, content = content)
}

internal fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** iOS 分组卡片容器：传入 backdrop 时启用真实折射玻璃，否则半透明白底 + 亮边 */
@Composable
fun IosGroupCard(
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val dark = MaterialTheme.colorScheme.surface == Color(0xFF000000) ||
        MaterialTheme.colorScheme.surface.luminance() < 0.25f
    val shape = RoundedCornerShape(20.dp)
    val cardModifier = modifier.fillMaxWidth().then(
        if (backdrop != null && Glass.enabled) {
            Modifier.then(
                if (Glass.liquid && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(8.dp.toPx())
                            lens(16.dp.toPx(), 28.dp.toPx(), depthEffect = true, chromaticAberration = true)
                        },
                        highlight = {
                            Highlight(
                                width = 1.dp,
                                alpha = 1f,
                                style = HighlightStyle.Default(intensity = 0.75f, falloff = 0.85f)
                            )
                        },
                        shadow = { Shadow(radius = 14.dp, alpha = 0.18f) },
                        innerShadow = { InnerShadow(radius = 6.dp, alpha = 0.12f) },
                        onDrawSurface = { drawRect(if (dark) Color.White.copy(0.07f) else Color.White.copy(0.42f)) }
                    )
                } else {
                    Modifier.drawPlainBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(12.dp.toPx())
                        },
                        onDrawSurface = { drawRect(if (dark) Color.White.copy(0.08f) else Color.White.copy(0.52f)) }
                    ).border(0.75.dp, if (dark) Color.White.copy(0.18f) else Color.White.copy(0.85f), shape)
                }
            )
        } else {
            Modifier.background(
                if (dark) Color.White.copy(0.08f) else Color.White.copy(0.80f),
                shape
            ).border(0.75.dp, if (dark) Color.White.copy(0.16f) else Color.White.copy(0.90f), shape)
        }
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
