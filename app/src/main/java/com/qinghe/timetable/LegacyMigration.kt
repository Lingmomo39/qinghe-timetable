package com.qinghe.timetable

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader

/**
 * 旧版（WebView 版）数据迁移：老版本把全部数据存在 WebView 的
 * localStorage['qh-timetable-v3']，origin 是 https://appassets.androidplatform.net。
 *
 * 升级到纯原生后第一次启动时，用一个临时不可见 WebView 加载同 origin 的
 * assets/www/migrate.html 读出 JSON，成功后写入原生数据文件；之后不再有 WebView。
 * 整个过程异步进行，不阻塞首屏；失败就继续使用示例数据，不影响使用。
 */
object LegacyMigration {

    private const val KEY = "qh-timetable-v3"
    private const val URL = "https://appassets.androidplatform.net/assets/www/migrate.html"

    @SuppressLint("SetJavaScriptEnabled")
    fun read(ctx: Context, onDone: (String?) -> Unit) {
        val appCtx = ctx.applicationContext
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(appCtx))
            .build()

        val web = WebView(appCtx)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.visibility = android.view.View.INVISIBLE
        var finished = false
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: android.webkit.WebResourceRequest): android.webkit.WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)

            override fun onPageFinished(view: WebView, url: String) {
                if (finished) return
                finished = true
                view.evaluateJavascript("(function(){try{return localStorage.getItem('$KEY')||'';}catch(e){return '';}})()") { raw ->
                    val s = raw?.let { unquote(it) }?.takeIf { it.isNotEmpty() }
                    try { view.loadUrl("about:blank"); view.destroy() } catch (_: Exception) {}
                    onDone(s)
                }
            }
        }
        try {
            web.loadUrl(URL)
        } catch (e: Exception) {
            try { web.destroy() } catch (_: Exception) {}
            onDone(null)
        }
        // 兜底：5 秒内没回调就按 "没有旧数据" 处理，避免一直等
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!finished) {
                finished = true
                try { web.destroy() } catch (_: Exception) {}
                onDone(null)
            }
        }, 5000)
    }

    private fun unquote(raw: String): String {
        var s = raw.trim()
        if (s.startsWith("\"") && s.endsWith("\"") && s.length >= 2) {
            s = s.substring(1, s.length - 1)
            s = s.replace("\\\"", "\"").replace("\\\\", "\\")
        }
        return s
    }
}
