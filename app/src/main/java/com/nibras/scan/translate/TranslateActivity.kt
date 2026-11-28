package com.nibras.scan.translate

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.nibras.scan.R
import com.nibras.scan.capture.CaptureFlow
import com.nibras.scan.ocr.OcrEngine
import com.nibras.scan.tools.Ui
import com.nibras.scan.util.FileUtils
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Scan-to-translate. Two engines:
 *  - Online (opt-in): Nibras Edge Function with an AI model – best quality, real Azerbaijani.
 *  - Offline: ML Kit on-device models – private, no internet after a one-time model download.
 * If online fails (no network / server off) it falls back to offline automatically.
 */
class TranslateActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TEXT = "text"
        const val EXTRA_SOURCE_HINT = "source_hint"
        /** Start by capturing a photo (home "Scan & translate" tool). */
        const val EXTRA_CAPTURE = "capture"
    }

    private val capture = CaptureFlow(this)
    private lateinit var input: EditText
    private lateinit var output: TextView
    private lateinit var note: TextView
    private lateinit var progress: ProgressBar
    private lateinit var srcSpinner: Spinner
    private lateinit var tgtSpinner: Spinner
    private lateinit var chipOnline: TextView
    private lateinit var chipOffline: TextView
    private var online = false
    private var sourceHint: String? = null
    private var ocrLang = SettingsManager.OcrLanguage.ARABIC

    private val langs = TranslateLangs.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val (root, header) = Ui.screen(this, getString(R.string.translate_title))
        setContentView(root)
        InsetsUtil.apply(root, header)

        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(24)) }
        scroll.addView(col)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        // Engine chips
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chipOnline = chip(getString(R.string.translate_online)) { chooseOnline() }
        chipOffline = chip(getString(R.string.translate_offline)) { setOnline(false) }
        chips.addView(chipOffline); chips.addView(chipOnline)
        col.addView(chips)
        col.addView(TextView(this).apply {
            setText(R.string.translate_engine_desc); setTextColor(ContextCompat.getColor(context, R.color.gray_medium)); textSize = 12.5f
            setPadding(dp(4), dp(6), dp(4), 0)
        })

        // Languages
        val names = listOf(getString(R.string.translate_auto)) + langs.map { it.second }
        srcSpinner = Spinner(this).apply { adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names) }
        tgtSpinner = Spinner(this).apply { adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, langs.map { it.second }) }
        val langRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        langRow.addView(srcSpinner, LinearLayout.LayoutParams(0, dp(52), 1f))
        langRow.addView(TextView(this).apply {
            text = "⇄"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
            contentDescription = getString(R.string.translate_swap)
            setOnClickListener { swap() }
        }, LinearLayout.LayoutParams(dp(48), dp(48)))
        langRow.addView(tgtSpinner, LinearLayout.LayoutParams(0, dp(52), 1f))
        col.addView(Ui.card(this).apply { addView(langRow) }, Ui.lp(-1, -2).apply { topMargin = dp(12) })

        input = EditText(this).apply {
            minLines = 5; gravity = Gravity.TOP or Gravity.START; textSize = 16f
            hint = getString(R.string.translate_input_hint); textDirection = View.TEXT_DIRECTION_ANY_RTL
            setBackgroundColor(Color.TRANSPARENT)
        }
        val inCard = Ui.card(this).apply { addView(input) }
        col.addView(inCard, Ui.lp(-1, -2).apply { topMargin = dp(12) })
        col.addView(Ui.secondaryButton(this, getString(R.string.translate_scan_photo)) { scanPhoto() }, Ui.lp(-1, dp(44)).apply { topMargin = dp(10) })

        col.addView(Ui.primaryButton(this, getString(R.string.translate)) { translate() }, Ui.lp(-1, dp(50)).apply { topMargin = dp(12) })
        progress = ProgressBar(this).apply { visibility = View.GONE }
        col.addView(progress, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(12) })

        note = TextView(this).apply { textSize = 12.5f; setTextColor(ContextCompat.getColor(context, R.color.note_amber)); visibility = View.GONE }
        output = TextView(this).apply {
            textSize = 17f; setTextIsSelectable(true); setTextColor(ContextCompat.getColor(context, R.color.gray_dark))
            textDirection = View.TEXT_DIRECTION_ANY_RTL; setLineSpacing(0f, 1.25f)
        }
        val outCard = Ui.card(this).apply {
            addView(TextView(context).apply {
                setText(R.string.translate_result); setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
            })
            addView(note); addView(output, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            val actions = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(Ui.secondaryButton(this@TranslateActivity, getString(R.string.copy_text)) { copy() }, LinearLayout.LayoutParams(0, dp(40), 1f))
            actions.addView(Ui.secondaryButton(this@TranslateActivity, getString(R.string.share)) { share() },
                LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginStart = dp(8) })
            addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        }
        col.addView(outCard, Ui.lp(-1, -2).apply { topMargin = dp(14) })

        // Defaults
        sourceHint = intent.getStringExtra(EXTRA_SOURCE_HINT)
        input.setText(intent.getStringExtra(EXTRA_TEXT).orEmpty())
        srcSpinner.setSelection(sourceHint?.let { h -> langs.indexOfFirst { it.first == h } + 1 }?.coerceAtLeast(0) ?: 0)
        val appLang = AppCompatDelegate.getApplicationLocales().get(0)?.language ?: resources.configuration.locales[0].language
        val target = SettingsManager.getTargetLanguage(this) ?: TranslateLangs.defaultTarget(appLang)
        tgtSpinner.setSelection(langs.indexOfFirst { it.first == target }.coerceAtLeast(0))
        tgtSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = SettingsManager.setTargetLanguage(this@TranslateActivity, langs[pos].first)
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        setOnline(SettingsManager.isOnlineTranslate(this) && OnlineTranslator.isConfigured())
        if (!OnlineTranslator.isConfigured()) chipOnline.alpha = 0.4f
        if (savedInstanceState == null && intent.getBooleanExtra(EXTRA_CAPTURE, false)) scanPhoto()
    }

    private fun dp(v: Int) = Ui.dp(this, v)

    private fun chip(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label; setBackgroundResource(R.drawable.bg_chip); setTextColor(Color.WHITE); textSize = 13.5f
        setPadding(dp(16), dp(9), dp(16), dp(9)); setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(8) }
    }

    private fun setOnline(on: Boolean) {
        online = on
        chipOnline.isSelected = on; chipOffline.isSelected = !on
    }

    private fun chooseOnline() {
        if (!OnlineTranslator.isConfigured()) { Toast.makeText(this, R.string.translate_online_not_configured, Toast.LENGTH_LONG).show(); return }
        if (SettingsManager.isOnlineTranslate(this)) { setOnline(true); return }
        AlertDialog.Builder(this).setTitle(R.string.translate_online_consent_title)
            .setMessage(R.string.translate_online_consent)
            .setPositiveButton(R.string.privacy_dialog_agree) { _, _ -> SettingsManager.setOnlineTranslate(this, true); setOnline(true) }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun swap() {
        val s = srcSpinner.selectedItemPosition
        if (s == 0) return
        val t = tgtSpinner.selectedItemPosition
        srcSpinner.setSelection(t + 1); tgtSpinner.setSelection(s - 1)
        val out = output.text?.toString().orEmpty()
        if (out.isNotBlank()) { input.setText(out); output.text = "" }
    }

    private fun scanPhoto() {
        capture.start(R.string.translate_scan_photo) { file ->
            val choices = arrayOf(getString(R.string.ocr_lang_arabic), getString(R.string.ocr_lang_latin), getString(R.string.ocr_lang_cyrillic))
            AlertDialog.Builder(this).setTitle(R.string.setting_ocr_language).setItems(choices) { _, i ->
                ocrLang = when (i) { 0 -> SettingsManager.OcrLanguage.ARABIC; 1 -> SettingsManager.OcrLanguage.LATIN; else -> SettingsManager.OcrLanguage.CYRILLIC }
                if (i == 0) srcSpinner.setSelection(langs.indexOfFirst { it.first == "ar" } + 1)
                if (i == 2) srcSpinner.setSelection(langs.indexOfFirst { it.first == "ru" } + 1)
                progress.visibility = View.VISIBLE
                lifecycleScope.launch {
                    val text = withContext(Dispatchers.Default) {
                        runCatching {
                            val bmp = FileUtils.decodeSampled(file.absolutePath, 2400) ?: return@runCatching ""
                            try { OcrEngine.recognize(this@TranslateActivity, bmp, ocrLang).text } finally { bmp.recycle(); file.delete() }
                        }.getOrDefault("")
                    }
                    progress.visibility = View.GONE
                    if (text.isBlank()) Toast.makeText(this@TranslateActivity, R.string.no_text_found, Toast.LENGTH_SHORT).show()
                    else { input.setText(text.trim()); translate() }
                }
            }.show()
        }
    }

    private fun hasNetwork(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun translate() {
        val text = input.text?.toString()?.trim().orEmpty()
        if (text.isBlank()) return
        val target = langs[tgtSpinner.selectedItemPosition].first
        val chosenSource = srcSpinner.selectedItemPosition.let { if (it == 0) null else langs[it - 1].first }
        progress.visibility = View.VISIBLE; note.visibility = View.GONE; output.text = ""
        lifecycleScope.launch {
            val source = chosenSource ?: withContext(Dispatchers.Default) { OfflineTranslator.detect(text) } ?: sourceHint
            if (online && hasNetwork()) {
                val r = withContext(Dispatchers.IO) {
                    runCatching { OnlineTranslator.translate(text, source, target, versionName()) }.getOrNull()
                }
                if (r != null) { show(r.text, null); return@launch }
                showNote(getString(R.string.translate_online_failed))
            }
            offline(text, source, target)
        }
    }

    private fun offline(text: String, source: String?, target: String) {
        val src = source?.let { TranslateLangs.offlineFor(it) }
        val tgt = TranslateLangs.offlineFor(target)
        if (src == null || tgt == null) {
            progress.visibility = View.GONE
            showNote(getString(R.string.translate_offline_unsupported, source?.let { TranslateLangs.name(it) } ?: "?"))
            return
        }
        lifecycleScope.launch {
            val ready = withContext(Dispatchers.IO) { OfflineTranslator.isDownloaded(src) && OfflineTranslator.isDownloaded(tgt) }
            if (!ready) {
                progress.visibility = View.GONE
                val need = listOf(src, tgt).filter { it != "en" }.distinct().joinToString(", ") { TranslateLangs.name(it) }
                AlertDialog.Builder(this@TranslateActivity).setTitle(R.string.translate_model_title)
                    .setMessage(getString(R.string.translate_model_message, need))
                    .setPositiveButton(R.string.translate_model_download) { _, _ -> runOffline(text, src, tgt, target, true) }
                    .setNegativeButton(R.string.cancel, null).show()
            } else runOffline(text, src, tgt, target, false)
        }
    }

    private fun runOffline(text: String, src: String, tgt: String, requested: String, download: Boolean) {
        progress.visibility = View.VISIBLE
        if (download) showNote(getString(R.string.translate_model_downloading))
        lifecycleScope.launch {
            val r = withContext(Dispatchers.IO) {
                runCatching { OfflineTranslator.translate(text, src, tgt, download, SettingsManager.wifiOnlyModels(this@TranslateActivity)) }
            }
            r.onSuccess {
                val sub = if (TranslateLangs.offlineIsSubstitute(requested))
                    getString(R.string.translate_offline_substitute, TranslateLangs.name(requested), TranslateLangs.name(tgt)) else null
                show(it, sub)
            }.onFailure {
                progress.visibility = View.GONE
                showNote(getString(if (download) R.string.translate_model_failed else R.string.translate_failed))
            }
        }
    }

    private fun show(text: String, n: String?) {
        progress.visibility = View.GONE
        output.text = text
        if (n != null) showNote(n) else note.visibility = View.GONE
    }

    private fun showNote(s: String) { note.text = s; note.visibility = View.VISIBLE }

    private fun versionName() = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: "1.2"

    private fun copy() {
        val t = output.text?.toString().orEmpty(); if (t.isBlank()) return
        (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("translation", t))
        Toast.makeText(this, R.string.text_copied, Toast.LENGTH_SHORT).show()
    }

    private fun share() {
        val t = output.text?.toString().orEmpty(); if (t.isBlank()) return
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), getString(R.string.share)))
    }
}
