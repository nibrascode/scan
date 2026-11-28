package com.nibras.scan

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.nibras.scan.databinding.ActivitySettingsBinding
import com.nibras.scan.model.FilterType
import com.nibras.scan.repo.ScanSession
import com.nibras.scan.util.AppConfig
import com.nibras.scan.util.FileUtils
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.SettingsManager
import com.nibras.scan.util.SettingsManager.OcrLanguage
import com.nibras.scan.util.SettingsManager.PdfQuality

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.apply(binding.root, binding.headerSettings)

        binding.btnBackSettings.setOnClickListener { finish() }
        binding.rowLanguage.setOnClickListener { chooseLanguage() }
        binding.rowFilter.setOnClickListener { chooseFilter() }
        binding.rowQuality.setOnClickListener { chooseQuality() }
        binding.rowOcrLang.setOnClickListener { chooseOcrLanguage() }
        binding.rowDeleteData.setOnClickListener { confirmDeleteAll() }
        binding.rowPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
        binding.rowWebsite.setOnClickListener { openWebsite() }
        binding.rowShare.setOnClickListener { shareApp() }
        binding.rowRate.setOnClickListener { rateApp() }
        binding.rowContact.setOnClickListener { contactSupport() }
        binding.rowHarakat.setOnClickListener { SettingsManager.setKeepHarakat(this, !SettingsManager.keepHarakat(this)); refreshValues() }
        binding.rowOnlineTranslate.setOnClickListener { toggleOnline() }
        binding.rowModels.setOnClickListener { manageModels() }
        binding.rowPin.setOnClickListener { com.nibras.scan.security.LockPrompt.createPin(this) { refreshValues() } }
        binding.rowBiometric.setOnClickListener {
            com.nibras.scan.security.LockManager.setUseBiometric(this, !com.nibras.scan.security.LockManager.useBiometric(this)); refreshValues()
        }
        binding.rowNoTracking.setOnClickListener {
            AlertDialog.Builder(this).setTitle(R.string.setting_no_tracking).setMessage(R.string.no_tracking_details)
                .setPositiveButton(android.R.string.ok, null).show()
        }

        binding.tvAppNameValue.text = getString(R.string.app_name)

        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0"
        } catch (e: Exception) { "1.0" }
        binding.tvVersionValue.text = versionName

        refreshValues()
    }

    private fun filterLabel(f: FilterType) = when (f) {
        FilterType.ORIGINAL -> getString(R.string.filter_original)
        FilterType.AUTO -> getString(R.string.filter_auto)
        FilterType.BLACK_WHITE -> getString(R.string.filter_bw)
        FilterType.GRAYSCALE -> getString(R.string.filter_grayscale)
    }

    private fun qualityLabel(q: PdfQuality) = when (q) {
        PdfQuality.LOW -> getString(R.string.quality_low)
        PdfQuality.MEDIUM -> getString(R.string.quality_medium)
        PdfQuality.HIGH -> getString(R.string.quality_high)
    }

    private fun langLabel(l: OcrLanguage) = when (l) {
        OcrLanguage.LATIN -> getString(R.string.ocr_lang_latin)
        OcrLanguage.ARABIC -> getString(R.string.ocr_lang_arabic)
        OcrLanguage.CYRILLIC -> getString(R.string.ocr_lang_cyrillic)
    }

    private fun onOff(on: Boolean) = getString(if (on) R.string.state_on else R.string.state_off)

    private fun toggleOnline() {
        if (SettingsManager.isOnlineTranslate(this)) { SettingsManager.setOnlineTranslate(this, false); refreshValues(); return }
        AlertDialog.Builder(this).setTitle(R.string.translate_online_consent_title).setMessage(R.string.translate_online_consent)
            .setPositiveButton(R.string.privacy_dialog_agree) { _, _ -> SettingsManager.setOnlineTranslate(this, true); refreshValues() }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun manageModels() {
        Thread {
            val langs = com.nibras.scan.translate.OfflineTranslator.downloadedLanguages().filter { it != "en" }
            runOnUiThread {
                if (isFinishing) return@runOnUiThread
                val wifi = SettingsManager.wifiOnlyModels(this)
                val items = listOf(getString(R.string.models_wifi_only) + ": " + onOff(wifi)) +
                    langs.map { getString(R.string.models_delete, com.nibras.scan.translate.TranslateLangs.name(it)) }
                AlertDialog.Builder(this).setTitle(R.string.setting_offline_models)
                    .setMessage(if (langs.isEmpty()) getString(R.string.models_none) else null)
                    .setItems(items.toTypedArray()) { _, i ->
                        if (i == 0) { SettingsManager.setWifiOnlyModels(this, !wifi); refreshValues() }
                        else Thread { com.nibras.scan.translate.OfflineTranslator.deleteModel(langs[i - 1]); runOnUiThread { refreshValues() } }.start()
                    }.setNegativeButton(R.string.cancel, null).show()
            }
        }.start()
    }

    private fun refreshValues() {
        binding.tvLanguageValue.text = languageLabel(currentLanguageTag())
        binding.tvFilterValue.text = filterLabel(SettingsManager.getDefaultFilter(this))
        binding.tvQualityValue.text = qualityLabel(SettingsManager.getPdfQuality(this))
        binding.tvOcrLangValue.text = langLabel(SettingsManager.getOcrLanguage(this))
        binding.tvHarakatValue.text = onOff(SettingsManager.keepHarakat(this))
        binding.tvOnlineTranslateValue.text = onOff(SettingsManager.isOnlineTranslate(this)) + " · " + getString(R.string.setting_online_translate_desc)
        binding.tvModelsValue.text = getString(R.string.setting_offline_models_desc)
        binding.tvPinValue.text = getString(if (com.nibras.scan.security.LockManager.hasPin(this)) R.string.pin_set else R.string.pin_not_set)
        binding.tvBiometricValue.text = onOff(com.nibras.scan.security.LockManager.useBiometric(this))
        binding.tvNoTrackingValue.text = getString(R.string.setting_no_tracking_desc)
    }

    // null = follow the phone's system language
    private val languageTags: List<String?> = listOf(null) + APP_LANGUAGES.map { it.first }

    private fun languageLabel(tag: String?): String =
        if (tag == null) getString(R.string.lang_system) else APP_LANGUAGES.firstOrNull { it.first == tag }?.second ?: tag

    private fun currentLanguageTag(): String? {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return null
        val l = locales[0] ?: return null
        val full = l.toLanguageTag()
        return APP_LANGUAGES.firstOrNull { it.first.equals(full, true) }?.first
            ?: APP_LANGUAGES.firstOrNull { it.first.substringBefore('-') == l.language }?.first
    }

    companion object {
        /** The 30 UI languages (same set as the store listing). Endonyms, so anyone can find theirs. */
        val APP_LANGUAGES = listOf(
            "az" to "Azərbaycan dili", "en-US" to "English (US)", "en-GB" to "English (UK)", "tr" to "Türkçe",
            "ru" to "Русский", "ar" to "العربية", "de" to "Deutsch", "fr" to "Français", "es-ES" to "Español (España)",
            "es-419" to "Español (Latinoamérica)", "pt-BR" to "Português (Brasil)", "pt-PT" to "Português (Portugal)",
            "it" to "Italiano", "id" to "Bahasa Indonesia", "ms" to "Bahasa Melayu", "uk" to "Українська", "kk" to "Қазақ тілі",
            "uz" to "Oʻzbekcha", "hi" to "हिन्दी", "ur" to "اردو", "zh-CN" to "简体中文", "zh-TW" to "繁體中文（台灣）",
            "zh-HK" to "繁體中文（香港）", "ja" to "日本語", "ko" to "한국어", "pl" to "Polski", "nl" to "Nederlands",
            "ro" to "Română", "vi" to "Tiếng Việt", "th" to "ไทย"
        )
    }

    private fun chooseLanguage() {
        val currentIndex = languageTags.indexOf(currentLanguageTag()).let { if (it == -1) 0 else it }
        AlertDialog.Builder(this)
            .setTitle(R.string.setting_app_language)
            .setSingleChoiceItems(languageTags.map { languageLabel(it) }.toTypedArray(), currentIndex) { d, which ->
                val tag = languageTags[which]
                val locales = if (tag == null) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    LocaleListCompat.forLanguageTags(tag)
                }
                // Applies immediately and persists automatically; recreates this (and other
                // running) activities so every screen picks up the new language right away.
                AppCompatDelegate.setApplicationLocales(locales)
                d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun openWebsite() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.WEBSITE_URL)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseFilter() {
        val all = FilterType.values()
        val current = all.indexOf(SettingsManager.getDefaultFilter(this))
        AlertDialog.Builder(this)
            .setTitle(R.string.setting_default_filter)
            .setSingleChoiceItems(all.map { filterLabel(it) }.toTypedArray(), current) { d, which ->
                SettingsManager.setDefaultFilter(this, all[which])
                refreshValues(); d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun chooseQuality() {
        val all = PdfQuality.values()
        val current = all.indexOf(SettingsManager.getPdfQuality(this))
        AlertDialog.Builder(this)
            .setTitle(R.string.setting_pdf_quality)
            .setSingleChoiceItems(all.map { qualityLabel(it) }.toTypedArray(), current) { d, which ->
                SettingsManager.setPdfQuality(this, all[which])
                refreshValues(); d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun chooseOcrLanguage() {
        val all = OcrLanguage.values()
        val current = all.indexOf(SettingsManager.getOcrLanguage(this))
        AlertDialog.Builder(this)
            .setTitle(R.string.setting_ocr_language)
            .setSingleChoiceItems(all.map { langLabel(it) }.toTypedArray(), current) { d, which ->
                SettingsManager.setOcrLanguage(this, all[which])
                refreshValues(); d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun confirmDeleteAll() {
        AlertDialog.Builder(this)
            .setMessage(R.string.delete_all_confirm)
            .setPositiveButton(R.string.delete) { _, _ ->
                FileUtils.documentsDir(this).listFiles()?.forEach { it.deleteRecursively() }
                com.nibras.scan.receipt.ReceiptStore.dir(this).deleteRecursively()
                com.nibras.scan.tools.QrHistory.clear(this)
                FileUtils.clearPagesDir(this)
                cacheDir.listFiles()?.forEach { it.delete() }
                ScanSession.clear()
                Toast.makeText(this, R.string.all_data_deleted, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_app_text) + "\n" + AppConfig.PLAY_STORE_URL)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_app)))
    }

    private fun rateApp() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_MARKET_URI)))
        } catch (e: ActivityNotFoundException) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.PLAY_STORE_URL)))
        }
    }

    private fun contactSupport() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${AppConfig.SUPPORT_EMAIL}")
            putExtra(Intent.EXTRA_SUBJECT, "Nibras Scan")
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show()
        }
    }
}
