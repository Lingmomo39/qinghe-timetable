package com.qinghe.timetable.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.TimetableData

data class ToolEntry(
    val key: String,
    val title: String,
    val desc: String,
    val group: String,
    val icon: ImageVector
)

val TOOLS: List<ToolEntry> = listOf(
    ToolEntry("daily-quote", "每日一句", "今天的一句话，可以换一句", "查看", Icons.Outlined.FormatQuote),
    ToolEntry("search", "课程搜索", "按科目、老师、教室找课", "查找", Icons.Outlined.Search),
    ToolEntry("stats", "课时统计", "各科每周课时分布", "查看", Icons.Outlined.BarChart),
    ToolEntry("pomodoro", "专注计时", "25 分钟番茄钟", "学习", Icons.Outlined.Timer),
    ToolEntry("todos", "作业清单", "记下要交的作业", "学习", Icons.Outlined.Checklist),
    ToolEntry("exams", "考试倒计时", "重要日期提醒", "学习", Icons.Outlined.Flag),
    ToolEntry("weektype", "单双周", "当前是单周还是双周", "查看", Icons.Outlined.DateRange),
    ToolEntry("copytext", "复制课表", "复制成文字发给同学", "分享", Icons.Outlined.ContentCopy),
    ToolEntry("backup", "备份与恢复", "换手机不丢数据", "数据", Icons.Outlined.Backup),
    ToolEntry("theme", "主题配色", "选一个种子色", "外观", Icons.Outlined.Palette),
    ToolEntry("dark", "深色模式", "切换浅色或深色", "外观", Icons.Outlined.DarkMode),
    ToolEntry("font", "字体大小", "常规字体 / 跟随系统", "外观", Icons.Outlined.FormatSize),
    ToolEntry("guide", "新手引导", "再看一次用法", "查看", Icons.Outlined.HelpOutline),
    ToolEntry("about", "关于与更新", "版本和更新日志", "关于", Icons.Outlined.Info),
    ToolEntry("periods", "节次设置", "加晚自习、改上课时间", "课表", Icons.Outlined.Schedule),
    ToolEntry("subcolors", "科目颜色", "每科配一个颜色", "课表", Icons.Outlined.ColorLens),
    ToolEntry("grades", "成绩记录", "记分数、算平均", "学习", Icons.Outlined.Assignment),
    ToolEntry("profiles", "班级切换", "多张课表分开存", "课表", Icons.Outlined.People),
    ToolEntry("teachers", "老师快捷", "选科目自动带出老师", "课表", Icons.Outlined.Person),
    ToolEntry("checkin", "学习打卡", "连续打卡天数", "学习", Icons.Outlined.CheckCircle),
    ToolEntry("trend", "成绩趋势", "看分数变化", "学习", Icons.Outlined.ShowChart),
    ToolEntry("speak", "朗读课表", "把今天的课念出来", "查看", Icons.Outlined.VolumeUp),
    ToolEntry("today-left", "还要上几节", "距离放学还有多久", "查看", Icons.Outlined.HourglassBottom),
    ToolEntry("weather", "天气", "今天穿什么、带不带伞", "查看", Icons.Outlined.WbSunny),
    ToolEntry("remind", "上课提醒", "课前几分钟弹通知", "学习", Icons.Outlined.Notifications),
    ToolEntry("progress", "课程进度", "每科讲到哪了", "课表", Icons.Outlined.Article),
    ToolEntry("template", "快速切班", "同一入口切换班级", "课表", Icons.Outlined.TaskAlt),
    ToolEntry("swap-log", "换课记录", "搬过的课可撤销", "课表", Icons.Outlined.SwapHoriz),
    ToolEntry("share-code", "共享课表", "生成课表码发给同学", "分享", Icons.Outlined.QrCode2),
    ToolEntry("report", "成绩单", "汇总并导出", "学习", Icons.Outlined.Description),
    ToolEntry("calendar", "学期日历", "考试和假期标记", "查看", Icons.Outlined.CalendarMonth),
    ToolEntry("wallpaper", "课表壁纸", "设成手机壁纸", "外观", Icons.Outlined.Wallpaper),
    ToolEntry("focus-stats", "学习时长", "专注记录统计", "学习", Icons.Outlined.Insights),
    ToolEntry("dark-theme", "深色主题", "单独调整深色主色", "外观", Icons.Outlined.Brightness4),
    ToolEntry("check-update", "检查更新", "看看有没有新版本", "关于", Icons.Outlined.SystemUpdate),
    ToolEntry("quick-panel", "快捷编辑", "批量改科目、增删节次", "课表", Icons.Outlined.Tune)
)

@Composable
fun ToolsScreen(data: TimetableData, onPick: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val list = remember(q) {
        if (q.isEmpty()) TOOLS
        else TOOLS.filter { it.title.contains(q) || it.desc.contains(q) || it.group.contains(q) }
    }
    val grouped = remember(list) { list.groupBy { it.group } }
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().qhScrollbar(listState),
        state = listState,
        contentPadding = QhPagePadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "tools-header") {
            QhScreenTitle(title = "工具箱", subtitle = "${TOOLS.size} 个工具 · 除天气和检查更新外不联网")
        }
        item(key = "tools-search") {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("搜索工具", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
        }
        if (list.isEmpty()) {
            item(key = "tools-empty") { QhEmpty("没有找到「$query」相关的工具") }
        }
        grouped.forEach { (group, items) ->
            item(key = "tools-group-$group") { QhSection(group) }
            items(items.size, key = { "tools-item-${items[it].key}" }) { i ->
                QhToolRow(items[i], onPick)
            }
        }
        item(key = "tools-overview") {
            val count = data.lessons.values.size
            Column {
                QhSection("今日概览")
                QhCard(Modifier.fillMaxWidth()) {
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
}

@Composable
private fun QhToolRow(t: ToolEntry, onPick: (String) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    QhCard(
        Modifier.fillMaxWidth(),
        onClick = { onPick(t.key) }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                t.icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(t.desc, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp))
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
