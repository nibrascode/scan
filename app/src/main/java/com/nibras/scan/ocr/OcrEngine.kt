package com.nibras.scan.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import com.nibras.scan.util.SettingsManager.OcrLanguage
import com.nibras.scan.util.TesseractHelper

/** One recognised word with its box in the coordinates of the bitmap that was recognised. */
data class OcrWord(val text: String, val box: Rect)

data class OcrResult(val text: String, val words: List<OcrWord>)

/**
 * Single entry point for on-device text recognition.
 *  - LATIN: ML Kit (bundled model) – Azerbaijani (ə ğ ı ö ş ü ç), Turkish, English, German, French…
 *  - ARABIC: Tesseract "best" LSTM model (ara+eng) – keeps harakat (fatha, kasra, damma, shadda, sukun, tanwin).
 *  - CYRILLIC: Tesseract (rus+eng) – Russian, and most Ukrainian/Kazakh letters.
 * Nothing is uploaded; all models ship inside the APK.
 */
object OcrEngine {

    /** Blocking. Call off the main thread. */
    fun recognize(context: Context, bitmap: Bitmap, lang: OcrLanguage): OcrResult = when (lang) {
        OcrLanguage.LATIN -> mlKit(bitmap)
        OcrLanguage.ARABIC -> tesseract(context, bitmap, "ara", true)
        OcrLanguage.CYRILLIC -> tesseract(context, bitmap, "rus", false)
    }

    private fun mlKit(bitmap: Bitmap): OcrResult {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            val r = Tasks.await(recognizer.process(InputImage.fromBitmap(bitmap, 0)))
            val words = r.textBlocks.flatMap { b -> b.lines.flatMap { l -> l.elements } }
                .mapNotNull { e -> e.boundingBox?.let { OcrWord(e.text, Rect(it)) } }
            OcrResult(r.text, words)
        } finally {
            recognizer.close()
        }
    }

    private fun tesseract(context: Context, source: Bitmap, primary: String, harakatFriendly: Boolean): OcrResult {
        if (!TesseractHelper.ensureLanguageAvailable(context, primary)) return OcrResult("", emptyList())
        val langs = if (TesseractHelper.ensureLanguageAvailable(context, "eng")) "$primary+eng" else primary
        // Small text (and especially small harakat) needs ~30px x-height; upscale low-res pages.
        val scale = upscaleFactor(source)
        val prepared = prepare(source, scale)
        val tess = TessBaseAPI()
        try {
            if (!tess.init(TesseractHelper.tessDataParentDir(context).absolutePath, langs)) return OcrResult("", emptyList())
            tess.setPageSegMode(TessBaseAPI.PageSegMode.PSM_AUTO)
            if (harakatFriendly) {
                // Keep tiny connected components (dots and diacritics) instead of treating them as noise.
                runCatching { tess.setVariable("textord_noise_rejwords", "0") }
                runCatching { tess.setVariable("textord_noise_rejrows", "0") }
            }
            runCatching { tess.setVariable("preserve_interword_spaces", "1") }
            tess.setImage(prepared)
            val text = tess.getUTF8Text() ?: ""
            val words = mutableListOf<OcrWord>()
            val it = tess.resultIterator
            if (it != null) {
                try {
                    it.begin()
                    do {
                        val w = it.getUTF8Text(TessBaseAPI.PageIteratorLevel.RIL_WORD) ?: continue
                        val r = it.getBoundingRect(TessBaseAPI.PageIteratorLevel.RIL_WORD)
                        if (w.isNotBlank()) words.add(OcrWord(w, Rect(
                            (r.left / scale).toInt(), (r.top / scale).toInt(),
                            (r.right / scale).toInt(), (r.bottom / scale).toInt())))
                    } while (it.next(TessBaseAPI.PageIteratorLevel.RIL_WORD))
                } finally {
                    it.delete()
                }
            }
            return OcrResult(text, words)
        } finally {
            runCatching { tess.recycle() }
            if (prepared !== source && !prepared.isRecycled) prepared.recycle()
        }
    }

    internal fun upscaleFactor(b: Bitmap): Float {
        val long = maxOf(b.width, b.height)
        return when {
            long < 1400 -> 2f
            long < 2000 -> 1.5f
            else -> 1f
        }
    }

    /** Grayscale + contrast stretch (keeps anti-aliased harakat; no hard binarisation). */
    private fun prepare(src: Bitmap, scale: Float): Bitmap {
        val w = (src.width * scale).toInt().coerceAtLeast(1)
        val h = (src.height * scale).toInt().coerceAtLeast(1)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val cm = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 1.25f
        val t = (-0.5f * contrast + 0.5f) * 255f
        cm.postConcat(ColorMatrix(floatArrayOf(
            contrast, 0f, 0f, 0f, t,
            0f, contrast, 0f, 0f, t,
            0f, 0f, contrast, 0f, t,
            0f, 0f, 0f, 1f, 0f)))
        val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(cm) }
        c.drawColor(android.graphics.Color.WHITE)
        c.save(); c.scale(scale, scale); c.drawBitmap(src, 0f, 0f, p); c.restore()
        return out
    }
}
