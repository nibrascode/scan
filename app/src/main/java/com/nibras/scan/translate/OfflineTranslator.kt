package com.nibras.scan.translate

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.concurrent.TimeUnit

/** ML Kit on-device translation. After a one-time model download (~30 MB per language) it works with no internet. */
object OfflineTranslator {

    /** Blocking language identification (on-device). Returns a BCP-47 tag or null. */
    fun detect(text: String): String? = runCatching {
        val client = LanguageIdentification.getClient()
        try {
            Tasks.await(client.identifyLanguage(text.take(1000)), 10, TimeUnit.SECONDS).takeIf { it != "und" }
        } finally { client.close() }
    }.getOrNull()

    fun isDownloaded(lang: String): Boolean = runCatching {
        val code = TranslateLanguage.fromLanguageTag(lang) ?: return false
        val models = Tasks.await(RemoteModelManager.getInstance().getDownloadedModels(TranslateRemoteModel::class.java), 10, TimeUnit.SECONDS)
        models.any { it.language == code }
    }.getOrDefault(false)

    fun downloadedLanguages(): List<String> = runCatching {
        Tasks.await(RemoteModelManager.getInstance().getDownloadedModels(TranslateRemoteModel::class.java), 10, TimeUnit.SECONDS)
            .map { it.language }
    }.getOrDefault(emptyList())

    fun deleteModel(lang: String) {
        val code = TranslateLanguage.fromLanguageTag(lang) ?: return
        if (code == TranslateLanguage.ENGLISH) return
        runCatching { Tasks.await(RemoteModelManager.getInstance().deleteDownloadedModel(TranslateRemoteModel.Builder(code).build()), 30, TimeUnit.SECONDS) }
    }

    /**
     * Blocking translation. [source]/[target] must be ML Kit-supported (see [TranslateLangs.offlineFor]).
     * [allowDownload] false -> throws if the model is missing.
     */
    fun translate(text: String, source: String, target: String, allowDownload: Boolean, wifiOnly: Boolean): String {
        val src = TranslateLanguage.fromLanguageTag(source) ?: throw IllegalArgumentException("source")
        val tgt = TranslateLanguage.fromLanguageTag(target) ?: throw IllegalArgumentException("target")
        if (src == tgt) return text
        val translator = Translation.getClient(TranslatorOptions.Builder().setSourceLanguage(src).setTargetLanguage(tgt).build())
        try {
            if (allowDownload) {
                val cond = DownloadConditions.Builder().apply { if (wifiOnly) requireWifi() }.build()
                Tasks.await(translator.downloadModelIfNeeded(cond), 10, TimeUnit.MINUTES)
            }
            // Paragraph by paragraph keeps long scans fast and preserves layout.
            return text.split("\n").joinToString("\n") { line ->
                if (line.isBlank()) line else Tasks.await(translator.translate(line), 60, TimeUnit.SECONDS)
            }
        } finally {
            translator.close()
        }
    }
}
