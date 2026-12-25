package com.qinghe.timetable.platform

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** 检查 GitHub Release 是否有新版本（纯原生 HTTP） */
object UpdateChecker {

    data class Release(
        val tag: String,
        val name: String,
        val body: String,
        val apkUrl: String,
        val apkName: String,
        val version: String
    )

    /** 从 Release 的 tag/name 里解析版本号，例如 v6.0.1.49 → 6.0.1，v6.0.1 → 6.0.1 */
    fun parseVersion(raw: String): String {
        val m = Regex("v?(\\d+(?:\\.\\d+){1,3})").find(raw) ?: return ""
        var v = m.groupValues[1]
        // tag 末尾常带构建号（如 6.0.1.49），如果第 4 段只是构建号就丢掉
        val parts = v.split(".")
        if (parts.size == 4) {
            // 只有前 3 段是语义版本时，第 4 段是 run_number
            v = parts.take(3).joinToString(".")
        }
        return v
    }

    fun compare(a: String, b: String): Int {
        val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrElse(i) { 0 }
            val y = pb.getOrElse(i) { 0 }
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    fun fetchLatest(mirrorSource: String = "gh-proxy", mirrorPrefix: String = ""): Release? {
        // 先直连（API 走镜像有时不被支持），失败再按镜像源逐个尝试
        val base = "https://api.github.com/repos/${com.qinghe.timetable.AppInfo.REPO}/releases/latest"
        val candidates = ArrayList<String>()
        candidates.add(base)
        GithubMirror.candidates(base, mirrorSource, mirrorPrefix).forEach { (_, url) ->
            if (url != base) candidates.add(url)
        }
        for (url in candidates) {
            val raw = http(url) ?: continue
            try {
                val o = JSONObject(raw)
                val assets = o.optJSONArray("assets")
                var apkUrl = ""
                var apkName = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val n = a.optString("name", "")
                        if (n.endsWith(".apk", true)) {
                            val size = a.optLong("size", 0)
                            if (apkUrl.isEmpty() || size > 500000) {
                                apkUrl = a.optString("browser_download_url", "")
                                apkName = n
                                if (size > 500000) break
                            }
                        }
                    }
                }
                if (apkUrl.isEmpty()) continue
                val name = o.optString("name", "")
                val tag = o.optString("tag_name", "")
                val version = parseVersion(name).ifEmpty { parseVersion(tag).ifEmpty { tag.removePrefix("v") } }
                return Release(tag, name, o.optString("body", ""), apkUrl, apkName, version)
            } catch (_: Exception) {
                continue
            }
        }
        return null
    }

    private fun http(url: String): String? {
        return try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 8000
            c.readTimeout = 10000
            c.setRequestProperty("User-Agent", "QingheTimetable/" + com.qinghe.timetable.AppInfo.VERSION)
            c.setRequestProperty("Accept", "application/vnd.github+json")
            if (c.responseCode != 200) return null
            c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            null
        }
    }
}
