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
        // 回退：open-meteo 地理编码 + 实时天气
        return try {
            val geo = http("https://geocoding-api.open-meteo.com/v1/search?name=" +
                java.net.URLEncoder.encode(c, "UTF-8") + "&count=1&language=zh&format=json")
            val results = JSONObject(geo).optJSONArray("results")
            val loc = results?.optJSONObject(0) ?: return ""
            val lat = loc.optDouble("latitude")
            val lon = loc.optDouble("longitude")
            val wx = http("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code")
            val cur = JSONObject(wx).optJSONObject("current") ?: return ""
            val temp = cur.optDouble("temperature_2m")
            "当前 ${weatherCode(cur.optInt("weather_code"))}　${temp.toInt()}°C"
        } catch (_: Exception) {
            ""
        }
    }

    private fun weatherCode(code: Int): String = when (code) {
        0 -> "晴"; 1, 2 -> "多云"; 3 -> "阴"
        45, 48 -> "雾"; 51, 53, 55 -> "毛毛雨"
        61, 63, 65 -> "雨"; 71, 73, 75 -> "雪"
        80, 81, 82 -> "阵雨"; 95, 96, 99 -> "雷阵雨"
        else -> "天气变化"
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
