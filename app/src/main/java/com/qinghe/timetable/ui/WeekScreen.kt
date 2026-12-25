package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.*

@Composable
fun WeekScreen(
    data: TimetableData,
    state: TimetableState,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onEditLesson: (String) -> Unit,
    onQuickPanel: () -> Unit,
    onSetMode: (String) -> Unit
) {
    val periods = data.settings.periods
    val mode = data.settings.viewMode
    val today = if (state.weekOffset == state.todayOffset()) state.todayDay else -1
    val nowIdx = if (today > 0) state.periodNow() else -1

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp, 10.dp, 12.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("全周视图", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("第 ${state.weekNo} 周", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${Dates.md(state.dayDate(1))} – ${Dates.md(state.dayDate(5))} · " +
                            (if (state.weekType == "odd") "单周" else "双周"),
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onPrevWeek) { Text("‹", fontSize = 20.sp) }
                TextButton(onClick = onNextWeek) { Text("›", fontSize = 20.sp) }
                TextButton(onClick = onQuickPanel) { Text("编辑", fontSize = 13.sp) }
            }
        }
        item {
            Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("course" to "课程表", "time" to "时刻表", "mix" to "混合").forEach { (k, label) ->
                    val on = mode == k
                    Surface(
                        color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable { onSetMode(k) }
                    ) {
                        Text(
                            label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontSize = 13.sp,
                            color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        if (mode == "time") {
            item {
                LazyColumn {
                    items(periods.size, key = { "time-${periods[it].id}" }) { i ->
                        val p = periods[i]
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.label, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(60.dp))
                            Text("${p.start} – ${p.end}", modifier = Modifier.weight(1f), fontSize = 13.sp)
                            TextButton(onClick = onQuickPanel) { Text("改") }
                        }
                    }
                }
            }
        } else {
            item {
                Row(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.width(36.dp))
                    for (d in 1..5) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(DAY_NAMES[d].removePrefix("周"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                color = if (today == d) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            Text(Dates.md(state.dayDate(d)), fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(periods.size, key = { "row-${periods[it].id}" }) { pi ->
                val p = periods[pi]
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        if (mode == "mix") Text(p.start, fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (c in 1..5) {
                        val key = "$c-${p.id}"
                        val l = data.lessons[key]
                        val shown = state.visible(l)
                        val isNow = today == c && nowIdx == pi
                        Box(
                            Modifier.weight(1f).padding(2.dp).height(52.dp)
                                .background(
                                    if (l != null && shown) Color(parseHexColor(subjectColor(data, l.subject))).copy(alpha = .12f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    RoundedCornerShape(10.dp)
                                )
                                .then(if (isNow) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)) else Modifier)
                                .clickable {
                                    if (l != null && shown) onOpenLesson(key) else onEditLesson(key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                l != null && shown -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(subjectShort(l.subject), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                        color = Color(parseHexColor(subjectColor(data, l.subject))), maxLines = 1)
                                    Text(l.teacher.take(1).ifEmpty { "·" }, fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                l != null && !shown -> Text("—", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> Text("＋", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "点格子可以看这节课或直接改；单双周课程用「单周 / 双周」标记。",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
    }
}
