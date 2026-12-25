package com.qinghe.timetable.platform

import java.net.URI

/**
 * GitHub 加速镜像（借鉴 BiliPai 的 GithubMirrorPolicy 思路）：
 * Release API 与安装包下载都直连 GitHub，国内直连经常连不上或速度极慢，
 * 这里提供若干镜像前缀，下载时按顺序尝试，全部失败再回退直连。
 */
object GithubMirror {

    data class Source(val id: String, val label: String, val prefixes: List<String>)

    val SOURCES: List<Source> = listOf(
        Source("gh-proxy", "gh-proxy CDN（默认）", listOf("https://cdn.gh-proxy.com/", "https://gh-proxy.com/")),
        Source("ghfast", "gh-proxy 优选节点", listOf("https://ghfast.top/", "https://gh-proxy.org/")),
        Source("hiwiki", "HiWiki 节点", listOf("https://gh.idayer.com/")),
        Source("custom", "自定义镜像", emptyList()),
        Source("direct", "直连 GitHub", listOf())
    )

    fun normalizePrefix(value: String): String? {
        val prefix = value.trim().trimEnd('/')
        if (prefix.length > 2048) return null
        val uri = runCatching { URI(prefix) }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrEmpty()) return null
        if (uri.userInfo != null || uri.query != null || uri.fragment != null) return null
        if (uri.port != -1 && uri.port !in 1..65535) return null
        return uri.toASCIIString() + "/"
    }

    fun isMirrorable(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.userInfo != null) return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.rawPath.orEmpty()
        return when (host) {
            "github.com" -> path.contains("/releases/download/")
            "raw.githubusercontent.com", "gist.githubusercontent.com" -> path.length > 1
            "api.github.com" -> path.startsWith("/repos/")
            else -> false
        }
    }

    fun sourceOf(id: String): Source = SOURCES.firstOrNull { it.id == id } ?: SOURCES.first()

    /** 生成下载候选地址（带标签，用于界面显示当前走的哪条路） */
    fun candidates(originalUrl: String, sourceId: String, customPrefix: String): List<Pair<String, String>> {
        val out = LinkedHashMap<String, String>()
        val src = sourceOf(sourceId)
        val prefixes = if (src.id == "custom") listOfNotNull(normalizePrefix(customPrefix)) else src.prefixes
        if (isMirrorable(originalUrl)) {
            prefixes.forEach { p -> out[p] = p + originalUrl }
        }
        out["direct"] = originalUrl
        return out.map { (label, url) -> label to url }
    }

    /** 给界面显示用的渠道名 */
    fun labelOf(candidateLabel: String): String = when (candidateLabel) {
        "direct" -> "直连 GitHub"
        else -> candidateLabel.trimEnd('/').removePrefix("https://")
    }
}
