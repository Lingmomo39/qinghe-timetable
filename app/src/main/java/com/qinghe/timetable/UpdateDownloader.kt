package com.qinghe.timetable

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import com.qinghe.timetable.platform.GithubMirror
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * 应用内更新：下载 APK → 检查安装权限 → 拉起系统安装（权限不足时先引导授权，返回后自动续装）。
 *
 * 下载会按「镜像源 → 直连」的顺序逐个尝试（镜像配置见 GithubMirror），
 * 进度在总大小未知时按已下载字节数回调（界面显示进度条跑动，不再卡在 0%）。
 */
object UpdateDownloader {

    interface Callback {
        /**
         * @param pct 0-100；当已下载字节数不足 1%（或总大小未知）时会按字节回调 0-99 的估算值
         * @param phase downloading / need-permission / done / cancelled / error
         * @param msg 失败原因、或当前使用的下载渠道名
         */
        fun onProgress(pct: Int, phase: String, msg: String)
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

    fun download(
        ctx: Context,
        url: String,
        fileName: String,
        cb: Callback,
        mirrorSource: String = "gh-proxy",
        mirrorPrefix: String = "",
        expectedSize: Long = 0L
    ) {
        cancel()
        cancelled = false
        callback = cb
        current = Thread {
            val candidates = GithubMirror.candidates(url, mirrorSource, mirrorPrefix)
            val extDir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            val dir: File = extDir ?: ctx.filesDir
            if (!dir.exists()) dir.mkdirs()
            val out = File(dir, fileName)
            var lastError = "下载失败"
            for ((label, candidateUrl) in candidates) {
                if (cancelled) { post(cb, 0, "cancelled"); return@Thread }
                post(cb, 0, "downloading", GithubMirror.labelOf(label))
                try {
                    downloadOne(candidateUrl, out, expectedSize, cb)
                    pendingApk = out
                    if (!canInstall(ctx)) {
                        awaitingPermission = true
                        post(cb, 100, "need-permission")
                        requestInstallPermission(ctx)
                        return@Thread
                    }
                    post(cb, 100, "done")
                    install(ctx, out, cb)
                    return@Thread
                } catch (e: Exception) {
                    if (cancelled) {
                        try { out.delete() } catch (_: Exception) {}
                        post(cb, 0, "cancelled")
                        return@Thread
                    }
                    lastError = e.message ?: "下载失败"
                    try { if (out.exists()) out.delete() } catch (_: Exception) {}
                }
            }
            post(cb, 0, "error", "所有下载源都失败了：$lastError")
        }.also {
            current = it
            it.start()
        }
    }

    /** 下载单个候选地址；失败抛异常，成功返回写入的文件 */
    private fun downloadOne(url: String, out: File, expectedSize: Long, cb: Callback) {
        var c: HttpURLConnection? = null
        try {
            var u = URL(url)
            var redirects = 0
            while (redirects < 5) {
                val conn = u.openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 12000
                conn.readTimeout = 30000
                conn.setRequestProperty("User-Agent", "QingheTimetable/" + AppInfo.VERSION)
                val code = conn.responseCode
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc == null) throw Exception("重定向地址为空")
                    u = URL(u, loc)
                    redirects++
                    continue
                }
                c = conn
                break
            }
            val conn = c ?: throw Exception("连接失败")
            if (conn.responseCode != 200) throw Exception("HTTP " + conn.responseCode)
            val total = if (conn.contentLengthLong > 0) conn.contentLengthLong else expectedSize
            var written = 0L
            var lastPct = -1
            conn.inputStream.use { inp ->
                FileOutputStream(out).use { fo ->
                    val buf = ByteArray(16384)
                    while (true) {
                        if (cancelled) throw Exception("已取消")
                        val n = inp.read(buf)
                        if (n <= 0) break
                        fo.write(buf, 0, n)
                        written += n
                        // 总大小已知按百分比，未知则按期望大小估算；都没有时用字节数循环（界面进度条会跑动）
                        val pct = when {
                            total > 0 -> ((written * 100) / total).toInt().coerceIn(0, 99)
                            else -> ((written / 1024) % 99).toInt()
                        }
                        if (pct != lastPct) {
                            lastPct = pct
                            post(cb, pct, "downloading")
                        }
                    }
                }
            }
            if (written <= 0) throw Exception("下载到的文件为空")
        } finally {
            try { c?.disconnect() } catch (_: Exception) {}
        }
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
