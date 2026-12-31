package com.qinghe.timetable.platform

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * 把图片 / 文件保存到用户选的自定义文件夹，未选时保存到手机「下载」目录。
 * 成功返回实际保存位置（如「下载/课程表-16周.png」或「青禾/课程表-16周.png」），失败返回 null。
 */
object FileSaver {

    fun saveBitmap(ctx: Context, name: String, bmp: Bitmap): String? {
        val out = java.io.ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return saveBytes(ctx, name, "image/png", out.toByteArray())
    }

    fun saveBytes(ctx: Context, name: String, mime: String, bytes: ByteArray): String? {
        // 首选用户通过系统文件夹选择器选的自定义目录（SAF 持久授权）
        ExportPrefs.treeUri(ctx)?.let { tree ->
            val saved = saveToTree(ctx, tree, name, mime, bytes)
            if (saved != null) return saved
        }
        return saveToDownloads(ctx, name, mime, bytes)
    }

    private fun saveToTree(ctx: Context, tree: Uri, name: String, mime: String, bytes: ByteArray): String? {
        return try {
            val docId = DocumentsContract.getTreeDocumentId(tree)
            val parent = DocumentsContract.buildDocumentUriUsingTree(tree, docId)
            val doc = DocumentsContract.createDocument(ctx.contentResolver, parent, mime, name) ?: return null
            val ok = try {
                ctx.contentResolver.openOutputStream(doc)?.use { it.write(bytes) } != null
            } catch (t: Throwable) { false }
            if (!ok) {
                runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, doc) }
                return null
            }
            val actual = displayName(ctx, doc) ?: name
            val folder = ExportPrefs.label(ctx).ifEmpty { "自定义文件夹" }
            "$folder/$actual"
        } catch (_: Throwable) {
            null
        }
    }

    private fun saveToDownloads(ctx: Context, name: String, mime: String, bytes: ByteArray): String? {
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                val v = ContentValues()
                v.put(MediaStore.Downloads.DISPLAY_NAME, name)
                v.put(MediaStore.Downloads.MIME_TYPE, mime)
                v.put(MediaStore.Downloads.IS_PENDING, 1)
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return null
                val wrote = try {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } != null
                } catch (t: Throwable) { false }
                if (!wrote) {
                    runCatching { ctx.contentResolver.delete(uri, null, null) }
                    return null
                }
                v.clear(); v.put(MediaStore.Downloads.IS_PENDING, 0)
                ctx.contentResolver.update(uri, v, null, null)
                "下载/$name"
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                FileOutputStream(File(dir, name)).use { it.write(bytes) }
                "下载/$name"
            }
        } catch (_: Throwable) {
            null
        }
    }

    /** 取系统文件夹选择器所选的目录名；查询失败时退化为 URI 末段 */
    fun treeLabel(ctx: Context, tree: Uri): String {
        return try {
            val docId = DocumentsContract.getTreeDocumentId(tree)
            val doc = DocumentsContract.buildDocumentUriUsingTree(tree, docId)
            displayName(ctx, doc)
                ?: Uri.decode(tree.lastPathSegment ?: "").substringAfter(':', "自定义文件夹").ifEmpty { "自定义文件夹" }
        } catch (_: Throwable) {
            Uri.decode(tree.lastPathSegment ?: "").substringAfter(':', "自定义文件夹").ifEmpty { "自定义文件夹" }
        }
    }

    private fun displayName(ctx: Context, uri: Uri): String? {
        return try {
            ctx.contentResolver.query(
                uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null
            )?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        } catch (_: Throwable) {
            null
        }
    }
}
