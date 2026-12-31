package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
    rememberNowMinutes()
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().qhScrollbar(listState),
        state = listState,
        contentPadding = QhPagePadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            QhScreenTitle(
                title = "第 ${state.weekNo} 周",
                subtitle = "${Dates.md(state.dayDate(1))} – ${Dates.md(state.dayDate(5))} · " +
                    (if (state.weekType == "odd") "单周" else "双周")
            ) {
                TextButton(onClick = onQuickPanel) { Text("编辑节次") }
                QhIconButton(onClick = onPrevWeek) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "上一周",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                }
                QhIconButton(onClick = onNextWeek) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "下一周",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                }
            }
        }
        item {
            QhSegmented(
                items = listOf("course" to "课程表", "time" to "时刻表", "mix" to "混合表"),
                selectedKey = mode
            ) { onSetMode(it) }
        }
        if (mode == "time") {
            items(periods, key = { "time-${it.id}" }) { p ->
                QhCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.full, Modifier.width(84.dp), style = MaterialTheme.typography.bodyLarge)
                        Text("${p.start} – ${p.end}", Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = onQuickPanel) { Text("调整节次") }
                    }
                }
            }
        } else {
            item {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Spacer(Modifier.width(40.dp))
                    for (d in 1..5) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                DAY_NAMES[d].removePrefix("周"),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (today == d) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(Dates.md(state.dayDate(d)), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(periods, key = { "row-${it.id}" }) { p ->
                val pi = periods.indexOf(p)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.width(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(p.label, style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface)
                        if (mode == "mix") {
                            Text(p.start, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    for (c in 1..5) {
                        val key = "$c-${p.id}"
                        val l = data.lessons[key]
                        val shown = state.visible(l)
                        val isNow = today == c && nowIdx == pi
                        val base = if (l != null && shown)
                            Color(parseHexColor(subjectColor(data, l.subject))) else Color.Transparent
                        val shape = RoundedCornerShape(8.dp)
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(52.dp)
                                .background(
                                    if (l != null && shown) base.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape
                                )
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                                .then(
                                    if (isNow) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                                    else Modifier
                                )
                                .clickable {
                                    if (l != null && shown) onOpenLesson(key) else onEditLesson(key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                l != null && shown -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        subjectShort(l.subject),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = base,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    if (l.teacher.isNotEmpty()) {
                                        Text(
                                            l.teacher.take(2),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                                l != null && !shown -> Text("本周不上",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> Text("添加",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "空格子可以添加课程；单双周课程只在对应周显示。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
