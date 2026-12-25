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
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import kotlinx.coroutines.delay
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
    val primary: Color = Color(0xFF2D6CF6),
    val onPrimary: Color = Color.White,
    val primaryContainer: Color = Color(0xFFE8F0FF),
    val onPrimaryContainer: Color = Color(0xFF0B1B3A),
    val tertiaryContainer: Color = Color(0xFFF0EBFF),
    val dark: Boolean = false
)

/**
 * 单 Activity 原生壳：
 * 原生 今日 / 全周 / 工具 由 Compose 绘制；导出 / 我的 / 弹层由下层 WebView 绘制（仅在需要时显示），
 * 底部导航由 Compose 覆盖在 WebView 之上，切页只切换显示层，不新建 Activity。
 */
class MainActivity : ComponentActivity() {

    private var web: WebView? = null
    private var webHost: FrameLayout? = null
    private lateinit var assetLoader: WebViewAssetLoader
    private var lastId: Int = R.id.today
    private var webReady = false
    private var wvBg = 0
    private val pendingJs = ArrayDeque<String>()

    // 壳状态（提升到 Activity，便于 WebView 层同步布局）
    private var tab by mutableStateOf(R.id.today)
    private var overlay by mutableStateOf(false)
    private var overlayOverNative by mutableStateOf(false)
    private var splashOn by mutableStateOf(true)
    private var payloadState by mutableStateOf("")
    private var weekState by mutableStateOf("")
    private var themeState by mutableStateOf("")

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashRecorder.install(this)
        styleSystemBars()

        assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        payloadState = getSharedPreferences("native_today", MODE_PRIVATE).getString("payload", "") ?: ""
        weekState = getSharedPreferences("native_week", MODE_PRIVATE).getString("payload", "") ?: ""
        themeState = getSharedPreferences("native_theme", MODE_PRIVATE).getString("payload", "") ?: ""

        if (Build.VERSION.SDK_INT < 29
            && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
        }

        // Compose 单壳：原生页面在底层，WebView 层按需盖在其上，底部导航再盖在最上层。
        // 只用一个 setContent，避免手动挂 ComposeView 时缺少 ViewTree 所有者导致启动闪退。
        setContent { Shell() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!webReady) {
                    if (lastId != R.id.today) pick(R.id.today) else finish()
                    return
                }
                web?.evaluateJavascript(
                    "(function(){try{return !!(window.__qhHandleBack && window.__qhHandleBack())}catch(e){return false}})()"
                ) { r ->
                    if (r != "true") {
                        if (lastId != R.id.today) pick(R.id.today)
                        else if (overlay) {
                            overlay = false
                            overlayOverNative = false
                            runJs("window.__qhCloseOverlayNow && window.__qhCloseOverlayNow()")
                        } else finish()
                    }
                }
            }
        })
    }

    /** 新建一个 WebView（首次启动与渲染进程崩溃后重建共用） */
    @SuppressLint("SetJavaScriptEnabled")
    private fun createWeb(): WebView {
        val wv = WebView(this).apply {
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

                // WebView 默认不弹 alert / confirm / prompt，这里用原生对话框接管（分享码导入、记进度、清空课程会用到）
                override fun onJsAlert(view: WebView, url: String, message: String, result: android.webkit.JsResult): Boolean =
                    showJsDialog(message, null, false, result)

                override fun onJsConfirm(view: WebView, url: String, message: String, result: android.webkit.JsResult): Boolean =
                    showJsDialog(message, null, true, result)

                override fun onJsPrompt(view: WebView, url: String, message: String, defaultValue: String, result: android.webkit.JsPromptResult): Boolean =
                    showJsDialog(message, defaultValue, true, result)
            }
            webViewClient = if (Build.VERSION.SDK_INT >= 26) QhWebViewClient26() else QhWebViewClient()
            visibility = View.INVISIBLE
            loadUrl("https://appassets.androidplatform.net/assets/www/index.html")
        }
        web = wv
        return wv
    }

    private open inner class QhWebViewClient : WebViewClientCompat() {
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
            assetLoader.shouldInterceptRequest(request.url)

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
            "appassets.androidplatform.net" != request.url.host

        override fun onPageFinished(view: WebView, url: String) {
            super.onPageFinished(view, url)
            webReady = true
            view.evaluateJavascript("document.body.classList.add('native-shell');", null)
            while (pendingJs.isNotEmpty()) view.evaluateJavascript(pendingJs.removeFirst(), null)
            // 渲染进程崩溃后重建的 WebView 需要回到当前页签
            applyCurrentView()
        }
    }

    /** Android 8+ 才有渲染进程回调；返回 true 表示由 App 自己处理，系统不再杀掉宿主进程 */
    @RequiresApi(26)
    private inner class QhWebViewClient26 : QhWebViewClient() {
        override fun onRenderProcessGone(view: WebView, detail: android.webkit.RenderProcessGoneDetail): Boolean {
            val where = "页签=" + when (lastId) {
                R.id.today -> "今日"; R.id.week -> "全周"; R.id.export -> "导出"; R.id.tools -> "工具"; else -> "我的"
            } + " 弹层=" + overlay
            CrashRecorder.record(
                this@MainActivity,
                "WebView 渲染进程退出",
                "didCrash=" + detail.didCrash() + " rendererPriorityAtExit=" + detail.rendererPriorityAtExit() + " " + where
            )
            rebuildWeb()
            Toast.makeText(this@MainActivity, "网页渲染进程异常退出，已自动恢复", Toast.LENGTH_LONG).show()
            return true
        }
    }

    /** 渲染进程崩溃后：丢掉旧 WebView，在原容器里换一个重新加载 */
    private fun rebuildWeb() {
        val host = webHost ?: return
        val old = web
        webReady = false
        pendingJs.clear()
        web = null
        try { host.removeAllViews() } catch (_: Exception) {}
        try { old?.destroy() } catch (_: Exception) {}
        try {
            host.addView(createWeb())
            syncWeb()
        } catch (e: Exception) {
            CrashRecorder.record(this, "重建 WebView 失败", e)
        }
    }

    /** 处理 JS 的 alert / confirm / prompt，返回 true 表示已接管 */
    private fun showJsDialog(message: String, input: String?, isConfirm: Boolean, result: android.webkit.JsResult): Boolean {
        val isPrompt = result is android.webkit.JsPromptResult
        val builder = android.app.AlertDialog.Builder(this)
            .setTitle("提示")
            .setMessage(message)
        var edit: android.widget.EditText? = null
        if (isPrompt) {
            edit = android.widget.EditText(this).apply {
                setText(input ?: "")
                setSingleLine(true)
            }
            builder.setView(edit)
        }
        val okText = if (isConfirm || isPrompt) "确定" else "知道了"
        builder.setPositiveButton(okText) { _, _ ->
            if (result is android.webkit.JsPromptResult) result.confirm(edit?.text?.toString() ?: "")
            else result.confirm()
        }
        builder.setOnCancelListener {
            if (result is android.webkit.JsPromptResult) result.cancel() else result.cancel()
        }
        if (isConfirm || isPrompt) {
            builder.setNegativeButton("取消") { _, _ ->
                if (result is android.webkit.JsPromptResult) result.cancel() else result.cancel()
            }
        }
        try { builder.show() } catch (_: Exception) { result.cancel() }
        return true
    }

    /** 底部导航 / 桥切换页面 */
    private fun pick(id: Int) {
        val wasOverlay = overlay
        if (id == lastId && !wasOverlay) return
        lastId = id
        tab = id
        overlay = false
        overlayOverNative = false
        if (wasOverlay && id != R.id.export && id != R.id.me) {
            runJs("window.__qhCloseOverlayNow && window.__qhCloseOverlayNow()")
        }
        applyCurrentView()
    }

    /** 让网页层跟到当前页签：只有「导出 / 我的」由网页渲染；原生页只同步当前视图名，不重绘网页 DOM */
    private fun applyCurrentView() {
        val id = lastId
        if (id == R.id.export || id == R.id.me) {
            val v = if (id == R.id.export) "export" else "me"
            runJs("window.__qhSetView && window.__qhSetView('$v')")
        } else {
            val v = when (id) { R.id.today -> "today"; R.id.week -> "week"; else -> "tools" }
            runJs("window.__qhSetNativeView && window.__qhSetNativeView('$v')")
        }
    }

    /** 执行 JS：页面未就绪时先排队，加载完成后按顺序执行 */
    private fun runJs(code: String) {
        runOnUiThread {
            val w = web ?: return@runOnUiThread
            if (!webReady) {
                if (pendingJs.size < 40) pendingJs.add(code)
            } else {
                w.evaluateJavascript(code, null)
            }
        }
    }

    /** 同步 WebView 层的可见性和背景（主线程调用） */
    private fun syncWeb() {
        val wv = web ?: return
        val show = !splashOn && (tab == R.id.export || tab == R.id.me || overlay)
        if (show) {
            val wantBg = if (overlay && overlayOverNative) 0 else AColor.parseColor("#F8F9FD")
            if (wvBg != wantBg) {
                wvBg = wantBg
                wv.setBackgroundColor(wantBg)
            }
            if (wv.visibility != View.VISIBLE) {
                wv.visibility = View.VISIBLE
                wv.requestLayout()
                wv.invalidate()
            }
        } else if (wv.visibility != View.INVISIBLE) {
            wv.visibility = View.INVISIBLE
        }
    }

    @Composable
    private fun Shell() {
        val pal = remember(themeState) { parsePal(themeState, Pal()) }
        val payload = payloadState
        val weekPayload = weekState
        LaunchedEffect(Unit) {
            delay(1050)
            splashOn = false
        }
        SideEffect { syncWeb() }

        Box(Modifier.fillMaxSize().background(pal.bg)) {
            // 原生页面层（导出 / 我的 时由 WebView 覆盖）
            if (tab == R.id.today || tab == R.id.week || tab == R.id.tools) {
                val idx = when (tab) { R.id.today -> 0; R.id.week -> 1; else -> 2 }
                val lastIdx = when (lastTabHolder) { R.id.today -> 0; R.id.week -> 1; else -> 2 }
                val dir = if (idx >= lastIdx) 1 else -1
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInHorizontally(tween(240)) { dir * it / 14 }) togetherWith
                            (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -dir * it / 14 })
                    },
                    modifier = Modifier.fillMaxSize()
                ) { t ->
                    Box(Modifier.fillMaxSize().background(pal.bg)) {
                        when (t) {
                            R.id.today -> TodayScreen(payload, pal) { action ->
                                runJs(
                                    "window.__qhNativeTodayAction && window.__qhNativeTodayAction(" +
                                        JSONObject.quote(action) + ")"
                                )
                            }
                            R.id.week -> WeekScreen(weekPayload, pal) { action ->
                                runJs(
                                    "window.__qhNativeWeekAction && window.__qhNativeWeekAction(" +
                                        JSONObject.quote(action) + ")"
                                )
                            }
                            R.id.tools -> ToolsScreen(pal) { key ->
                                runJs("window.__qhOpenTool && window.__qhOpenTool(" + JSONObject.quote(key) + ")")
                            }
                        }
                    }
                }
            }

            // WebView 层：导出 / 我的 / 弹层时有效（显示与位置由 syncWeb 控制）
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).also { host ->
                        webHost = host
                        host.addView(web ?: createWeb())
                    }
                },
                update = { },
                modifier = Modifier.fillMaxSize().zIndex(1f)
            )

            // 底部导航（弹层打开或启动时隐藏）
            if (!overlay && !splashOn) {
                Box(Modifier.fillMaxSize().zIndex(2f), contentAlignment = Alignment.BottomCenter) {
                    BottomBar(tab, pal) { pick(it) }
                }
            }

            // 启动动画
            AnimatedVisibility(
                visible = splashOn,
                enter = fadeIn(tween(180)) + scaleIn(tween(460), initialScale = 0.88f),
                exit = fadeOut(tween(320)),
                modifier = Modifier.fillMaxSize().zIndex(5f)
            ) {
                Box(Modifier.fillMaxSize().background(pal.primary), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(88.dp).background(Color.White, RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(painterResource(R.drawable.ic_splash), contentDescription = null,
                                modifier = Modifier.size(72.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("青禾课程表", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 2.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("MONET · MATERIAL 3", fontSize = 12.sp, color = Color.White.copy(alpha = .82f), letterSpacing = 2.sp)
                    }
                }
            }
        }
        LaunchedEffect(tab) { lastTabHolder = tab }
    }

    private var lastTabHolder: Int = R.id.today

    private fun parsePal(json: String, old: Pal): Pal {
        return try {
            val o = JSONObject(json)
            fun c(key: String, def: Color): Color {
                val h = o.optString(key, "")
                if (h.length != 7 || !h.startsWith("#")) return def
                return try { Color(0xFF000000L.or(h.substring(1).toLong(16)).toInt()) } catch (e: Exception) { def }
            }
            val dark = o.optBoolean("dark", false)
            Pal(
                bg = c("surface", old.bg), card = c("surfaceContainerLow", old.card),
                done = c("surfaceContainer", old.done), text = c("onSurface", old.text),
                muted = c("onSurfaceVariant", old.muted), primary = c("primary", old.primary),
                onPrimary = c("onPrimary", old.onPrimary),
                primaryContainer = c("primaryContainer", old.primaryContainer),
                onPrimaryContainer = c("onPrimaryContainer", old.onPrimaryContainer),
                tertiaryContainer = c("tertiaryContainer", old.tertiaryContainer),
                dark = dark
            )
        } catch (e: Exception) { old }
    }


    @Composable
    private fun BottomBar(selected: Int, pal: Pal, modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
        val items: List<Triple<Int, String, String>> = listOf(
            Triple(R.id.today, "今日", "▦"),
            Triple(R.id.week, "全周", "▤"),
            Triple(R.id.export, "导出", "↓"),
            Triple(R.id.tools, "工具", "≡"),
            Triple(R.id.me, "我的", "○")
        )
        Box(modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 10.dp).height(60.dp)) {
            Surface(
                color = pal.card, shadowElevation = 6.dp, shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Row(Modifier.fillMaxSize().padding(4.dp)) {
                    items.forEach { (id, label, icon) ->
                        val on = selected == id
                        val tint = if (on) pal.primary else pal.muted
                        Column(
                            Modifier.weight(1f).fillMaxHeight().clickable { onPick(id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(icon, fontSize = 17.sp, color = tint)
                            Spacer(Modifier.height(2.dp))
                            Text(label, fontSize = 11.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                color = tint)
                        }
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
        fun showToast(msg: String) {
            runOnUiThread { Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show() }
        }

        @JavascriptInterface
        fun httpGet(url: String): String {
            return try {
                val c = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                c.connectTimeout = 6000; c.readTimeout = 8000
                c.setRequestProperty("User-Agent", "QingheTimetable/5.4")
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
                runOnUiThread { payloadState = json }
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun updateWeek(json: String) {
            try {
                getSharedPreferences("native_week", MODE_PRIVATE).edit().putString("payload", json).apply()
                runOnUiThread { weekState = json }
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun updateTheme(json: String) {
            try {
                getSharedPreferences("native_theme", MODE_PRIVATE).edit().putString("payload", json).apply()
                runOnUiThread { themeState = json }
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun openNativeToday() { runOnUiThread { pick(R.id.today) } }

        @JavascriptInterface
        fun openNativeTools() { runOnUiThread { pick(R.id.tools) } }

        /** 网页里打开弹层时，通知壳收起底部导航并让 WebView 铺满屏幕 */
        @JavascriptInterface
        fun showToolOverlay(overNative: Boolean) {
            runOnUiThread {
                overlayOverNative = overNative
                overlay = true
            }
        }

        @JavascriptInterface
        fun hideToolOverlay() {
            runOnUiThread {
                overlay = false
                overlayOverNative = false
            }
        }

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

        @JavascriptInterface
        fun crashLog(): String = CrashRecorder.read(this@MainActivity)

        @JavascriptInterface
        fun clearCrashLog() { CrashRecorder.clear(this@MainActivity) }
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
        try { web?.loadUrl("about:blank") } catch (_: Exception) {}
        try { web?.destroy() } catch (_: Exception) {}
        web = null
        webHost = null
        super.onDestroy()
    }
}
