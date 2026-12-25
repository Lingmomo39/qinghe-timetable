package com.qinghe.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 800f),
        label = "btnScale"
    )
    val m = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    if (filled) {
        Button(
            onClick = onClick, enabled = enabled, modifier = m,
            shape = RoundedCornerShape(50),
            interactionSource = interaction,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    } else {
        FilledTonalButton(
            onClick = onClick, enabled = enabled, modifier = m,
            shape = RoundedCornerShape(50),
            interactionSource = interaction,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

/** 设置项行 */
@Composable
fun QhTile(title: String, desc: String? = null, glyph: String? = null, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (glyph != null) {
                Box(
                    Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Text(glyph, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer) }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (!desc.isNullOrEmpty()) Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 统计小卡片 */
@Composable
fun QhStatRow(items: List<Pair<String, String>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (value, label) ->
            Column(
                Modifier.weight(1f).background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp), content = content)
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
    Box(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(50))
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
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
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
                            label,
                            fontSize = 13.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
