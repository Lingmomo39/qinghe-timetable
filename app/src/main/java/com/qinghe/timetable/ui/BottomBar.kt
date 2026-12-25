package com.qinghe.timetable.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
    val index by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "tabIndicator"
    )

    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(62.dp)
    ) {
        val shape = RoundedCornerShape(31.dp)
        if (glass) {
            LiquidGlassBox(
                backdrop = backdrop!!,
                modifier = Modifier.fillMaxSize(),
                shape = shape
            ) {}
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = shape,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxSize()
            ) {}
        }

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
                        val dx = index - kotlin.math.round(index)
                        scaleX = 1f + kotlin.math.abs(dx) * 0.18f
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
