package com.qinghe.timetable.data

import java.util.Calendar

data class Subject(val key: String, val name: String, val short: String, val color: String)

val SUBJECTS: List<Subject> = listOf(
    Subject("chinese", "语文", "语文", "#a03a16"),
    Subject("math", "数学", "数学", "#1f4fd8"),
    Subject("english", "英语", "英语", "#146b3a"),
    Subject("physics", "物理", "物理", "#5530b5"),
    Subject("biology", "生物", "生物", "#3a6b12"),
    Subject("politics", "道德与法治", "道法", "#9b1d63"),
    Subject("history", "历史", "历史", "#8a4b0b"),
    Subject("geography", "地理", "地理", "#0b6e63"),
    Subject("pe", "体育", "体育", "#9c3a0e"),
    Subject("music", "音乐", "音乐", "#6b21a8"),
    Subject("art", "美术", "美术", "#b01b3c"),
    Subject("it", "信息科技", "信息", "#0b6a87"),
    Subject("class", "班会", "班会", "#3a4a6b"),
    Subject("study", "自习", "自习", "#64748b")
)

fun subjectOf(key: String): Subject = SUBJECTS.firstOrNull { it.key == key } ?: SUBJECTS.last()
fun subjectName(key: String): String = subjectOf(key).name
fun subjectShort(key: String): String = subjectOf(key).short

fun defaultPeriods(): List<Period> = listOf(
    Period("p0", "早读", "早读", "07:50", "08:15"),
    Period("p1", "1", "第 1 节", "08:20", "09:05"),
    Period("p2", "2", "第 2 节", "09:15", "10:00"),
    Period("p3", "3", "第 3 节", "10:30", "11:15"),
    Period("p4", "4", "第 4 节", "11:25", "12:10"),
    Period("p5", "5", "第 5 节", "14:00", "14:45"),
    Period("p6", "6", "第 6 节", "14:55", "15:40"),
    Period("p7", "7", "第 7 节", "15:50", "16:35"),
    Period("p8", "8", "第 8 节", "16:45", "17:30")
)

val DAY_NAMES = listOf("", "周一", "周二", "周三", "周四", "周五")
val DAY_FULL = listOf("", "星期一", "星期二", "星期三", "星期四", "星期五")

/** 日期工具 */
object Dates {
    fun pad(n: Int): String = if (n < 10) "0$n" else "$n"
    fun ymd(day: Calendar): String =
        "${day.get(Calendar.YEAR)}-${pad(day.get(Calendar.MONTH) + 1)}-${pad(day.get(Calendar.DAY_OF_MONTH))}"
    fun md(day: Calendar): String = "${day.get(Calendar.MONTH) + 1}/${day.get(Calendar.DAY_OF_MONTH)}"
    fun mdCN(day: Calendar): String = "${day.get(Calendar.MONTH) + 1} 月 ${day.get(Calendar.DAY_OF_MONTH)} 日"

    fun parse(s: String): Calendar {
        val c = Calendar.getInstance()
        val p = s.split("-")
        if (p.size >= 3) {
            c.set(p[0].toIntOrNull() ?: 2026, (p[1].toIntOrNull() ?: 1) - 1, p[2].toIntOrNull() ?: 1, 0, 0, 0)
            c.set(Calendar.MILLISECOND, 0)
        }
        return c
    }

    fun daysBetween(from: Calendar, to: Calendar): Long {
        val a = androidTruncate(from)
        val b = androidTruncate(to)
        return Math.round((b.timeInMillis - a.timeInMillis) / 86400000.0)
    }

    private fun androidTruncate(c: Calendar): Calendar {
        val x = c.clone() as Calendar
        x.set(Calendar.HOUR_OF_DAY, 0); x.set(Calendar.MINUTE, 0); x.set(Calendar.SECOND, 0); x.set(Calendar.MILLISECOND, 0)
        return x
    }

    fun mondayOf(day: Calendar): Calendar {
        val d = androidTruncate(day)
        val w = d.get(Calendar.DAY_OF_WEEK)          // SUNDAY=1 ... SATURDAY=7
        val shift = if (w == Calendar.SUNDAY) -6 else 1 - w
        d.add(Calendar.DAY_OF_MONTH, shift)
        return d
    }

    fun addDays(day: Calendar, n: Int): Calendar {
        val d = androidTruncate(day)
        d.add(Calendar.DAY_OF_MONTH, n)
        return d
    }
}

/** 节次时间换算：HH:mm → 分钟 */
fun hm(t: String): Int {
    val p = t.split(":")
    if (p.size < 2) return -1
    return (p[0].toIntOrNull() ?: 0) * 60 + (p[1].toIntOrNull() ?: 0)
}

const val BREAK_AFTER_P2 = "课间操 10:00 – 10:30"
const val BREAK_AFTER_P4 = "午休 12:10 – 14:00"

/** 示例课表（对应网页版 SEED） */
fun seedData(): TimetableData {
    val seed = mapOf(
        "1" to listOf(
            "chinese|王丽娟|本班教室|背诵《三峡》", "math|陈志远|本班教室|一次函数图象",
            "english|林晓|本班教室|Unit 6 阅读", "physics|赵鹏|实验楼 302|凸透镜成像实验",
            "pe|孙皓|操场|800 米测试", "politics|周敏|本班教室|维护国家安全",
            "biology|许静|生物实验室|细菌和真菌", "history|胡兵|本班教室|抗日战争的胜利",
            "study||本班教室|错题整理"
        ),
        "2" to listOf(
            "english|林晓|本班教室|Unit 6 语法", "chinese|王丽娟|本班教室|说明文阅读",
            "math|陈志远|本班教室|函数图象练习", "geography|吴倩|本班教室|中国的气候",
            "physics|赵鹏|实验楼 302|习题讲评", "it|郑凯|机房 A|Excel 函数",
            "music|钱蕾|音乐教室|合唱排练", "history|胡兵|本班教室|内战爆发",
            "study||本班教室|英语单词背诵"
        ),
        "3" to listOf(
            "chinese|王丽娟|本班教室|作文讲评", "english|林晓|本班教室|听力训练",
            "chinese|王丽娟|本班教室|古诗鉴赏", "math|陈志远|本班教室|一次函数应用",
            "biology|许静|生物实验室|细菌和真菌实验", "it|郑凯|机房 A|图表制作",
            "pe|孙皓|操场|篮球", "politics|周敏|本班教室|维护国家安全",
            "study||本班教室|数学作业"
        ),
        "4" to listOf(
            "english|林晓|本班教室|Unit 6 写作", "physics|赵鹏|实验楼 302|质量与密度",
            "math|陈志远|本班教室|单元小测", "chinese|王丽娟|本班教室|综合性学习",
            "english|林晓|本班教室|阅读理解", "history|胡兵|本班教室|人民解放战争",
            "geography|吴倩|本班教室|长江三角洲", "art|冯涛|美术教室|色彩构成",
            "study||本班教室|物理习题"
        ),
        "5" to listOf(
            "chinese|王丽娟|本班教室|文言文复习", "chinese|王丽娟|本班教室|名著导读",
            "english|林晓|本班教室|口语展示", "math|陈志远|本班教室|周末作业讲评",
            "politics|周敏|本班教室|国家利益", "pe|孙皓|操场|体能训练",
            "biology|许静|生物实验室|人类对细菌的利用", "class|周敏|本班教室|冬季安全主题班会",
            "study||本班教室|整理一周笔记"
        )
    )
    val d = TimetableData()
    val periods = defaultPeriods()
    seed.forEach { (day, rows) ->
        rows.forEachIndexed { i, row ->
            val f = row.split("|")
            val period = periods.getOrNull(i) ?: return@forEachIndexed
            d.lessons["$day-${period.id}"] = Lesson(
                subject = f.getOrElse(0) { "study" },
                teacher = f.getOrElse(1) { "" },
                room = f.getOrElse(2) { "" },
                note = f.getOrElse(3) { "" }
            )
        }
    }
    d.profiles.add(Profile(d.settings.klass, LinkedHashMap(d.lessons)))
    val today = Calendar.getInstance()
    d.exams.add(Exam("物理单元测", Dates.ymd(Dates.addDays(today, 3))))
    d.exams.add(Exam("期末考试", Dates.ymd(Dates.addDays(today, 38))))
    d.todos.add(Todo("数学错题整理 P48", false))
    d.todos.add(Todo("英语 Unit 6 单词默写", true))
    return d
}
