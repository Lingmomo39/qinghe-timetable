package com.qinghe.timetable.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*

/** 课程详情弹层 */
@Composable
fun LessonDetailSheet(
    key: String, data: TimetableData, state: TimetableState,
    onDismiss: () -> Unit, onEdit: () -> Unit, onClear: () -> Unit,
    onProgress: (String) -> Unit, onMove: (String) -> Unit
) {
    val l = data.lessons[key]
    val parts = key.split("-")
    val day = parts.getOrNull(0)?.toIntOrNull() ?: 1
    val pid = parts.getOrNull(1) ?: ""
    val p = state.periods.firstOrNull { it.id == pid }
    val todo = data.todos.count { !it.done && it.subject == l?.subject }
    var progress by remember(key) { mutableStateOf(l?.progress ?: "") }
    var moving by remember { mutableStateOf(false) }
    var moveDay by remember { mutableStateOf(day) }
    var movePid by remember { mutableStateOf(pid) }

    QhSheet(onDismiss) {
        Text(subjectName(l?.subject ?: ""), style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color(parseHexColor(subjectColor(data, l?.subject ?: "study"))))
        Text(
            "${DAY_NAMES.getOrElse(day) { "周$day" }} ${Dates.md(state.dayDate(day))} · " +
                "${p?.full ?: pid} · ${p?.start ?: ""} – ${p?.end ?: ""}",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        listOf(
            "老师" to (l?.teacher ?: "—").ifEmpty { "—" },
            "教室" to (l?.room ?: "—").ifEmpty { "—" },
            "内容" to (l?.note ?: "—").ifEmpty { "—" },
            "周次" to when (l?.week) { "odd" -> "仅单周"; "even" -> "仅双周"; else -> "每周" },
            "作业" to "$todo 项未完成"
        ).forEach { (k, v) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(k, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(60.dp))
                Text(v, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            progress, { progress = it },
            label = { Text("学习进度（如 第 3 章 P48）") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        QhBtn("编辑这节课", Modifier.fillMaxWidth()) { onEdit() }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhBtn("保存进度", Modifier.weight(1f), filled = false) { onProgress(progress.trim()) }
            QhBtn("清空", Modifier.weight(1f), filled = false) { onClear() }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn(if (moving) "取消搬移" else "搬到别的格子", Modifier.fillMaxWidth(), filled = false) { moving = !moving }
        if (moving) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QhSelect("星期", (1..5).map { it.toString() to DAY_NAMES[it] }, moveDay.toString(), Modifier.weight(1f)) { moveDay = it.toInt() }
                QhSelect("节次", state.periods.map { it.id to "${it.full}（${it.start}）" }, movePid, Modifier.weight(1f)) { movePid = it }
            }
            Spacer(Modifier.height(8.dp))
            QhBtn("确认搬移（两格互换）", Modifier.fillMaxWidth()) {
                if (moveDay == day && movePid == pid) {
                    moving = false
                } else {
                    onMove(key + "->" + "$moveDay-$movePid")
                }
            }
        }
    }
}

/** 课程编辑弹层 */
@Composable
fun LessonEditSheet(
    key: String, data: TimetableData, state: TimetableState, actions: TimetableActions,
    onDismiss: () -> Unit
) {
    val parts = key.split("-")
    var day by remember { mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull() ?: 1) }
    var pid by remember { mutableStateOf(parts.getOrNull(1) ?: "p1") }
    val existing = data.lessons[key]
    var subject by remember { mutableStateOf(existing?.subject ?: "chinese") }
    var week by remember { mutableStateOf(existing?.week ?: "") }
    var teacher by remember { mutableStateOf(existing?.teacher ?: "") }
    var room by remember { mutableStateOf(existing?.room ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var bind by remember { mutableStateOf(true) }

    QhSheet(onDismiss) {
        Text(if (existing != null) "编辑课程" else "添加课程",
            style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhSelect("星期", (1..5).map { it.toString() to DAY_NAMES[it] }, day.toString(), Modifier.weight(1f)) { day = it.toInt() }
            QhSelect("节次", state.periods.map { it.id to "${it.full}（${it.start}）" }, pid, Modifier.weight(1f)) { pid = it }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhSelect("科目", SUBJECTS.map { it.key to it.name }, subject, Modifier.weight(1f)) { picked ->
                subject = picked
                val bound = data.teacherMap[picked]
                if (!bound.isNullOrBlank() && teacher.isBlank()) teacher = bound
            }
            QhSelect("周次", listOf("" to "每周", "odd" to "仅单周", "even" to "仅双周"), week, Modifier.weight(1f)) { week = it }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(teacher, { teacher = it }, label = { Text("老师") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(room, { room = it }, label = { Text("教室") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(note, { note = it }, label = { Text("内容 / 备注") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(bind, { bind = it })
            Text("把「${subjectName(subject)}」和这位老师记住", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("保存", Modifier.fillMaxWidth()) {
            actions.saveLesson(day, pid, Lesson(subject, teacher.trim(), room.trim(), note.trim(), week,
                existing?.progress ?: ""), bind, oldKey = key)
            onDismiss()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QhSelect(label: String, options: List<Pair<String, String>>, value: String, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.fillMaxWidth()) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(options.firstOrNull { it.first == value }?.second ?: value, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (v, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { onPick(v); open = false })
            }
        }
    }
}
