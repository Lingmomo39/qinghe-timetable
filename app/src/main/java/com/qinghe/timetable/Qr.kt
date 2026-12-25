package com.qinghe.timetable

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream

/** 二维码：为了不引入第三方依赖，这里移植了一个极简 QR 编码器（字节模式，版本 1-10，纠错 L/M） */
object Qr {
    data class Matrix(val size: Int, val modules: List<BooleanArray>)

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11d
        }
        for (i in 255 until 512) GF_EXP[i] = GF_EXP[i - 255]
    }

    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else GF_EXP[(GF_LOG[a] + GF_LOG[b]) % 255]

    /** Reed-Solomon 生成多项式 */
    private fun rsGenPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        var root = 1
        repeat(degree) {
            val next = IntArray(poly.size + 1)
            for (i in poly.indices) {
                next[i] = next[i] xor poly[i]
                next[i + 1] = next[i + 1] xor gfMul(poly[i], root)
            }
            poly = next
            root = gfMul(root, 2)
        }
        return poly
    }

    private fun rsEncode(data: IntArray, eccLen: Int): IntArray {
        val gen = rsGenPoly(eccLen)
        val res = IntArray(eccLen)
        for (b in data) {
            val factor = b xor res[0]
            System.arraycopy(res, 1, res, 0, eccLen - 1)
            res[eccLen - 1] = 0
            if (factor != 0) {
                for (i in 0 until eccLen) res[i] = res[i] xor gfMul(gen[i + 1], factor)
            }
        }
        return res
    }

    // 各版本（含纠错等级 M）的容量：[数据码字数, 纠错码字数]
    private val VERSION_M = arrayOf(
        intArrayOf(16, 10), intArrayOf(28, 16), intArrayOf(44, 26), intArrayOf(64, 18),
        intArrayOf(86, 24), intArrayOf(108, 16), intArrayOf(124, 18), intArrayOf(154, 22),
        intArrayOf(182, 22), intArrayOf(216, 26)
    )

    fun build(text: String): Matrix {
        val bytes = text.toByteArray(Charsets.UTF_8)
        var ver = -1
        for (v in 0..9) {
            val cap = VERSION_M[v][0] * 8
            if (bytes.size * 8 + 4 + 8 <= cap) { ver = v; break }
        }
        if (ver < 0) ver = 9
        val dataCodewords = VERSION_M[ver][0]
        val eccCodewords = VERSION_M[ver][1]

        // 组装数据比特流
        val bits = ArrayList<Boolean>()
        fun put(value: Int, len: Int) { for (i in len - 1 downTo 0) bits.add(((value shr i) and 1) == 1) }
        put(0b0100, 4)              // 字节模式
        put(bytes.size, 8)
        bytes.forEach { put(it.toInt() and 0xFF, 8) }
        put(0, 4)                   // 终止符
        while (bits.size % 8 != 0) bits.add(false)
        val padBytes = intArrayOf(0xEC, 0x11)
        var pi = 0
        while (bits.size < dataCodewords * 8) {
            put(padBytes[pi % 2], 8); pi++
        }
        val data = IntArray(dataCodewords)
        for (i in 0 until dataCodewords) {
            var v = 0
            for (j in 0 until 8) if (bits[i * 8 + j]) v = v or (1 shl (7 - j))
            data[i] = v
        }
        val ecc = rsEncode(data, eccCodewords)
        val codewords = data + ecc

        val size = 17 + 4 * (ver + 1)
        val modules = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun setFinder(row: Int, col: Int) {
            for (r in -1..7) for (c in -1..7) {
                val rr = row + r; val cc = col + c
                if (rr in 0 until size && cc in 0 until size) {
                    val on = (r in 0..6 && (c == 0 || c == 6)) || (c in 0..6 && (r == 0 || r == 6)) || (r in 2..4 && c in 2..4)
                    modules[rr][cc] = on
                    reserved[rr][cc] = true
                }
            }
        }
        setFinder(0, 0); setFinder(0, size - 7); setFinder(size - 7, 0)

        // 定位图形（对齐图案）
        val align = when (ver) {
            0 -> null; 1 -> intArrayOf(18); 2 -> intArrayOf(22); 3 -> intArrayOf(26); 4 -> intArrayOf(30)
            5 -> intArrayOf(34); 6 -> intArrayOf(22, 38); 7 -> intArrayOf(24, 42); 8 -> intArrayOf(26, 46)
            else -> intArrayOf(28, 50)
        }
        if (align != null) {
            for (r in align) for (c in align) {
                if (reserved[r][c]) continue
                for (dr in -2..2) for (dc in -2..2) {
                    val rr = r + dr; val cc = c + dc
                    if (rr in 0 until size && cc in 0 until size) {
                        modules[rr][cc] = (Math.abs(dr) == 2 || Math.abs(dc) == 2 || (dr == 0 && dc == 0))
                        reserved[rr][cc] = true
                    }
                }
            }
        }
        // 时序图案
        for (i in 8 until size - 8) {
            if (!reserved[6][i]) { modules[6][i] = i % 2 == 0; reserved[6][i] = true }
            if (!reserved[i][6]) { modules[i][6] = i % 2 == 0; reserved[i][6] = true }
        }
        // 固定黑点
        modules[size - 8][8] = true; reserved[size - 8][8] = true
        // 预留格式信息区
        for (i in 0..8) { if (i != 6) { reserved[8][i] = true; reserved[i][8] = true } }
        for (i in 0 until 8) { reserved[8][size - 1 - i] = true; reserved[size - 1 - i][8] = true }

        // 放置数据（之字形）
        var bitIndex = 0
        val totalBits = codewords.size * 8
        fun nextBit(): Boolean {
            if (bitIndex >= totalBits) return false
            val cw = codewords[bitIndex / 8]
            val b = ((cw shr (7 - (bitIndex % 8))) and 1) == 1
            bitIndex++
            return b
        }
        var upward = true
        var col = size - 1
        while (col > 0) {
            if (col == 6) col--
            val rows = if (upward) (size - 1 downTo 0) else (0 until size)
            for (r in rows) {
                for (dc in 0..1) {
                    val cc = col - dc
                    if (!reserved[r][cc]) {
                        var bit = nextBit()
                        // 掩码 0
                        if ((r + cc) % 2 == 0) bit = !bit
                        modules[r][cc] = bit
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // 格式信息（纠错等级 M + 掩码 0）
        val formatBits = formatInfo(0b00, 0)
        // 左上
        for (i in 0..5) modules[8][i] = ((formatBits shr (14 - i)) and 1) == 1
        modules[8][7] = ((formatBits shr 8) and 1) == 1
        modules[8][8] = ((formatBits shr 7) and 1) == 1
        modules[7][8] = ((formatBits shr 6) and 1) == 1
        for (i in 0..5) modules[5 - i][8] = ((formatBits shr (5 - i)) and 1) == 1
        for (i in 0..7) modules[8][size - 1 - i] = ((formatBits shr (14 - i)) and 1) == 1
        for (i in 0..6) modules[size - 1 - i][8] = ((formatBits shr (7 - i)) and 1) == 1
        modules[size - 8][8] = true

        return Matrix(size, modules.map { it.toList().toBooleanArray() })
    }

    private fun formatInfo(ecc: Int, mask: Int): Int {
        val data = (ecc shl 3) or mask
        var rem = data shl 10
        val poly = 0b10100110111
        for (i in 14 downTo 10) {
            if ((rem shr i) and 1 == 1) rem = rem xor (poly shl (i - 10))
        }
        return ((data shl 10) or rem) xor 0b101010000010010
    }

    /** 供分享卡使用：生成字节模式二维码矩阵 */
    fun matrixFor(text: String): List<BooleanArray> = build(text).modules
}
