package com.qinghe.timetable;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import org.json.JSONObject;

/** 桌面小部件：显示今天 / 下一节课 */
public class TimetableWidget extends AppWidgetProvider {

    public static final String PREFS = "qh_widget";

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, build(context));
        }
    }

    public static void updateAll(Context context) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            ComponentName name = new ComponentName(context, TimetableWidget.class);
            int[] ids = mgr.getAppWidgetIds(name);
            for (int id : ids) {
                mgr.updateAppWidget(id, build(context));
            }
        } catch (Exception ignored) {
        }
    }

    private static RemoteViews build(Context context) {
        RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget_today);
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString("payload", "");
        String title = "今日课表";
        String body = "打开青禾课程表查看";
        try {
            if (raw != null && raw.length() > 0) {
                JSONObject o = new JSONObject(raw);
                title = o.optString("title", title);
                body = o.optString("body", body);
            }
        } catch (Exception ignored) {
        }
        rv.setTextViewText(R.id.widget_title, title);
        rv.setTextViewText(R.id.widget_body, body);

        Intent it = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, it,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.widget_body, pi);
        rv.setOnClickPendingIntent(R.id.widget_title, pi);
        return rv;
    }
}
