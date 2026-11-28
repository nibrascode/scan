package com.nibras.scan.translate

import android.content.Context
import com.nibras.scan.ocr.ArabicText
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import java.io.File
import java.io.FileOutputStream

/**
 * On-device bilingual study PDF: original text and its translation on A4 pages,
 * with Noto fonts so Arabic (including harakat) and Azerbaijani render correctly.
 * Nothing is uploaded.
 */
object BilingualPdf {

    private const val PAGE_W = 595.27f
    private const val PAGE_H = 841.89f
    private const val MARGIN = 50f
    private const val BODY = 11f
    private const val LEADING = 15.5f
    private const val HEAD = 14f

    /** Word-wrap [text] so each returned line measures at most [maxWidth]. */
    fun wrap(text: String, widthOf: (String) -> Float, maxWidth: Float): List<String> {
        val out = ArrayList<String>()
        for (para in text.replace("\r\n", "\n").split("\n")) {
            if (para.isEmpty()) { out.add(""); continue }
            val line = StringBuilder()
            for (w in para.split(Regex("\\s+"))) {
                if (w.isEmpty()) continue
                val trial = if (line.isEmpty()) w else "$line $w"
                if (widthOf(trial) <= maxWidth || line.isEmpty()) {
                    if (line.isNotEmpty()) line.append(' ')
                    line.append(w)
                } else {
                    out.add(line.toString())
                    line.setLength(0)
                    line.append(w)
                }
            }
            if (line.isNotEmpty()) out.add(line.toString())
        }
        return out
    }

    fun write(
        context: Context,
        output: File,
        title: String,
        sourceLabel: String,
        sourceText: String,
        targetLabel: String,
        targetText: String,
    ) {
        val tmp = File(output.parentFile, output.name + ".tmp")
        PDDocument().use { doc ->
            val fonts: List<PDFont> = listOf("fonts/NotoSans-Regular.ttf", "fonts/NotoNaskhArabic-Regular.ttf").mapNotNull { path ->
                runCatching { context.assets.open(path).use { PDType0Font.load(doc, it, true) } }.getOrNull()
            }.ifEmpty { listOf(PDType1Font.HELVETICA) }

            fun fontFor(s: String): PDFont =
                fonts.firstOrNull { f -> runCatching { f.encode(s); true }.getOrDefault(false) } ?: fonts.first()

            fun rawLetters(s: String) = s.filter { it.isLetter() }

            fun width(s: String, size: Float): Float {
                if (s.isEmpty()) return 0f
                val show = if (ArabicText.isRtlWord(s.replace(" ", ""))) ArabicText.toVisualOrder(s) else s
                return runCatching { fontFor(show).getStringWidth(show) / 1000f * size }.getOrDefault(size * s.length * 0.5f)
            }

            val max = PAGE_W - 2 * MARGIN
            val blocks = listOf(
                Triple(sourceLabel, sourceText, HEAD),
                Triple(targetLabel, targetText, HEAD),
            )
            var page = PDPage(PDRectangle(PAGE_W, PAGE_H))
            doc.addPage(page)
            var cs = PDPageContentStream(doc, page)
            var y = PAGE_H - MARGIN

            fun newPage() {
                cs.close()
                page = PDPage(PDRectangle(PAGE_W, PAGE_H))
                doc.addPage(page)
                cs = PDPageContentStream(doc, page)
                y = PAGE_H - MARGIN
            }

            fun show(text: String, size: Float, heading: Boolean = false) {
                val letters = rawLetters(text)
                val rtl = ArabicText.isRtlWord(letters)
                val display = if (rtl) ArabicText.toVisualOrder(text) else text
                val font = fontFor(display)
                if (y < MARGIN + LEADING) newPage()
                val w = runCatching { font.getStringWidth(display) / 1000f * size }.getOrDefault(0f)
                val x = if (rtl) MARGIN + (max - w).coerceAtLeast(0f) else MARGIN
                cs.beginText()
                cs.setFont(font, size)
                cs.newLineAtOffset(x, y)
                cs.showText(display.take(2000))
                cs.endText()
                y -= if (heading) LEADING + 4f else LEADING
            }

            show(title, 16f, heading = true)
            y -= 6f
            for ((label, body, _) in blocks) {
                y -= 8f
                show(label, HEAD, heading = true)
                y -= 2f
                for (line in wrap(body, { width(it, BODY) }, max)) {
                    if (line.isEmpty()) { y -= LEADING / 2f; continue }
                    show(line, BODY)
                }
            }
            cs.close()
            FileOutputStream(tmp).use { doc.save(it) }
        }
        if (output.exists()) output.delete()
        if (!tmp.renameTo(output)) { tmp.copyTo(output, true); tmp.delete() }
    }
}
