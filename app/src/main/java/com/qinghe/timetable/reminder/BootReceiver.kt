package com.qinghe.timetable.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.qinghe.timetable.data.TimetableStore

/** 开机 / 时区变化后重排上课提醒 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_TIME_CHANGED &&
            intent.action != Intent.ACTION_TIMEZONE_CHANGED) return
        try {
            val store = TimetableStore.get(context)
            store.load()
            reschedule(context, store.data)
        } catch (_: Exception) {
        }
    }

    private fun reschedule(ctx: Context, data: com.qinghe.timetable.data.TimetableData) {
        TimetableReminder.reschedule(ctx, data)
    }
}
