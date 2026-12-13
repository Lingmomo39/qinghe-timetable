package com.qinghe.timetable;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

/** 把网页传来的课程排成系统闹钟 */
public class ReminderScheduler {

    static void schedule(Context ctx, String json) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        // 先取消之前排的（同一批 requestCode 0..49）
        for (int i = 0; i < 50; i++) {
            Intent it = new Intent(ctx, ReminderReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, i, it,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.cancel(pi);
        }

        try {
            JSONObject o = new JSONObject(json);
            boolean test = o.optBoolean("test", false);
            int min = o.optInt("min", 5);

            if (test) {
                Intent it = new Intent(ctx, ReminderReceiver.class);
                it.putExtra("title", "提醒测试");
                it.putExtra("text", "课前提醒设置成功，会在这个时间叫你");
                PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, it,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                am.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 3000, pi);
                return;
            }

            JSONArray arr = o.optJSONArray("items");
            if (arr == null) return;

            int id = 1;
            for (int i = 0; i < arr.length() && id < 50; i++) {
                JSONObject item = arr.getJSONObject(i);
                String time = item.optString("time", "");
                if (time.length() < 4) continue;
                String[] hm = time.split(":");
                if (hm.length != 2) continue;

                Calendar c = Calendar.getInstance();
                c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(hm[0].trim()));
                c.set(Calendar.MINUTE, Integer.parseInt(hm[1].trim()));
                c.set(Calendar.SECOND, 0);
                long trigger = c.getTimeInMillis() - min * 60L * 1000L;
                if (trigger <= System.currentTimeMillis()) continue;

                Intent it = new Intent(ctx, ReminderReceiver.class);
                it.putExtra("title", min > 0 ? (min + " 分钟后上课") : "马上上课");
                String name = item.optString("name", "");
                String room = item.optString("room", "");
                it.putExtra("text", name + (room.isEmpty() ? "" : " · " + room) + "  " + time);

                PendingIntent pi = PendingIntent.getBroadcast(ctx, id, it,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi);
                id++;
            }
        } catch (Exception ignored) {
        }
    }
}
