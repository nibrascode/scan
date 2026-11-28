package com.nibras.scan.idcard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.nibras.scan.ocr.ArabicText
import com.nibras.scan.ocr.OcrWord

/**
 * ID card mode: front and back of an ID-1 card (85.6 × 54 mm – ID cards, driving licences,
 * bank cards) placed at real size on one A4 page, ready to print or send as a copy.
 */
object IdCardComposer {

    const val DPI = 250
    private fun mm(v: Double) = (v / 25.4 * DPI).toInt()
    val PAGE_W = mm(210.0)
    val PAGE_H = mm(297.0)
    val CARD_W = mm(85.6)
    val CARD_H = mm(54.0)

    /** Rects (page pixels) where the front and the back go. */
    fun slots(): Pair<Rect, Rect> {
        val left = (PAGE_W - CARD_W) / 2
        val gap = mm(20.0)
        val top = (PAGE_H - (CARD_H * 2 + gap)) / 2
        return Rect(left, top, left + CARD_W, top + CARD_H) to
            Rect(left, top + CARD_H + gap, left + CARD_W, top + CARD_H * 2 + gap)
    }

    fun compose(front: Bitmap, back: Bitmap?, label: String? = null): Bitmap {
        val page = Bitmap.createBitmap(PAGE_W, PAGE_H, Bitmap.Config.ARGB_8888)
        val c = Canvas(page)
        c.drawColor(Color.WHITE)
        val (a, b) = slots()
        val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        c.drawBitmap(landscape(front), null, a, p)
        back?.let { c.drawBitmap(landscape(it), null, b, p) }
        if (!label.isNullOrBlank()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(70, 40, 40, 40); textSize = mm(4.0).toFloat() }
            c.drawText(label, a.left.toFloat(), (PAGE_H - mm(12.0)).toFloat(), tp)
        }
        return page
    }

    /** Cards are landscape; rotate portrait captures. */
    private fun landscape(b: Bitmap): Bitmap {
        if (b.width >= b.height) return b
        val m = android.graphics.Matrix().apply { postRotate(90f) }
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    }

    /** Burns black boxes into the image (real redaction, the pixels are gone). */
    fun redact(src: Bitmap, boxes: List<RectF>): Bitmap {
        val out = src.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(out)
        val p = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
        val pad = maxOf(2f, out.width * 0.004f)
        boxes.forEach { r -> c.drawRect(r.left - pad, r.top - pad, r.right + pad, r.bottom + pad, p) }
        return out
    }
}

/** Decides which OCR words on an ID card are personal identifiers worth hiding. */
object Redactor {

    private val DATE = Regex("\\d{1,2}[./\\-]\\d{1,2}[./\\-]\\d{2,4}")

    fun isSensitive(raw: String): Boolean {
        val t = ArabicText.normalizeDigits(raw.trim())
        if (t.isEmpty()) return false
        if (t.contains("<<") || (t.length >= 20 && t.count { it == '<' } >= 2)) return true // MRZ lines
        if (DATE.containsMatchIn(t)) return true // birth / expiry dates
        val digits = t.count { it.isDigit() }
        if (digits >= 5) return true // document, personal and card numbers
        // Azerbaijani FIN (7 chars), passport numbers like AA1234567, mixed alnum codes.
        val alnum = t.filter { it.isLetterOrDigit() }
        if (alnum.length in 6..12 && digits >= 2 && alnum.any { it.isLetter() } && alnum.all { it.isUpperCase() || it.isDigit() }) return true
        return false
    }

    fun sensitiveBoxes(words: List<OcrWord>): List<RectF> = words.filter { isSensitive(it.text) }.map { RectF(it.box) }
}
