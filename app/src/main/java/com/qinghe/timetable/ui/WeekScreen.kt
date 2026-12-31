package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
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
    rememberNowMinutes() // 每分钟触发一次重组，让当前课高亮跟着走

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp, 10.dp, 12.dp, 150.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("全周视图", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("第 ${state.weekNo} 周", fontSize = 30.sp, fontWeight = FontWeight.Bold)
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
            QhSegmented(
                items = listOf("course" to "课程表", "time" to "时刻表", "mix" to "混合"),
                selectedKey = mode,
                modifier = Modifier.padding(vertical = 4.dp)
            ) { onSetMode(it) }
        }
        if (mode == "time") {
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
                        Text(p.label, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface)
                        if (mode == "mix") Text(p.start, fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (c in 1..5) {
                        val key = "$c-${p.id}"
                        val l = data.lessons[key]
                        val shown = state.visible(l)
                        val isNow = today == c && nowIdx == pi
                        val dark = isDarkSurface()
                        val base = if (l != null && shown) Color(parseHexColor(subjectColor(data, l.subject))) else Color.Transparent
                        // 深色模式下科目色偏暗，提亮字色；浅色模式略压暗，保证与浅底有区分
                        val ink = if (dark) mixColor(base, Color.White, 0.60f) else mixColor(base, Color.Black, 0.12f)
                        Box(
                            Modifier.weight(1f).padding(2.dp).height(54.dp)
                                .glassSurface(
                                    shape = RoundedCornerShape(14.dp),
                                    opaqueColor = if (l != null && shown)
                                        base.copy(alpha = if (dark) .30f else .22f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = .72f),
                                    tintColor = if (l != null && shown)
                                        base.copy(alpha = if (dark) .18f else .12f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.30f)
                                )
                                .then(
                                    when {
                                        isNow -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                        l != null && shown -> Modifier.border(1.dp, base.copy(alpha = if (dark) .65f else .55f), RoundedCornerShape(14.dp))
                                        else -> Modifier
                                    }
                                )
                                .clickable {
                                    if (l != null && shown) onOpenLesson(key) else onEditLesson(key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                l != null && shown -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(subjectShort(l.subject), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                        color = ink, maxLines = 1)
                                    Text(l.teacher.take(1).ifEmpty { "·" }, fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = .72f))
                                }
                                l != null && !shown -> Text("—", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                else -> Text("＋", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f))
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

/** 在两种颜色之间线性混合 */
private fun mixColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)
