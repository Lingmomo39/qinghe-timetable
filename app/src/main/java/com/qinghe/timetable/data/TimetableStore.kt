package com.qinghe.timetable.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.io.File

/**
 * 数据仓库：整个 App 的数据都从这里读写。
 * 主文件 filesDir/timetable.json，写入用临时文件 + rename，避免写到一半被杀导致文件损坏。
 */
class TimetableStore private constructor(context: Context) {

    private val appCtx = context.applicationContext
    private val file = File(appCtx.filesDir, "timetable.json")
    private val prefs: SharedPreferences = appCtx.getSharedPreferences("qh_store", Context.MODE_PRIVATE)

    var data: TimetableData = TimetableData()
        private set

    /** 是否有数据变化需要通知界面（简单计数器，Compose 里 remember 它会重新读取） */
    var version: Int = 0
        private set

    private val listeners = mutableListOf<() -> Unit>()

    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }

    fun load() {
        if (file.exists()) {
            try {
                data = TimetableData.fromJson(JSONObject(file.readText()))
                normalize()
                return
            } catch (e: Exception) {
                // 文件损坏：保留一份副本，继续尝试迁移 / 使用示例数据
                try { file.copyTo(File(appCtx.filesDir, "timetable.broken.json"), overwrite = true) } catch (_: Exception) {}
            }
        }
        if (prefs.getBoolean(KEY_MIGRATED, false)) {
            data = seedData()
            normalize()
            save()
            return
        }
        data = seedData()
        normalize()
        save()
    }

    /** 数据一致性兜底：补齐缺失字段、修正越界的班级下标等 */
    fun normalize() {
        val d = data
        val s = d.settings
        if (s.weekNo < 1) s.weekNo = 1
        if (s.baseMonday.length < 8) s.baseMonday = "2026-12-14"
        if (s.periods.isEmpty()) s.periods = defaultPeriods().toMutableList()
        if (d.profiles.isEmpty()) d.profiles.add(Profile(s.klass, d.lessons))
        d.activeProfile = d.activeProfile.coerceIn(0, d.profiles.size - 1)
        if (d.profiles[d.activeProfile].lessons !== d.lessons) {
            d.profiles[d.activeProfile].lessons.clear()
            d.profiles[d.activeProfile].lessons.putAll(d.lessons)
        }
        // 旧数据可能直接放在顶层，这里同步回当前班级
        d.teacherMap.keys.removeAll { it.isNullOrEmpty() }
    }

    fun save(notify: Boolean = true) {
        try {
            val profLessons = data.profiles[data.activeProfile.coerceIn(0, data.profiles.size - 1)].lessons
            if (profLessons !== data.lessons) {
                profLessons.clear()
                profLessons.putAll(data.lessons)
            }
            val tmp = File(appCtx.filesDir, "timetable.json.tmp")
            tmp.writeText(data.toJson().toString())
            if (!tmp.renameTo(file)) {
                file.writeText(tmp.readText())
                tmp.delete()
            }
        } catch (_: Exception) {
        }
        if (notify) {
            version++
            listeners.toList().forEach { runCatching { it() } }
        }
    }

    /** 用导入的 JSON 整体替换数据（先校验必填字段） */
    fun replace(json: JSONObject): Boolean {
        return try {
            if (!json.has("lessons") || !json.has("settings")) return false
            val d = TimetableData.fromJson(json)
            data = d
            normalize()
            save()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 旧版（WebView 版）数据迁移：
     * 老版本把 JSON 存在 WebView 的 localStorage['qh-timetable-v3']。
     * 这里通过一个不可见 WebView 读出那段字符串；成功后写入 timetable.json 并打标记。
     * 返回 true 表示迁移完成或本来就不需要迁移。
     */
    fun markMigrated() = prefs.edit().putBoolean(KEY_MIGRATED, true).commit()
    fun isMigrated(): Boolean = prefs.getBoolean(KEY_MIGRATED, false)

    companion object {
        private const val KEY_MIGRATED = "migrated_from_webview"
        @Volatile private var inst: TimetableStore? = null

        fun get(context: Context): TimetableStore {
            return inst ?: synchronized(this) {
                inst ?: TimetableStore(context).also { inst = it }
            }
        }
    }
}
