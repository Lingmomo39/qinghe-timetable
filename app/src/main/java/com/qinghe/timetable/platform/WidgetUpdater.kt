package com.qinghe.timetable.platform

import android.content.Context
import com.qinghe.timetable.TimetableWidget
import com.qinghe.timetable.data.Dates
import com.qinghe.timetable.data.TimetableData
import com.qinghe.timetable.data.TimetableState
import com.qinghe.timetable.data.hm
import com.qinghe.timetable.data.subjectName
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/** 把原生课表数据写入桌面小组件读取的 SharedPreferences，并触发刷新 */
object WidgetUpdater {

    private const val PREFS = "qh_widget"
    private const val KEY = "payload"

    fun refresh(ctx: Context, data: TimetableData, state: TimetableState) {
        try {
            val now = state.nowMin()
            val today = Calendar.getInstance()
            val day = state.todayDay
            val periods = data.settings.periods
            val lines = JSONArray()
            var nextSubject = ""
            var nextTime = ""
            for (p in periods) {
                if (day !in 1..5) break
                val l = data.lessons["$day-${p.id}"] ?: continue
                if (!state.visible(l)) continue
                lines.put("${p.label} ${subjectName(l.subject)}")
                if (nextSubject.isEmpty() && hm(p.end) > now) {
                    nextSubject = subjectName(l.subject)
                    nextTime = "${p.start}–${p.end}"
                }
            }
            val payload = JSONObject().apply {
                put("title", "${data.settings.school} · 第 ${state.weekNo} 周 · ${Dates.md(today)}")
                put("body", if (nextSubject.isEmpty()) "今天没有课了" else "下一节：$nextSubject  $nextTime")
                put("lines", lines)
            }
            ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, payload.toString()).apply()
            TimetableWidget.updateAll(ctx)
        } catch (_: Exception) {
        }
    }
}
