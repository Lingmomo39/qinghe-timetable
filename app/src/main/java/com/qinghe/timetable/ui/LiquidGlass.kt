package com.qinghe.timetable.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow

/**
 * 液态玻璃（AndroidLiquidGlass / Backdrop）。
 *
 * - Android 12+（API 31+）：真实模糊 + 透镜折射 + 高光/投影，背景由 layerBackdrop 捕获。
 * - 低版本：库的 blur/lens 自动不生效，这里额外叠一层半透明玻璃渐变，保证观感不退步。
 * - 性能：只在底部导航这种固定少量元素上用，不用在长列表的每一行。
 */
object Glass {
    /** 是否启用视觉效果（用户可在「莫奈取色」里关掉） */
    var enabled: Boolean = true
}

/** 给内容层挂上「可被液态玻璃采样」的标记：把 backdrop 传给需要绘制玻璃的组件 */
@Composable
fun rememberAppBackdrop(): LayerBackdrop = rememberLayerBackdrop()

fun Modifier.captureBackdrop(backdrop: LayerBackdrop): Modifier = this.layerBackdrop(backdrop)

/**
 * 液态玻璃胶囊/卡片。
 * @param backdrop 由 rememberLayerBackdrop() 创建并挂在同一个父布局的内容层上
 */
@Composable
fun LiquidGlassBox(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    tint: Color = Color.White.copy(0.30f),
    interactive: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.4f
    val surfaceColor = if (dark) Color.Black.copy(0.28f) else Color.White.copy(0.34f)
    val baseModifier = if (!Glass.enabled) {
        Modifier.background(surfaceColor, shape)
    } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        // Android 12 以下：库的渲染效果不会生效，用半透明玻璃渐变代替
        Modifier.background(
            Brush.verticalGradient(listOf(Color.White.copy(0.55f), Color.White.copy(0.28f))),
            shape
        )
    } else {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                blur(10.dp.toPx())
                lens(18.dp.toPx(), 18.dp.toPx(), depthEffect = true)
            },
            highlight = { Highlight.Default.copy(alpha = 0.55f) },
            shadow = { Shadow(alpha = 0.35f) },
            onDrawSurface = { drawRect(surfaceColor) }
        )
    }
    Box(modifier.then(baseModifier), contentAlignment = Alignment.Center, content = content)
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** 用于卡片/弹层入口的小面积玻璃高光描边，低版本安全 */
@Composable
fun LiquidGlassDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(
        Brush.verticalGradient(listOf(Color.White.copy(0.55f), Color.Transparent))
    ))
}
