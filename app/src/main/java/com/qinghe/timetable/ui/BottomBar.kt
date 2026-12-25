package com.qinghe.timetable.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

/** 底部导航 5 个页签 */
data class TabItem(val index: Int, val label: String, val icon: ImageVector)

val TABS = listOf(
    TabItem(0, "今日", Icons.Filled.Home),
    TabItem(1, "全周", Icons.Filled.DateRange),
    TabItem(2, "导出", Icons.Filled.Download),
    TabItem(3, "工具", Icons.Filled.Build),
    TabItem(4, "我的", Icons.Filled.Person)
)

/**
 * 底部胶囊导航：
 * 选中指示块用 spring 在 5 个页签之间滑动，按下的页签会先缩一下再回弹，
 * 整体是液态玻璃胶囊（低版本自动退回半透明胶囊）。
 */
@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit, backdrop: LayerBackdrop? = null) {
    val glass = Glass.enabled && backdrop != null
    val dark = MaterialTheme.colorScheme.surface == Color(0xFF000000) ||
        MaterialTheme.colorScheme.surface.luminance() < 0.25f
    val shape = RoundedCornerShape(31.dp)
    val glassModifier = if (glass) {
        Modifier.drawBackdrop(
            backdrop = backdrop!!,
            shape = { shape },
            effects = {
                vibrancy()
                blur(10.dp.toPx())
                lens(20.dp.toPx(), 40.dp.toPx(), depthEffect = true, chromaticAberration = true)
            },
            highlight = {
                Highlight(
                    width = 1.5.dp,
                    blurRadius = 0.7.dp,
                    alpha = 1f,
                    style = HighlightStyle.Default(intensity = 0.9f, angle = 45f, falloff = 0.75f)
                )
            },
            shadow = { Shadow(radius = 20.dp, alpha = 0.30f) },
            innerShadow = { InnerShadow(radius = 8.dp, alpha = 0.18f) },
            onDrawSurface = { drawRect(if (dark) Color.White.copy(0.08f) else Color.White.copy(0.22f)) }
        )
    } else Modifier
    // 指示器位置动画：沿用 BiliPai 的弹簧参数（位置 spring(1f, 1000f)、速度回到原位时收一点）
    val index by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "tabIndicator"
    )
    // 速度驱动的拉伸/压缩：用两个相邻状态间差值近似速度，移动中 X 拉宽、Y 压扁，停下回弹
    var lastSelected by remember { mutableStateOf(selected) }
    val velocity = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(selected) {
        val dir = (selected - lastSelected).toFloat()
        lastSelected = selected
        velocity.snapTo(if (dir != 0f) dir * 1.2f else 0f)
        velocity.animateTo(0f, androidx.compose.animation.core.spring(0.5f, 300f))
    }

    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(62.dp)
    ) {
        if (!glass) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = shape,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxSize()
            ) {}
        }
        Box(Modifier.fillMaxSize().then(glassModifier))

        // 选中指示胶囊：随选中项滑动，带液态玻璃高光
        BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
            val tabW = maxWidth / TABS.size
            // 选中胶囊：滑动过程中按与目标位置的距离轻微拉伸，形成液态拖拽感
            Box(
                Modifier
                    .offset(x = tabW * index)
                    .width(tabW)
                    .fillMaxHeight()
                    .graphicsLayer {
                        // 距离目标位置越远拉得越宽（BiliPai 的 deformation 思路）：X 拉伸、Y 略压
                        val dx = index - kotlin.math.round(index)
                        val deform = kotlin.math.abs(dx) * 0.22f + kotlin.math.abs(velocity.value) * 0.12f
                        scaleX = 1f + deform
                        scaleY = 1f - deform * 0.45f
                        alpha = 1f
                    }
                    .clip(RoundedCornerShape(27.dp))
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    )
            )
        }

        Row(Modifier.fillMaxSize().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            TABS.forEach { t ->
                val on = t.index == selected
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.86f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
                    label = "tabScale"
                )
                val tint by animateColorAsState(
                    targetValue = if (on) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(stiffness = 600f),
                    label = "tabTint"
                )
                Column(
                    Modifier
                        .weight(1f).fillMaxHeight()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clickable(
                            interactionSource = interaction,
                            indication = null
                        ) { onSelect(t.index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(t.icon, contentDescription = t.label, tint = tint, modifier = Modifier.size(22.dp))
                    Text(
                        t.label, fontSize = 10.5.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint
                    )
                }
            }
        }
    }
}
