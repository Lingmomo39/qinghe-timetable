package com.qinghe.timetable.export

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** 导出：把课表输出成各种格式（xlsx / docx / doc / html / csv / pdf） */
object Exporter {

    private fun xmlEsc(s: String?): String =
        (s ?: "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&apos;")

    /** 与网页版一致的 6 列表格：节次 + 周一~周五，共 8 节 */
    fun gridRows(cfg: PosterConfig): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        rows.add(listOf("节次") + listOf("星期一", "星期二", "星期三", "星期四", "星期五"))
        val names = listOf("第一节", "第二节", "第三节", "第四节", "第五节", "第六节", "第七节", "第八节")
        for (r in 0 until 8) {
            val row = mutableListOf(names[r])
            for (col in 0 until 5) row.add(cfg.grid.getOrNull(col)?.getOrNull(r) ?: "")
            rows.add(row)
        }
        return rows
    }

    fun csv(cfg: PosterConfig): ByteArray {
        val text = buildString {
            append('\uFEFF')
            gridRows(cfg).forEachIndexed { i, row ->
                if (i > 0) append("\r\n")
                append(row.joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" })
            }
        }
        return text.toByteArray(Charsets.UTF_8)
    }

    fun doc(cfg: PosterConfig, th: PosterTheme): ByteArray {
        val rows = gridRows(cfg)
        val head = rows[0].joinToString("") {
            "<th style=\"background:${th.heads[0]};color:#fff;border:1px solid #ddd;padding:8px;font-size:14pt\">${xmlEsc(it)}</th>"
        }
        val body = rows.drop(1).joinToString("") { row ->
            "<tr>" + row.mapIndexed { i, v ->
                "<td style=\"border:1px solid #ddd;padding:8px;text-align:center;font-size:${if (i == 0) 12 else 14}pt\">${xmlEsc(v)}</td>"
            }.joinToString("") + "</tr>"
        }
        val html = "<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" xmlns:w=\"urn:schemas-microsoft-com:office:word\">" +
            "<head><meta charset=\"utf-8\"><title>${xmlEsc(cfg.title)}</title></head>" +
            "<body style=\"font-family:'PingFang SC',sans-serif\">" +
            "<h1 style=\"text-align:center;color:${th.text}\">${xmlEsc(cfg.title)}</h1>" +
            "<p style=\"text-align:center;color:#888\">${xmlEsc(cfg.footer)}</p>" +
            "<table cellspacing=\"0\" cellpadding=\"0\" style=\"border-collapse:collapse;width:100%\">" +
            "<tr>$head</tr>$body</table></body></html>"
        return html.toByteArray(Charsets.UTF_8)
    }

    fun html(cfg: PosterConfig, th: PosterTheme): ByteArray {
        val rows = gridRows(cfg)
        val head = rows[0].mapIndexed { i, t ->
            "<th style=\"background:${if (i == 0) th.text else th.heads[(i - 1) % th.heads.size]};color:#fff\">${xmlEsc(t)}</th>"
        }.joinToString("")
        val body = rows.drop(1).joinToString("") { row ->
            "<tr>" + row.joinToString("") { "<td>${xmlEsc(it)}</td>" } + "</tr>"
        }
        val html = "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"utf-8\">" +
            "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>${xmlEsc(cfg.title)}</title>" +
            "<style>body{font-family:'PingFang SC',sans-serif;background:${th.bg};margin:0;padding:24px}" +
            "h1{text-align:center;color:${th.text}}table{border-collapse:collapse;width:100%;max-width:900px;margin:0 auto;background:#fff;border-radius:16px;overflow:hidden}" +
            "th,td{border:1px solid #eee;padding:12px;text-align:center;color:#333}th{font-weight:600}</style></head><body>" +
            "<h1>${xmlEsc(cfg.title)}</h1><table><tr>$head</tr>$body</table></body></html>"
        return html.toByteArray(Charsets.UTF_8)
    }

    /** 用 ZipOutputStream 生成 xlsx（不依赖 POI，纯手写 OOXML） */
    fun xlsx(cfg: PosterConfig): ByteArray {
        val rows = gridRows(cfg)
        val sheet = StringBuilder(
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
                "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
                "<cols><col min=\"1\" max=\"1\" width=\"12\" customWidth=\"1\"/><col min=\"2\" max=\"6\" width=\"16\" customWidth=\"1\"/></cols><sheetData>"
        )
        rows.forEachIndexed { ri, row ->
            sheet.append("<row r=\"${ri + 1}\">")
            row.forEachIndexed { ci, cell ->
                val ref = ('A' + ci) + (ri + 1)
                sheet.append("<c r=\"$ref\" t=\"inlineStr\" s=\"${if (ri == 0) 1 else 0}\"><is><t>${xmlEsc(cell)}</t></is></c>")
            }
            sheet.append("</row>")
        }
        sheet.append("</sheetData></worksheet>")

        val styles = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
            "<fonts count=\"2\"><font><sz val=\"12\"/><name val=\"等线\"/></font><font><b/><sz val=\"12\"/><name val=\"等线\"/></font></fonts>" +
            "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill></fills>" +
            "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>" +
            "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>" +
            "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>" +
            "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/></cellXfs></styleSheet>"

        val wb = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
            "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
            "<sheets><sheet name=\"课程表\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>"
        val wbRels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
            "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>"
        val rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>"
        val ct = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
            "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
            "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/></Types>"

        return zip(
            listOf(
                "[Content_Types].xml" to ct.toByteArray(Charsets.UTF_8),
                "_rels/.rels" to rels.toByteArray(Charsets.UTF_8),
                "xl/workbook.xml" to wb.toByteArray(Charsets.UTF_8),
                "xl/_rels/workbook.xml.rels" to wbRels.toByteArray(Charsets.UTF_8),
                "xl/styles.xml" to styles.toByteArray(Charsets.UTF_8),
                "xl/worksheets/sheet1.xml" to sheet.toString().toByteArray(Charsets.UTF_8)
            )
        )
    }

    fun docx(cfg: PosterConfig): ByteArray {
        val rows = gridRows(cfg)
        val body = "<w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val=\"36\"/></w:rPr>" +
            "<w:t>${xmlEsc(cfg.title)}</w:t></w:r></w:p>" +
            "<w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr><w:r><w:rPr><w:color w:val=\"888888\"/><w:sz w:val=\"20\"/></w:rPr>" +
            "<w:t>${xmlEsc(cfg.footer)}</w:t></w:r></w:p>"
        val tbl = StringBuilder(
            "<w:tbl><w:tblPr><w:tblW w:w=\"5000\" w:type=\"pct\"/><w:tblBorders>" +
                "<w:top w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/>" +
                "<w:left w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/>" +
                "<w:bottom w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/>" +
                "<w:right w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/>" +
                "<w:insideH w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/>" +
                "<w:insideV w:val=\"single\" w:sz=\"6\" w:color=\"BBBBBB\"/></w:tblBorders></w:tblPr>"
        )
        rows.forEachIndexed { ri, row ->
            tbl.append("<w:tr>")
            row.forEach { cell ->
                tbl.append("<w:tc><w:tcPr><w:tcW w:w=\"1000\" w:type=\"dxa\"/></w:tcPr>" +
                    "<w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr><w:r>" +
                    (if (ri == 0) "<w:rPr><w:b/></w:rPr>" else "") +
                    "<w:t>${xmlEsc(cell)}</w:t></w:r></w:p></w:tc>")
            }
            tbl.append("</w:tr>")
        }
        tbl.append("</w:tbl>")
        val doc = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>" +
            body + tbl +
            "<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"1134\" w:right=\"1134\" w:bottom=\"1134\" w:left=\"1134\"/></w:sectPr>" +
            "</w:body></w:document>"
        val ct = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/></Types>"
        val rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/></Relationships>"
        return zip(
            listOf(
                "[Content_Types].xml" to ct.toByteArray(Charsets.UTF_8),
                "_rels/.rels" to rels.toByteArray(Charsets.UTF_8),
                "word/document.xml" to doc.toByteArray(Charsets.UTF_8)
            )
        )
    }

    private fun zip(files: List<Pair<String, ByteArray>>): ByteArray {
        val bo = ByteArrayOutputStream()
        ZipOutputStream(bo).use { zos ->
            files.forEach { (name, data) ->
                val e = ZipEntry(name)
                zos.putNextEntry(e)
                zos.write(data)
                zos.closeEntry()
            }
        }
        return bo.toByteArray()
    }

    /**
     * 把一张位图存成 PDF（单页，横向 842×595 pt，与网页版一致）。
     * 直接把 JPEG 作为 /DCTDecode 图像对象写进 PDF，避免依赖三方 PDF 库。
     */
    fun pdfFromBitmap(bmp: Bitmap, pageW: Float = 842f, pageH: Float = 595f): ByteArray {
        val jpeg = ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
        return jpegToPdf(jpeg, bmp.width, bmp.height, pageW, pageH)
    }

    fun jpegToPdf(jpeg: ByteArray, imgW: Int, imgH: Int, pw: Float, ph: Float): ByteArray {
        val out = ByteArrayOutputStream()
        val offsets = ArrayList<Int>()
        fun emit(s: String) { out.write(s.toByteArray(Charsets.ISO_8859_1)) }

        emit("%PDF-1.4\n")
        offsets.add(out.size()); emit("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        offsets.add(out.size()); emit("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n")
        offsets.add(out.size()); emit("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $pw $ph] " +
            "/Resources << /XObject << /Im0 5 0 R >> >> /Contents 4 0 R >>\nendobj\n")
        val content = "q $pw 0 0 $ph 0 0 cm /Im0 Do Q\n"
        offsets.add(out.size()); emit("4 0 obj\n<< /Length ${content.length} >>\nstream\n$content endstream\nendobj\n")
        offsets.add(out.size())
        emit("5 0 obj\n<< /Type /XObject /Subtype /Image /Width $imgW /Height $imgH " +
            "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${jpeg.size} >>\nstream\n")
        out.write(jpeg)
        emit("\nendstream\nendobj\n")

        val xrefPos = out.size()
        emit("xref\n0 6\n0000000000 65535 f \n")
        offsets.forEach { emit(String.format("%010d 00000 n \n", it)) }
        emit("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n$xrefPos\n%%EOF\n")
        return out.toByteArray()
    }
}
