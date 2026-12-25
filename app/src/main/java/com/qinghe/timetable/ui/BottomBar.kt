package com.qinghe.timetable.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop

/** 底部导航 5 个页签 */
data class TabItem(val index: Int, val label: String, val glyph: String)

val TABS = listOf(
    TabItem(0, "今日", "▦"),
    TabItem(1, "全周", "▤"),
    TabItem(2, "导出", "↓"),
    TabItem(3, "工具", "≡"),
    TabItem(4, "我的", "○")
)

@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit, backdrop: LayerBackdrop? = null) {
    val glass = Glass.enabled && backdrop != null
    val container: @Composable (content: @Composable BoxScope.() -> Unit) -> Unit = { content ->
        if (glass) {
            LiquidGlassBox(
                backdrop = backdrop!!,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(60.dp),
                shape = RoundedCornerShape(26.dp),
                content = content
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(60.dp)
            ) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center, content = content) }
        }
    }
    container {
        Row(Modifier.fillMaxSize().padding(4.dp)) {
            TABS.forEach { t ->
                val on = t.index == selected
                val tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    Modifier.weight(1f).fillMaxHeight().clickable { onSelect(t.index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(t.glyph, fontSize = 17.sp, color = tint)
                    Text(t.label, fontSize = 11.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint)
                }
            }
        }
    }
}
