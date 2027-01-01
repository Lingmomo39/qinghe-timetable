package com.qinghe.timetable.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.qinghe.timetable.data.Dates
import com.qinghe.timetable.data.Period
import java.util.Calendar

data class PosterTheme(
    val name: String,
    val bg: String,
    val card: String,
    val cloud: String,
    val title: String,
    val text: String,
    val line: String,
    val rowAlt: String,
    val heads: List<String>,
    val ink: String,
    val accent: String
)

data class PosterStyle(val name: String, val layout: String, val palette: String, val decor: Boolean)

data class PosterConfig(
    val title: String = "课 程 表",
    val footer: String = "",
    val theme: String = "sakura",
    val decor: Boolean = true,
    val week: Int = 1,
    /** grid[列(0=周一)][行(0=第一节)] = 科目简称 */
    val grid: List<List<String?>> = emptyList(),
    val periods: List<Period> = emptyList(),
    val style: String = "sakura",
    val custom: com.qinghe.timetable.data.CustomStyle = com.qinghe.timetable.data.CustomStyle()
)

object Poster {
    const val W = 1600
    const val H = 1200

    val THEMES: Map<String, PosterTheme> = mapOf(
        "sakura" to PosterTheme("樱花粉", "#f7d9dc", "#ffffff", "#e9929b", "#ffffff", "#a8595a", "#f0b8bd", "#fff7f7", listOf("#a8d8e8", "#f2cf6b", "#a9d49f", "#e9a7b7", "#f2cf6b"), "#9c5b5e", "#a8595a"),
        "mint" to PosterTheme("薄荷绿", "#d7ece4", "#ffffff", "#7fbfa8", "#ffffff", "#2f6b58", "#bfe0d3", "#f6fcf9", listOf("#a9d9c4", "#f0d78c", "#9fc9e8", "#e5b6c8", "#b8d9a8"), "#37695a", "#2f6b58"),
        "cream" to PosterTheme("奶油黄", "#fdf0d5", "#ffffff", "#e9b872", "#ffffff", "#8a6224", "#f0dcb0", "#fffcf4", listOf("#f3d59a", "#e9c46a", "#cbdba4", "#eec7b4", "#f3d59a"), "#8a6224", "#8a6224"),
        "lavender" to PosterTheme("薰衣草", "#e6dff2", "#ffffff", "#a48fd0", "#ffffff", "#5c4a80", "#d6c9ea", "#faf8ff", listOf("#c9bcea", "#f0cfa0", "#b6d3ea", "#e7bcd4", "#c9bcea"), "#5c4a80", "#5c4a80"),
        "night" to PosterTheme("深夜高级", "#111419", "#181c24", "#c9a86a", "#f2ead9", "#e9e3d6", "#2b313d", "#1d222b", listOf("#2a303c"), "#f2ead9", "#c9a86a"),
        "mono" to PosterTheme("极简留白", "#ffffff", "#ffffff", "#111418", "#111418", "#111418", "#e8e8e8", "#fbfbfb", listOf("#f1f2f4"), "#111418", "#111418"),
        "ink" to PosterTheme("国风宣纸", "#f4efe4", "#fffdf7", "#b08d6a", "#2b2b2b", "#3c3a36", "#ded3bf", "#faf6ec", listOf("#c9b79c", "#d8c9ad", "#bfae94", "#cdbda2", "#c9b79c"), "#4a4139", "#8b3a2f"),
        "ocean" to PosterTheme("科技蓝", "#0b1626", "#101d30", "#4fb8e8", "#bfe9ff", "#dbeaf8", "#1d3350", "#132339", listOf("#16304d"), "#bfe9ff", "#4fb8e8")
    )

    val STYLES: Map<String, PosterStyle> = linkedMapOf(
        "sakura" to PosterStyle("樱花手绘", "card", "sakura", true),
        "cream" to PosterStyle("奶油暖调", "card", "cream", true),
        "ink" to PosterStyle("国风宣纸", "card", "ink", true),
        "table" to PosterStyle("简洁表格", "table", "sakura", false),
        "mint" to PosterStyle("薄荷清爽", "table", "mint", false),
        "minimal" to PosterStyle("极简留白", "minimal", "mono", false),
        "elegant" to PosterStyle("高级深色", "elegant", "night", false),
        "ocean" to PosterStyle("科技蓝", "elegant", "ocean", false),
        "custom" to PosterStyle("自定义", "custom", "sakura", false)
    )

    private fun c(hex: String): Int = try { Color.parseColor(hex) } catch (e: Exception) { Color.GRAY }

    private fun themeOf(cfg: PosterConfig): PosterTheme {
        val style = STYLES[cfg.style]
        val key = style?.palette ?: cfg.theme
        return THEMES[key] ?: THEMES["sakura"]!!
    }

    private fun paint(color: Int, size: Float, bold: Boolean = false, align: Paint.Align = Paint.Align.CENTER): Paint {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = color
        p.textSize = size
        p.textAlign = align
        p.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
        return p
    }

    private fun roundRect(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, p: Paint) {
        canvas.drawRoundRect(l, t, r, b, rad, rad, p)
    }

    private fun spaced(canvas: Canvas, text: String, cx: Float, cy: Float, gap: Float, p: Paint) {
        val chars = text.toCharArray()
        var total = 0f
        for (ch in chars) total += p.measureText(ch.toString()) + gap
        total -= gap
        var x = cx - total / 2
        val oldAlign = p.textAlign
        p.textAlign = Paint.Align.LEFT
        for (ch in chars) {
            canvas.drawText(ch.toString(), x, cy, p)
            x += p.measureText(ch.toString()) + gap
        }
        p.textAlign = oldAlign
    }

    fun render(cfg: PosterConfig, width: Int = W, height: Int = H): Bitmap {
        val style = STYLES[cfg.style]
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val scaled = width != W || height != H
        when (style?.layout) {
            "table" -> drawTable(canvas, cfg, themeOf(cfg))
            "minimal" -> drawMinimal(canvas, cfg)
            "elegant" -> drawElegant(canvas, cfg, themeOf(cfg))
            "custom" -> drawCustom(canvas, cfg)
            else -> drawCard(canvas, cfg, themeOf(cfg))
        }
        return if (!scaled) bmp else Bitmap.createScaledBitmap(bmp, width, height, true)
    }

    fun renderTimeTable(cfg: PosterConfig): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawTimeTable(canvas, cfg, themeOf(cfg))
        return bmp
    }

    fun renderMix(cfg: PosterConfig): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawMix(canvas, cfg, themeOf(cfg))
        return bmp
    }

    /* ---------------- 手绘卡片 ---------------- */
    private fun drawCard(canvas: Canvas, cfg: PosterConfig, th: PosterTheme) {
        canvas.drawColor(c(if (cfg.decor) th.bg else th.bg))
        if (cfg.decor) {
            // 装饰只用简单几何图形，不放 emoji 字符
            val deco = Paint(Paint.ANTI_ALIAS_FLAG)
            deco.color = Color.argb(36, Color.red(c(th.cloud)), Color.green(c(th.cloud)), Color.blue(c(th.cloud)))
            canvas.drawCircle(250f, 200f, 96f, deco)
            canvas.drawCircle(330f, 172f, 66f, deco)
            deco.color = Color.argb(30, 90, 160, 90)
            canvas.drawCircle(1370f, 250f, 70f, deco)
        }
        // 白纸
        val paper = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c(th.card)
            setShadowLayer(24f, 0f, 10f, Color.argb(40, 120, 90, 95))
        }
        roundRect(canvas, 90f, 200f, 1510f, 1100f, 44f, paper)

        // 标题云
        val cloud = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.cloud) }
        roundRect(canvas, 300f, 70f, 1300f, 190f, 60f, cloud)
        val title = paint(c(th.title), 96f, true)
        spaced(canvas, cfg.title, 800f, 142f, 10f, title)

        val left = 150f; val top = 300f; val right = 1450f; val bottom = 1020f
        val labelW = 150f; val colW = (right - left - labelW) / 5f; val headH = 76f; val rowH = (bottom - top - headH) / 8f
        val days = listOf("星期一", "星期二", "星期三", "星期四", "星期五")
        for (d in 0 until 5) {
            val x0 = left + labelW + d * colW
            roundRect(canvas, x0 + 6f, top + 8f, x0 + colW - 6f, top + headH, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.heads[d % th.heads.size]) })
            spaced(canvas, days[d], x0 + colW / 2, top + headH / 2 + 10f, 10f, paint(c("#ffffff"), 34f, true))
        }
        spaced(canvas, "节 次", left + labelW / 2, top + headH / 2 + 10f, 8f, paint(c(th.ink), 34f, true))

        val names = listOf("第一节", "第二节", "第三节", "第四节", "第五节", "第六节", "第七节", "第八节")
        for (r in 0 until 8) {
            val ry = top + headH + r * rowH
            if (r % 2 == 1) canvas.drawRect(left, ry, right, ry + rowH, Paint().apply { color = c(th.rowAlt) })
            canvas.drawLine(left, ry, right, ry, Paint().apply { color = c(th.line); strokeWidth = 3f })
            spaced(canvas, names[r], left + labelW / 2, ry + rowH / 2 + 12f, 6f, paint(c(th.ink), 34f, true))
            for (col in 0 until 5) {
                val label = cfg.grid.getOrNull(col)?.getOrNull(r)
                if (!label.isNullOrEmpty()) {
                    spaced(canvas, label, left + labelW + col * colW + colW / 2, ry + rowH / 2 + 14f, 10f, paint(c(th.text), 40f, true))
                }
            }
        }
        val line = Paint().apply { color = c(th.line); strokeWidth = 3f }
        for (i in 0..5) {
            val lx = left + labelW + i * colW
            canvas.drawLine(lx, top, lx, bottom, line)
        }
        canvas.drawLine(left, bottom, right, bottom, line)

        val footer = paint(Color.argb(220, 255, 255, 255), 30f)
        canvas.drawText(cfg.footer, W / 2f, H - 42f, footer)
    }

    /* ---------------- 简洁表格 ---------------- */
    private fun drawTable(canvas: Canvas, cfg: PosterConfig, th: PosterTheme) {
        canvas.drawColor(Color.WHITE)
        canvas.drawRect(0f, 0f, W.toFloat(), 190f, Paint().apply { color = c(th.bg) })
        canvas.drawText(cfg.title.replace(" ", ""), 96f, 105f, paint(c(th.text), 66f, true, Paint.Align.LEFT))
        canvas.drawText(cfg.footer, 98f, 156f, paint(Color.argb(160, 60, 50, 60), 28f, false, Paint.Align.LEFT))

        val left = 96f; val right = W - 96f; val top = 268f; val bottom = H - 132f
        val labelW = 170f; val colW = (right - left - labelW) / 5f; val headH = 96f; val rowH = (bottom - top - headH) / 8f
        val days = listOf("星期一", "星期二", "星期三", "星期四", "星期五")
        val names = listOf("第一节", "第二节", "第三节", "第四节", "第五节", "第六节", "第七节", "第八节")
        canvas.drawRect(left, top, right, top + headH, Paint().apply { color = c("#f7f9fd") })
        canvas.drawText("节 次", left + labelW / 2, top + headH / 2 + 10f, paint(c("#31405c"), 30f, true))
        for (d in 0 until 5) {
            val hx = left + labelW + d * colW
            val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.heads[d % th.heads.size]); alpha = 217 }
            canvas.drawRect(hx + 2, top + 8, hx + colW - 2, top + headH - 2, hp)
            canvas.drawText(days[d], hx + colW / 2, top + headH / 2 + 10f, paint(Color.WHITE, 30f, true))
        }
        for (r in 0 until 8) {
            val ry = top + headH + r * rowH
            if (r % 2 == 1) canvas.drawRect(left, ry, right, ry + rowH, Paint().apply { color = c("#fafcff") })
            canvas.drawText(names[r], left + labelW / 2, ry + rowH / 2 + 10f, paint(c("#31405c"), 28f, true))
            for (col in 0 until 5) {
                val label = cfg.grid.getOrNull(col)?.getOrNull(r) ?: continue
                canvas.drawText(label, left + labelW + col * colW + colW / 2, ry + rowH / 2 + 13f, paint(c("#2b3550"), 38f))
            }
        }
        val line = Paint().apply { color = c("#e3e8f2"); strokeWidth = 2f }
        for (i in 0..8) {
            val y = top + headH + i * rowH
            canvas.drawLine(left, y, right, y, line)
        }
        canvas.drawLine(left, top, left, bottom, line)
        for (j in 0..5) {
            val x = left + labelW + j * colW
            canvas.drawLine(x, if (j == 0) top else top + headH, x, bottom, line)
        }
        canvas.drawLine(left, top, right, top, line)
    }

    private fun drawMinimal(canvas: Canvas, cfg: PosterConfig) {
        canvas.drawColor(Color.WHITE)
        canvas.drawText("课程表", 110f, 160f, paint(c("#111418"), 74f, true, Paint.Align.LEFT))
        canvas.drawText(cfg.footer.replace(" · ", "   "), 112f, 206f, paint(c("#949bab"), 26f, false, Paint.Align.LEFT))
        canvas.drawText("第 ${cfg.week} 周", 1490f, 150f, paint(c("#111418"), 24f, false, Paint.Align.RIGHT))
        gridBox(canvas, cfg, 110f, 1490f, 270f, 1030f, 170f, 84f, c("#111418"), c("#e8e8e8"))
        canvas.drawText("青禾课程表", 110f, 1110f, paint(c("#b7bdc9"), 22f, false, Paint.Align.LEFT))
    }

    private fun drawElegant(canvas: Canvas, cfg: PosterConfig, th: PosterTheme) {
        canvas.drawColor(c(th.bg))
        val gold = Paint().apply { color = c(th.accent); strokeWidth = 2f; alpha = 128 }
        canvas.drawLine(110f, 96f, 470f, 96f, gold)
        canvas.drawLine(1130f, 96f, 1490f, 96f, gold)
        spaced(canvas, "课 程 表", W / 2f, 110f, 22f, paint(c(th.title), 66f, false))
        canvas.drawText(cfg.footer, W / 2f, 180f, paint(c(th.accent), 22f))
        gridBox(canvas, cfg, 130f, 1470f, 250f, 1020f, 160f, 86f, c(th.accent), c(th.line), textColor = c(th.text), rowAlt = c(th.rowAlt))
        canvas.drawText("QINGHE · TIMETABLE", 130f, 1105f, paint(c("#5c6673"), 20f, false, Paint.Align.LEFT))
    }

    /** 通用网格（极简 / 高级共用） */
    private fun gridBox(
        canvas: Canvas, cfg: PosterConfig, left: Float, right: Float, top: Float, bottom: Float,
        labelW: Float, headH: Float, headColor: Int, lineColor: Int,
        textColor: Int = c("#111418"), rowAlt: Int? = null
    ) {
        val colW = (right - left - labelW) / 5f
        val rowH = (bottom - top - headH) / 8f
        val days = listOf("星期一", "星期二", "星期三", "星期四", "星期五")
        val names = listOf("第一节", "第二节", "第三节", "第四节", "第五节", "第六节", "第七节", "第八节")
        canvas.drawText("节 次", left + labelW / 2, top + headH / 2 + 10f, paint(headColor, 26f, true))
        for (d in 0 until 5) {
            canvas.drawText(days[d], left + labelW + d * colW + colW / 2, top + headH / 2 + 10f, paint(headColor, 26f, true))
        }
        for (r in 0 until 8) {
            val ry = top + headH + r * rowH
            if (rowAlt != null && r % 2 == 1) canvas.drawRect(left, ry, right, ry + rowH, Paint().apply { color = rowAlt })
            canvas.drawText(names[r], left + labelW / 2, ry + rowH / 2 + 9f, paint(c("#7c8494"), 24f))
            for (col in 0 until 5) {
                val label = cfg.grid.getOrNull(col)?.getOrNull(r) ?: continue
                canvas.drawText(label, left + labelW + col * colW + colW / 2, ry + rowH / 2 + 13f, paint(textColor, 36f))
            }
        }
        val line = Paint().apply { color = lineColor; strokeWidth = 2f }
        for (i in 0..8) {
            val y = top + headH + i * rowH
            canvas.drawLine(left, y, right, y, line)
        }
        for (j in 0..5) {
            val x = left + labelW + j * colW
            canvas.drawLine(x, top, x, bottom, line)
        }
        canvas.drawLine(left, top, right, top, line)
    }

    private fun drawCustom(canvas: Canvas, cfg: PosterConfig) {
        val cs = cfg.custom
        val pal = PosterTheme(
            "自定义", cs.bg, cs.card, cs.head, "#ffffff", cs.text,
            "#dddddd", "#ffffff", listOf(cs.head), cs.text, cs.head
        )
        when (cs.layout) {
            "table" -> drawTable(canvas, cfg, pal)
            "minimal" -> drawMinimal(canvas, cfg)
            "elegant" -> drawElegant(canvas, cfg, pal)
            else -> drawCard(canvas, cfg.copy(style = "custom"), pal)
        }
    }

    /* ---------------- 时刻表 ---------------- */
    private fun drawTimeTable(canvas: Canvas, cfg: PosterConfig, th: PosterTheme) {
        // 跟随所选海报主题：底色、表头色块、文字色都从主题取，避免「选了樱花手绘却还是普通白表」
        canvas.drawColor(c(th.card))
        canvas.drawRect(0f, 0f, W.toFloat(), 190f, Paint().apply { color = c(th.bg) })
        if (cfg.decor) {
            val bubble = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.cloud); alpha = 70 }
            canvas.drawCircle(1220f, 90f, 54f, bubble)
            canvas.drawCircle(1360f, 130f, 34f, bubble)
            canvas.drawCircle(1290f, 50f, 24f, bubble)
        }
        canvas.drawText("时刻表", 96f, 112f, paint(c(th.ink), 66f, true, Paint.Align.LEFT))
        canvas.drawText(cfg.footer, 98f, 160f, paint(c(th.ink), 26f, false, Paint.Align.LEFT))
        val periods = cfg.periods
        val left = 110f; val right = W - 110f; val top = 260f; val bottom = H - 120f
        val headH = 76f; val rowH = Math.min(96f, (bottom - top - headH) / Math.max(periods.size, 1))
        val cols = listOf("节次", "开始", "结束", "时长")
        val colW = (right - left) / 4f
        val headColors = th.heads
        cols.forEachIndexed { i, s ->
            val x0 = left + colW * i
            roundRect(canvas, x0 + 4f, top + 4f, x0 + colW - 4f, top + headH - 4f, 26f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(headColors[i % headColors.size]) })
            canvas.drawText(s, x0 + colW / 2, top + headH / 2 + 10f, paint(Color.WHITE, 28f, true))
        }
        periods.forEachIndexed { i, p ->
            val y = top + headH + i * rowH
            if (i % 2 == 1) canvas.drawRect(left, y, right, y + rowH, Paint().apply { color = c(th.rowAlt) })
            val mins = com.qinghe.timetable.data.hm(p.end) - com.qinghe.timetable.data.hm(p.start)
            val row = listOf(p.label, p.start, p.end, if (mins > 0) "$mins 分钟" else "—")
            row.forEachIndexed { ci, v ->
                canvas.drawText(v, left + colW * ci + colW / 2, y + rowH / 2 + 10f, paint(c(th.text), if (i == 0) 30f else 28f))
            }
        }
        val line = Paint().apply { color = c(th.line); strokeWidth = 2f }
        for (i in 0..periods.size + 1) {
            val yy = top + headH + i * rowH
            canvas.drawLine(left, yy, right, yy, line)
        }
        for (j in 0..4) {
            val xx = left + colW * j
            canvas.drawLine(xx, top, xx, bottom, line)
        }
        canvas.drawLine(left, top, right, top, line)
        canvas.drawText("青禾课程表", right, H - 70f, paint(c(th.ink), 22f, false, Paint.Align.RIGHT))
    }

    /* ---------------- 混合 ---------------- */
    private fun drawMix(canvas: Canvas, cfg: PosterConfig, th: PosterTheme) {
        canvas.drawColor(c(th.bg))
        roundRect(canvas, 380f, 60f, 1220f, 180f, 60f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.cloud) })
        canvas.drawText(cfg.title.replace(" ", ""), 800f, 140f, paint(c(th.title), 62f, true))
        val card = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c(th.card); setShadowLayer(18f, 0f, 8f, Color.argb(40, 120, 90, 95))
        }
        roundRect(canvas, 80f, 220f, 1520f, 1100f, 40f, card)
        val periods = cfg.periods
        val left = 120f; val right = 1480f; val top = 280f
        val labelW = 130f; val timeW = 220f; val headH = 72f
        val rowH = Math.min(88f, (H - 380 - top - headH) / Math.max(periods.size, 1))
        val colW = (right - left - labelW - timeW) / 5f
        canvas.drawText("节次", left + labelW / 2, top + headH / 2 + 10f, paint(c(th.text), 26f, true))
        canvas.drawText("上课时间", left + labelW + timeW / 2, top + headH / 2 + 10f, paint(c(th.text), 26f, true))
        listOf("一", "二", "三", "四", "五").forEachIndexed { i, d ->
            roundRect(canvas, left + labelW + timeW + i * colW + 4, top + 12f, left + labelW + timeW + (i + 1) * colW - 4, top + headH - 8f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.heads[i % th.heads.size]) })
            canvas.drawText("周$d", left + labelW + timeW + i * colW + colW / 2, top + headH / 2 + 10f, paint(Color.WHITE, 26f, true))
        }
        periods.forEachIndexed { r, p ->
            val ry = top + headH + r * rowH
            if (r % 2 == 1) canvas.drawRect(left, ry, right, ry + rowH, Paint().apply { color = c(th.rowAlt) })
            canvas.drawText(p.label, left + labelW / 2, ry + rowH / 2 + 9f, paint(c(th.ink), 24f, true))
            canvas.drawText("${p.start}–${p.end}", left + labelW + timeW / 2, ry + rowH / 2 + 8f, paint(c(th.ink), 22f))
            for (col in 0 until 5) {
                val label = cfg.grid.getOrNull(col)?.getOrNull(r) ?: continue
                canvas.drawText(label, left + labelW + timeW + col * colW + colW / 2, ry + rowH / 2 + 10f, paint(c(th.text), 28f))
            }
        }
        val line = Paint().apply { color = c(th.line); strokeWidth = 2f }
        for (i in 0..periods.size) {
            val y = top + headH + i * rowH
            canvas.drawLine(left, y, right, y, line)
        }
        canvas.drawLine(left, top, right, top, line)
        canvas.drawLine(left, top + headH, right, top + headH, line)
        listOf(left, left + labelW, left + labelW + timeW).forEach { x ->
            canvas.drawLine(x, top, x, H - 200f, line)
        }
        canvas.drawText(cfg.footer, 800f, H - 60f, paint(c("#9aa5bb"), 22f))
    }

    /* ---------------- 分享卡（二维码） ---------------- */
    fun renderShareCard(cfg: PosterConfig, shareDay: Int, shareRows: List<Pair<String, String>>, shareTimes: List<String>, qrMatrix: List<BooleanArray>?): Bitmap {
        val th = themeOf(cfg)
        val width = 1080; val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(c(th.bg))
        canvas.drawText("课 程 表", 80f, 150f, paint(c(th.text), 64f, true, Paint.Align.LEFT))
        canvas.drawText(cfg.footer, 82f, 200f, paint(c(th.accent), 28f, false, Paint.Align.LEFT))
        roundRect(canvas, 60f, 250f, width - 60f, 810f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.card) })
        val rowH = (560f - 110f) / Math.max(shareRows.size, 1)
        shareRows.forEachIndexed { i, (slot, name) ->
            val y = 250f + 74f + i * rowH
            canvas.drawText(slot, 110f, y, paint(c(th.accent), 26f, true, Paint.Align.LEFT))
            canvas.drawText(name, 220f, y, paint(c(th.text), 34f, true, Paint.Align.LEFT))
            canvas.drawText(shareTimes.getOrElse(i) { "" }, width - 110f, y, paint(c("#8b94a6"), 24f, false, Paint.Align.RIGHT))
        }
        if (shareRows.isEmpty()) {
            canvas.drawText("今天没有课", width / 2f, 530f, paint(c("#8b94a6"), 28f))
        }
        val qsize = 300f; val qx = (width - qsize) / 2f; val qy = 880f
        roundRect(canvas, qx - 26f, qy - 26f, qx + qsize + 26f, qy + qsize + 26f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        if (qrMatrix != null && qrMatrix.isNotEmpty()) {
            val size = qrMatrix.size
            val cell = qsize / size
            val qp = Paint().apply { color = c("#111418") }
            for (r in 0 until size) for (col in 0 until size) {
                if (qrMatrix[r][col]) canvas.drawRect(qx + col * cell, qy + r * cell, qx + col * cell + cell + 0.6f, qy + r * cell + cell + 0.6f, qp)
            }
        }
        canvas.drawText("扫码查看课程表", width / 2f, qy + qsize + 76f, paint(c(th.text), 26f))
        canvas.drawText("青禾课程表 · 离线可用", width / 2f, height - 60f, paint(c("#9aa3b2"), 22f))
        return bmp
    }

    /* ---------------- 壁纸 ---------------- */
    fun renderWallpaper(cfg: PosterConfig): Bitmap {
        val th = themeOf(cfg)
        val w = 1080; val h = 2400
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bg = android.graphics.LinearGradient(0f, 0f, 0f, h.toFloat(), c(th.bg), lerpWhite(c(th.bg), 0.45f), android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { shader = bg })
        val tp = paint(c(th.text), 150f, true); tp.alpha = 36
        canvas.drawText("课程表", w / 2f, 250f, tp)
        canvas.drawText(cfg.footer, w / 2f, 400f, paint(c(th.text), 52f, true))
        val left = 80f; val right = w - 80f; val top = 520f
        val labelW = 120f; val headH = 90f; val colW = (right - left - labelW) / 5f; val rowH = 128f
        listOf("一", "二", "三", "四", "五").forEachIndexed { d, s ->
            roundRect(canvas, left + labelW + d * colW + 4, top - headH, left + labelW + (d + 1) * colW - 4, top - 8f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.heads[d % th.heads.size]) })
            canvas.drawText(s, left + labelW + d * colW + colW / 2, top - headH / 2f - 4f, paint(Color.WHITE, 34f, true))
        }
        val rowLabels = listOf("一", "二", "三", "四", "五", "六", "七", "八")
        for (r in 0 until 8) {
            val ry = top + r * rowH
            if (r % 2 == 1) canvas.drawRect(left, ry, right, ry + rowH, Paint().apply { color = Color.argb(140, 255, 255, 255) })
            canvas.drawText(rowLabels[r], left + labelW / 2, ry + rowH / 2 + 10f, paint(c(th.text), 30f, true))
            for (col in 0 until 5) {
                val label = cfg.grid.getOrNull(col)?.getOrNull(r) ?: continue
                canvas.drawText(label, left + labelW + col * colW + colW / 2, ry + rowH / 2 + 10f, paint(c(th.text), 34f))
            }
        }
        val line = Paint().apply { color = Color.argb(90, 255, 255, 255); strokeWidth = 2f }
        for (i in 0..8) {
            val y = top + i * rowH
            canvas.drawLine(left, y, right, y, line)
        }
        canvas.drawText("青禾课程表", w / 2f, h - 120f, paint(Color.argb(204, 255, 255, 255), 28f))
        return bmp
    }

    private fun lerpWhite(color: Int, t: Float): Int {
        val r = (Color.red(color) + (255 - Color.red(color)) * t).toInt()
        val g = (Color.green(color) + (255 - Color.green(color)) * t).toInt()
        val b = (Color.blue(color) + (255 - Color.blue(color)) * t).toInt()
        return Color.rgb(r, g, b)
    }

    /* ---------------- 成绩单 ---------------- */
    fun renderReport(rows: List<List<String>>, cfg: PosterConfig): Bitmap {
        val th = themeOf(cfg)
        val w = 1600; val h = 1100
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        canvas.drawRect(0f, 0f, w.toFloat(), 170f, Paint().apply { color = c(th.bg) })
        canvas.drawText("成绩单", 90f, 108f, paint(c(th.text), 58f, true, Paint.Align.LEFT))
        canvas.drawText(cfg.footer, 92f, 146f, paint(Color.argb(153, 60, 50, 60), 26f, false, Paint.Align.LEFT))
        val cols = listOf("科目", "考试", "得分", "满分", "折算", "日期")
        val left = 90f; val right = w - 90f; val top = 240f
        val colW = (right - left) / cols.size
        val rowH = Math.min(72f, (h - top - 120f) / Math.max(rows.size + 1, 1))
        canvas.drawRect(left, top, right, top + rowH, Paint().apply { color = c("#f3f6fc") })
        cols.forEachIndexed { i, s -> canvas.drawText(s, left + colW * i + colW / 2, top + rowH / 2 + 10f, paint(c("#31405c"), 28f, true)) }
        rows.forEachIndexed { ri, row ->
            val y = top + rowH * (ri + 1)
            if (ri % 2 == 1) canvas.drawRect(left, y, right, y + rowH, Paint().apply { color = c("#fafcff") })
            row.forEachIndexed { ci, v -> canvas.drawText(v, left + colW * ci + colW / 2, y + rowH / 2 + 9f, paint(c("#2b3550"), 26f)) }
        }
        val line = Paint().apply { color = c("#e3e8f2"); strokeWidth = 2f }
        for (i in 0..rows.size + 1) {
            val yy = top + rowH * i
            canvas.drawLine(left, yy, right, yy, line)
        }
        return bmp
    }

    /* ---------------- 学期日历 ---------------- */
    fun renderCalendar(year: Int, month: Int, marks: Map<Int, String>, cfg: PosterConfig): Bitmap {
        val th = themeOf(cfg)
        val w = 1200; val h = 1500
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        canvas.drawRect(0f, 0f, w.toFloat(), 150f, Paint().apply { color = c(th.bg) })
        canvas.drawText("$year 年 $month 月", w / 2f, 95f, paint(c(th.text), 52f, true))
        val first = Calendar.getInstance()
        first.set(year, month - 1, 1, 0, 0, 0)
        val startDow = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7   // 周一=0
        val daysIn = first.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cellW = (w - 100f) / 7f; val cellH = 150f
        val head = listOf("一", "二", "三", "四", "五", "六", "日")
        head.forEachIndexed { i, s -> canvas.drawText(s, 50f + cellW * i + cellW / 2, 215f, paint(c("#8b94a6"), 30f, true)) }
        for (d in 1..daysIn) {
            val idx = startDow + d - 1
            val col = idx % 7; val row = idx / 7
            val x = 50f + col * cellW; val y = 230f + row * cellH
            roundRect(canvas, x + 6f, y + 6f, x + cellW - 6f, y + cellH - 6f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c("#f7f9fd") })
            canvas.drawText("$d", x + cellW / 2, y + 66f, paint(if (col >= 5) c("#b0b8c8") else c("#2b3550"), 34f, true))
            val ev = marks[d]
            if (!ev.isNullOrEmpty()) {
                roundRect(canvas, x + 14f, y + 86f, x + cellW - 14f, y + 120f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c(th.cloud) })
                canvas.drawText(ev.take(4), x + cellW / 2, y + 110f, paint(Color.WHITE, 20f))
            }
        }
        return bmp
    }

    /**
     * 课程网格的几何：[left, labelW, top, headH, colW, rowH]，按 1600×1200 坐标。
     * 供「海报图上直接点格子改科目」把点击位置映射回行列；时刻表 / 混合表没有 5×8 课程网格，返回 null。
     */
    fun gridGeometry(cfg: PosterConfig, width: Int = W, height: Int = H): FloatArray? {
        val layout = when (STYLES[cfg.style]?.layout) {
            "custom" -> cfg.custom.layout.ifEmpty { "card" }
            null -> "card"
            else -> STYLES[cfg.style]!!.layout
        }
        val left: Float
        val right: Float
        val top: Float
        val bottom: Float
        val labelW: Float
        val headH: Float
        when (layout) {
            "table" -> {
                left = 96f; right = W - 96f; top = 268f; bottom = H - 132f
                labelW = 170f; headH = 96f
            }
            "minimal" -> {
                left = 110f; right = 1490f; top = 270f; bottom = 1030f
                labelW = 170f; headH = 84f
            }
            "elegant" -> {
                left = 130f; right = 1470f; top = 250f; bottom = 1020f
                labelW = 160f; headH = 86f
            }
            else -> {
                left = 150f; right = 1450f; top = 300f; bottom = 1020f
                labelW = 150f; headH = 76f
            }
        }
        val sx = width.toFloat() / W
        val sy = height.toFloat() / H
        return floatArrayOf(
            left * sx, labelW * sx, top * sy, headH * sy,
            (right - left - labelW) / 5f * sx,
            (bottom - top - headH) / 8f * sy
        )
    }
}
