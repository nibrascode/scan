package com.nibras.scan.util

import android.content.Context
import com.nibras.scan.ocr.OcrEngine
import com.nibras.scan.ocr.OcrResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * Builds the searchable text of a PDF on the device (ML Kit Latin, Tesseract Arabic with
 * harakat, or Tesseract Cyrillic – whichever OCR language is chosen) and stores it beside the PDF.
 */
object OcrIndexer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Mutex()

    fun indexAsync(context: Context, pdf: File, onDone: (() -> Unit)? = null) {
        val app = context.applicationContext
        scope.launch {
            lock.withLock { runCatching { index(app, pdf) } }
            onDone?.let { launch(Dispatchers.Main) { it() } }
        }
    }

    /** Blocking; call off the main thread. Returns the recognised text. */
    fun index(context: Context, pdf: File): String {
        val result = recognizePages(context, pdf, SettingsManager.getOcrLanguage(context), 2000) { _, _ -> }
        val sb = StringBuilder()
        result.forEachIndexed { i, r ->
            if (result.size > 1) sb.append("— ").append(i + 1).append(" —\n")
            sb.append(r.text.trim()).append("\n\n")
        }
        val text = sb.toString().trim()
        if (pdf.exists()) Library.ocrFile(pdf).writeText(text)
        return text
    }

    /** Recognises every page (rendered at [maxDim]); [onPage] gets each rendered bitmap with its result before it is recycled. */
    fun recognizePages(
        context: Context, pdf: File, lang: SettingsManager.OcrLanguage, maxDim: Int,
        onPage: (android.graphics.Bitmap, OcrResult) -> Unit
    ): List<OcrResult> {
        val count = PdfTools.pageCount(pdf)
        val out = ArrayList<OcrResult>(count)
        for (i in 0 until count) {
            val bmp = PdfTools.renderPage(pdf, i, maxDim)
            try {
                val r = runCatching { OcrEngine.recognize(context, bmp, lang) }.getOrElse { OcrResult("", emptyList()) }
                onPage(bmp, r)
                out.add(r)
            } finally {
                if (!bmp.isRecycled) bmp.recycle()
            }
        }
        return out
    }
}
