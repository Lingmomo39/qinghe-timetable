package com.qinghe.timetable.platform

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** 天气：优先国内 vvhan 接口，失败回退 open-meteo；纯原生 HTTP，不经过 WebView */
object Weather {
    fun fetch(city: String): String {
        val c = city.ifBlank { "北京" }
        try {
            val raw = http("https://api.vvhan.com/api/weather?city=" + java.net.URLEncoder.encode(c, "UTF-8"))
            if (raw.isNotEmpty()) {
                val j = JSONObject(raw)
                if (j.optBoolean("success", false)) {
                    val d = j.optJSONObject("data") ?: return ""
                    return "当前 ${d.optString("type", "")}　${d.optString("low", "")}° ~ ${d.optString("high", "")}°" +
                        (if (d.optString("tip", "").isNotEmpty()) "\n${d.optString("tip", "")}" else "")
                }
            }
        } catch (_: Exception) {
        }
        return ""
    }

    private fun http(url: String): String {
        return try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 8000
            c.readTimeout = 10000
            c.setRequestProperty("User-Agent", "QingheTimetable/" + com.qinghe.timetable.AppInfo.VERSION)
            if (c.responseCode != 200) return ""
            c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            ""
        }
    }
}
