package com.nibras.scan.ocr

import android.content.Context
import android.graphics.Bitmap
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.state.RenderingMode
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Writes an image PDF with an invisible OCR text layer, so the PDF is selectable and
 * searchable in any viewer (Arabic with harakat, Azerbaijani, Cyrillic, Latin).
 * Fonts (Noto Sans + Noto Naskh Arabic, OFL) are bundled and embedded as subsets.
 */
class SearchablePdf(private val fontStreams: () -> List<InputStream>) {

    companion object {
        private const val LONG_SIDE_PT = 842f

        fun forContext(context: Context) = SearchablePdf {
            listOf("fonts/NotoSans-Regular.ttf", "fonts/NotoNaskhArabic-Regular.ttf").mapNotNull {
                runCatching { context.assets.open(it) }.getOrNull()
            }
        }
    }

    class PageInput(val image: Bitmap, val words: List<OcrWord>)

    fun write(pageCount: Int, output: File, jpegQuality: Int, provider: (Int) -> PageInput) {
        val tmp = File(output.parentFile, output.name + ".tmp")
        PDDocument().use { doc ->
            val fonts: List<PDFont> = fontStreams().mapNotNull { s ->
                s.use { runCatching { PDType0Font.load(doc, it, true) }.getOrNull() }
            }.ifEmpty { listOf(PDType1Font.HELVETICA) }
            for (i in 0 until pageCount) {
                val input = provider(i)
                val bmp = input.image
                try {
                    val s = LONG_SIDE_PT / maxOf(bmp.width, bmp.height)
                    val pw = bmp.width * s
                    val ph = bmp.height * s
                    val page = PDPage(PDRectangle(pw, ph))
                    doc.addPage(page)
                    val img = JPEGFactory.createFromImage(doc, bmp, jpegQuality.coerceIn(30, 100) / 100f)
                    PDPageContentStream(doc, page).use { cs ->
                        cs.drawImage(img, 0f, 0f, pw, ph)
                        for (w in input.words) writeWord(cs, fonts, w, s, ph)
                    }
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
            }
            FileOutputStream(tmp).use { doc.save(it) }
        }
        if (output.exists()) output.delete()
        if (!tmp.renameTo(output)) { tmp.copyTo(output, true); tmp.delete() }
    }

    private fun fontFor(fonts: List<PDFont>, text: String): PDFont? =
        fonts.firstOrNull { f -> runCatching { f.encode(text); true }.getOrDefault(false) }

    private fun writeWord(cs: PDPageContentStream, fonts: List<PDFont>, w: OcrWord, s: Float, pageH: Float) {
        val raw = w.text.trim()
        if (raw.isEmpty() || w.box.width() <= 0 || w.box.height() <= 0) return
        val text = if (ArabicText.isRtlWord(raw)) ArabicText.toVisualOrder(raw) else raw
        val font = fontFor(fonts, text) ?: return
        val boxW = w.box.width() * s
        val boxH = w.box.height() * s
        val size = (boxH * 0.85f).coerceIn(2f, 200f)
        val natural = runCatching { font.getStringWidth(text) / 1000f * size }.getOrDefault(0f)
        if (natural <= 0f) return
        cs.beginText()
        cs.setRenderingMode(RenderingMode.NEITHER)
        cs.setFont(font, size)
        cs.setHorizontalScaling((boxW / natural * 100f).coerceIn(10f, 1000f))
        // PDF origin is bottom-left; put the baseline ~20% above the box bottom.
        cs.newLineAtOffset(w.box.left * s, pageH - w.box.bottom * s + boxH * 0.2f)
        cs.showText(text)
        cs.endText()
    }
}
