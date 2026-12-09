package com.nibras.scan.idcard

import android.graphics.Bitmap
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.nibras.scan.R
import com.nibras.scan.capture.CaptureFlow
import com.nibras.scan.ocr.OcrEngine
import com.nibras.scan.tools.Ui
import com.nibras.scan.util.FileUtils
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.Library
import com.nibras.scan.util.PdfTools
import com.nibras.scan.util.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** ID card mode: front + back at real size on one A4 page, with optional (burned-in) redaction. */
class IdCardActivity : AppCompatActivity() {

    private val capture = CaptureFlow(this)
    private val images = arrayOfNulls<Bitmap>(2)
    private val views = arrayOfNulls<RedactView>(2)
    private val hints = arrayOfNulls<TextView>(2)
    private lateinit var progress: ProgressBar
    private lateinit var redactToggle: CheckBox
    private lateinit var redactHint: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val (root, header) = Ui.screen(this, getString(R.string.idcard_title))
        setContentView(root); InsetsUtil.apply(root, header)
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(24)) }
        scroll.addView(col); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        col.addView(TextView(this).apply {
            setText(R.string.idcard_intro); textSize = 13.5f; setTextColor(ContextCompat.getColor(context, R.color.gray_dark))
        })
        col.addView(TextView(this).apply {
            setText(R.string.idcard_disclaimer); textSize = 12.5f; setTypeface(typeface, Typeface.ITALIC)
            setTextColor(ContextCompat.getColor(context, R.color.gray_dark))
        }, Ui.lp(-1, -2).apply { topMargin = dp(8) })
        for (i in 0..1) {
            val card = Ui.card(this)
            card.addView(TextView(this).apply {
                setText(if (i == 0) R.string.idcard_front else R.string.idcard_back); setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue)); textSize = 15f
            })
            val rv = RedactView(this)
            views[i] = rv
            card.addView(rv, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            val hint = TextView(this).apply {
                setText(R.string.idcard_tap_to_capture); gravity = Gravity.CENTER; textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.gray_medium)); setPadding(0, dp(28), 0, dp(28))
                setBackgroundResource(R.drawable.bg_chip); alpha = 0.9f
                setTextColor(ContextCompat.getColor(context, R.color.white))
                setOnClickListener { shoot(i) }
            }
            hints[i] = hint
            card.addView(hint, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            card.addView(Ui.secondaryButton(this, getString(R.string.idcard_retake)) { shoot(i) }, LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(8) })
            col.addView(card, Ui.lp(-1, -2).apply { topMargin = dp(12) })
        }
        redactToggle = CheckBox(this).apply {
            setText(R.string.idcard_redact); textSize = 15f
            setOnCheckedChangeListener { _, on -> if (on) autoRedact() else views.forEach { it?.boxes?.clear(); it?.invalidate() }; updateHint() }
        }
        col.addView(redactToggle, Ui.lp(-1, -2).apply { topMargin = dp(12) })
        redactHint = TextView(this).apply {
            setText(R.string.idcard_redact_hint); textSize = 12.5f; setTextColor(ContextCompat.getColor(context, R.color.gray_medium))
        }
        col.addView(redactHint)
        progress = ProgressBar(this).apply { visibility = View.GONE }
        col.addView(progress, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(8) })
        col.addView(Ui.primaryButton(this, getString(R.string.idcard_create_pdf)) { createPdf() }, Ui.lp(-1, dp(50)).apply { topMargin = dp(14) })
        updateHint()
    }

    override fun onDestroy() {
        images.forEach { it?.recycle() }
        super.onDestroy()
    }

    private fun dp(v: Int) = Ui.dp(this, v)

    private fun updateHint() { redactHint.visibility = if (redactToggle.isChecked) View.VISIBLE else View.GONE }

    private fun shoot(i: Int) {
        capture.start(if (i == 0) R.string.idcard_front else R.string.idcard_back) { file ->
            lifecycleScope.launch {
                val bmp = withContext(Dispatchers.IO) { FileUtils.decodeSampled(file.absolutePath, 1800).also { file.delete() } }
                    ?: return@launch Toast.makeText(this@IdCardActivity, R.string.import_failed, Toast.LENGTH_SHORT).show()
                val landscape = if (bmp.height > bmp.width) {
                    Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, android.graphics.Matrix().apply { postRotate(90f) }, true).also { bmp.recycle() }
                } else bmp
                images[i]?.recycle()
                images[i] = landscape
                views[i]?.boxes?.clear()
                views[i]?.bitmap = landscape
                hints[i]?.visibility = View.GONE
                if (redactToggle.isChecked) autoRedact(i)
            }
        }
    }

    private fun autoRedact(only: Int? = null) {
        progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            for (i in 0..1) {
                if (only != null && i != only) continue
                val b = images[i] ?: continue
                val boxes = withContext(Dispatchers.Default) {
                    runCatching {
                        val words = OcrEngine.recognize(this@IdCardActivity, b, SettingsManager.OcrLanguage.LATIN).words
                        Redactor.sensitiveBoxes(words)
                    }.getOrDefault(emptyList())
                }
                views[i]?.boxes?.apply { clear(); addAll(boxes) }
                views[i]?.invalidate()
            }
            progress.visibility = View.GONE
        }
    }

    private fun createPdf() {
        val front = images[0]
        if (front == null) { Toast.makeText(this, R.string.idcard_need_front, Toast.LENGTH_SHORT).show(); return }
        progress.visibility = View.VISIBLE
        val redact = redactToggle.isChecked
        val boxes = views.map { v -> v?.boxes?.map { RectF(it) } ?: emptyList() }
        lifecycleScope.launch {
            val out = withContext(Dispatchers.Default) {
                runCatching {
                    val f = if (redact) IdCardComposer.redact(front, boxes[0]) else front
                    val b = images[1]?.let { if (redact) IdCardComposer.redact(it, boxes[1]) else it }
                    val page = IdCardComposer.compose(f, b)
                    if (f !== front) f.recycle()
                    if (b != null && b !== images[1]) b.recycle()
                    val dest = Library.uniqueFile(FileUtils.documentsDir(this@IdCardActivity), "ID_" + FileUtils.defaultDocumentName().substringAfter('_'))
                    PdfTools.writeJpegPdf(1, dest, 90) { page }
                    dest
                }.getOrNull()
            }
            progress.visibility = View.GONE
            if (out == null) Toast.makeText(this@IdCardActivity, R.string.pdf_failed, Toast.LENGTH_LONG).show()
            else {
                Toast.makeText(this@IdCardActivity, getString(R.string.saved_as, out.name), Toast.LENGTH_LONG).show()
                startActivity(android.content.Intent.createChooser(FileUtils.buildShareIntent(this@IdCardActivity, out), getString(R.string.share)))
                finish()
            }
        }
    }
}
