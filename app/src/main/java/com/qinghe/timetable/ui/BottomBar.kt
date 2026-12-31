package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 底部导航 5 个页签 */
data class TabItem(val index: Int, val label: String, val icon: ImageVector)

val TABS = listOf(
    TabItem(0, "今日", Icons.Outlined.Home),
    TabItem(1, "全周", Icons.Outlined.DateRange),
    TabItem(2, "导出", Icons.Outlined.Download),
    TabItem(3, "工具", Icons.Outlined.Build),
    TabItem(4, "我的", Icons.Outlined.Person)
)

/**
 * 底部导航：实色底栏 + 细分隔线，唯一强调色给选中页签。
 * 支持按住横向拖动切换：指示块中心始终跟随手指。
 */
@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val density = LocalDensity.current
    var dragging by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableFloatStateOf(selected.toFloat()) }
    var tabWidthPx by remember { mutableFloatStateOf(1f) }
    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)

    LaunchedEffect(selected) {
        if (!dragging) dragIndex = selected.toFloat()
    }

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
            val tabW = maxWidth / TABS.size
            tabWidthPx = with(density) { tabW.toPx() }.coerceAtLeast(1f)

            // 选中背景块：位于文字与图标之后，只做颜色区分
            Box(
                Modifier
                    .offset(x = tabW * dragIndex)
                    .width(tabW)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
            )

            Row(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                dragging = true
                                dragIndex = ((start.x / tabWidthPx.coerceAtLeast(1f)) - 0.5f)
                                    .coerceIn(0f, TABS.size - 1f)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragIndex = ((change.position.x / tabWidthPx.coerceAtLeast(1f)) - 0.5f)
                                    .coerceIn(0f, TABS.size - 1f)
                            },
                            onDragEnd = {
                                val target = kotlin.math.round(dragIndex).toInt().coerceIn(0, TABS.size - 1)
                                dragging = false
                                dragIndex = target.toFloat()
                                if (target != currentSelected) currentOnSelect(target)
                            },
                            onDragCancel = {
                                dragging = false
                                dragIndex = currentSelected.toFloat()
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                TABS.forEach { t ->
                    val on = t.index == selected
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (pressed) 0.94f else 1f,
                        label = "tabScale"
                    )
                    val tint = if (on) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .pressSpring(true, 0.98f, interaction)
                            .clickable(interactionSource = interaction, indication = null) {
                                onSelect(t.index)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(t.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(
                            t.label, style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint
                        )
                    }
                }
            }
        }
    }
}
