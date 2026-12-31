package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*
import java.util.Calendar

@Composable
fun TodayScreen(
    data: TimetableData,
    state: TimetableState,
    onOpenLesson: (Int, String) -> Unit,
    onEditLesson: (Int, String) -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onSearch: () -> Unit,
    onAdd: (Int) -> Unit,
    onPickDay: (Int) -> Unit,
    onOpenExam: () -> Unit = {},
    onOpenDailyQuote: () -> Unit = {}
) {
    val nowMin = rememberNowMinutes()
    val periods = data.settings.periods
    val real = state.isReal(state.day)
    val nowIdx = if (real) state.periodNow() else -1
    val nextIdx = if (real) state.nextPeriod() else -1
    val day = state.day
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().qhScrollbar(listState),
        state = listState,
        contentPadding = QhPagePadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QhScreenTitle(
                title = "第 ${state.weekNo} 周",
                subtitle = "${Dates.mdCN(state.dayDate(1))} – ${Dates.mdCN(state.dayDate(5))}"
            ) {
                QhIconButton(onClick = onSearch) {
                    Icon(Icons.Outlined.Search, contentDescription = "搜索课程",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                }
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
            QhCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(4.dp)) {
                    for (d in 1..5) {
                        val on = d == day
                        val src = remember { MutableInteractionSource() }
                        Column(
                            Modifier
                                .weight(1f)
                                .background(
                                    if (on) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(interactionSource = src, indication = null) { onPickDay(d) }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                DAY_NAMES[d].removePrefix("周"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (on) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                Dates.md(state.dayDate(d)),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (on) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        val soonExam = data.exams.mapNotNull { e ->
            val d = Dates.parse(e.date)
            val days = Dates.daysBetween(Calendar.getInstance(), d)
            if (days in 0..14) e to days.toInt() else null
        }.minByOrNull { it.second }
        if (soonExam != null) {
            val (exam, days) = soonExam
            item {
                QhCard(Modifier.fillMaxWidth(), onClick = onOpenExam) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Flag, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(exam.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (days == 0) "就是今天" else "还有 $days 天",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        item {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val quote = DAILY_QUOTES[Math.floorMod(dayOfYear + data.settings.dailyQuoteOffset, DAILY_QUOTES.size)]
            QhCard(Modifier.fillMaxWidth(), onClick = onOpenDailyQuote) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.FormatQuote, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(quote, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface, maxLines = 2)
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
        if (real && nextIdx >= 0) {
            val np = periods[nextIdx]
            val nl = data.lessons["$day-${np.id}"]?.takeIf { state.visible(it) }
            val doing = nextIdx == nowIdx
            val extra = if (doing) "，还有 ${hm(np.end) - nowMin} 分钟下课"
            else if (hm(np.start) - nowMin > 0) "，还有 ${hm(np.start) - nowMin} 分钟" else ""
            item {
                QhCard(Modifier.fillMaxWidth()) {
                    Text(
                        (if (doing) "正在上" else "下一节") + " · " + np.full + " · " +
                            (if (nl != null) subjectName(nl.subject) else "空课") +
                            (if (nl != null && nl.room.isNotEmpty()) " · ${nl.room}" else "") + extra,
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (real && state.todayDay > 5) {
            item {
                QhCard(Modifier.fillMaxWidth()) {
                    Text(
                        "周末愉快 · 今天没有课，可以看看下周安排",
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        itemsIndexed(periods, key = { _, p -> "row-" + p.id }) { i, p ->
            val key = "$day-${p.id}"
            val l = data.lessons[key]
            val shown = state.visible(l)
            val now = real && i == nowIdx
            val next = real && i == nextIdx && !now
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(52.dp), horizontalAlignment = Alignment.Start) {
                    Text(p.label, style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text(p.start, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                QhCard(
                    Modifier.weight(1f),
                    onClick = { if (l != null && shown) onOpenLesson(day, p.id) else onEditLesson(day, p.id) }
                ) {
                    Row(
                        Modifier.fillMaxWidth()
                            .background(
                                if (now) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (l == null || !shown) "空课" else subjectName(l.subject),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (l == null || !shown) MaterialTheme.colorScheme.onSurfaceVariant
                                else Color(parseHexColor(subjectColor(data, l.subject)))
                            )
                            if (l != null && shown) {
                                val meta = buildList {
                                    add(l.teacher.ifEmpty { "—" })
                                    if (l.note.isNotEmpty()) add(l.note)
                                    val todo = data.todos.count { !it.done && it.subject == l.subject }
                                    if (todo > 0) add("$todo 项作业")
                                }.joinToString(" · ")
                                Text(meta, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2, modifier = Modifier.padding(top = 2.dp))
                                if (l.room.isNotEmpty()) {
                                    Text(l.room, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                            if (now) {
                                Text("正在上课", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/** 科目颜色：设置里的自定义色优先，否则用默认色 */
fun subjectColor(data: TimetableData, subject: String): String =
    data.settings.subColors[subject] ?: subjectOf(subject).color

fun parseHexColor(hex: String): Long {
    return try {
        val h = hex.removePrefix("#")
        if (h.length == 6) 0xFF000000L or h.toLong(16) else 0xFF64748BL
    } catch (e: Exception) {
        0xFF64748BL
    }
}
