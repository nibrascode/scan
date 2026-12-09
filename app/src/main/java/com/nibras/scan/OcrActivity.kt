package com.nibras.scan

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.BackgroundColorSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nibras.scan.databinding.ActivityOcrBinding
import com.nibras.scan.ocr.ArabicText
import com.nibras.scan.ocr.OcrEngine
import com.nibras.scan.receipt.ReceiptParser
import com.nibras.scan.receipt.ReceiptsActivity
import com.nibras.scan.translate.TranslateActivity
import com.nibras.scan.util.FileUtils
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.Library
import com.nibras.scan.util.OcrIndexer
import com.nibras.scan.util.SettingsManager
import com.nibras.scan.util.SettingsManager.OcrLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Text recognition screen: Latin (Azerbaijani/English/Turkish…), Arabic with harakat, Cyrillic.
 * Copy, share, find-in-text, translate, and "add to receipts" when the text looks like a receipt.
 */
class OcrActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "extra_image_path"
        /** Whole-PDF mode: recognises every page and stores the searchable text. */
        const val EXTRA_PDF_PATH = "extra_pdf_path"
    }

    private lateinit var binding: ActivityOcrBinding
    private var imagePath: String? = null
    private var pdfPath: String? = null
    private var rawText: String = ""
    private var lang = OcrLanguage.LATIN
    private var job: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOcrBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.apply(binding.root, binding.headerOcr)
        if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) binding.btnBackOcr.scaleX = -1f
        binding.btnBackOcr.setOnClickListener { finish() }

        imagePath = intent.getStringExtra(EXTRA_IMAGE_PATH)
        pdfPath = intent.getStringExtra(EXTRA_PDF_PATH)
        if (imagePath == null && pdfPath == null) { finish(); return }

        binding.btnShareText.setOnClickListener { shareResult() }
        binding.btnCopyText.setOnClickListener { copyResultToClipboard() }
        binding.btnTranslate.setOnClickListener { translate() }
        binding.btnDocx.setOnClickListener { exportDocx() }
        binding.btnAddReceipt.setOnClickListener { addToReceipts() }
        binding.chipLangLatin.setOnClickListener { run(OcrLanguage.LATIN, true) }
        binding.chipLangArabic.setOnClickListener { run(OcrLanguage.ARABIC, true) }
        binding.chipLangCyrillic.setOnClickListener { run(OcrLanguage.CYRILLIC, true) }
        binding.chipHarakat.setOnClickListener {
            SettingsManager.setKeepHarakat(this, !SettingsManager.keepHarakat(this)); render()
        }
        binding.etFind.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render() }
            override fun afterTextChanged(s: Editable?) {}
        })
        run(SettingsManager.getOcrLanguage(this), false)
    }

    private fun showLoading(show: Boolean) {
        binding.progressOcr.visibility = if (show) View.VISIBLE else View.GONE
        binding.tvOcrStatus.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun run(l: OcrLanguage, force: Boolean) {
        lang = l
        binding.chipLangLatin.isSelected = l == OcrLanguage.LATIN
        binding.chipLangArabic.isSelected = l == OcrLanguage.ARABIC
        binding.chipLangCyrillic.isSelected = l == OcrLanguage.CYRILLIC
        val pdf = pdfPath?.let { File(it) }
        if (pdf != null && !force) {
            val cached = Library.ocrText(pdf)
            if (cached.isNotBlank()) { setText(cached); showLoading(false); return }
        }
        job?.cancel()
        showLoading(true)
        rawText = ""; binding.tvOcrResult.text = ""
        job = lifecycleScope.launch {
            val text = withContext(Dispatchers.Default) {
                runCatching {
                    if (pdf != null) {
                        SettingsManager.setOcrLanguage(this@OcrActivity, l)
                        OcrIndexer.index(this@OcrActivity, pdf)
                    } else {
                        val bmp = FileUtils.decodeSampled(imagePath!!, 2400) ?: return@runCatching null
                        try { OcrEngine.recognize(this@OcrActivity, bmp, l).text } finally { bmp.recycle() }
                    }
                }.getOrElse { e -> getString(R.string.ocr_error, e.message ?: "") }
            }
            showLoading(false)
            if (text == null) { binding.tvOcrResult.setText(R.string.import_failed); return@launch }
            setText(text)
        }
    }

    private fun setText(text: String) {
        rawText = text.trim()
        binding.chipHarakat.visibility = if (ArabicText.hasHarakat(rawText)) View.VISIBLE else View.GONE
        binding.bannerReceipt.visibility = if (ReceiptParser.looksLikeReceipt(rawText)) View.VISIBLE else View.GONE
        render()
    }

    /** Text as shown/copied: optionally without harakat. */
    private fun displayText(): String =
        if (SettingsManager.keepHarakat(this)) rawText else ArabicText.stripHarakat(rawText)

    private fun render() {
        if (rawText.isBlank()) { binding.tvOcrResult.setText(R.string.no_text_found); binding.tvFindCount.text = ""; return }
        val shown = displayText()
        binding.chipHarakat.isSelected = SettingsManager.keepHarakat(this)
        val q = binding.etFind.text?.toString()?.trim().orEmpty()
        if (q.isEmpty()) { binding.tvOcrResult.text = shown; binding.tvFindCount.text = ""; return }
        // Match ignoring case, harakat and Azerbaijani dotless-i, highlight in the shown text.
        val span = SpannableString(shown)
        val (folded, map) = fold(shown)
        val needle = fold(q).first
        var count = 0
        var from = 0
        var first = -1
        while (needle.isNotEmpty()) {
            val i = folded.indexOf(needle, from)
            if (i < 0) break
            val s = map[i]; val e = if (i + needle.length < map.size) map[i + needle.length] else shown.length
            span.setSpan(BackgroundColorSpan(Color.argb(140, 255, 214, 0)), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (first < 0) first = s
            count++; from = i + needle.length
        }
        binding.tvOcrResult.text = span
        binding.tvFindCount.text = count.toString()
        if (first >= 0) binding.tvOcrResult.post {
            val layout = binding.tvOcrResult.layout ?: return@post
            binding.scrollOcr.smoothScrollTo(0, layout.getLineTop(layout.getLineForOffset(first)))
        }
    }

    /** Lower-cases and drops combining marks, returning a map from folded index -> original index. */
    private fun fold(s: String): Pair<String, IntArray> {
        val sb = StringBuilder(); val map = ArrayList<Int>()
        s.forEachIndexed { i, c ->
            if (Character.getType(c) == Character.NON_SPACING_MARK.toInt() || c == '\u0640') return@forEachIndexed
            val l = when (c) { 'I', 'ı', 'İ' -> 'i'; 'Ə' -> 'ə'; else -> c.lowercaseChar() }
            sb.append(l); map.add(i)
        }
        return sb.toString() to map.toIntArray()
    }

    private fun translate() {
        val text = displayText()
        if (text.isBlank()) return
        startActivity(Intent(this, TranslateActivity::class.java)
            .putExtra(TranslateActivity.EXTRA_TEXT, text)
            .putExtra(TranslateActivity.EXTRA_SOURCE_HINT, when (lang) {
                OcrLanguage.ARABIC -> "ar"; OcrLanguage.CYRILLIC -> "ru"; else -> null
            }))
    }

    /** Editable Word file (RTL for Arabic, harakat kept as shown). Pro. */
    private fun exportDocx() {
        val text = displayText()
        if (text.isBlank()) { Toast.makeText(this, R.string.no_text_found, Toast.LENGTH_SHORT).show(); return }
        com.nibras.scan.billing.ProGate.require(this, com.nibras.scan.billing.ProFeature.DOCX) {
            lifecycleScope.launch {
                val f = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(cacheDir, "export_docx").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
                        File(dir, "Nibras_Scan_" + FileUtils.defaultDocumentName().substringAfter('_') + ".docx")
                            .also { com.nibras.scan.ocr.DocxWriter.write(it, null, text) }
                    }.getOrNull()
                }
                if (f == null) { Toast.makeText(this@OcrActivity, R.string.pdf_failed, Toast.LENGTH_LONG).show(); return@launch }
                val uri = FileUtils.shareUriFor(this@OcrActivity, f)
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = com.nibras.scan.ocr.DocxWriter.MIME; putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri("docx", uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }, getString(R.string.export_docx)))
            }
        }
    }

    private fun addToReceipts() {
        startActivity(Intent(this, ReceiptsActivity::class.java)
            .putExtra(ReceiptsActivity.EXTRA_TEXT, rawText)
            .putExtra(ReceiptsActivity.EXTRA_IMAGE, imagePath))
    }

    private fun shareResult() {
        val text = displayText()
        if (text.isBlank()) return
        startActivity(Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), getString(R.string.share)))
    }

    private fun copyResultToClipboard() {
        val text = displayText()
        if (text.isBlank()) return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Nibras Scan OCR", text))
        Toast.makeText(this, R.string.text_copied, Toast.LENGTH_SHORT).show()
    }
}
