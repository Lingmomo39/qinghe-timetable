package com.qinghe.timetable.ui

import androidx.compose.animation.togetherWith

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${data.settings.school} · ${data.settings.klass}", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("第 ${state.weekNo} 周", fontSize = 32.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("${Dates.mdCN(state.dayDate(1))} – ${Dates.mdCN(state.dayDate(5))}", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onPrevWeek) { Text("‹", fontSize = 24.sp) }
                IconButton(onClick = onNextWeek) { Text("›", fontSize = 24.sp) }
                IconButton(onClick = onSearch) { Text("⌕", fontSize = 20.sp) }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().background(
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                    RoundedCornerShape(22.dp)
                ).glassSurface(shape = RoundedCornerShape(22.dp), interactive = false).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (d in 1..5) {
                    val on = d == day
                    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    Surface(
                        color = if (on) Color.White.copy(alpha = 0.95f) else Color.Transparent,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = if (on) 2.dp else 0.dp,
                        modifier = Modifier.weight(1f)
                            .then(
                                if (on) Modifier.glassSurface(
                                    shape = RoundedCornerShape(18.dp),
                                    opaqueColor = Color.White.copy(0.95f),
                                    tintColor = Color.White.copy(0.45f),
                                    interactionSource = interaction
                                ) else Modifier.pressSpring(true, 0.92f, interaction)
                            )
                            .clickable(interactionSource = interaction, indication = null) { onPickDay(d) }
                    ) {
                        Column(
                            Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(DAY_NAMES[d].removePrefix("周"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            Text(Dates.md(state.dayDate(d)), fontSize = 11.sp,
                                color = if (on) MaterialTheme.colorScheme.primary.copy(alpha = .75f)
                                else MaterialTheme.colorScheme.onSurfaceVariant)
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
            item(key = "soon-exam") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                        .glassSurface(
                            shape = RoundedCornerShape(14.dp),
                            opaqueColor = MaterialTheme.colorScheme.primaryContainer,
                            tintColor = Color.Transparent
                        ).clickable(onClick = onOpenExam)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("⚑ ${exam.name}", Modifier.weight(1f), fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(if (days == 0) "就是今天" else "还有 $days 天", fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        item(key = "daily-quote") {
            val dayOfYear = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
            val quote = DAILY_QUOTES[Math.floorMod(dayOfYear + data.settings.dailyQuoteOffset, DAILY_QUOTES.size)]
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenDailyQuote)
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✦", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    androidx.compose.animation.AnimatedContent(
                        targetState = quote,
                        transitionSpec = {
                            (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(200)) +
                                androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(240)) { it / 5 }) togetherWith
                                (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(150)) +
                                    androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween(200)) { -it / 5 })
                        },
                        label = "dailyQuoteCard",
                        modifier = Modifier.weight(1f)
                    ) { q ->
                        Text(q, fontSize = 13.sp, maxLines = 2, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("›", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (real && nextIdx >= 0) {
            val np = periods[nextIdx]
            val nl = state.visible(data.lessons["$day-${np.id}"])?.let { data.lessons["$day-${np.id}"] }
            val doing = nextIdx == nowIdx
            val extra = if (doing) "，还有 ${hm(np.end) - nowMin} 分钟下课"
            else if (hm(np.start) - nowMin > 0) "，还有 ${hm(np.start) - nowMin} 分钟" else ""
            item {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        (if (doing) "正在上" else "下一节") + " · " + np.full + " · " +
                            (if (nl != null) subjectName(nl.subject) else "空课") +
                            (if (nl != null && nl.room.isNotEmpty()) " · ${nl.room}" else "") + extra,
                        modifier = Modifier.padding(12.dp), fontSize = 13.sp
                    )
                }
            }
        } else if (real && state.todayDay > 5) {
            item {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(14.dp)) {
                    Text("周末愉快 · 今天没有课，可以看看下周安排",
                        Modifier.padding(12.dp), fontSize = 13.sp)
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
                Column(Modifier.width(46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(p.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(p.start, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = if (now || next) Color.White.copy(alpha = 0.90f)
                            else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).glassSurface(
                        shape = RoundedCornerShape(20.dp),
                        opaqueColor = if (now || next) Color.White.copy(alpha = 0.90f)
                            else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                        interactive = false
                    )
                ) {
                    Row(
                        Modifier.padding(14.dp, 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (l == null || !shown) "＋ 添加课程" else subjectName(l.subject),
                                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (l == null) MaterialTheme.colorScheme.onSurfaceVariant
                                    else Color(parseHexColor(subjectColor(data, l.subject)))
                                )
                                if (now) {
                                    Spacer(Modifier.width(8.dp))
                                    Text("进行中", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (l != null && shown) {
                                val meta = buildList {
                                    add(l.teacher.ifEmpty { "—" })
                                    if (l.note.isNotEmpty()) add(l.note)
                                    val todo = data.todos.count { !it.done && it.subject == l.subject }
                                    if (todo > 0) add("$todo 项作业")
                                }.joinToString(" · ")
                                Text(meta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2)
                                if (l.room.isNotEmpty()) {
                                    Text(l.room, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        if (l != null && shown) {
                            TextButton(onClick = { onOpenLesson(day, p.id) }) { Text("查看") }
                        } else {
                            TextButton(onClick = { onEditLesson(day, p.id) }) { Text("添加") }
                        }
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
