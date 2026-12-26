package com.qinghe.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 顶部标题栏（Material 3 风格，非 NavHost 结构也能用） */
@Composable
fun QhTopBar(eyebrow: String, title: String, sub: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(eyebrow, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (!sub.isNullOrEmpty()) {
                Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** 主按钮 / 次按钮 / 描边按钮 统一入口：胶囊形状 + 按压缩放回弹 */
@Composable
fun QhBtn(text: String, modifier: Modifier = Modifier, filled: Boolean = true, enabled: Boolean = true, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    if (filled) {
        Button(
            onClick = onClick, enabled = enabled,
            modifier = modifier.pressSpring(enabled, 0.94f, interaction),
            shape = RoundedCornerShape(50),
            interactionSource = interaction,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    } else {
        FilledTonalButton(
            onClick = onClick, enabled = enabled,
            modifier = modifier.pressSpring(enabled, 0.94f, interaction),
            shape = RoundedCornerShape(50),
            interactionSource = interaction,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

/** iOS 分组列表行：半透明行底 + 细分隔线，常配合 IosSettingsGroup 使用 */
@Composable
fun QhTile(title: String, desc: String? = null, glyph: String? = null, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth()
            .pressSpring(true, 0.97f, interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (glyph != null) {
            Box(
                Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) { Text(glyph, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Normal)
            if (!desc.isNullOrEmpty()) Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
    }
}

/** iOS 设置分组：多行包在一个圆角玻璃卡片里，行间细分隔线 */
@Composable
fun IosSettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    IosGroupCard {
        content()
        // 用分隔线包在每行后面更自然，这里由调用方在行间插入
    }
}

@Composable
fun IosRowDivider() {
    val glassDivider = LocalGlassAmount.current > 0.01f
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Box(
        Modifier.fillMaxWidth().padding(start = 58.dp).height(0.6.dp).then(
            if (glassDivider) Modifier.background(
                Brush.horizontalGradient(
                    listOf(Color.White.copy(0.45f), Color.White.copy(0.05f), Color.Transparent)
                )
            ) else Modifier.background(dividerColor)
        )
    )
}

/** iOS 开关行：整行可点，右侧 iOS 风格胶囊开关 */
@Composable
fun QhSwitchTile(title: String, desc: String? = null, checked: Boolean, onToggle: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth()
            .pressSpring(true, 0.97f, interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) { Text("⏰", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Normal)
            if (!desc.isNullOrEmpty()) Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

/** 统计小卡片 */
@Composable
fun QhStatRow(items: List<Pair<String, String>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (value, label) ->
            Column(
                Modifier.weight(1f)
                    .glassSurface(shape = RoundedCornerShape(16.dp), interactive = false)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** 空状态 */
@Composable
fun QhEmpty(text: String) {
    Text(
        text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}

@Composable
fun QhSection(title: String) {
    Text(
        title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)
    )
}

/** 底部弹层：所有工具都用它，自动处理返回键与遮罩 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QhSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.25f
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (dark) Color(0xFF1C1C1E) else Color(0xFFF9F9FB),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { Box(Modifier.padding(vertical = 10.dp).size(width = 38.dp, height = 5.dp)
            .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))) }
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
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onOk) { Text("确定") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } }
    )
}

/**
 * 胶囊分段控件：选中块用 spring 在各选项间滑动（流动性）。
 * items: key to label，selectedKey 当前选中。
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
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "segPos"
    )
    val amount = LocalGlassAmount.current
    val segShape = RoundedCornerShape(50)
    Box(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .glassSurface(
                shape = segShape,
                opaqueColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tintColor = if (isDarkSurface()) Color.White.copy(0.10f) else Color.White.copy(0.32f),
                interactive = false
            )
            .padding(3.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val itemW = maxWidth / count
            // 滑动的选中胶囊
            Box(
                Modifier
                    .offset(x = itemW * pos)
                    .width(itemW)
                    .fillMaxHeight()
                    .then(
                        if (amount > 0.01f && LocalGlassBackdrop.current != null) {
                            Modifier.glassSurface(
                                shape = segShape,
                                opaqueColor = Color.White.copy(0.95f),
                                tintColor = Color.White.copy(0.42f + 0.28f * amount),
                                interactive = false
                            )
                        } else {
                            Modifier.background(Color.White.copy(alpha = 0.95f), segShape)
                        }
                    )
                    .graphicsLayer { shadowElevation = 2.dp.toPx() }
            )
            Row(Modifier.fillMaxSize()) {
                items.forEach { (key, label) ->
                    val on = key == selectedKey
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        Modifier
                            .weight(1f).fillMaxHeight()
                            .pressSpring(true, 0.94f, interaction)
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onSelect(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontSize = 13.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
