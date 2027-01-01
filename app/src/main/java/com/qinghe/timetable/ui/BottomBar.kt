package com.qinghe.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.glass.lens
import com.qinghe.timetable.glass.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop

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
 * 底部导航，随界面风格变化：
 * - 标准风格：实色底栏 + 细分隔线，选中块实色区分
 * - 液态玻璃风格：浮动胶囊底栏，drawBackdrop 采样背景光斑做模糊 + 透镜折射 + 色散
 * 两种风格都支持按住横向拖动切换：指示块中心始终跟随手指。
 */
@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit, backdrop: Backdrop? = null) {
    val density = LocalDensity.current
    val amount = LocalGlassAmount.current
    val glass = amount > 0.01f && backdrop != null
    val dark = isDarkSurface()
    val shape = RoundedCornerShape(31.dp)
    val indicatorShape = RoundedCornerShape(if (glass) 27.dp else 10.dp)
    val liquidPart = ((amount - 0.45f) / 0.55f).coerceIn(0f, 1f)
    val opaqueShell = MaterialTheme.colorScheme.surfaceContainerLow
    val indicatorTint = MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.30f else 0.22f)

    var dragging by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableFloatStateOf(selected.toFloat()) }
    var tabWidthPx by remember { mutableFloatStateOf(1f) }
    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)

    LaunchedEffect(selected) {
        if (!dragging) dragIndex = selected.toFloat()
    }

    val shell: Modifier = if (glass) {
        Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(62.dp)
            .drawBackdrop(
                backdrop = backdrop!!,
                shape = { shape },
                effects = {
                    vibrancy(1f + 0.5f * amount)
                    blur(4.dp.toPx() * amount)
                    if (liquidPart > 0.02f) {
                        lens(
                            refractionHeight = 24.dp.toPx() * liquidPart,
                            refractionAmount = 24.dp.toPx() * liquidPart,
                            depthEffect = true,
                            chromaticAberration = 0.3f * liquidPart
                        )
                    }
                },
                onDrawSurface = {
                    val solid = 1f - amount
                    if (solid > 0.01f) drawRect(opaqueShell.copy(alpha = solid))
                    val tint = if (dark) Color.White.copy(0.12f) else Color.White.copy(0.40f)
                    drawRect(tint.copy(alpha = tint.alpha * amount))
                }
            )
    } else {
        Modifier.height(64.dp).background(MaterialTheme.colorScheme.surfaceContainerLow)
    }

    Box(Modifier.fillMaxWidth().then(shell)) {
        if (!glass) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
        }
        BoxWithConstraints(
            Modifier.fillMaxSize()
                .padding(if (glass) 4.dp else 0.dp)
                // 标准风格的分隔线画在底栏最上方，内容下移 1dp 免得压住图标
                .padding(top = if (glass) 0.dp else 1.dp)
        ) {
            val tabW = maxWidth / TABS.size
            tabWidthPx = with(density) { tabW.toPx() }.coerceAtLeast(1f)

            // 选中背景块：标准风格用实色，玻璃风格用独立透镜（10dp / 14dp / 0.5 色散）
            val indicator: Modifier = if (glass) {
                Modifier
                    .fillMaxHeight()
                    .drawBackdrop(
                        backdrop = backdrop!!,
                        shape = { indicatorShape },
                        effects = {
                            vibrancy(1f + 0.5f * amount)
                            if (liquidPart > 0.02f) {
                                lens(
                                    refractionHeight = 10.dp.toPx() * liquidPart,
                                    refractionAmount = 14.dp.toPx() * liquidPart,
                                    depthEffect = true,
                                    chromaticAberration = 0.5f * liquidPart
                                )
                            }
                        },
                        onDrawSurface = {
                            drawRect(indicatorTint.copy(alpha = indicatorTint.alpha * liquidPart))
                        }
                    )
            } else {
                Modifier
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, indicatorShape)
            }
            Box(
                Modifier
                    .offset(x = tabW * dragIndex)
                    .width(tabW)
                    .fillMaxHeight()
                    .then(indicator)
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
                    val scale by animateFloatAsState(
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
