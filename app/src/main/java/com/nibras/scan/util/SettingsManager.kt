package com.nibras.scan.util

import android.content.Context
import com.nibras.scan.model.FilterType

/** User preferences stored locally in SharedPreferences (never leaves the device). */
object SettingsManager {

    private const val PREFS = "nibras_settings"
    private const val KEY_FILTER = "default_filter"
    private const val KEY_QUALITY = "pdf_quality"
    private const val KEY_OCR_LANG = "ocr_language"

    enum class PdfQuality(val maxDimensionPx: Int, val jpegQuality: Int) {
        LOW(1240, 72),
        MEDIUM(1754, 86),
        HIGH(3000, 94)
    }

    enum class OcrLanguage { LATIN, ARABIC, CYRILLIC }

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getDefaultFilter(c: Context): FilterType = try {
        FilterType.valueOf(prefs(c).getString(KEY_FILTER, FilterType.AUTO.name)!!)
    } catch (e: Exception) { FilterType.AUTO }

    fun setDefaultFilter(c: Context, f: FilterType) {
        prefs(c).edit().putString(KEY_FILTER, f.name).apply()
    }

    fun getPdfQuality(c: Context): PdfQuality = try {
        PdfQuality.valueOf(prefs(c).getString(KEY_QUALITY, PdfQuality.MEDIUM.name)!!)
    } catch (e: Exception) { PdfQuality.MEDIUM }

    fun setPdfQuality(c: Context, q: PdfQuality) {
        prefs(c).edit().putString(KEY_QUALITY, q.name).apply()
    }

    fun getOcrLanguage(c: Context): OcrLanguage = try {
        OcrLanguage.valueOf(prefs(c).getString(KEY_OCR_LANG, OcrLanguage.LATIN.name)!!)
    } catch (e: Exception) { OcrLanguage.LATIN }

    fun setOcrLanguage(c: Context, l: OcrLanguage) {
        prefs(c).edit().putString(KEY_OCR_LANG, l.name).apply()
    }

    // ---------------------------------------------------------------- 1.2 features

    private const val KEY_ONLINE_TRANSLATE = "online_translate"
    private const val KEY_ONLINE_ASKED = "online_translate_asked"
    private const val KEY_TARGET_LANG = "translate_target"
    private const val KEY_KEEP_HARAKAT = "keep_harakat"
    private const val KEY_WIFI_MODELS = "wifi_only_models"
    private const val KEY_ONBOARDING = "onboarding_done_v12"

    /** Online (server) translation is OFF by default – the app is fully offline until the user opts in. */
    fun isOnlineTranslate(c: Context) = prefs(c).getBoolean(KEY_ONLINE_TRANSLATE, false)
    fun setOnlineTranslate(c: Context, on: Boolean) =
        prefs(c).edit().putBoolean(KEY_ONLINE_TRANSLATE, on).putBoolean(KEY_ONLINE_ASKED, true).apply()
    fun onlineTranslateAsked(c: Context) = prefs(c).getBoolean(KEY_ONLINE_ASKED, false)

    fun getTargetLanguage(c: Context): String? = prefs(c).getString(KEY_TARGET_LANG, null)
    fun setTargetLanguage(c: Context, tag: String) = prefs(c).edit().putString(KEY_TARGET_LANG, tag).apply()

    fun keepHarakat(c: Context) = prefs(c).getBoolean(KEY_KEEP_HARAKAT, true)
    fun setKeepHarakat(c: Context, keep: Boolean) = prefs(c).edit().putBoolean(KEY_KEEP_HARAKAT, keep).apply()

    fun wifiOnlyModels(c: Context) = prefs(c).getBoolean(KEY_WIFI_MODELS, true)
    fun setWifiOnlyModels(c: Context, on: Boolean) = prefs(c).edit().putBoolean(KEY_WIFI_MODELS, on).apply()

    fun onboardingDone(c: Context) = prefs(c).getBoolean(KEY_ONBOARDING, false)
    fun setOnboardingDone(c: Context) = prefs(c).edit().putBoolean(KEY_ONBOARDING, true).apply()
}
