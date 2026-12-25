package com.qinghe.timetable.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.qinghe.timetable.ReminderReceiver
import com.qinghe.timetable.data.Dates
import com.qinghe.timetable.data.Lesson
import com.qinghe.timetable.data.TimetableData
import com.qinghe.timetable.data.TimetableState
import com.qinghe.timetable.data.hm
import com.qinghe.timetable.data.subjectName
import java.util.Calendar

/**
 * 原生上课提醒：按未来 7 天的课程排系统闹钟，遵循单双周过滤。
 * 数据变化时重排，开机后由 BootReceiver 重排。
 */
object TimetableReminder {

    private const val MAX_ALARMS = 80

    fun reschedule(ctx: Context, data: TimetableData) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        cancelAll(ctx, am)
        val s = data.settings
        if (!s.remindOn || s.periods.isEmpty()) return
        val min = s.remindMin.coerceIn(1, 60)
        val now = System.currentTimeMillis()
        val state = TimetableState(s)
        val today = Calendar.getInstance()
        var id = 1
        for (offset in 0..7) {
            val date = Dates.addDays(today, offset)
            val dow = date.get(Calendar.DAY_OF_WEEK)
            val day = when (dow) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                else -> -1
            }
            if (day < 1) continue
            val weekNo = state.weekNo + state.todayOffset() + offset / 7
            val weekType = if (weekNo % 2 == 0) "even" else "odd"
            for (p in s.periods) {
                if (id > MAX_ALARMS) return
                val l: Lesson = data.lessons["$day-${p.id}"] ?: continue
                if (l.week.isNotEmpty() && l.week != weekType) continue
                val start = hm(p.start)
                if (start < 0) continue
                val trigger = Calendar.getInstance().apply {
                    set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH),
                        start / 60, start % 60, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis - min * 60_000L
                if (trigger <= now) continue
                val it = Intent(ctx, ReminderReceiver::class.java).apply {
                    putExtra("title", "$min 分钟后上课")
                    putExtra("text", "${subjectName(l.subject)} · ${p.start}" +
                        (if (l.room.isNotEmpty()) " · ${l.room}" else ""))
                }
                val pi = PendingIntent.getBroadcast(ctx, id, it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                try {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                } catch (_: Exception) {
                }
                id++
            }
        }
    }

    fun test(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val it = Intent(ctx, ReminderReceiver::class.java).apply {
            putExtra("title", "上课提醒测试")
            putExtra("text", "提醒已生效，课前会准时通知你")
        }
        val pi = PendingIntent.getBroadcast(ctx, 0, it,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        try {
            am.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 3000, pi)
        } catch (_: Exception) {
        }
    }

    private fun cancelAll(ctx: Context, am: AlarmManager) {
        for (i in 0..MAX_ALARMS) {
            val pi = PendingIntent.getBroadcast(ctx, i, Intent(ctx, ReminderReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            am.cancel(pi)
        }
    }
}
