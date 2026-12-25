package com.qinghe.timetable;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 崩溃记录：把 Java 层未捕获异常和 WebView 渲染进程退出写进本机 SharedPreferences，
 * 下次打开「我的 → 关于与更新」时可以看到，方便定位闪退。
 */
public class CrashRecorder {

    private static final String PREFS = "qh_crash";
    private static final String KEY = "log";
    private static final int MAX_ENTRIES = 3;
    private static final int MAX_ENTRY_LEN = 2500;

    private static final String SEP = "\n\n———\n\n";

    /** 安装全局未捕获异常处理器；原处理器仍然会被调用，App 行为不变 */
    public static void install(final Context ctx) {
        try {
            final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread t, Throwable e) {
                    try { record(ctx, "Java 异常 · 线程 " + t.getName(), stackOf(e)); } catch (Throwable ignored) {}
                    if (prev != null) prev.uncaughtException(t, e);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void record(Context ctx, String tag, Throwable e) {
        record(ctx, tag, stackOf(e));
    }

    public static void record(Context ctx, String tag, String detail) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String entry = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()).format(new Date())
                    + "\n" + tag + "\n" + (detail == null ? "" : detail);
            if (entry.length() > MAX_ENTRY_LEN) entry = entry.substring(0, MAX_ENTRY_LEN) + "…";

            String old = sp.getString(KEY, "");
            String[] parts = old == null || old.isEmpty() ? new String[0] : old.split(SEP, -1);
            StringBuilder sb = new StringBuilder(entry);
            for (int i = 0; i < parts.length && i < MAX_ENTRIES - 1; i++) {
                if (parts[i].isEmpty()) continue;
                sb.append(SEP).append(parts[i]);
            }
            // 崩溃时进程马上被杀，用 commit 保证写盘
            sp.edit().putString(KEY, sb.toString()).commit();
        } catch (Throwable ignored) {
        }
    }

    public static String read(Context ctx) {
        try {
            String s = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "");
            return s == null ? "" : s;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void clear(Context ctx) {
        try { ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).commit(); } catch (Throwable ignored) {}
    }

    private static String stackOf(Throwable e) {
        if (e == null) return "";
        try {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            return sw.toString();
        } catch (Throwable ignored) {
            return String.valueOf(e);
        }
    }
}
