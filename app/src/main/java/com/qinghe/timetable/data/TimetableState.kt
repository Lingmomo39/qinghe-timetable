package com.qinghe.timetable.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.util.Calendar

/**
 * 课表视图状态：把「当前周次 / 星期 / 当前节次 / 单双周过滤」集中在一起。
 * 时间相关计算每次都用当前时间，不再缓存旧 Calendar，避免跨节次后状态不刷新。
 */
class TimetableState(
    val settings: Settings,
    val day: Int = 1,
    val weekOffset: Int = 0
) {
    val periods get() = settings.periods
    val weekNo: Int get() = settings.weekNo + weekOffset
    val weekType: String get() = if (weekNo % 2 == 0) "even" else "odd"

    val todayDay: Int
        get() = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> 7
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            else -> 6
        }

    fun todayOffset(): Int {
        val base = Dates.parse(settings.baseMonday)
        val cur = Dates.mondayOf(Calendar.getInstance())
        return Math.round(Dates.daysBetween(base, cur) / 7.0).toInt()
    }

    fun dayDate(d: Int): Calendar {
        val base = Dates.parse(settings.baseMonday)
        base.add(Calendar.DAY_OF_MONTH, weekOffset * 7 + (d - 1))
        return base
    }

    fun isReal(d: Int): Boolean = weekOffset == todayOffset() && todayDay == d

    fun nowMin(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    fun periodNow(): Int =
        periods.indexOfFirst { nowMin() >= hm(it.start) && nowMin() < hm(it.end) }

    fun nextPeriod(): Int =
        periods.indexOfFirst { nowMin() < hm(it.end) }

    /** 这节课是否在当周显示（单双周过滤） */
    fun visible(l: Lesson?): Boolean = l == null || l.week.isEmpty() || l.week == weekType
}

/** 当前时间每分钟刷新一次，供今日/全周页高亮使用 */
@Composable
fun rememberNowMinutes(): Int {
    var minute by remember {
        mutableIntStateOf(Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) })
    }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            minute = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
        }
    }
    return minute
}
