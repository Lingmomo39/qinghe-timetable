package com.qinghe.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 原生工具箱列表：点开后由壳内 WebView 弹出对应工具弹层。 */
data class ToolItem(
    val key: String,
    val title: String,
    val desc: String,
    val group: String,
    val glyph: String
)

val NATIVE_TOOLS = listOf(
    ToolItem("search", "课程搜索", "按科目、老师、教室找课", "查找", "⌕"),
    ToolItem("stats", "课时统计", "各科每周课时分布", "查看", "▥"),
    ToolItem("pomodoro", "专注计时", "25 分钟番茄钟", "学习", "◔"),
    ToolItem("todos", "作业清单", "记下要交的作业", "学习", "✓"),
    ToolItem("exams", "考试倒计时", "重要日期提醒", "学习", "⚑"),
    ToolItem("weektype", "单双周", "当前是单周还是双周", "查看", "◎"),
    ToolItem("copytext", "复制课表", "一键复制成文字发给同学", "分享", "▤"),
    ToolItem("backup", "备份与恢复", "换手机不丢数据", "数据", "⇅"),
    ToolItem("theme", "莫奈取色", "换个配色整个 App 都变", "外观", "◐"),
    ToolItem("dark", "深色模式", "夜里看不刺眼", "外观", "☾"),
    ToolItem("guide", "新手引导", "再看一次用法", "查看", "?"),
    ToolItem("about", "关于与更新", "版本和更新日志", "关于", "i"),
    ToolItem("periods", "节次设置", "加晚自习、改上课时间", "课表", "≡"),
    ToolItem("subcolors", "科目颜色", "每科配一个颜色", "课表", "◑"),
    ToolItem("grades", "成绩记录", "记分数、算平均", "学习", "✎"),
    ToolItem("profiles", "班级切换", "多张课表分开存", "课表", "▦"),
    ToolItem("teachers", "老师快捷", "选科目自动带出老师", "课表", "☺"),
    ToolItem("checkin", "学习打卡", "连续打卡天数", "学习", "✓"),
    ToolItem("trend", "成绩趋势", "看分数怎么走", "学习", "↗"),
    ToolItem("speak", "朗读课表", "把今天念出来", "查看", "♪"),
    ToolItem("today-left", "还要上几节", "距离放学还有多久", "查看", "◷"),
    ToolItem("weather", "天气", "今天穿什么、带不带伞", "查看", "☀"),
    ToolItem("remind", "上课提醒", "课前几分钟弹通知", "学习", "⏰"),
    ToolItem("progress", "课程进度", "每科讲到哪了", "课表", "◫"),
    ToolItem("template", "课表模板", "常规周 / 考试周分开存", "课表", "◧"),
    ToolItem("swap-log", "换课记录", "搬过的课可撤销", "课表", "↺"),
    ToolItem("share-code", "共享课表", "生成课表码发给同学", "分享", "⌘"),
    ToolItem("report", "成绩单", "汇总并导出", "学习", "▤"),
    ToolItem("calendar", "学期日历", "考试和假期标记", "查看", "▦"),
    ToolItem("wallpaper", "课表壁纸", "设成手机壁纸", "外观", "▣"),
    ToolItem("focus-stats", "学习时长", "专注记录统计", "学习", "◔"),
    ToolItem("dark-theme", "深色主题", "五套深色配色", "外观", "☾"),
    ToolItem("check-update", "检查更新", "看看有没有新版本", "关于", "⇧"),
    ToolItem("quick-panel", "快捷编辑", "批量改科目、增删行", "课表", "✎")
)

@Composable
fun ToolsScreen(pal: Pal, onPick: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) NATIVE_TOOLS
        else NATIVE_TOOLS.filter { it.title.contains(q) || it.desc.contains(q) || it.group.contains(q) }
    }
    val grouped = remember(list) { list.groupBy { it.group } }
    val groupOrder = remember(grouped) { grouped.keys.toList() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "head-header") {
            Column(Modifier.padding(bottom = 4.dp)) {
                Text("工具箱", fontSize = 12.sp, color = pal.muted)
                Text("${NATIVE_TOOLS.size} 个工具", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = pal.text)
                Text("全在本机跑，不联网", fontSize = 12.sp, color = pal.muted)
            }
        }
        item(key = "head-search") {
            Surface(
                color = pal.card,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", fontSize = 18.sp, color = pal.muted)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                        if (query.isEmpty()) {
                            Text("搜索工具，如「番茄钟」「备份」", fontSize = 14.sp, color = pal.muted)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 14.sp, color = pal.text),
                            cursorBrush = SolidColor(pal.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Text(
                            "✕",
                            fontSize = 15.sp,
                            color = pal.muted,
                            modifier = Modifier
                                .clickable { query = "" }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
        if (list.isEmpty()) {
            item(key = "head-empty") {
                Text(
                    "没有找到「$query」相关的工具",
                    fontSize = 13.sp,
                    color = pal.muted,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp)
                )
            }
        }
        groupOrder.forEach { group ->
            val tools = grouped[group] ?: emptyList()
            item(key = "group-$group") {
                Text(
                    group,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = pal.muted,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp)
                )
            }
            items(tools, key = { "tool-${it.key}" }) { tool ->
                ToolRow(tool, pal, onPick)
            }
        }
    }
}

@Composable
private fun ToolRow(tool: ToolItem, pal: Pal, onPick: (String) -> Unit) {
    Surface(
        color = pal.card,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().clickable { onPick(tool.key) }
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(pal.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(tool.glyph, fontSize = 18.sp, color = pal.onPrimaryContainer)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tool.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = pal.text)
                Text(tool.desc, fontSize = 12.sp, color = pal.muted)
            }
            Text("›", fontSize = 20.sp, color = pal.muted)
        }
    }
}
