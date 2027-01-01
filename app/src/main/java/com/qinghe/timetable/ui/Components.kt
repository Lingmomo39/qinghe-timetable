package com.qinghe.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * 主按钮 / 次按钮统一入口：无阴影、按压轻微回弹。
 * 标准风格是 10dp 圆角（主按钮实色、次按钮描边）；
 * 液态玻璃风格恢复旧版胶囊（主按钮实色、次按钮浅色填充）。
 */
@Composable
fun QhBtn(
    text: String,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val glass = LocalGlassAmount.current > 0.01f
    val shape = if (glass) RoundedCornerShape(50) else RoundedCornerShape(10.dp)
    val padding = if (glass) PaddingValues(horizontal = 20.dp, vertical = 11.dp)
    else PaddingValues(horizontal = 16.dp, vertical = 2.dp)
    val textStyle = if (glass) MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
    else MaterialTheme.typography.labelLarge
    if (filled) {
        Button(
            onClick = onClick, enabled = enabled,
            modifier = modifier.heightIn(min = 44.dp).pressSpring(enabled, 0.98f, interaction),
            shape = shape,
            interactionSource = interaction,
            contentPadding = padding,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
        ) { Text(text, style = textStyle) }
    } else if (glass) {
        FilledTonalButton(
            onClick = onClick, enabled = enabled,
            modifier = modifier.heightIn(min = 44.dp).pressSpring(enabled, 0.98f, interaction),
            shape = shape,
            interactionSource = interaction,
            contentPadding = padding,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
        ) { Text(text, style = textStyle) }
    } else {
        OutlinedButton(
            onClick = onClick, enabled = enabled,
            modifier = modifier.heightIn(min = 44.dp).pressSpring(enabled, 0.98f, interaction),
            shape = shape,
            interactionSource = interaction,
            contentPadding = padding
        ) { Text(text, style = textStyle) }
    }
}

/** 设置/工具列表行：左侧可选图标，右侧箭头 */
@Composable
fun QhTile(
    title: String,
    desc: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth()
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface)
            if (!desc.isNullOrEmpty()) {
                Text(desc, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
        Icon(
            Icons.Outlined.ChevronRight, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** 列表行分隔线 */
@Composable
fun QhRowDivider() = GlassRowDivider()

/** 开关行 */
@Composable
fun QhSwitchTile(
    title: String,
    desc: String? = null,
    icon: ImageVector? = null,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!desc.isNullOrEmpty()) {
                Text(desc, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

/** 三项统计，不带任何装饰 */
@Composable
fun QhStatRow(items: List<Pair<String, String>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        items.forEachIndexed { index, (value, label) ->
            if (index > 0) {
                Box(Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
            Column(
                Modifier.weight(1f).padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(value, style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(label, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

/** 空状态 */
@Composable
fun QhEmpty(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        textAlign = TextAlign.Center
    )
}

/** 分组标题 */
@Composable
fun QhSection(title: String) {
    Text(
        title, style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp, start = 4.dp)
    )
}

/** 底部弹层 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QhSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val glass = LocalGlassAmount.current > 0.01f
    val dark = isDarkSurface()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (glass) {
            if (dark) Color(0xFF1C1C1E) else Color(0xFFF9F9FB)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = if (glass) RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        else RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 10.dp)
                    .size(width = if (glass) 38.dp else 36.dp, height = if (glass) 5.dp else 4.dp)
                    .background(
                        MaterialTheme.colorScheme.outlineVariant,
                        if (glass) RoundedCornerShape(50) else RoundedCornerShape(2.dp)
                    )
            )
        }
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 24.dp),
            content = content
        )
    }
}

/** 确认对话框 */
@Composable
fun QhConfirm(title: String, text: String, onOk: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { TextButton(onClick = onOk) { Text("确定") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * 分段切换：选中块位移过渡。
 * 标准风格是 40dp 高、8dp 圆角的实色分段；液态玻璃风格恢复 44dp 高、胶囊形玻璃分段。
 */
@Composable
fun QhSegmented(
    items: List<Pair<String, String>>,
    selectedKey: String,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    val count = items.size
    val selectedIndex = items.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)
    val pos by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "segPos"
    )
    val glass = LocalGlassAmount.current > 0.01f
    val segShape = if (glass) RoundedCornerShape(50) else RoundedCornerShape(8.dp)
    val shell = if (glass) {
        Modifier.glassSurface(
            shape = segShape,
            opaqueColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tintColor = if (isDarkSurface()) Color.White.copy(0.10f) else Color.White.copy(0.32f),
            interactive = false
        )
    } else {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, segShape)
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(if (glass) 44.dp else 40.dp)
            .then(shell)
            .padding(3.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val itemW = maxWidth / count
            Box(
                Modifier
                    .offset(x = itemW * pos)
                    .width(itemW)
                    .fillMaxHeight()
                    .then(
                        if (glass) Modifier.glassSurface(
                            shape = segShape,
                            opaqueColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tintColor = Color.White.copy(0.30f),
                            interactive = false
                        ) else Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow, segShape)
                    )
            )
            Row(Modifier.fillMaxSize()) {
                items.forEach { (key, label) ->
                    val on = key == selectedKey
                    Box(
                        Modifier
                            .weight(1f).fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label, style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/** 可选项标签：选中用主色实底，未选中用容器色 + 细边 */
@Composable
fun QhChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape
            )
            .then(
                if (selected) Modifier
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text, style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

/** 页面统一内边距：底部给底栏留出空间 */
val QhPagePadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 112.dp)

/** 大标题行：标题在左，操作在右 */
@Composable
fun QhScreenTitle(title: String, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** 右侧细滚动条：随 LazyColumn 滚动出现，静止时自动隐去 */
@Composable
fun Modifier.qhScrollbar(state: LazyListState): Modifier {
    val show by remember(state) {
        derivedStateOf { state.isScrollInProgress }
    }
    val alpha by animateFloatAsState(targetValue = if (show) 1f else 0f, label = "scrollbar")
    val barColor = MaterialTheme.colorScheme.onSurfaceVariant
    return this.drawWithContent {
        drawContent()
        val total = state.layoutInfo.totalItemsCount
        val visible = state.layoutInfo.visibleItemsInfo.size
        if (total <= visible || visible == 0) return@drawWithContent
        val thumbH = (size.height * visible / total).coerceAtLeast(48.dp.toPx())
        val maxScroll = (total - visible).coerceAtLeast(1)
        val y = (size.height - thumbH) * (state.firstVisibleItemIndex.toFloat() / maxScroll)
        val x = size.width - 4.dp.toPx()
        drawRoundRect(
            color = barColor.copy(alpha = 0.35f * alpha),
            topLeft = Offset(x, y),
            size = Size(3.dp.toPx(), thumbH),
            cornerRadius = CornerRadius(1.5f * density, 1.5f * density)
        )
    }
}
