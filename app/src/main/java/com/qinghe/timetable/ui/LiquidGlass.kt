package com.qinghe.timetable.ui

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 统一按压回弹，幅度尽量小，避免页面晃动 */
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
 * 标准表面：实色底 + 1dp 细边，不带任何阴影、光晕或渐变。
 * 保留旧函数名是为了让页面代码保持稳定。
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
    val src = interactionSource ?: remember { MutableInteractionSource() }
    val surface = opaqueColor ?: MaterialTheme.colorScheme.surfaceContainerLow
    val edge = MaterialTheme.colorScheme.outlineVariant
    return this
        .background(surface, shape)
        .border(rimWidth, edge, shape)
        .pressSpring(interactive, pressedScale, src)
}

/** 全应用统一的基础卡片 */
@Composable
fun QhCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(12.dp),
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

/** 列表行之间的 1dp 分隔线 */
@Composable
fun GlassRowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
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
