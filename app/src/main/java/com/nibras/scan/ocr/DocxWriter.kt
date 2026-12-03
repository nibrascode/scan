package com.nibras.scan.ocr

import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Writes OCR text as an editable Word (.docx) file, fully on the device with no library: a .docx is a small zip of
 * XML parts. Arabic / Hebrew / Persian / Urdu paragraphs are written right-to-left (harakat are kept as-is), and the
 * "— 2 —" page markers produced by the OCR index become real page breaks.
 */
object DocxWriter {
    const val MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    private const val NS = "xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\""
    private val pageMarker = Regex("^[—–-]\\s*\\d+\\s*[—–-]$")

    fun write(dest: File, title: String?, text: String) {
        dest.parentFile?.mkdirs()
        ZipOutputStream(FileOutputStream(dest)).use { z ->
            fun part(name: String, body: String) {
                z.putNextEntry(ZipEntry(name)); z.write(body.toByteArray(Charsets.UTF_8)); z.closeEntry()
            }
            part("[Content_Types].xml", CONTENT_TYPES)
            part("_rels/.rels", RELS)
            part("word/_rels/document.xml.rels", DOC_RELS)
            part("word/styles.xml", STYLES)
            part("word/document.xml", documentXml(title, text))
        }
    }

    fun documentXml(title: String?, text: String): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><w:document ").append(NS).append("><w:body>")
        if (!title.isNullOrBlank()) sb.append(paragraph(title.trim(), heading = true))
        var firstPage = true
        for (raw in text.replace("\r\n", "\n").replace('\r', '\n').split('\n')) {
            val line = raw.trimEnd()
            if (pageMarker.matches(line.trim())) {
                if (!firstPage || sb.contains("<w:t")) sb.append("<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>")
                firstPage = false
                continue
            }
            sb.append(paragraph(line, heading = false))
        }
        sb.append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"1134\" w:right=\"1134\" w:bottom=\"1134\" w:left=\"1134\" w:header=\"708\" w:footer=\"708\" w:gutter=\"0\"/></w:sectPr>")
        sb.append("</w:body></w:document>")
        return sb.toString()
    }

    private fun paragraph(line: String, heading: Boolean): String {
        val clean = xmlSafe(line)
        val rtl = isRtl(clean)
        val ppr = StringBuilder("<w:pPr>")
        if (heading) ppr.append("<w:pStyle w:val=\"Title\"/>")
        if (rtl) ppr.append("<w:bidi/><w:jc w:val=\"left\"/>")   // with bidi, "left" means the leading (right) edge
        ppr.append("</w:pPr>")
        if (clean.isEmpty()) return "<w:p>$ppr</w:p>"
        val rpr = if (rtl) "<w:rPr><w:rtl/></w:rPr>" else ""
        return "<w:p>$ppr<w:r>$rpr<w:t xml:space=\"preserve\">${escape(clean)}</w:t></w:r></w:p>"
    }

    /** True when the first strong character is from an RTL script. */
    fun isRtl(s: String): Boolean {
        for (ch in s) {
            when (Character.getDirectionality(ch)) {
                Character.DIRECTIONALITY_RIGHT_TO_LEFT, Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return true
                Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return false
                else -> {}
            }
        }
        return false
    }

    private fun xmlSafe(s: String): String {
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val cp = s.codePointAt(i)
            val ok = cp == 0x9 || cp == 0xA || cp == 0xD || cp in 0x20..0xD7FF || cp in 0xE000..0xFFFD || cp in 0x10000..0x10FFFF
            if (ok) sb.appendCodePoint(cp)
            i += Character.charCount(cp)
        }
        return sb.toString().replace("\t", "    ")
    }

    private fun escape(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private const val CONTENT_TYPES = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
        "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
        "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
        "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
        "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>" +
        "<Override PartName=\"/word/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml\"/>" +
        "</Types>"

    private const val RELS = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>" +
        "</Relationships>"

    private const val DOC_RELS = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
        "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
        "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>" +
        "</Relationships>"

    private const val STYLES = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
        "<w:styles $NS>" +
        "<w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\" w:eastAsia=\"SimSun\" w:cs=\"Arial\"/>" +
        "<w:sz w:val=\"24\"/><w:szCs w:val=\"28\"/></w:rPr></w:rPrDefault>" +
        "<w:pPrDefault><w:pPr><w:spacing w:after=\"120\" w:line=\"276\" w:lineRule=\"auto\"/></w:pPr></w:pPrDefault></w:docDefaults>" +
        "<w:style w:type=\"paragraph\" w:default=\"1\" w:styleId=\"Normal\"><w:name w:val=\"Normal\"/></w:style>" +
        "<w:style w:type=\"paragraph\" w:styleId=\"Title\"><w:name w:val=\"Title\"/><w:basedOn w:val=\"Normal\"/>" +
        "<w:pPr><w:spacing w:after=\"240\"/></w:pPr><w:rPr><w:b/><w:sz w:val=\"36\"/><w:szCs w:val=\"36\"/></w:rPr></w:style>" +
        "</w:styles>"
}
