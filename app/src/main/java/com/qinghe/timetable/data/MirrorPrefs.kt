package com.qinghe.timetable.data

import android.content.Context

/** 下载镜像源偏好：存 SharedPreferences，供后台检查更新线程直接读取 */
object MirrorPrefs {
    private const val PREFS = "qh_update"
    private const val KEY_SOURCE = "mirror_source"
    private const val KEY_PREFIX = "mirror_prefix"
    private const val KEY_CHECK = "last_check"
    private const val KEY_TAG = "last_tag"
    private const val KEY_DISMISSED = "dismissed_tag"

    @Volatile var source: String = "gh-proxy"
    @Volatile var prefix: String = ""

    fun init(ctx: Context) {
        val sp = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        source = sp.getString(KEY_SOURCE, "gh-proxy") ?: "gh-proxy"
        prefix = sp.getString(KEY_PREFIX, "") ?: ""
    }

    fun save(ctx: Context, src: String, pre: String) {
        source = src
        prefix = pre
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_SOURCE, src).putString(KEY_PREFIX, pre).apply()
    }

    fun remember(ctx: Context, tag: String) {
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_CHECK, System.currentTimeMillis()).putString(KEY_TAG, tag).apply()
    }

    fun lastCheck(ctx: Context): Long =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_CHECK, 0L)

    fun lastTag(ctx: Context): String =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_TAG, "") ?: ""

    fun dismissedTag(ctx: Context): String =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_DISMISSED, "") ?: ""

    fun dismiss(ctx: Context, tag: String) {
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DISMISSED, tag).apply()
    }
}
