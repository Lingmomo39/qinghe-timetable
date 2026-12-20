package com.qinghe.timetable;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * 青禾课程表：WebView 加载 assets/www 里的本地页面。
 * 通过 WebViewAssetLoader 以 https://appassets.androidplatform.net 提供资源，
 * 这样 localStorage 等按安全上下文处理，数据能稳定存在手机上。
 * 另外提供一个桥，让网页把导出的 PNG / PDF / Word 存到手机「下载」目录。
 */
public class MainActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        styleSystemBars();

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#F8F9FD"));
        // 不强制整页常驻硬件层：部分机型上会导致长列表发白/掉帧
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);
        s.setBuiltInZoomControls(false);
        s.setUseWideViewPort(false);
        s.setLoadWithOverviewMode(false);
        s.setMediaPlaybackRequiresUserGesture(true);

        web.addJavascriptInterface(new Bridge(), "AndroidBridge");

        // 把页面里的 console 错误写到 logcat，方便排查机型问题
        web.setWebChromeClient(new android.webkit.WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage msg) {
                try {
                    android.util.Log.i("QingheWeb", msg.message() + " @" + msg.lineNumber() + " " + msg.sourceId());
                } catch (Exception ignored) {}
                return true;
            }
        });

        web.setWebViewClient(new WebViewClientCompat() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !"appassets.androidplatform.net".equals(request.getUrl().getHost());
            }
        });

        setContentView(web);
        web.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");

        if (Build.VERSION.SDK_INT < 29
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1001);
        }
    }

    /** 网页 → 系统：保存导出文件 */
    public class Bridge {
        @JavascriptInterface
        public String saveFile(String name, String mime, String base64) {
            try {
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                    v.put(MediaStore.Downloads.MIME_TYPE, mime);
                    v.put(MediaStore.Downloads.IS_PENDING, 1);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) return "无法创建文件";
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    if (os == null) return "无法写入";
                    os.write(bytes);
                    os.close();
                    v.clear();
                    v.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, v, null, null);
                    return "ok";
                }
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists() && !dir.mkdirs()) return "无法创建下载目录";
                File f = new File(dir, name);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(bytes);
                fos.close();
                return "ok";
            } catch (Exception e) {
                return String.valueOf(e.getMessage());
            }
        }

        @JavascriptInterface
        public String platform() {
            return "android";
        }

        /** 网页 → 系统：GET 一个网址（绕过 WebView 跨域限制） */
        @JavascriptInterface
        public String httpGet(String url) {
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                c.setConnectTimeout(6000);
                c.setReadTimeout(8000);
                c.setRequestProperty("User-Agent", "QingheTimetable/4.4");
                c.setRequestProperty("Accept", "application/json,text/plain,*/*");
                if (c.getResponseCode() != 200) return "";
                java.io.InputStream in = c.getInputStream();
                java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                in.close();
                return new String(bo.toByteArray(), "UTF-8");
            } catch (Exception e) {
                return "";
            }
        }

        /** 网页 → 系统：应用内下载更新并提示安装 */
        @JavascriptInterface
        public void downloadUpdate(String url, String name) {
            UpdateDownloader.download(MainActivity.this, web, url, name);
        }

        @JavascriptInterface
        public void cancelUpdate() {
            UpdateDownloader.cancel();
        }

        /** 请求「安装未知应用」权限 */
        @JavascriptInterface
        public void requestInstallPermission() {
            UpdateDownloader.requestInstallPermission(MainActivity.this);
        }

        /** 重试安装已下载的包 */
        @JavascriptInterface
        public void retryInstall() {
            UpdateDownloader.retryInstall(MainActivity.this);
        }

        /** 当前是否能安装 APK */
        @JavascriptInterface
        public boolean canInstall() {
            return UpdateDownloader.canInstall(MainActivity.this);
        }

        /** 网页 → 系统：用浏览器打开链接 */
        @JavascriptInterface
        public void openUrl(String url) {
            try {
                Intent it = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(it);
            } catch (Exception ignored) {
            }
        }

        /** 网页 → 原生壳：推送今日课表数据，并打开原生界面 */
        @JavascriptInterface
        public void updateToday(String json) {
            try {
                getSharedPreferences("native_today", MODE_PRIVATE).edit().putString("payload", json).apply();
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public void openNativeToday() {
            try {
                startActivityForResult(new Intent(MainActivity.this, NativeToday.class), 2002);
            } catch (Exception ignored) {
            }
        }

        /** 打开原生工具箱列表；选中的工具返回后由网页执行 */
        @JavascriptInterface
        public void openNativeTools() {
            try {
                startActivityForResult(new Intent(MainActivity.this, NativeTools.class), 2001);
            } catch (Exception ignored) {
            }
        }

        /** 网页 → 系统：用户开启提醒时再请求通知权限 */
        @JavascriptInterface
        public void requestNotifications() {
            try {
                if (Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1002);
                }
            } catch (Exception ignored) {}
        }

        /** 网页 → 系统：排上课提醒 */
        @JavascriptInterface
        public void scheduleReminders(String json) {
            try {
                ReminderScheduler.schedule(MainActivity.this, json);
            } catch (Exception ignored) {
            }
        }

        /** 网页 → 桌面小部件：把今天的课程推给 widget */
        @JavascriptInterface
        public void updateWidget(String payload) {
            try {
                getSharedPreferences(TimetableWidget.PREFS, MODE_PRIVATE)
                        .edit().putString("payload", payload).apply();
                TimetableWidget.updateAll(MainActivity.this);
            } catch (Exception ignored) {
            }
        }
    }

    private void styleSystemBars() {
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#F8F9FD"));
        w.setNavigationBarColor(Color.parseColor("#F8F9FD"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = w.getDecorView();
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2001 && resultCode == RESULT_OK && data != null && web != null) {
            String key = data.getStringExtra("tool");
            if (key != null && key.length() > 0) {
                try {
                    web.evaluateJavascript("window.__qhOpenTool && window.__qhOpenTool(" + org.json.JSONObject.quote(key) + ")", null);
                } catch (Exception ignored) {}
            }
        }
        if (requestCode == 2002 && resultCode == RESULT_OK && data != null && web != null) {
            String action = data.getStringExtra("action");
            if (action != null && action.length() > 0) {
                try {
                    web.evaluateJavascript("window.__qhNativeTodayAction && window.__qhNativeTodayAction(" + org.json.JSONObject.quote(action) + ")", null);
                } catch (Exception ignored) {}
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) {
            web.onResume();
            UpdateDownloader.resumePending(this, web);
            notifyInstallPermission();
        }
    }

    private long lastPermCheck = 0;
    private void notifyInstallPermission() {
        try {
            if (web == null) return;
            long now = System.currentTimeMillis();
            if (now - lastPermCheck < 800) return;
            lastPermCheck = now;
            boolean can = UpdateDownloader.canInstall(this);
            web.evaluateJavascript("window.__qhInstallPermission && window.__qhInstallPermission(" + (can ? "true" : "false") + ")", null);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.loadUrl("about:blank");
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
