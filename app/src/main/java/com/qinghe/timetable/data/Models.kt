package com.qinghe.timetable.data

import org.json.JSONArray
import org.json.JSONObject

/** 一节课的节次：早读 / 第1节 / … / 晚自习 */
data class Period(
    val id: String,
    val label: String,
    val full: String,
    val start: String,
    val end: String
)

/** 一格课程，键为 "星期-节次id"，例如 "1-p1" */
data class Lesson(
    val subject: String = "chinese",
    val teacher: String = "",
    val room: String = "",
    val note: String = "",
    val week: String = "",          // "" 每周 / "odd" 单周 / "even" 双周
    val progress: String = ""
)

data class Profile(val name: String = "", val lessons: MutableMap<String, Lesson> = mutableMapOf())

data class Todo(val text: String = "", val done: Boolean = false, val subject: String = "")
data class Exam(val name: String = "", val date: String = "")
data class Grade(
    val subject: String = "chinese",
    val name: String = "测验",
    val score: Double = 0.0,
    val full: Double = 100.0,
    val date: String = ""
)
data class FocusEntry(val date: String = "", val minutes: Int = 0)
data class SwapEntry(val from: String = "", val to: String = "", val at: Long = 0L)

/** 全部设置，字段名与网页版 localStorage 里的 settings 保持一致，方便导入导出 */
data class Settings(
    var seed: String = "#7a8fd8",
    var dark: Boolean = false,
    var darkSeed: String = "#7a8fd8",
    var haptic: Boolean = true,
    var liquidGlass: Boolean = true,   // 液态玻璃效果开关（兼容旧设置）
    var glassMode: String = "liquid",  // off / glass / liquid（旧字段，保留兼容）
    var glassUi: Boolean = false,      // 界面风格：false 标准实色 / true 液态玻璃
    var dailyQuoteOffset: Int = 0,     // 每日一句「换一句」累计偏移，今日页与弹层共享
    var regularFont: Boolean = false,  // 常规字体：不跟随系统字体放大，避免大字体撑破布局
    var school: String = "青禾中学",
    var klass: String = "八年级 (2) 班",
    var nickname: String = "李同学",
    var avatar: String = "李",
    var weekNo: Int = 16,
    var baseMonday: String = "2026-12-14",
    var posterTheme: String = "sakura",
    var posterTitle: String = "课 程 表",
    var posterDecor: Boolean = true,
    var posterStyle: String = "sakura",
    var guided: Boolean = false,
    var viewMode: String = "course",     // course / time / mix
    var city: String = "北京",
    var remindOn: Boolean = false,
    var remindMin: Int = 5,
    var autoUpdate: Boolean = true,
    var mirrorSource: String = "gh-proxy",   // gh-proxy / ghfast / hiwiki / direct / custom
    var mirrorPrefix: String = "",          // 自定义镜像前缀
    var lastTag: String = "",
    var lastCheck: Long = 0L,
    var customStyle: CustomStyle = CustomStyle(),
    var subColors: MutableMap<String, String> = mutableMapOf(),
    var periods: MutableList<Period> = defaultPeriods().toMutableList()
)

data class CustomStyle(
    val layout: String = "card",
    val bg: String = "#fdf6f7",
    val card: String = "#ffffff",
    val head: String = "#a8d8e8",
    val text: String = "#a8595a"
)

/** 整个 App 的数据（对应网页版 localStorage 的 qh-timetable-v3 那个 JSON） */
class TimetableData {
    var settings = Settings()
    val lessons: MutableMap<String, Lesson> = mutableMapOf()
    val profiles: MutableList<Profile> = mutableListOf()
    var activeProfile: Int = 0
    val todos: MutableList<Todo> = mutableListOf()
    val exams: MutableList<Exam> = mutableListOf()
    val grades: MutableList<Grade> = mutableListOf()
    val checkins: MutableList<String> = mutableListOf()
    val focusLog: MutableList<FocusEntry> = mutableListOf()
    val swapLog: MutableList<SwapEntry> = mutableListOf()
    val teacherMap: MutableMap<String, String> = mutableMapOf()
    val holidays: MutableMap<String, String> = mutableMapOf()
    /** 原始 JSON，用来保留本 App 不认识的字段，导出时原样带回去 */
    var raw: JSONObject = JSONObject()

    fun toJson(): JSONObject {
        val o = JSONObject(raw.toString())
        val st = o.optJSONObject("settings") ?: JSONObject().also { o.put("settings", it) }
        st.put("seed", settings.seed)
        st.put("dark", settings.dark)
        st.put("darkSeed", settings.darkSeed)
        st.put("haptic", settings.haptic)
        st.put("liquidGlass", settings.liquidGlass)
        st.put("glassMode", settings.glassMode)
        st.put("glassUi", settings.glassUi)
        st.put("dailyQuoteOffset", settings.dailyQuoteOffset)
        st.put("regularFont", settings.regularFont)
        st.put("school", settings.school)
        st.put("klass", settings.klass)
        st.put("nickname", settings.nickname)
        st.put("avatar", settings.avatar)
        st.put("weekNo", settings.weekNo)
        st.put("baseMonday", settings.baseMonday)
        st.put("posterTheme", settings.posterTheme)
        st.put("posterTitle", settings.posterTitle)
        st.put("posterDecor", settings.posterDecor)
        st.put("posterStyle", settings.posterStyle)
        st.put("guided", settings.guided)
        st.put("viewMode", settings.viewMode)
        st.put("city", settings.city)
        st.put("remindOn", settings.remindOn)
        st.put("remindMin", settings.remindMin)
        st.put("autoUpdate", settings.autoUpdate)
        st.put("mirrorSource", settings.mirrorSource)
        st.put("mirrorPrefix", settings.mirrorPrefix)
        st.put("lastTag", settings.lastTag)
        st.put("lastCheck", settings.lastCheck)
        st.put("subColors", JSONObject(settings.subColors as Map<*, *>))
        st.put("periods", periodsToJson(settings.periods))
        st.put("customStyle", JSONObject().apply {
            put("layout", settings.customStyle.layout)
            put("bg", settings.customStyle.bg)
            put("card", settings.customStyle.card)
            put("head", settings.customStyle.head)
            put("text", settings.customStyle.text)
        })
        o.put("lessons", lessonsToJson(lessons))
        o.put("profiles", JSONArray().apply {
            profiles.forEach { p -> put(JSONObject().put("name", p.name).put("lessons", lessonsToJson(p.lessons))) }
        })
        o.put("activeProfile", activeProfile)
        o.put("todos", JSONArray().apply { todos.forEach { t -> put(JSONObject().put("text", t.text).put("done", t.done).put("subject", t.subject)) } })
        o.put("exams", JSONArray().apply { exams.forEach { e -> put(JSONObject().put("name", e.name).put("date", e.date)) } })
        o.put("grades", JSONArray().apply {
            grades.forEach { g ->
                put(JSONObject().put("subject", g.subject).put("name", g.name)
                    .put("score", g.score).put("full", g.full).put("date", g.date))
            }
        })
        o.put("checkins", JSONArray(checkins))
        o.put("focusLog", JSONArray().apply { focusLog.forEach { f -> put(JSONObject().put("date", f.date).put("minutes", f.minutes)) } })
        o.put("swapLog", JSONArray().apply { swapLog.forEach { s -> put(JSONObject().put("from", s.from).put("to", s.to).put("at", s.at)) } })
        o.put("teacherMap", JSONObject(teacherMap as Map<*, *>))
        o.put("holidays", JSONObject(holidays as Map<*, *>))
        return o
    }

    companion object {
        fun fromJson(o: JSONObject): TimetableData {
            val d = TimetableData()
            d.raw = o
            val st = o.optJSONObject("settings") ?: JSONObject()
            val s = d.settings
            s.seed = st.optString("seed", s.seed)
            s.dark = st.optBoolean("dark", s.dark)
            s.darkSeed = st.optString("darkSeed", s.darkSeed)
            s.haptic = st.optBoolean("haptic", s.haptic)
            s.liquidGlass = st.optBoolean("liquidGlass", s.liquidGlass)
            s.glassMode = st.optString("glassMode", if (s.liquidGlass) "liquid" else "off")
            s.glassUi = st.optBoolean("glassUi", false)
            s.dailyQuoteOffset = st.optInt("dailyQuoteOffset", 0)
            s.regularFont = st.optBoolean("regularFont", false)
            s.school = st.optString("school", s.school)
            s.klass = st.optString("klass", s.klass)
            s.nickname = st.optString("nickname", s.nickname)
            s.avatar = st.optString("avatar", s.avatar)
            s.weekNo = st.optInt("weekNo", s.weekNo)
            s.baseMonday = st.optString("baseMonday", s.baseMonday)
            s.posterTheme = st.optString("posterTheme", s.posterTheme)
            s.posterTitle = st.optString("posterTitle", s.posterTitle)
            s.posterDecor = st.optBoolean("posterDecor", s.posterDecor)
            s.posterStyle = st.optString("posterStyle", s.posterStyle)
            s.guided = st.optBoolean("guided", s.guided)
            s.viewMode = st.optString("viewMode", s.viewMode)
            s.city = st.optString("city", s.city).ifEmpty { "北京" }
            s.remindOn = st.optBoolean("remindOn", s.remindOn)
            s.remindMin = st.optInt("remindMin", s.remindMin).coerceIn(1, 60)
            s.autoUpdate = st.optBoolean("autoUpdate", s.autoUpdate)
            s.mirrorSource = st.optString("mirrorSource", s.mirrorSource)
            s.mirrorPrefix = st.optString("mirrorPrefix", s.mirrorPrefix)
            s.lastTag = st.optString("lastTag", s.lastTag)
            s.lastCheck = st.optLong("lastCheck", s.lastCheck)
            st.optJSONObject("customStyle")?.let { cs ->
                s.customStyle = CustomStyle(
                    cs.optString("layout", "card"), cs.optString("bg", "#fdf6f7"),
                    cs.optString("card", "#ffffff"), cs.optString("head", "#a8d8e8"),
                    cs.optString("text", "#a8595a")
                )
            }
            st.optJSONObject("subColors")?.let { sc ->
                val it = sc.keys()
                while (it.hasNext()) { val k = it.next(); s.subColors[k] = sc.optString(k, "") }
            }
            // 旧数据里科目颜色有时存在顶层
            if (s.subColors.isEmpty()) {
                o.optJSONObject("subColors")?.let { sc ->
                    val it = sc.keys()
                    while (it.hasNext()) { val k = it.next(); s.subColors[k] = sc.optString(k, "") }
                }
            }
            val periodsJson = st.optJSONArray("periods") ?: o.optJSONArray("periods")
            if (periodsJson != null && periodsJson.length() > 0) {
                s.periods = periodsFromJson(periodsJson).toMutableList()
            }
            readLessons(o.optJSONObject("lessons"), d.lessons)
            o.optJSONArray("profiles")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val p = arr.optJSONObject(i) ?: continue
                    val prof = Profile(p.optString("name", ""), mutableMapOf())
                    readLessons(p.optJSONObject("lessons"), prof.lessons)
                    d.profiles.add(prof)
                }
            }
            d.activeProfile = o.optInt("activeProfile", 0)
            if (d.profiles.isEmpty()) {
                d.profiles.add(Profile(s.klass, d.lessons))
            } else {
                // 顶层 lessons 与当前班级保持一致（独立副本，避免两个 Map 被误当同一个）
                d.lessons.clear()
                d.lessons.putAll(d.profiles[d.activeProfile.coerceIn(0, d.profiles.size - 1)].lessons)
            }
            o.optJSONArray("todos")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val t = arr.optJSONObject(i) ?: continue
                    d.todos.add(Todo(t.optString("text", ""), t.optBoolean("done", false), t.optString("subject", "")))
                }
            }
            o.optJSONArray("exams")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val e = arr.optJSONObject(i) ?: continue
                    d.exams.add(Exam(e.optString("name", ""), e.optString("date", "")))
                }
            }
            o.optJSONArray("grades")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val g = arr.optJSONObject(i) ?: continue
                    d.grades.add(Grade(g.optString("subject", "chinese"), g.optString("name", "测验"),
                        g.optDouble("score", 0.0), g.optDouble("full", 100.0), g.optString("date", "")))
                }
            }
            o.optJSONArray("checkins")?.let { arr -> for (i in 0 until arr.length()) d.checkins.add(arr.optString(i, "")) }
            o.optJSONArray("focusLog")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val f = arr.optJSONObject(i) ?: continue
                    d.focusLog.add(FocusEntry(f.optString("date", ""), f.optInt("minutes", 0)))
                }
            }
            o.optJSONArray("swapLog")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val x = arr.optJSONObject(i) ?: continue
                    d.swapLog.add(SwapEntry(x.optString("from", ""), x.optString("to", ""), x.optLong("at", 0L)))
                }
            }
            o.optJSONObject("teacherMap")?.let { m ->
                val it = m.keys(); while (it.hasNext()) { val k = it.next(); d.teacherMap[k] = m.optString(k, "") }
            }
            o.optJSONObject("holidays")?.let { m ->
                val it = m.keys(); while (it.hasNext()) { val k = it.next(); d.holidays[k] = m.optString(k, "") }
            }
            return d
        }

        private fun readLessons(obj: JSONObject?, out: MutableMap<String, Lesson>) {
            if (obj == null) return
            val it = obj.keys()
            while (it.hasNext()) {
                val k = it.next()
                val o = obj.optJSONObject(k) ?: continue
                out[k] = Lesson(
                    o.optString("subject", "chinese"), o.optString("teacher", ""),
                    o.optString("room", ""), o.optString("note", ""),
                    o.optString("week", ""), o.optString("progress", "")
                )
            }
        }

        private fun lessonsToJson(m: Map<String, Lesson>): JSONObject {
            val o = JSONObject()
            m.forEach { (k, l) ->
                o.put(k, JSONObject().put("subject", l.subject).put("teacher", l.teacher)
                    .put("room", l.room).put("note", l.note).put("week", l.week).put("progress", l.progress))
            }
            return o
        }

        private fun periodsToJson(list: List<Period>): JSONArray {
            val arr = JSONArray()
            list.forEach { p ->
                arr.put(JSONObject().put("id", p.id).put("label", p.label).put("full", p.full)
                    .put("start", p.start).put("end", p.end))
            }
            return arr
        }

        private fun periodsFromJson(arr: JSONArray): List<Period> {
            val out = mutableListOf<Period>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(Period(o.optString("id", "p$i"), o.optString("label", "$i"),
                    o.optString("full", o.optString("label", "$i")),
                    o.optString("start", "08:00"), o.optString("end", "08:45")))
            }
            return out
        }
    }
}
