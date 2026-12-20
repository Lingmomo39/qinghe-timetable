package com.qinghe.timetable

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

/** 原生 Compose：今日课表（数据来自 WebView 通过桥推送的 JSON） */
class NativeToday : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val payload = getSharedPreferences("native_today", Context.MODE_PRIVATE)
            .getString("payload", "") ?: ""
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF2D6CF6))) {
                TodayScreen(payload) { action ->
                    val data = android.content.Intent().putExtra("action", action)
                    setResult(RESULT_OK, data)
                    finish()
                }
            }
        }
    }
}

@Composable
fun TodayScreen(payload: String, onAction: (String) -> Unit) {
    val data = remember { parsePayload(payload) }
    var day by remember { mutableStateOf(data.todayDay.takeIf { it in 1..5 } ?: 1) }
    val dayData = data.days.firstOrNull { it.d == day } ?: data.days.firstOrNull()

    Surface(color = Color(0xFFF8F9FD), modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 18.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Column {
                        Text(data.school + " · " + data.klass, fontSize = 12.sp, color = Color(0xFF566079))
                        Spacer(Modifier.height(4.dp))
                        Text("第 " + data.week + " 周", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                            color = Color(0xFF17203A))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        data.days.forEach { d ->
                            val on = d.d == day
                            Surface(
                                color = if (on) Color(0xFF2D6CF6) else Color(0xFFF1F3F9),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).clickable { day = d.d }
                            ) {
                                Column(
                                    Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(d.name.takeLast(1), fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                        color = if (on) Color.White else Color(0xFF17203A))
                                    Text(d.date, fontSize = 11.sp,
                                        color = if (on) Color.White.copy(alpha = .85f) else Color(0xFF566079))
                                }
                            }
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
                                Text(r.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF17203A))
                                Text(r.start, fontSize = 11.sp, color = Color(0xFF566079))
                            }
                            Spacer(Modifier.width(8.dp))
                            val bg = when (state) {
                                "now" -> Color(0xFFE8F0FF)
                                "done" -> Color(0xFFF1F3F9)
                                else -> Color(0xFFFDFDFF)
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).clickable {
                                    onAction(if (r.name.isEmpty()) "new:" + day else "open:" + r.key)
                                }
                            ) {
                                Row(Modifier.padding(14.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(
                                        Modifier.weight(1f).then(
                                            if (r.color.isNotEmpty() && state != "now") Modifier else Modifier
                                        )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(r.name.ifEmpty { "＋ 添加课程" }, fontSize = 17.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (r.name.isEmpty()) Color(0xFF8B94A6)
                                                        else parseColor(r.color, Color(0xFF17203A)))
                                            if (state == "now") {
                                                Spacer(Modifier.width(8.dp))
                                                Text("进行中", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF2D6CF6),
                                                    modifier = Modifier
                                                        .background(Color(0xFFE8F0FF), RoundedCornerShape(50))
                                                        .padding(4.dp, 2.dp))
                                            }
                                        }
                                        if (r.teacher.isNotEmpty() || r.room.isNotEmpty()) {
                                            Text(listOf(r.teacher, r.room).filter { it.isNotEmpty() }.joinToString(" · "),
                                                fontSize = 12.sp, color = Color(0xFF566079))
                                        }
                                    }
                                    if (r.room.isNotEmpty()) {
                                        Text(r.room, fontSize = 11.sp, color = Color(0xFF566079),
                                            modifier = Modifier
                                                .background(Color(0xFFF1F3F9), RoundedCornerShape(50))
                                                .padding(5.dp, 3.dp))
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
                containerColor = Color(0xFF2D6CF6),
                contentColor = Color.White
            ) {
                Text("＋", fontSize = 24.sp)
            }
        }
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
        val full = if (h.length == 6) h else return fallback
        Color(0xFF000000L.or(full.toLong(16)).toInt())
    } catch (e: Exception) {
        fallback
    }
}

data class TodayRow(
    val key: String, val label: String, val start: String, val end: String, val name: String,
    val teacher: String, val room: String, val week: String, val color: String
)
data class TodayDay(val d: Int, val name: String, val date: String, val rows: List<TodayRow>)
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
                days.add(TodayDay(d.optInt("d"), d.optString("name"), d.optString("date"), rows))
            }
        }
        return TodayData(o.optString("week"), o.optString("school"), o.optString("klass"), day, days)
    } catch (e: Exception) {
        return TodayData("", "青禾中学", "", 1, emptyList())
    }
}
