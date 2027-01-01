package com.qinghe.timetable.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*
import com.qinghe.timetable.export.Poster
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.floor
import java.util.Calendar

@Composable
fun BackupSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit, ctx: Context) {
    var text by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val content = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            text = content
            if (actions.importBackupJson(content)) toast(ctx, "已从文件导入备份") else toast(ctx, "导入失败：格式不对")
        } catch (_: Exception) {
            toast(ctx, "读取文件失败")
        }
    }
    val json = remember(data) { actions.exportBackupJson() }
    QhSheet(onDismiss) {
        SheetTitle("备份与恢复", "换手机前导出一次，在新手机上导入")
        Text("当前 ${data.lessons.size} 节课 · ${data.todos.size} 条作业 · ${data.exams.size} 个日期",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
                TextField(json, {}, label = { Text("备份内容（可复制保存）") }, readOnly = true,
            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 180.dp))
        Spacer(Modifier.height(8.dp))
        TextField(text, { text = it }, label = { Text("粘贴备份 JSON 导入") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp, max = 160.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhBtn("导入", Modifier.weight(1f)) {
                if (actions.importBackupJson(text)) toast(ctx, "已导入") else toast(ctx, "导入失败：格式不对")
            }
            QhBtn("从文件导入", Modifier.weight(1f), filled = false) {
                picker.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
            QhBtn("保存备份", Modifier.weight(1f), filled = false) {
                val saved = com.qinghe.timetable.platform.FileSaver.saveBytes(ctx, "课程表备份.json", "application/json", json.toByteArray())
                if (saved != null) toast(ctx, "已保存到 $saved") else toast(ctx, "保存失败：无法写入保存位置")
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ThemeSheet(actions: TimetableActions, data: TimetableData, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val currentSeed = if (data.settings.dark) data.settings.darkSeed else data.settings.seed
    val scheme = Monet.scheme(currentSeed, data.settings.dark)
    QhSheet(onDismiss) {
        SheetTitle("主题配色", "选一个种子色，界面强调色会跟着变")
        // 实时调色板预览：点色块后这里立刻变化，确认生效
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 10.dp)) {
            listOf(
                "主色" to scheme.primary, "浅主色" to scheme.primaryContainer,
                "点缀" to scheme.tertiary, "表面" to scheme.surface
            ).forEach { (label, argb) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = androidx.compose.ui.graphics.Color(argb.toInt()),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(34.dp)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    ) {}
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Monet.PRESETS.take(4).forEach { (name, color) ->
                ColorSwatch(name, color, selected = color.equals(currentSeed, ignoreCase = true)) {
                    actions.setSeed(color)
                    toast(ctx, "已切换为 $name")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Monet.PRESETS.drop(4).forEach { (name, color) ->
                ColorSwatch(name, color, selected = color.equals(currentSeed, ignoreCase = true)) {
                    actions.setSeed(color)
                    toast(ctx, "已切换为 $name")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhBtn("浅色", Modifier.weight(1f), filled = !data.settings.dark) { actions.setDark(false) }
            QhBtn("深色", Modifier.weight(1f), filled = data.settings.dark) { actions.setDark(true) }
        }
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ColorSwatch(name: String, color: String, selected: Boolean, onClick: () -> Unit) {
    val argb = parseHexColor(color)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(44.dp)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = androidx.compose.foundation.shape.CircleShape
                )
                .padding(4.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(androidx.compose.ui.graphics.Color(argb))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {}
        Text(name.substringAfter("·"), style = MaterialTheme.typography.bodySmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
fun DarkThemeSheet(actions: TimetableActions, data: TimetableData, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    QhSheet(onDismiss) {
        SheetTitle("深色主题", "深色模式下的主色调")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Monet.DARK_PRESETS.forEach { (name, color) ->
                ColorSwatch(name, color, selected = color.equals(data.settings.darkSeed, ignoreCase = true)) {
                    actions.setDarkSeed(color)
                    actions.setDark(true)
                    toast(ctx, "已切换为 $name")
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun PeriodsSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    QhSheet(onDismiss) {
        SheetTitle("节次设置", "改名称与时间，可增加节次")
        Column(Modifier.padding(vertical = 8.dp)) {
            data.settings.periods.forEachIndexed { i, p ->
                var label by remember(p.id) { mutableStateOf(p.label) }
                var start by remember(p.id) { mutableStateOf(p.start) }
                var end by remember(p.id) { mutableStateOf(p.end) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(label, { label = it }, singleLine = true,
                        modifier = Modifier.weight(1f), label = { Text("名称", style = MaterialTheme.typography.bodySmall) })
                    OutlinedTextField(start, { start = it }, singleLine = true,
                        modifier = Modifier.width(74.dp), label = { Text("开始", style = MaterialTheme.typography.bodySmall) })
                    OutlinedTextField(end, { end = it }, singleLine = true,
                        modifier = Modifier.width(74.dp), label = { Text("结束", style = MaterialTheme.typography.bodySmall) })
                    TextButton(onClick = {
                        actions.updatePeriod(i, label.trim().ifEmpty { p.label }, start.trim(), end.trim())
                        toast(ctx, "已保存「${p.full}」")
                    }) { Text("保存") }
                    TextButton(onClick = { actions.removePeriod(i) }) { Text("删除") }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        QhBtn("添加一节", Modifier.fillMaxWidth(), filled = false) { actions.addPeriod() }
        Spacer(Modifier.height(8.dp))
        QhBtn("完成", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

private val COLOR_CHOICES = listOf(
    "#a03a16", "#d94f4f", "#e07a5f", "#b01b3c", "#9b1d63", "#6b21a8",
    "#5530b5", "#1f4fd8", "#0b6a87", "#146b3a", "#3a6b12", "#8a4b0b",
    "#64748b", "#3a4a6b", "#0b6e63"
)

@Composable
fun SubjectColorsSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var editing by remember { mutableStateOf<String?>(null) }
    QhSheet(onDismiss) {
        SheetTitle("科目颜色", "选择颜色，课表与统计一起更新")
        Column(Modifier.padding(vertical = 8.dp)) {
            SUBJECTS.forEach { sub ->
                val cur = subjectColor(data, sub.key)
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(sub.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Box(
                            Modifier.size(28.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                .background(androidx.compose.ui.graphics.Color(parseHexColor(cur)))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant,
                                    androidx.compose.foundation.shape.CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { editing = if (editing == sub.key) null else sub.key }
                        )
                        TextButton(onClick = { actions.setSubjectColor(sub.key, sub.color) }) { Text("默认") }
                    }
                    if (editing == sub.key) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            COLOR_CHOICES.forEach { hex ->
                                Box(
                                    Modifier.size(24.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(androidx.compose.ui.graphics.Color(parseHexColor(hex)))
                                        .border(
                                            if (cur.equals(hex, true)) 2.dp else 0.5.dp,
                                            if (cur.equals(hex, true)) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            androidx.compose.foundation.shape.CircleShape
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            actions.setSubjectColor(sub.key, hex)
                                            editing = null
                                            toast(ctx, "已修改${sub.name}颜色")
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("恢复默认", Modifier.fillMaxWidth(), filled = false) { actions.resetSubjectColors() }
        Spacer(Modifier.height(8.dp))
        QhBtn("完成", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
fun GradesSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var subject by remember { mutableStateOf("chinese") }
    var name by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var full by remember { mutableStateOf("100") }
    var date by remember { mutableStateOf("") }
    val avg = if (data.grades.isEmpty()) "—" else
        "%.1f".format(data.grades.sumOf { it.score / it.full.coerceAtLeast(1.0) * 100 } / data.grades.size)
    QhSheet(onDismiss) {
        SheetTitle("成绩记录", "${data.grades.size} 次记录，折算平均 $avg 分")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhSelect("科目", SUBJECTS.map { it.key to it.name }, subject, Modifier.weight(1f)) { subject = it }
            OutlinedTextField(name, { name = it }, label = { Text("考试名称") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(score, { score = it }, label = { Text("得分") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(full, { full = it }, label = { Text("满分") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(date, { date = it }, label = { Text("日期") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("记一笔", Modifier.fillMaxWidth()) {
            val sc = score.toDoubleOrNull()
            if (sc == null) toast(ctx, "填一下分数")
            else {
                actions.addGrade(subject, name, sc, full.toDoubleOrNull() ?: 100.0,
                    date.ifEmpty { Dates.ymd(Calendar.getInstance()) })
                name = ""; score = ""
            }
        }
        Column(Modifier.padding(vertical = 8.dp)) {
            data.grades.forEachIndexed { i, g ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("${subjectName(g.subject)} · ${g.name}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    Text("${g.score}/${g.full} · ${g.date}", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { actions.removeGrade(i) }) { Text("删除") }
                }
            }
        }
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ProfilesSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    QhSheet(onDismiss) {
        SheetTitle("班级切换", "每个班级一张独立的课表，互不影响")
        Column {
            data.profiles.forEachIndexed { i, p ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("${p.lessons.size} 节课", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { actions.switchProfile(i) }) { Text(if (i == data.activeProfile) "当前" else "切换") }
                }
            }
        }
        OutlinedTextField(name, { name = it }, label = { Text("新班级名称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        QhBtn("新建空课表", Modifier.fillMaxWidth(), filled = false) { actions.addProfile(name); name = "" }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
fun TeachersSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    var subject by remember { mutableStateOf("chinese") }
    var teacher by remember { mutableStateOf("") }
    QhSheet(onDismiss) {
        SheetTitle("老师快捷", "绑定后，选择科目会自动填入老师")
        Column {
            data.teacherMap.forEach { (sub, t) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(subjectName(sub), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(t, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhSelect("科目", SUBJECTS.map { it.key to it.name }, subject, Modifier.weight(1f)) { subject = it }
            OutlinedTextField(teacher, { teacher = it }, label = { Text("老师姓名") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("绑定", Modifier.fillMaxWidth()) {
            if (teacher.isNotBlank()) {
                // 通过公开 API 写入 teacherMap
                actions.bindTeacher(subject, teacher.trim())
                teacher = ""
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun CheckinSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    val today = Dates.ymd(Calendar.getInstance())
    val done = data.checkins.contains(today)
    var streak = 0
    var d = Calendar.getInstance()
    while (data.checkins.contains(Dates.ymd(d))) { streak++; d = Dates.addDays(d, -1) }
    QhSheet(onDismiss) {
        SheetTitle("学习打卡", "连续 $streak 天，累计 ${data.checkins.size} 天")
        Text("$streak", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
        QhBtn(if (done) "今天已经打过卡了" else "今天打卡", Modifier.fillMaxWidth(), filled = !done) {
            actions.checkinToday()
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun TrendSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("成绩趋势", "按时间查看每次折算分")
        val sorted = data.grades.sortedBy { it.date }
        if (sorted.size < 2) QhEmpty("至少记录两次成绩才能画趋势")
        else {
            val values = sorted.map { (it.score / it.full.coerceAtLeast(1.0) * 100).coerceIn(0.0, 100.0).toFloat() }
            val labels = sorted.map { it.date.take(5) }
            LineChart(values, labels, Modifier.fillMaxWidth().height(180.dp).padding(vertical = 10.dp))
            Column {
                sorted.forEach { g ->
                    val pct = (g.score / g.full.coerceAtLeast(1.0) * 100).coerceIn(0.0, 100.0)
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${subjectName(g.subject)} · ${g.name}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text("%.0f".format(pct), Modifier.width(40.dp), style = MaterialTheme.typography.bodySmall)
                        Text(g.date, Modifier.width(90.dp), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 简单折线图：纵轴 0–100，画点与折线 */
@Composable
fun LineChart(values: List<Float>, labels: List<String>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val left = 28f
        val bottom = h - 18f
        val plotW = w - left - 8f
        val plotH = bottom - 8f
        for (i in 0..4) {
            val y = bottom - plotH * i / 4f
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(left, y),
                androidx.compose.ui.geometry.Offset(w - 4f, y), strokeWidth = 1.5f)
        }
        if (values.size >= 2) {
            val step = plotW / (values.size - 1)
            for (i in 0 until values.size - 1) {
                val x1 = left + step * i
                val y1 = bottom - plotH * values[i] / 100f
                val x2 = left + step * (i + 1)
                val y2 = bottom - plotH * values[i + 1] / 100f
                drawLine(lineColor, androidx.compose.ui.geometry.Offset(x1, y1),
                    androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = 4f)
            }
            values.forEachIndexed { i, v ->
                val x = left + step * i
                val y = bottom - plotH * v / 100f
                drawCircle(lineColor, radius = 6f, center = androidx.compose.ui.geometry.Offset(x, y))
            }
        }
    }
}

@Composable
fun TodayLeftSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit) {
    val real = state.isReal(state.day)
    val m = state.nowMin()
    var left = 0; var rest = 0
    state.periods.forEach { p ->
        if (hm(p.end) > m) {
            val l = data.lessons["${state.day}-${p.id}"]
            if (l != null && state.visible(l)) { left++; rest += hm(p.end) - maxOf(m, hm(p.start)) }
        }
    }
    QhSheet(onDismiss) {
        SheetTitle("还要上几节", "${DAY_NAMES.getOrElse(state.day) { "" }} · ${if (real) "今天" else "所选日期"}")
        Spacer(Modifier.height(10.dp))
        QhStatRow(listOf(
            left.toString() to "还剩几节",
            "${rest / 60}h${rest % 60}m" to "上课时间",
            (state.periods.lastOrNull()?.end ?: "—") to "最后一节"
        ))
        Spacer(Modifier.height(12.dp))
        QhBtn("知道了", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
fun ProgressSheet(data: TimetableData, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("课程进度", "在课程详情里记录讲到第几章")
        val rows = data.lessons.filter { it.value.progress.isNotEmpty() }
        if (rows.isEmpty()) QhEmpty("还没有记录。打开任意一节课 → 记进度。")
        else Column {
            rows.forEach { (k, l) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text(subjectName(l.subject), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(l.progress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun SwapLogSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("换课记录", "最近的搬移可以撤销")
        if (data.swapLog.isEmpty()) QhEmpty("还没有搬过课。在课程详情里点「搬到别的格子」。")
        else Column {
            data.swapLog.take(12).forEachIndexed { i, e ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${e.from} → ${e.to}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { actions.undoSwap(i) }) { Text("撤销") }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ShareCodeSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit, ctx: Context) {
    val code = remember(data.lessons) { actions.shareCode() }
    var input by remember { mutableStateOf("") }
    QhSheet(onDismiss) {
        SheetTitle("共享课表", "把课表码发给同学，对方粘贴即可导入")
        Text(code, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 10.dp))
        QhBtn("复制", Modifier.fillMaxWidth()) {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("share-code", code))
            toast(ctx, "课表码已复制")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(input, { input = it }, label = { Text("粘贴同学发来的课表码") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        QhBtn("导入别人的码", Modifier.fillMaxWidth(), filled = false) {
            if (actions.importShareCode(input)) toast(ctx, "已导入") else toast(ctx, "导入失败：格式不对")
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ReportSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit, ctx: Context) {
    QhSheet(onDismiss) {
        SheetTitle("成绩单", "汇总并导出 PNG")
        if (data.grades.isEmpty()) QhEmpty("先在「成绩记录」里记几条")
        else {
            Column {
                data.grades.sortedByDescending { it.date }.forEach { g ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text("${subjectName(g.subject)} · ${g.name}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text("${g.score}/${g.full}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            QhBtn("导出 PNG", Modifier.fillMaxWidth()) {
                val rows = data.grades.map {
                    listOf(subjectName(it.subject), it.name, "${it.score}", "${it.full}",
                        "${(it.score / it.full.coerceAtLeast(1.0) * 100).toInt()}", it.date)
                }
                val cfg = buildPosterConfig(data, state)
                val bmp = Poster.renderReport(rows, cfg)
                val saved = com.qinghe.timetable.platform.FileSaver.saveBitmap(ctx, "成绩单.png", bmp)
                if (saved != null) toast(ctx, "已保存到 $saved") else toast(ctx, "保存失败：无法写入保存位置")
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun CalendarSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit) {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR); val month = cal.get(Calendar.MONTH) + 1
    val marks = remember(data.exams) {
        data.exams.associate { e ->
            val p = Dates.parse(e.date)
            p.get(Calendar.DAY_OF_MONTH) to e.name
        }
    }
    QhSheet(onDismiss) {
        SheetTitle("学期日历", "$year 年 $month 月")
        Column {
            val daysIn = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            for (d in 1..daysIn) {
                val mark = marks[d]
                if (mark != null) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text("$d 日", Modifier.width(56.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(mark, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun WallpaperSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit, ctx: Context) {
    QhSheet(onDismiss) {
        SheetTitle("课表壁纸", "1080 × 2400，可直接设为壁纸")
        Spacer(Modifier.height(8.dp))
        QhBtn("保存到相册", Modifier.fillMaxWidth()) {
            val bmp = Poster.renderWallpaper(buildPosterConfig(data, state))
            val saved = com.qinghe.timetable.platform.FileSaver.saveBitmap(ctx, "课程表壁纸.png", bmp)
            if (saved != null) toast(ctx, "已保存到 $saved") else toast(ctx, "保存失败：无法写入保存位置")
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun FocusStatsSheet(data: TimetableData, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("学习时长", "近 7 天专注记录")
        val today = Calendar.getInstance()
        val days = (6 downTo 0).map { i ->
            val d = Dates.addDays(today, -i)
            val key = Dates.ymd(d)
            val min = data.focusLog.filter { it.date == key }.sumOf { it.minutes }
            "${Dates.md(d)}" to min
        }
        val total = days.sumOf { it.second }
        val max = (days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
        Text("共 $total 分钟", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.padding(top = 10.dp)) {
            days.forEach { (label, min) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, Modifier.width(44.dp), style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(progress = min.toFloat() / max, modifier = Modifier.weight(1f))
                    Text("${min}m", Modifier.width(46.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun ProfileSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var nickname by remember { mutableStateOf(data.settings.nickname) }
    var avatar by remember { mutableStateOf(data.settings.avatar) }
    var school by remember { mutableStateOf(data.settings.school) }
    var klass by remember { mutableStateOf(data.settings.klass) }
    var weekNo by remember { mutableStateOf(data.settings.weekNo.toString()) }
    var base by remember { mutableStateOf(data.settings.baseMonday) }
    QhSheet(onDismiss) {
        SheetTitle("个人资料", "昵称、头像、学校与班级")
        OutlinedTextField(nickname, { nickname = it }, label = { Text("昵称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(avatar, { avatar = it }, label = { Text("头像文字（1 个字）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(school, { school = it }, label = { Text("学校") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(klass, { klass = it }, label = { Text("班级") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(weekNo, { weekNo = it }, label = { Text("本周是第几周") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(base, { base = it }, label = { Text("该周周一") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("保存", Modifier.fillMaxWidth()) {
            actions.saveProfile(nickname, avatar, school, klass, weekNo.toIntOrNull() ?: 1, base)
            toast(ctx, "已更新")
            onDismiss()
        }
    }
}

@Composable
fun AboutSheet(data: TimetableData, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val crash = remember { com.qinghe.timetable.CrashRecorder.read(ctx) }
    QhSheet(onDismiss) {
        SheetTitle("关于青禾课程表", "v${com.qinghe.timetable.AppInfo.VERSION} · 纯原生版")
        Text("今日课表 · 全周网格 · 加课改课 · 单双周 · 倒计时 · 课程搜索 · 课时统计 · 作业清单 · 番茄钟 · 备份恢复 · 海报导出（PNG / PDF / xlsx / docx / HTML / CSV）· 莫奈取色 · 深色模式 · ${TOOLS.size} 个工具",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 10.dp))
        if (crash.isNotEmpty()) {
            Text("上次闪退记录", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 14.dp))
            Text(crash.take(600), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun OpenSourceSheet(onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("开源声明", "本应用使用的开源组件与许可")
        Column(Modifier.padding(vertical = 10.dp)) {
            listOf(
                "AndroidX / Jetpack Compose / Material Components" to "Apache License 2.0 · Copyright (C) The Android Open Source Project\n用途：界面框架、Compose UI、Material 组件、Activity 等基础能力\n来源：https://developer.android.com/jetpack",
                "Kotlin 标准库 / kotlinx.coroutines" to "Apache License 2.0 · Copyright (C) JetBrains s.r.o. 及 Kotlin 贡献者\n用途：应用主要开发语言与协程并发库\n来源：https://kotlinlang.org/",
                "Material Icons Extended (androidx.compose.material:material-icons-extended)" to "Apache License 2.0 · Copyright (C) Google LLC\n用途：Material 3 界面中的功能图标\n来源：https://github.com/google/material-design-icons",
                "Geist / Newsreader 字体" to "SIL Open Font License 1.1 · Copyright (C) The Geist Project Authors / The Newsreader Project Authors\n用途：界面无衬线字体与标题衬线字体\n来源：https://github.com/vercel/geist-font · https://github.com/productiontype/Newsreader",
                "Miuix Blur / BiliPai LiquidGlass" to "Apache License 2.0 · Copyright (C) compose-miuix-ui contributors / Kyant0\n用途：液态玻璃界面的模糊、光谱色散折射与高光渲染\n来源：https://github.com/compose-miuix-ui/miuix · https://github.com/Kyant0/AndroidLiquidGlass"
            ).forEach { (name, desc) ->
                Text(name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("许可证全文", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
            Text("Apache License 2.0：https://www.apache.org/licenses/LICENSE-2.0",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("本应用界面全部为原生 Compose 实现；课表数据只保存在手机本地。除「检查更新」与天气功能外不联网。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun UpdateSheet(onDismiss: () -> Unit, ctx: Context) {
    val cur = com.qinghe.timetable.AppInfo.VERSION
    var status by remember { mutableStateOf("正在检查…") }
    var checking by remember { mutableStateOf(true) }
    var release by remember { mutableStateOf<com.qinghe.timetable.platform.UpdateChecker.Release?>(null) }
    var error by remember { mutableStateOf("") }
    var phase by remember { mutableStateOf("idle") }   // idle/ready/downloading/need-permission/done/cancelled/error
    var pct by remember { mutableStateOf(0) }
    var channel by remember { mutableStateOf("") }
    var permOpen by remember { mutableStateOf(false) }
    var mirrorSource by remember { mutableStateOf(com.qinghe.timetable.data.MirrorPrefs.source) }
    var mirrorPrefix by remember { mutableStateOf(com.qinghe.timetable.data.MirrorPrefs.prefix) }
    var showMirror by remember { mutableStateOf(false) }

    val callback = remember {
        object : com.qinghe.timetable.UpdateDownloader.Callback {
            override fun onProgress(p: Int, ph: String, msg: String) {
                phase = ph
                if (ph == "downloading") { pct = p; if (msg.isNotEmpty()) channel = msg }
                if (ph == "need-permission") { permOpen = true }
                if (ph == "error") error = msg
            }
        }
    }

    LaunchedEffect(Unit) {
        val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.qinghe.timetable.platform.UpdateChecker.fetchLatest(mirrorSource, mirrorPrefix)
        }
        checking = false
        if (r == null) {
            status = "检查失败：连不上 GitHub（可尝试切换下载镜像源）"
        } else {
            release = r
            val newer = com.qinghe.timetable.platform.UpdateChecker.compare(r.version, cur) > 0
            status = if (newer) "发现新版本 v${r.version}" else "已是最新版本 v$cur"
            try {
                com.qinghe.timetable.data.MirrorPrefs.remember(ctx, r.tag)
            } catch (_: Exception) {}
        }
    }

    QhSheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (release != null && com.qinghe.timetable.platform.UpdateChecker.compare(release!!.version, cur) > 0) "发现新版本" else "检查更新",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    release?.let { "版本 ${it.version}" } ?: "当前 v$cur",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
        Spacer(Modifier.height(6.dp))
        Text(status, style = MaterialTheme.typography.bodyMedium)

        val r = release
        if (r != null && com.qinghe.timetable.platform.UpdateChecker.compare(r.version, cur) > 0) {
            Spacer(Modifier.height(12.dp))
            // 下载进度卡片
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        when (phase) {
                            "downloading" -> "正在下载 · $pct%"
                            "need-permission" -> "下载完成，等待安装权限"
                            "done" -> "下载完成，正在安装"
                            "error" -> "下载失败"
                            else -> "准备下载"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    LinearProgressIndicator(
                        progress = if (phase == "downloading") pct / 100f else if (phase == "done" || phase == "need-permission") 1f else 0f,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                    if (channel.isNotEmpty() && phase == "downloading") {
                        Text("下载渠道：$channel", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            // 版本信息卡片
            Spacer(Modifier.height(10.dp))
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text("当前版本", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(cur, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("更新至", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(r.version, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text("安装包 ${r.apkName}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
            }
            if (r.body.isNotBlank()) {
                Text("本次更新", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
                Text(r.body.take(900), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp))
            }
            if (phase == "need-permission") {
                Text("需要「安装未知应用」权限。去设置里允许本应用安装后返回即可自动继续。",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp))
            }
            if (phase == "error") {
                Text("下载失败：$error", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(12.dp))
            Text("其他下载渠道", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val src = com.qinghe.timetable.platform.GithubMirror.sourceOf(mirrorSource)
                QhBtn(
                    "镜像下载 · ${src.label}",
                    Modifier.weight(1.4f),
                    filled = false
                ) { showMirror = true }
                QhBtn(
                    "直连 GitHub",
                    Modifier.weight(1f),
                    filled = false
                ) {
                    error = ""
                    pct = 0
                    phase = "downloading"
                    com.qinghe.timetable.UpdateDownloader.download(ctx, r.apkUrl, r.apkName, callback, "direct", "", 0L)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QhBtn("取消下载", Modifier.weight(1f), filled = false,
                    enabled = phase == "downloading") {
                    com.qinghe.timetable.UpdateDownloader.cancel()
                    phase = "cancelled"
                    pct = 0
                }
                QhBtn(
                    when (phase) {
                        "downloading" -> "下载中"
                        "need-permission" -> "等待授权"
                        else -> "下载更新"
                    },
                    Modifier.weight(1f),
                    enabled = phase != "downloading" && phase != "need-permission"
                ) {
                    error = ""
                    pct = 0
                    phase = "downloading"
                    channel = ""
                    com.qinghe.timetable.UpdateDownloader.download(ctx, r.apkUrl, r.apkName, callback, mirrorSource, mirrorPrefix, 0L)
                }
            }
            if (phase == "need-permission") {
                QhBtn("去授权", Modifier.fillMaxWidth(), filled = false) {
                    com.qinghe.timetable.UpdateDownloader.requestInstallPermission(ctx)
                }
            }
            if (permOpen) {
                QhBtn("已授权，继续安装", Modifier.fillMaxWidth(), filled = false) {
                    com.qinghe.timetable.UpdateDownloader.retryInstall(ctx, callback)
                }
            }
        } else if (!checking && r == null) {
            Spacer(Modifier.height(10.dp))
            QhBtn("重试", Modifier.fillMaxWidth(), filled = false) {
                // 重新打开弹层触发检查
                onDismiss()
            }
        }
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = { showMirror = true }, modifier = Modifier.fillMaxWidth()) {
            Text("下载镜像源设置", style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showMirror) {
        MirrorDialog(
            source = mirrorSource, prefix = mirrorPrefix,
            onSave = { src, prefix ->
                mirrorSource = src; mirrorPrefix = prefix
                com.qinghe.timetable.data.MirrorPrefs.save(ctx, src, prefix)
                showMirror = false
            },
            onDismiss = { showMirror = false }
        )
    }
}

/** 下载镜像源选择（对应截图里的「下载镜像源」） */
@Composable
fun MirrorDialog(source: String, prefix: String, onSave: (String, String) -> Unit, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(source) }
    var custom by remember { mutableStateOf(prefix) }
    val sources = com.qinghe.timetable.platform.GithubMirror.SOURCES
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("下载镜像源", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column {
                Text("加速更新包下载；直连表示直接连 GitHub", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                sources.forEach { src ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { selected = src.id },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(src.label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected == src.id) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected == src.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        if (selected == src.id) Text("已选", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (selected == "custom") {
                    OutlinedTextField(custom, { custom = it },
                        label = { Text("镜像前缀，如 https://cdn.gh-proxy.com/") },
                        singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { selected = "gh-proxy"; custom = "" }) { Text("恢复默认") }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected, custom) }) { Text("保存") } }
    )
}

@Composable
fun WeatherSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit, ctx: Context) {
    var city by remember { mutableStateOf(data.settings.city) }
    var status by remember { mutableStateOf("") }
    QhSheet(onDismiss) {
        SheetTitle("天气", "今天穿什么、带不带伞")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(city, { city = it }, label = { Text("城市") }, singleLine = true, modifier = Modifier.weight(1f))
            QhBtn("获取") {
                actions.setCity(city)
                status = "正在获取…"
                // 真实请求在后台线程，避免阻塞 UI
                Thread {
                    val result = com.qinghe.timetable.platform.Weather.fetch(city)
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        status = result.ifEmpty { "获取失败（可能没网）" }
                    }
                }.start()
            }
        }
        if (status.isNotEmpty()) Text(status, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun RemindSheet(actions: TimetableActions, onDismiss: () -> Unit, ctx: Context) {
    val data = actions.data
    var on by remember { mutableStateOf(data.settings.remindOn) }
    var min by remember { mutableStateOf(data.settings.remindMin.toString()) }
    QhSheet(onDismiss) {
        SheetTitle("上课提醒", "课前几分钟弹一条通知")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(on, { on = it })
            Text("开启提醒")
        }
        OutlinedTextField(min, { min = it }, label = { Text("提前几分钟（1–30）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        QhBtn("保存并排程", Modifier.fillMaxWidth()) {
            actions.setRemind(on, min.toIntOrNull() ?: 5)
            toast(ctx, "已保存")
            onDismiss()
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("发一条测试提醒", Modifier.fillMaxWidth(), filled = false) {
            com.qinghe.timetable.reminder.TimetableReminder.test(ctx)
            toast(ctx, "约 3 秒后弹出测试通知")
        }
    }
}

/**
 * 海报编辑：预览图直接点格子改科目（课程表模式），标题 / 画风 / 装饰照常调整。
 * 改科目立即写入并保存，所以预览会跟着刷新。
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun PosterEditSheet(
    data: TimetableData, actions: TimetableActions, state: TimetableState,
    version: Int, onDismiss: () -> Unit
) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(data.settings.posterTitle) }
    var sel by remember { mutableStateOf<Pair<Int, Int>?>(null) }   // 列(0..4) 到 行(0..7)
    val editable = data.settings.viewMode == "course"
    // 预览始终用已保存的设置（标题点「保存标题」才生效），避免输入时反复整张重绘
    val cfg = remember(version, data.settings.posterStyle, data.settings.viewMode, state.weekNo) {
        buildPosterConfig(data, state)
    }
    var preview by remember(cfg) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(cfg) {
        preview = null
        preview = withContext(Dispatchers.Default) { renderPosterBitmap(data, cfg) }
    }
    QhSheet(onDismiss) {
        SheetTitle("海报编辑", "点图上的格子改科目；标题、画风与装饰在下方调整")
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            val bmp = preview
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(), contentDescription = "海报预览",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
            } else {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            if (editable && bmp != null) {
                val highlight = MaterialTheme.colorScheme.primary
                // 点击位置换算回 1600×1200 画布坐标，再按当前画风的网格几何算行列
                Canvas(
                    Modifier.matchParentSize().pointerInput(cfg) {
                        detectTapGestures { off ->
                            val geo = Poster.gridGeometry(cfg) ?: return@detectTapGestures
                            val px = off.x / size.width * Poster.W
                            val py = off.y / size.height * Poster.H
                            val c = floor(((px - geo[0] - geo[1]) / geo[4]).toDouble()).toInt()
                            val r = floor(((py - geo[2] - geo[3]) / geo[5]).toDouble()).toInt()
                            sel = if (c in 0..4 && r in 0..7) c to r else null
                        }
                    }
                ) {
                    val geo = Poster.gridGeometry(cfg)
                    val cell = sel
                    if (geo != null && cell != null) {
                        val sx = size.width / Poster.W
                        val sy = size.height / Poster.H
                        val x = (geo[0] + geo[1] + geo[4] * cell.first) * sx
                        val y = (geo[2] + geo[3] + geo[5] * cell.second) * sy
                        drawRoundRect(
                            color = highlight,
                            topLeft = Offset(x, y),
                            size = Size(geo[4] * sx, geo[5] * sy),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }
        }
        if (!editable) {
            Text(
                "当前是时刻表 / 混合表，没有课程网格可点。切回课程表后再点格子改科目。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            val cell = sel
            val period = cell?.let { state.periods.getOrNull(it.second + 1) }
            if (cell == null || period == null) {
                Text(
                    "点图上的任意格子改科目",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                val day = cell.first + 1
                val key = actions.key(day, period.id)
                val cur = data.lessons[key]
                Text(
                    "${DAY_NAMES[day]} · 第 ${cell.second + 1} 节 · 现在：${cur?.let { subjectName(it.subject) } ?: "空课"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 10.dp)
                )
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SUBJECTS.forEach { sub ->
                        QhChoiceChip(sub.name, selected = cur?.subject == sub.key) {
                            actions.saveLesson(
                                day, period.id,
                                (cur ?: Lesson()).copy(subject = sub.key),
                                bindTeacher = false
                            )
                            toast(ctx, "已改成${sub.name}")
                        }
                    }
                }
                if (cur != null) {
                    Spacer(Modifier.height(8.dp))
                    QhBtn("清空这格", Modifier.fillMaxWidth(), filled = false) {
                        actions.clearLesson(key)
                        toast(ctx, "已清空 ${DAY_NAMES[day]} 第 ${cell.second + 1} 节")
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(title, { title = it }, label = { Text("标题") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text("画风", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Poster.STYLES.forEach { (k, style) ->
                QhChoiceChip(style.name, selected = data.settings.posterStyle == k) {
                    actions.setStyle(k)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
            Checkbox(data.settings.posterDecor, { actions.setPosterDecor(it) })
            Text("显示装饰", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("保存标题", Modifier.fillMaxWidth()) {
            actions.setPosterTitle(title)
            onDismiss()
        }
    }
}
