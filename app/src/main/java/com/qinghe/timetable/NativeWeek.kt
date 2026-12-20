package com.qinghe.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

/** 原生 Compose：全周网格（数据来自壳内 WebView 推送的 JSON）。 */
@Composable
fun WeekScreen(payload: String, pal: Pal, onAction: (String) -> Unit) {
    val data = remember(payload) { parseWeek(payload) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("全周视图", fontSize = 12.sp, color = pal.muted)
                    Text("第 " + data.week + " 周", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = pal.text)
                    Text(data.range + " · " + data.weekType, fontSize = 12.sp, color = pal.muted)
                }
                TextButton(onClick = { onAction("prev") }) { Text("‹", fontSize = 22.sp, color = pal.primary) }
                TextButton(onClick = { onAction("next") }) { Text("›", fontSize = 22.sp, color = pal.primary) }
                TextButton(onClick = { onAction("quick") }) { Text("编辑", fontSize = 13.sp, color = pal.primary) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(36.dp))
                data.dates.forEach { d ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(d.name.takeLast(1), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = pal.text)
                        Text(d.date, fontSize = 10.sp, color = pal.muted)
                    }
                }
            }
        }
        items(data.periods) { p ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(p.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = pal.text)
                    Text(p.start, fontSize = 9.sp, color = pal.muted)
                }
                for (c in 1..5) {
                    val cell = data.cells["$c-${p.id}"]
                    val key = "$c-${p.id}"
                    Box(
                        Modifier.weight(1f).padding(2.dp).height(52.dp)
                            .background(
                                if (cell != null && !cell.hidden) parseHex(cell.color).copy(alpha = .12f) else pal.card,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onAction(if (cell != null && !cell.hidden) "open:$key" else "edit:$key") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (cell == null) {
                            Text("＋", fontSize = 14.sp, color = pal.muted)
                        } else if (cell.hidden) {
                            Text("—", fontSize = 12.sp, color = pal.muted)
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(cell.short, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    color = parseHex(cell.color))
                                Text(cell.teacher.take(1).ifEmpty { "·" }, fontSize = 10.sp, color = pal.muted)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("点格子可以看这节课或直接改；单双周课程用「单周 / 双周」标记。",
                fontSize = 11.sp, color = pal.muted, modifier = Modifier.padding(4.dp))
        }
    }
}

private fun parseHex(hex: String): Color {
    return try {
        val h = hex.removePrefix("#")
        if (h.length != 6) Color(0xFF566079)
        else Color(0xFF000000L.or(h.toLong(16)).toInt())
    } catch (e: Exception) { Color(0xFF566079) }
}

data class WeekPeriod(val id: String, val label: String, val start: String)
data class WeekDay(val d: Int, val name: String, val date: String)
data class WeekCell(val short: String, val teacher: String, val color: String, val hidden: Boolean)
data class WeekData(
    val week: String, val range: String, val weekType: String,
    val dates: List<WeekDay>, val periods: List<WeekPeriod>,
    val cells: Map<String, WeekCell>
)

fun parseWeek(p: String): WeekData {
    try {
        if (p.isBlank()) return WeekData("", "", "", emptyList(), emptyList(), emptyMap())
        val o = JSONObject(p)
        val dates = mutableListOf<WeekDay>()
        o.optJSONArray("dates")?.let { arr ->
            for (i in 0 until arr.length()) {
                val d = arr.getJSONObject(i)
                dates.add(WeekDay(d.optInt("d"), d.optString("name"), d.optString("date")))
            }
        }
        val periods = mutableListOf<WeekPeriod>()
        o.optJSONArray("periods")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p2 = arr.getJSONObject(i)
                periods.add(WeekPeriod(p2.optString("id"), p2.optString("label"), p2.optString("start")))
            }
        }
        val cells = mutableMapOf<String, WeekCell>()
        val co = o.optJSONObject("cells")
        if (co != null) {
            val keys = co.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val c = co.getJSONObject(k)
                cells[k] = WeekCell(c.optString("short"), c.optString("teacher"), c.optString("color"), c.optBoolean("hidden"))
            }
        }
        return WeekData(o.optString("week"), o.optString("range"), o.optString("weekType"),
            dates, periods, cells)
    } catch (e: Exception) {
        return WeekData("", "", "", emptyList(), emptyList(), emptyMap())
    }
}
