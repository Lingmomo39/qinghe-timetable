package com.qinghe.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.util.Calendar

/** 原生 Compose：今日课表（数据来自壳内 WebView 通过桥推送的 JSON）。 */
@Composable
fun TodayScreen(payload: String, pal: Pal, onAction: (String) -> Unit) {
    val data = remember(payload) { parsePayload(payload) }
    var day by remember(payload) { mutableStateOf(data.todayDay.takeIf { it in 1..5 } ?: 1) }
    val dayData = data.days.firstOrNull { it.d == day } ?: data.days.firstOrNull()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(data.school + " · " + data.klass, fontSize = 12.sp, color = pal.muted)
                        Text("第 " + data.week + " 周", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = pal.text)
                    }
                    TextButton(onClick = { onAction("prev") }) { Text("‹", fontSize = 22.sp, color = pal.primary) }
                    TextButton(onClick = { onAction("next") }) { Text("›", fontSize = 22.sp, color = pal.primary) }
                    TextButton(onClick = { onAction("search") }) { Text("⌕", fontSize = 20.sp, color = pal.primary) }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.days.forEach { d ->
                        val on = d.d == day
                        Surface(
                            color = if (on) pal.primary else pal.card,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).clickable { day = d.d }
                        ) {
                            Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(d.name.takeLast(1), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                    color = if (on) Color.White else pal.text)
                                Text(d.date, fontSize = 11.sp,
                                    color = if (on) Color.White.copy(alpha = .85f) else pal.muted)
                            }
                        }
                    }
                }
            }
            if (dayData != null && dayData.nextText.isNotEmpty()) {
                item {
                    Surface(color = pal.tertiaryContainer, shape = RoundedCornerShape(14.dp)) {
                        Text(dayData.nextText, modifier = Modifier.padding(12.dp), fontSize = 13.sp, color = pal.text)
                    }
                }
            }
            if (dayData != null) {
                val m = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
                itemsIndexed(dayData.rows) { _, r ->
                    val state = if (day != data.todayDay) "todo"
                        else if (m >= hm(r.start) && m < hm(r.end)) "now"
                        else if (m >= hm(r.end)) "done"
                        else "todo"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.width(46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(r.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = pal.text)
                            Text(r.start, fontSize = 11.sp, color = pal.muted)
                        }
                        Spacer(Modifier.width(8.dp))
                        val bg = when (state) {
                            "now" -> pal.primary.copy(alpha = .14f)
                            "done" -> pal.done
                            else -> pal.card
                        }
                        Surface(
                            color = bg, shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).clickable {
                                onAction(if (r.name.isEmpty()) "new:" + day else "open:" + r.key)
                            }
                        ) {
                            Row(Modifier.padding(14.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(r.name.ifEmpty { "＋ 添加课程" }, fontSize = 17.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (r.name.isEmpty()) pal.muted else parseColor(r.color, pal.text))
                                        if (state == "now") {
                                            Spacer(Modifier.width(8.dp))
                                            Text("进行中", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                                color = pal.primary, modifier = Modifier
                                                    .background(pal.primary.copy(alpha = .14f), RoundedCornerShape(50))
                                                    .padding(4.dp, 2.dp))
                                        }
                                    }
                                    if (r.teacher.isNotEmpty() || r.room.isNotEmpty()) {
                                        Text(listOf(r.teacher, r.room).filter { it.isNotEmpty() }.joinToString(" · "),
                                            fontSize = 12.sp, color = pal.muted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { onAction("new:" + day) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            containerColor = pal.primary, contentColor = Color.White
        ) { Text("＋", fontSize = 24.sp) }
    }
}

private fun hm(t: String): Int {
    val p = t.split(":")
    if (p.size < 2) return -1
    return (p[0].toIntOrNull() ?: 0) * 60 + (p[1].toIntOrNull() ?: 0)
}

private fun parseColor(hex: String, fallback: Color): Color {
    return try {
        val h = hex.removePrefix("#")
        if (h.length != 6) return fallback
        Color(0xFF000000L.or(h.toLong(16)).toInt())
    } catch (e: Exception) {
        fallback
    }
}

data class TodayRow(
    val key: String, val label: String, val start: String, val end: String, val name: String,
    val teacher: String, val room: String, val week: String, val color: String
)
data class TodayDay(val d: Int, val name: String, val date: String, val rows: List<TodayRow>, val nextText: String = "")
data class TodayData(
    val week: String, val school: String, val klass: String, val todayDay: Int,
    val days: List<TodayDay>
)

fun parsePayload(p: String): TodayData {
    try {
        if (p.isBlank()) return TodayData("", "青禾中学", "", 1, emptyList())
        val o = JSONObject(p)
        val day = o.optInt("todayDay", 1)
        val days = mutableListOf<TodayDay>()
        val dayArr = o.optJSONArray("days")
        if (dayArr != null) {
            for (i in 0 until dayArr.length()) {
                val d = dayArr.getJSONObject(i)
                val rows = mutableListOf<TodayRow>()
                val arr = d.optJSONArray("rows")
                if (arr != null) {
                    for (j in 0 until arr.length()) {
                        val r = arr.getJSONObject(j)
                        rows.add(TodayRow(
                            r.optString("key"), r.optString("label"), r.optString("start"), r.optString("end"),
                            r.optString("name"), r.optString("teacher"), r.optString("room"),
                            r.optString("week"), r.optString("color")
                        ))
                    }
                }
                days.add(TodayDay(d.optInt("d"), d.optString("name"), d.optString("date"), rows, d.optString("nextText")))
            }
        }
        return TodayData(o.optString("week"), o.optString("school"), o.optString("klass"), day, days)
    } catch (e: Exception) {
        return TodayData("", "青禾中学", "", 1, emptyList())
    }
}
