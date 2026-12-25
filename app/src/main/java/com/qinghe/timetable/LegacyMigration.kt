package com.qinghe.timetable

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * 旧版（WebView 版）数据迁移：老版本把全部数据存在 WebView 的
 * localStorage['qh-timetable-v3']，origin 是 https://appassets.androidplatform.net。
 *
 * 升级到纯原生后第一次启动时，用一个临时不可见 WebView 加载同 origin 的
 * migrate.html 读出 JSON，成功后写入原生数据文件；之后不再有 WebView。
 * 不依赖 androidx.webkit：直接拦截请求返回 assets 里的字节，origin 与旧版一致。
 */
object LegacyMigration {

    private const val KEY = "qh-timetable-v3"
    private const val URL = "https://appassets.androidplatform.net/assets/www/migrate.html"

    @SuppressLint("SetJavaScriptEnabled")
    fun read(ctx: Context, onDone: (String?) -> Unit) {
        val appCtx = ctx.applicationContext
        val web = WebView(appCtx)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.visibility = android.view.View.INVISIBLE
        var finished = false

        fun finish(value: String?) {
            if (finished) return
            finished = true
            try { web.loadUrl("about:blank"); web.destroy() } catch (_: Exception) {}
            onDone(value)
        }

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: android.webkit.WebResourceRequest): WebResourceResponse? {
                val u: Uri = request.url
                if (u.host == "appassets.androidplatform.net" && u.path == "/assets/www/migrate.html") {
                    return try {
                        val data = appCtx.assets.open("www/migrate.html").readBytes()
                        WebResourceResponse("text/html", "utf-8", ByteArrayInputStream(data))
                    } catch (e: Exception) {
                        null
                    }
                }
                return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (finished) return
                view.evaluateJavascript("(function(){try{return localStorage.getItem('$KEY')||'';}catch(e){return '';}})()") { raw ->
                    finish(raw?.let { unquote(it) }?.takeIf { it.isNotEmpty() })
                }
            }
        }
        try {
            web.loadUrl(URL)
        } catch (e: Exception) {
            finish(null)
        }
        // 兜底：5 秒内没回调就按 "没有旧数据" 处理，避免一直等
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ finish(null) }, 5000)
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
