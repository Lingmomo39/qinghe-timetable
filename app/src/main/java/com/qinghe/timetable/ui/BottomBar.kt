package com.qinghe.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.glass.lens
import com.qinghe.timetable.glass.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop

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
 * 底部胶囊导航 —— BiliPai 同款 miuix-blur 玻璃 + 光谱色散透镜 + 长按/按住滑动指示器：
 * - 外壳：vibrancy(1.5) + blur(20dp) + lens(24dp, 24dp, chromaticAberration=0.3f)
 * - 指示器：独立 drawBackdrop + lens(10dp, 14dp, chromaticAberration=0.5f) 光谱彩虹边
 * - 按住胶囊后横向拖动，指示器跟随手指在 5 个页签间滑动，松手落位并切换页签
 */
@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit, backdrop: Backdrop? = null) {
    val amount = LocalGlassAmount.current
    val glass = amount > 0.01f && backdrop != null
    val density = LocalDensity.current
    val dark = MaterialTheme.colorScheme.surface == Color(0xFF000000) ||
        MaterialTheme.colorScheme.surface.luminance() < 0.25f
    val shape = RoundedCornerShape(31.dp)
    val opaqueShell = MaterialTheme.colorScheme.surfaceContainerLow
    val indicatorTint = MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.30f else 0.22f)
    val fallbackTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val liquidPart = ((amount - 0.45f) / 0.55f).coerceIn(0f, 1f)

    // 拖拽状态：按下后进入 dragging，指示器中心直接跟随手指，松手落到最近页签
    var dragging by remember { mutableStateOf(false) }
    var dragPos by remember { mutableFloatStateOf(selected.toFloat()) }
    var tabWidthPx by remember { mutableFloatStateOf(1f) }
    // pointerInput(Unit) 只创建一次，闭包会拿到旧的 selected/onSelect，这里用最新值
    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelect by rememberUpdatedState(onSelect)

    LaunchedEffect(selected) {
        if (!dragging) dragPos = selected.toFloat()
    }

    val index by animateFloatAsState(
        targetValue = if (dragging) dragPos else selected.toFloat(),
        // 拖拽中直接跟手，不套弹簧，避免指示器落后手指
        animationSpec = if (dragging) androidx.compose.animation.core.snap()
        else spring(dampingRatio = 0.85f, stiffness = 1000f),
        label = "tabIndicator"
    )
    var lastSelected by remember { mutableStateOf(selected) }
    val velocity = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(selected) {
        val dir = (selected - lastSelected).toFloat()
        lastSelected = selected
        velocity.snapTo(if (dir != 0f) dir * 1.2f else 0f)
        velocity.animateTo(0f, spring(0.5f, 300f))
    }

    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(62.dp)
    ) {
        val shellModifier = if (glass) {
            Modifier.drawBackdrop(
                backdrop = backdrop!!,
                shape = { shape },
                effects = {
                    if (amount > 0.02f) vibrancy(1f + 0.5f * amount)
                    if (amount > 0.02f) blur(4.dp.toPx() * amount)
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
            Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
        }
        Box(Modifier.fillMaxSize().then(shellModifier))

        // 选中指示胶囊：独立 BiliPai 光谱透镜（10dp / 14dp / 0.5 色散）
        BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
            val tabW = maxWidth / TABS.size
            tabWidthPx = with(density) { tabW.toPx() }.coerceAtLeast(1f)
            val indicatorShape = RoundedCornerShape(27.dp)
            val indicatorModifier = if (glass && liquidPart > 0.02f) {
                Modifier.drawBackdrop(
                    backdrop = backdrop!!,
                    shape = { indicatorShape },
                    effects = {
                        vibrancy(1f + 0.5f * amount)
                        lens(
                            refractionHeight = 10.dp.toPx() * liquidPart,
                            refractionAmount = 14.dp.toPx() * liquidPart,
                            depthEffect = true,
                            chromaticAberration = 0.5f * liquidPart
                        )
                    },
                    onDrawSurface = {
                        drawRect(indicatorTint.copy(alpha = indicatorTint.alpha * liquidPart))
                    }
                )
            } else {
                Modifier.background(fallbackTint.copy(alpha = fallbackTint.alpha * amount.coerceAtLeast(0.5f)), indicatorShape)
            }
            Box(
                Modifier
                    .offset(x = tabW * index)
                    .width(tabW)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val dx = index - kotlin.math.round(index)
                        val deform = kotlin.math.abs(dx) * 0.22f + kotlin.math.abs(velocity.value) * 0.12f
                        scaleX = 1f + deform
                        scaleY = 1f - deform * 0.45f
                    }
                    .then(indicatorModifier)
                    .clip(indicatorShape)
            )
        }

        Row(
            Modifier
                .fillMaxSize()
                .padding(4.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { start ->
                            dragging = true
                            // 指示器中心对齐手指横坐标（第 i 个页签中心在 (i+0.5)*tabW）
                            dragPos = ((start.x / tabWidthPx.coerceAtLeast(1f)) - 0.5f)
                                .coerceIn(0f, TABS.size - 1f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragPos = ((change.position.x / tabWidthPx.coerceAtLeast(1f)) - 0.5f)
                                .coerceIn(0f, TABS.size - 1f)
                        },
                        onDragEnd = {
                            val target = kotlin.math.round(dragPos).toInt().coerceIn(0, TABS.size - 1)
                            dragging = false
                            dragPos = target.toFloat()
                            if (target != currentSelected) currentOnSelect(target)
                        },
                        onDragCancel = {
                            dragging = false
                            dragPos = currentSelected.toFloat()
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
                    targetValue = if (pressed) 0.86f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
                    label = "tabScale"
                )
                val tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    Modifier
                        .weight(1f).fillMaxHeight()
                        .graphicsLayer { scaleX = scale; scaleY = scale }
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
