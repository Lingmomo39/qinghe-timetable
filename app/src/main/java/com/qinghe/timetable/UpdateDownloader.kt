package com.qinghe.timetable

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * 应用内更新：下载 APK → 检查安装权限 → 拉起系统安装（权限不足时先引导授权，返回后自动续装）。
 * 纯原生实现，通过回调把进度交给界面，不再依赖 WebView。
 */
object UpdateDownloader {

    interface Callback {
        fun onProgress(pct: Int, phase: String, msg: String)   // phase: downloading / need-permission / done / cancelled / error
    }

    private val UI = Handler(Looper.getMainLooper())
    @Volatile private var cancelled = false
    private var current: Thread? = null
    @Volatile private var pendingApk: File? = null
    @Volatile private var awaitingPermission = false
    private var callback: Callback? = null

    private fun post(cb: Callback?, pct: Int, phase: String, msg: String = "") {
        cb ?: return
        UI.post { try { cb.onProgress(pct, phase, msg) } catch (_: Exception) {} }
    }

    fun cancel() {
        cancelled = true
        current?.interrupt()
    }

    fun canInstall(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < 26) return true
        return try { ctx.packageManager.canRequestPackageInstalls() } catch (e: Exception) { false }
    }

    fun requestInstallPermission(ctx: Context) {
        try {
            val i = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + ctx.packageName))
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        } catch (e: Exception) {
            try {
                val i = Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(i)
            } catch (_: Exception) {}
        }
    }

    fun download(ctx: Context, url: String, fileName: String, cb: Callback) {
        cancel()
        cancelled = false
        callback = cb
        current = Thread {
            var c: HttpURLConnection? = null
            var out: File? = null
            try {
                val extDir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                val dir: File = extDir ?: ctx.filesDir
                if (!dir.exists()) dir.mkdirs()
                out = File(dir, fileName)
                var u = URL(url)
                for (hop in 0 until 5) {
                    c = u.openConnection() as HttpURLConnection
                    c.instanceFollowRedirects = false
                    c.connectTimeout = 15000
                    c.readTimeout = 40000
                    c.setRequestProperty("User-Agent", "QingheTimetable/" + AppInfo.VERSION)
                    val code = c.responseCode
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        val loc = c.getHeaderField("Location")
                        c.disconnect()
                        if (loc == null) break
                        u = URL(u, loc)
                        continue
                    }
                    break
                }
                if (c == null) throw Exception("连接失败")
                if (c.responseCode != 200) throw Exception("HTTP " + c.responseCode)
                val total = c.contentLength.toLong()
                val inp = c.inputStream
                FileOutputStream(out).use { fo ->
                    val buf = ByteArray(8192)
                    var done = 0L
                    var last = -1
                    while (true) {
                        val n = inp.read(buf)
                        if (n <= 0) break
                        if (cancelled) {
                            inp.close()
                            out.delete()
                            post(cb, 0, "cancelled")
                            return@Thread
                        }
                        fo.write(buf, 0, n)
                        done += n
                        if (total > 0) {
                            val pct = (done * 100 / total).toInt()
                            if (pct != last) { last = pct; post(cb, pct, "downloading") }
                        }
                    }
                }
                inp.close()
                pendingApk = out
                if (!canInstall(ctx)) {
                    awaitingPermission = true
                    post(cb, 100, "need-permission")
                    requestInstallPermission(ctx)
                    return@Thread
                }
                post(cb, 100, "done")
                install(ctx, out, cb)
            } catch (e: Exception) {
                try { out?.delete() } catch (_: Exception) {}
                if (!cancelled) post(cb, 0, "error", e.message ?: "下载出错")
            } finally {
                current = null
            }
        }.also { it.start() }
    }

    /** Activity 回到前台时调用：有下载好的包且已授权就继续安装 */
    fun resumePending(ctx: Context, cb: Callback? = callback) {
        if (!awaitingPermission) return
        val apk = pendingApk ?: return
        if (!apk.exists()) return
        if (!canInstall(ctx)) {
            post(cb, 100, "need-permission")
            return
        }
        awaitingPermission = false
        pendingApk = null
        post(cb, 100, "done")
        install(ctx, apk, cb)
    }

    fun retryInstall(ctx: Context, cb: Callback? = callback) {
        val apk = pendingApk ?: return
        if (!apk.exists()) return
        if (!canInstall(ctx)) { requestInstallPermission(ctx); return }
        awaitingPermission = false
        pendingApk = null
        install(ctx, apk, cb)
    }

    private fun install(ctx: Context, apk: File, cb: Callback?) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !ctx.packageManager.canRequestPackageInstalls()) {
                requestInstallPermission(ctx)
                return
            }
            val uri: Uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", apk)
            val i = Intent(Intent.ACTION_VIEW)
            i.setDataAndType(uri, "application/vnd.android.package-archive")
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        } catch (e: Exception) {
            post(cb, 100, "error", "安装器打不开")
        }
    }
}
