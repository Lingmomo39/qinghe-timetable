package com.qinghe.timetable

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

/** 原生 Compose 原型：今日课表（数据来自 WebView 通过桥推送的 JSON） */
class NativeToday : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val payload = getSharedPreferences("native_today", Context.MODE_PRIVATE)
            .getString("payload", "") ?: ""
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF2D6CF6))) {
                TodayScreen(payload)
            }
        }
    }
}

@Composable
fun TodayScreen(payload: String) {
    val data = remember { parsePayload(payload) }
    Surface(color = Color(0xFFF8F9FD), modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 18.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(data.school + " · " + data.klass, fontSize = 12.sp, color = Color(0xFF566079))
                    Spacer(Modifier.height(4.dp))
                    Text("第 " + data.week + " 周 · " + data.day + " " + data.date,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17203A))
                    if (data.next.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Color(0xFFF0EBFF), shape = RoundedCornerShape(14.dp)) {
                            Text("下一节 " + data.next, Modifier.padding(12.dp), fontSize = 13.sp, color = Color(0xFF2B1B5A))
                        }
                    }
                }
            }
            itemsIndexed(data.rows) { _, r ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(r.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF17203A))
                        Text(r.start, fontSize = 11.sp, color = Color(0xFF566079))
                    }
                    Spacer(Modifier.width(8.dp))
                    val bg = when (r.state) {
                        "now" -> Color(0xFFE8F0FF)
                        "done" -> Color(0xFFF1F3F9)
                        else -> Color(0xFFFDFDFF)
                    }
                    Surface(color = bg, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                        Row(
                            Modifier.padding(14.dp, 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(r.name.ifEmpty { "空课" }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                                        color = if (r.state == "now") Color(0xFF0B1B3A) else Color(0xFF17203A))
                                    if (r.state == "now") {
                                        Spacer(Modifier.width(8.dp))
                                        Text("进行中", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF2D6CF6), modifier = Modifier
                                                .background(Color(0xFFE8F0FF), RoundedCornerShape(50))
                                                .padding(4.dp, 2.dp))
                                    }
                                }
                                if (r.teacher.isNotEmpty() || r.room.isNotEmpty()) {
                                    Text(listOf(r.teacher, r.room).filter { it.isNotEmpty() }.joinToString(" · "),
                                        fontSize = 12.sp, color = Color(0xFF566079))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class TodayData(
    val week: String, val day: String, val date: String,
    val school: String, val klass: String, val next: String, val rows: List<TodayRow>
)
data class TodayRow(
    val label: String, val start: String, val end: String, val name: String,
    val teacher: String, val room: String, val state: String, val week: String
)

fun parsePayload(p: String): TodayData {
    try {
        if (p.isBlank()) return TodayData("", "", "", "青禾中学", "", "", emptyList())
        val o = JSONObject(p)
        val rows = mutableListOf<TodayRow>()
        val arr = o.optJSONArray("rows")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val r = arr.getJSONObject(i)
                rows.add(TodayRow(
                    r.optString("label"), r.optString("start"), r.optString("end"),
                    r.optString("name"), r.optString("teacher"), r.optString("room"),
                    r.optString("state"), r.optString("week")
                ))
            }
        }
        return TodayData(
            o.optString("week"), o.optString("day"), o.optString("date"),
            o.optString("school"), o.optString("klass"), o.optString("next"), rows
        )
    } catch (e: Exception) {
        return TodayData("", "", "", "青禾中学", "", "", emptyList())
    }
}
