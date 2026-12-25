package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.TimetableData

data class ToolEntry(val key: String, val title: String, val desc: String, val group: String, val glyph: String)

val TOOLS: List<ToolEntry> = listOf(
    ToolEntry("search", "课程搜索", "按科目、老师、教室找课", "查找", "⌕"),
    ToolEntry("stats", "课时统计", "各科每周课时分布", "查看", "▥"),
    ToolEntry("pomodoro", "专注计时", "25 分钟番茄钟", "学习", "◔"),
    ToolEntry("todos", "作业清单", "记下要交的作业", "学习", "✓"),
    ToolEntry("exams", "考试倒计时", "重要日期提醒", "学习", "⚑"),
    ToolEntry("weektype", "单双周", "当前是单周还是双周", "查看", "◎"),
    ToolEntry("copytext", "复制课表", "一键复制成文字发给同学", "分享", "▤"),
    ToolEntry("backup", "备份与恢复", "换手机不丢数据", "数据", "⇅"),
    ToolEntry("theme", "莫奈取色", "换个配色整个 App 都变", "外观", "◐"),
    ToolEntry("dark", "深色模式", "夜里看不刺眼", "外观", "☾"),
    ToolEntry("guide", "新手引导", "再看一次用法", "查看", "?"),
    ToolEntry("about", "关于与更新", "版本和更新日志", "关于", "i"),
    ToolEntry("periods", "节次设置", "加晚自习、改上课时间", "课表", "≡"),
    ToolEntry("subcolors", "科目颜色", "每科配一个颜色", "课表", "◑"),
    ToolEntry("grades", "成绩记录", "记分数、算平均", "学习", "✎"),
    ToolEntry("profiles", "班级切换", "多张课表分开存", "课表", "▦"),
    ToolEntry("teachers", "老师快捷", "选科目自动带出老师", "课表", "☺"),
    ToolEntry("checkin", "学习打卡", "连续打卡天数", "学习", "✓"),
    ToolEntry("trend", "成绩趋势", "看分数怎么走", "学习", "↗"),
    ToolEntry("speak", "朗读课表", "把今天念出来", "查看", "♪"),
    ToolEntry("today-left", "还要上几节", "距离放学还有多久", "查看", "◷"),
    ToolEntry("weather", "天气", "今天穿什么、带不带伞", "查看", "☀"),
    ToolEntry("remind", "上课提醒", "课前几分钟弹通知", "学习", "⏰"),
    ToolEntry("progress", "课程进度", "每科讲到哪了", "课表", "◫"),
    ToolEntry("template", "课表模板", "常规周 / 考试周分开存", "课表", "◧"),
    ToolEntry("swap-log", "换课记录", "搬过的课可撤销", "课表", "↺"),
    ToolEntry("share-code", "共享课表", "生成课表码发给同学", "分享", "⌘"),
    ToolEntry("report", "成绩单", "汇总并导出", "学习", "▤"),
    ToolEntry("calendar", "学期日历", "考试和假期标记", "查看", "▦"),
    ToolEntry("wallpaper", "课表壁纸", "设成手机壁纸", "外观", "▣"),
    ToolEntry("focus-stats", "学习时长", "专注记录统计", "学习", "◔"),
    ToolEntry("dark-theme", "深色主题", "五套深色配色", "外观", "☾"),
    ToolEntry("check-update", "检查更新", "看看有没有新版本", "关于", "⇧"),
    ToolEntry("quick-panel", "快捷编辑", "批量改科目、增删行", "课表", "✎")
)

@Composable
fun ToolsScreen(data: TimetableData, onPick: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) TOOLS
        else TOOLS.filter { it.title.contains(q) || it.desc.contains(q) || it.group.contains(q) }
    }
    val grouped = remember(list) { list.groupBy { it.group } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "tools-header") {
            Column {
                Text("工具箱", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${TOOLS.size} 个工具", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("全在本机跑，不联网", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(key = "tools-search") {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("搜索工具，如「番茄钟」「备份」", fontSize = 14.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        }
        if (list.isEmpty()) {
            item(key = "tools-empty") {
                QhEmpty("没有找到「$query」相关的工具")
            }
        }
        // 分组标题和工具项使用不同前缀的 key，避免 key 冲突
        grouped.forEach { (group, items) ->
            item(key = "tools-group-$group") {
                Text(
                    group, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
            items(items.size, key = { "tools-item-${items[it].key}" }) { i ->
                val t = items[i]
                QhToolRow(t, onPick)
            }
        }
        item(key = "tools-overview") {
            val count = data.lessons.values.size
            Column {
                QhSection("今日概览")
                QhStatRow(
                    listOf(
                        count.toString() to "本周课程",
                        data.todos.count { !it.done }.toString() to "待办作业",
                        data.exams.size.toString() to "重要日期"
                    )
                )
            }
        }
    }
}

@Composable
private fun QhToolRow(t: ToolEntry, onPick: (String) -> Unit) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "toolRowScale"
    )
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null) { onPick(t.key) }
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) { Text(t.glyph, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(t.desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
