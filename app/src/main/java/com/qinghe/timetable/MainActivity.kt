package com.qinghe.timetable

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

data class Pal(
    val bg: Color = Color(0xFFF8F9FD),
    val card: Color = Color(0xFFFDFDFF),
    val done: Color = Color(0xFFF1F3F9),
    val text: Color = Color(0xFF17203A),
    val muted: Color = Color(0xFF566079),
    val primary: Color = Color(0xFF2D6CF6)
)

/** 单 Activity 原生壳：原生今日、原生工具、WebView（全周/导出/我的）共用底部导航，页面间平滑切换。 */
class MainActivity : ComponentActivity() {

    private var web: WebView? = null
    private var lastId: Int = R.id.today

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        styleSystemBars()

        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web = WebView(this).apply {
            setBackgroundColor(AColor.parseColor("#F8F9FD"))
            overScrollMode = View.OVER_SCROLL_NEVER
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                setSupportZoom(false)
                textZoom = 100
                builtInZoomControls = false
                useWideViewPort = false
                loadWithOverviewMode = false
                mediaPlaybackRequiresUserGesture = true
            }
            addJavascriptInterface(Bridge(), "AndroidBridge")
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(msg: android.webkit.ConsoleMessage): Boolean {
                    try { Log.i("QingheWeb", msg.message() + " @" + msg.lineNumber() + " " + msg.sourceId()) } catch (_: Exception) {}
                    return true
                }
            }
            webViewClient = object : WebViewClientCompat() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                    loader.shouldInterceptRequest(request.url)
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                    "appassets.androidplatform.net" != request.url.host

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    // 原生壳自带底部导航，隐藏网页里的底部导航
                    view.evaluateJavascript("document.body.classList.add('native-shell');", null)
                }
            }
            loadUrl("https://appassets.androidplatform.net/assets/www/index.html")
        }

        if (Build.VERSION.SDK_INT < 29
            && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
        }

        setContent { Shell() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web?.evaluateJavascript("(function(){try{return !!(window.__qhHandleBack && window.__qhHandleBack())}catch(e){return false}})()") { r ->
                    if (r != "true") {
                        if (lastId != R.id.today) bridgePick?.invoke(R.id.today) else finish()
                    }
                }
            }
        })
    }

    @Composable
    private fun Shell() {
        val pal = remember { Pal() }
        var tab by remember { mutableStateOf(R.id.today) }
        var payload by remember { mutableStateOf(getSharedPreferences("native_today", MODE_PRIVATE).getString("payload", "") ?: "") }
        var weekPayload by remember { mutableStateOf(getSharedPreferences("native_week", MODE_PRIVATE).getString("payload", "") ?: "") }
        var overlay by remember { mutableStateOf(false) }
        closeOverlay = { overlay = false }

        fun pick(id: Int) {
            lastId = id
            tab = id
            overlay = false
            if (id == R.id.export || id == R.id.me) {
                val view = if (id == R.id.export) "export" else "me"
                web?.evaluateJavascript("window.__qhSetView && window.__qhSetView('$view')", null)
            }
        }
        // JS 调用原生壳切换页面
        bridgePick = { id -> pick(id) }

        Scaffold(
            containerColor = pal.bg,
            bottomBar = { BottomBar(tab, pal) { pick(it) } }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner)) {
                // 原生今日
                AnimatedVisibility(
                    visible = tab == R.id.today,
                    enter = fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 14 },
                    exit = fadeOut(tween(120)) + slideOutHorizontally(tween(180)) { -it / 14 },
                    modifier = Modifier.fillMaxSize()
                ) {
                    TodayScreen(payload, pal) { action ->
                        overlay = true
                        web?.evaluateJavascript(
                            "window.__qhNativeTodayAction && window.__qhNativeTodayAction(" + JSONObject.quote(action) + ")",
                            null
                        )
                    }
                }
                // 原生全周
                AnimatedVisibility(
                    visible = tab == R.id.week,
                    enter = fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 14 },
                    exit = fadeOut(tween(120)) + slideOutHorizontally(tween(180)) { -it / 14 },
                    modifier = Modifier.fillMaxSize()
                ) {
                    WeekScreen(weekPayload, pal) { action ->
                        overlay = true
                        web?.evaluateJavascript(
                            "window.__qhNativeWeekAction && window.__qhNativeWeekAction(" + JSONObject.quote(action) + ")",
                            null
                        )
                    }
                }
                // 原生工具
                AnimatedVisibility(
                    visible = tab == R.id.tools,
                    enter = fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 14 },
                    exit = fadeOut(tween(120)) + slideOutHorizontally(tween(180)) { -it / 14 },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ToolsScreen(pal) { key ->
                        // 浮层方式在 WebView 中打开工具弹层
                        overlay = true
                        web?.evaluateJavascript("window.__qhOpenTool && window.__qhOpenTool(" + JSONObject.quote(key) + ")", null)
                    }
                }
                // WebView（全周 / 导出 / 我的，以及工具/详情浮层）：始终挂在视图树里，仅切换可见性
                val webVisible = tab == R.id.export || tab == R.id.me || overlay
                AndroidView(
                    factory = { ctx -> web ?: WebView(ctx) },
                    update = { it.visibility = if (webVisible) View.VISIBLE else View.INVISIBLE },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 桥回调：推送新的今日/全周数据
        pushToday = { json -> payload = json }
        pushWeek = { json -> weekPayload = json }
    }

    private var bridgePick: ((Int) -> Unit)? = null
    private var pushToday: ((String) -> Unit)? = null
    private var pushWeek: ((String) -> Unit)? = null
    private var closeOverlay: (() -> Unit)? = null

    @Composable
    private fun BottomBar(selected: Int, pal: Pal, onPick: (Int) -> Unit) {
        val items = listOf(
            Triple(R.id.today, "今日", "▦"),
            Triple(R.id.week, "全周", "▤"),
            Triple(R.id.export, "导出", "↓"),
            Triple(R.id.tools, "工具", "≡"),
            Triple(R.id.me, "我的", "○")
        )
        Surface(color = pal.card, shadowElevation = 8.dp, shape = RoundedCornerShape(26.dp),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp, top = 2.dp)) {
            Row(Modifier.fillMaxWidth().padding(4.dp)) {
                items.forEach { (id, label, icon) ->
                    val on = selected == id
                    Column(
                        Modifier.weight(1f).clickable { onPick(id) }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(icon, fontSize = 18.sp, color = if (on) pal.primary else pal.muted)
                        Text(label, fontSize = 11.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (on) pal.primary else pal.muted)
                    }
                }
            }
        }
    }

    inner class Bridge {
        @JavascriptInterface
        fun saveFile(name: String, mime: String, base64: String): String {
            return try {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                if (Build.VERSION.SDK_INT >= 29) {
                    val v = ContentValues()
                    v.put(MediaStore.Downloads.DISPLAY_NAME, name)
                    v.put(MediaStore.Downloads.MIME_TYPE, mime)
                    v.put(MediaStore.Downloads.IS_PENDING, 1)
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return "无法创建文件"
                    val os: OutputStream? = contentResolver.openOutputStream(uri)
                    if (os == null) return "无法写入"
                    os.write(bytes); os.close()
                    v.clear(); v.put(MediaStore.Downloads.IS_PENDING, 0)
                    contentResolver.update(uri, v, null, null)
                    return "ok"
                }
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists() && !dir.mkdirs()) return "无法创建下载目录"
                FileOutputStream(File(dir, name)).use { it.write(bytes) }
                "ok"
            } catch (e: Exception) { e.message ?: "保存失败" }
        }

        @JavascriptInterface
        fun platform(): String = "android"

        @JavascriptInterface
        fun httpGet(url: String): String {
            return try {
                val c = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                c.connectTimeout = 6000; c.readTimeout = 8000
                c.setRequestProperty("User-Agent", "QingheTimetable/4.7")
                c.setRequestProperty("Accept", "application/json,text/plain,*/*")
                if (c.responseCode != 200) return ""
                val bo = java.io.ByteArrayOutputStream()
                val buf = ByteArray(4096); var n: Int
                c.inputStream.use { inp -> while (inp.read(buf).also { n = it } > 0) bo.write(buf, 0, n) }
                String(bo.toByteArray(), Charsets.UTF_8)
            } catch (e: Exception) { "" }
        }

        @JavascriptInterface
        fun downloadUpdate(url: String, name: String) { UpdateDownloader.download(this@MainActivity, web, url, name) }
        @JavascriptInterface
        fun cancelUpdate() { UpdateDownloader.cancel() }
        @JavascriptInterface
        fun requestInstallPermission() { UpdateDownloader.requestInstallPermission(this@MainActivity) }
        @JavascriptInterface
        fun retryInstall() { UpdateDownloader.retryInstall(this@MainActivity) }
        @JavascriptInterface
        fun canInstall(): Boolean = UpdateDownloader.canInstall(this@MainActivity)

        @JavascriptInterface
        fun openUrl(url: String) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun updateToday(json: String) {
            try {
                getSharedPreferences("native_today", MODE_PRIVATE).edit().putString("payload", json).apply()
                pushToday?.invoke(json)
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun updateWeek(json: String) {
            try {
                getSharedPreferences("native_week", MODE_PRIVATE).edit().putString("payload", json).apply()
                pushWeek?.invoke(json)
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun openNativeToday() { runOnUiThread { bridgePick?.invoke(R.id.today) } }

        @JavascriptInterface
        fun openNativeTools() { runOnUiThread { bridgePick?.invoke(R.id.tools) } }

        @JavascriptInterface
        fun hideToolOverlay() { runOnUiThread { closeOverlay?.invoke() } }

        @JavascriptInterface
        fun requestNotifications() {
            try {
                if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1002)
                }
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun scheduleReminders(json: String) {
            try { ReminderScheduler.schedule(this@MainActivity, json) } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun updateWidget(payload: String) {
            try {
                getSharedPreferences(TimetableWidget.PREFS, MODE_PRIVATE).edit().putString("payload", payload).apply()
                TimetableWidget.updateAll(this@MainActivity)
            } catch (_: Exception) {}
        }
    }

    private fun styleSystemBars() {
        val w: Window = window
        w.statusBarColor = AColor.parseColor("#F8F9FD")
        w.navigationBarColor = AColor.parseColor("#F8F9FD")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val decor = w.decorView
            decor.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
        w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
    }

    override fun onResume() {
        super.onResume()
        web?.onResume()
        web?.let { UpdateDownloader.resumePending(this, it) }
        notifyInstallPermission()
    }

    override fun onPause() {
        super.onPause()
        web?.onPause()
    }

    private var lastPermCheck = 0L
    private fun notifyInstallPermission() {
        try {
            val w = web ?: return
            val now = System.currentTimeMillis()
            if (now - lastPermCheck < 800) return
            lastPermCheck = now
            val can = UpdateDownloader.canInstall(this)
            w.evaluateJavascript("window.__qhInstallPermission && window.__qhInstallPermission(${if (can) "true" else "false"})", null)
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        web?.loadUrl("about:blank")
        web?.destroy()
        web = null
        super.onDestroy()
    }
}
