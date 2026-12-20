package com.qinghe.timetable;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** 应用内更新：下载 APK → 检查安装权限 → 拉起系统安装（权限不足时先引导授权，返回后自动续装） */
public class UpdateDownloader {

    private static volatile boolean cancelled = false;
    private static Thread current;
    private static File pendingApk;
    private static WebView pendingWeb;
    private static final Handler UI = new Handler(Looper.getMainLooper());

    private static void js(final WebView web, final String code) {
        if (web == null) return;
        UI.post(new Runnable() {
            public void run() {
                try { web.evaluateJavascript(code, null); } catch (Exception ignored) {}
            }
        });
    }

    public static void cancel() {
        cancelled = true;
        if (current != null) current.interrupt();
    }

    public static boolean canInstall(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return true;
        try { return ctx.getPackageManager().canRequestPackageInstalls(); } catch (Exception e) { return false; }
    }

    /** 请求“安装未知应用”权限；授权后会回到本 Activity，onResume 里续装 */
    public static void requestInstallPermission(Context ctx) {
        try {
            Intent i = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + ctx.getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Exception e) {
            try {
                Intent i = new Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);
            } catch (Exception ignored) {}
        }
    }

    public static void download(final Context ctx, final WebView web, final String url, final String fileName) {
        cancel();
        cancelled = false;
        pendingWeb = web;
        current = new Thread(new Runnable() {
            public void run() {
                HttpURLConnection c = null;
                File out = null;
                try {
                    File dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (dir == null) dir = ctx.getFilesDir();
                    if (!dir.exists()) dir.mkdirs();
                    out = new File(dir, fileName);

                    URL u = new URL(url);
                    for (int hop = 0; hop < 5; hop++) {
                        c = (HttpURLConnection) u.openConnection();
                        c.setInstanceFollowRedirects(false);
                        c.setConnectTimeout(15000);
                        c.setReadTimeout(40000);
                        c.setRequestProperty("User-Agent", "QingheTimetable/4.4");
                        int code = c.getResponseCode();
                        if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                            String loc = c.getHeaderField("Location");
                            c.disconnect();
                            if (loc == null) break;
                            u = new URL(u, loc);
                            continue;
                        }
                        break;
                    }
                    if (c == null) throw new Exception("连接失败");
                    if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());

                    long total = c.getContentLength();
                    InputStream in = c.getInputStream();
                    FileOutputStream fo = new FileOutputStream(out);
                    byte[] buf = new byte[8192];
                    int n, last = -1;
                    long done = 0;
                    while ((n = in.read(buf)) > 0) {
                        if (cancelled) {
                            in.close(); fo.close(); out.delete();
                            js(web, "window.__qhUpdate && window.__qhUpdate(0,'cancelled','')");
                            return;
                        }
                        fo.write(buf, 0, n);
                        done += n;
                        if (total > 0) {
                            int pct = (int) (done * 100 / total);
                            if (pct != last) {
                                last = pct;
                                js(web, "window.__qhUpdate && window.__qhUpdate(" + pct + ",'downloading','')");
                            }
                        }
                    }
                    fo.close(); in.close();

                    // 下载完成，检查安装权限
                    pendingApk = out;
                    if (!canInstall(ctx)) {
                        js(web, "window.__qhUpdate && window.__qhUpdate(100,'need-permission','')");
                        requestInstallPermission(ctx);
                        return;
                    }
                    js(web, "window.__qhUpdate && window.__qhUpdate(100,'done','')");
                    install(ctx, out, web);
                } catch (Exception e) {
                    if (out != null && out.exists()) out.delete();
                    if (!cancelled) {
                        String m = e.getMessage() == null ? "下载出错" : e.getMessage().replace("'", " ");
                        js(web, "window.__qhUpdate && window.__qhUpdate(0,'error','" + m + "')");
                    }
                } finally {
                    current = null;
                }
            }
        });
        current.start();
    }

    /** Activity 回到前台时调用：有下载好的包且已授权就继续安装 */
    public static void resumePending(Context ctx, WebView web) {
        if (pendingApk == null || !pendingApk.exists()) return;
        if (!canInstall(ctx)) {
            js(web, "window.__qhUpdate && window.__qhUpdate(100,'need-permission','')");
            return;
        }
        File apk = pendingApk;
        pendingApk = null;
        js(web, "window.__qhUpdate && window.__qhUpdate(100,'done','')");
        install(ctx, apk, web);
    }

    /** 直接安装已下载的包（用户点“重试安装”时调用） */
    public static void retryInstall(Context ctx) {
        if (pendingApk == null || !pendingApk.exists()) return;
        if (!canInstall(ctx)) { requestInstallPermission(ctx); return; }
        install(ctx, pendingApk, pendingWeb);
    }

    private static void install(Context ctx, File apk, WebView web) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !ctx.getPackageManager().canRequestPackageInstalls()) {
                requestInstallPermission(ctx);
                return;
            }
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", apk);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Exception e) {
            js(web != null ? web : pendingWeb, "window.__qhUpdate && window.__qhUpdate(100,'error','安装器打不开')");
        }
    }
}
