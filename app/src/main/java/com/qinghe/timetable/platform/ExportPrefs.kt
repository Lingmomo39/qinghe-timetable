package com.qinghe.timetable.platform

import android.content.Context
import android.content.Intent
import android.net.Uri

/** 导出保存位置：用户通过系统文件夹选择器选的目录（SAF 持久授权），空表示默认「下载」 */
object ExportPrefs {
    private const val PREFS = "qh_export"
    private const val KEY_URI = "tree_uri"
    private const val KEY_LABEL = "tree_label"

    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun treeUri(ctx: Context): Uri? {
        val s = sp(ctx).getString(KEY_URI, null) ?: return null
        if (s.isEmpty()) return null
        return runCatching { Uri.parse(s) }.getOrNull()
    }

    fun label(ctx: Context): String = sp(ctx).getString(KEY_LABEL, "") ?: ""

    fun set(ctx: Context, tree: Uri, label: String) {
        sp(ctx).edit().putString(KEY_URI, tree.toString()).putString(KEY_LABEL, label).apply()
    }

    fun clear(ctx: Context) {
        treeUri(ctx)?.let { tree ->
            runCatching {
                ctx.contentResolver.releasePersistableUriPermission(
                    tree,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
        }
        sp(ctx).edit().remove(KEY_URI).remove(KEY_LABEL).apply()
    }
}
