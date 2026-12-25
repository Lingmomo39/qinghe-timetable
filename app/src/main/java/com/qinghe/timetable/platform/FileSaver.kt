package com.qinghe.timetable.platform

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/** 把图片 / 文件保存到手机「下载」目录：Android 10+ 走 MediaStore，旧系统走公共目录 */
object FileSaver {

    fun saveBitmap(ctx: Context, name: String, bmp: Bitmap) {
        val out = java.io.ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        saveBytes(ctx, name, "image/png", out.toByteArray())
    }

    fun saveBytes(ctx: Context, name: String, mime: String, bytes: ByteArray) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                val v = ContentValues()
                v.put(MediaStore.Downloads.DISPLAY_NAME, name)
                v.put(MediaStore.Downloads.MIME_TYPE, mime)
                v.put(MediaStore.Downloads.IS_PENDING, 1)
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                v.clear(); v.put(MediaStore.Downloads.IS_PENDING, 0)
                ctx.contentResolver.update(uri, v, null, null)
                return
            }
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            FileOutputStream(File(dir, name)).use { it.write(bytes) }
        } catch (_: Exception) {
        }
    }
}
