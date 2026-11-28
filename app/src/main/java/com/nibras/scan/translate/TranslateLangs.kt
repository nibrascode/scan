package com.nibras.scan.translate

/**
 * Languages offered for scan-to-translate. Online (server AI) supports all of them.
 * Offline uses Google ML Kit on-device models, which have no Azerbaijani, Kazakh or Uzbek:
 * for those the offline engine translates into the closest supported language (Turkish)
 * and the UI says so.
 */
object TranslateLangs {

    /** BCP-47 tag -> endonym. Order = how the picker shows them. */
    val ALL: List<Pair<String, String>> = listOf(
        "az" to "Azərbaycan", "ar" to "العربية", "en" to "English", "tr" to "Türkçe", "ru" to "Русский",
        "de" to "Deutsch", "fr" to "Français", "es" to "Español", "pt" to "Português", "it" to "Italiano",
        "id" to "Bahasa Indonesia", "ms" to "Bahasa Melayu", "uk" to "Українська", "kk" to "Қазақ", "uz" to "Oʻzbek",
        "hi" to "हिन्दी", "ur" to "اردو", "fa" to "فارسی", "zh" to "中文", "ja" to "日本語", "ko" to "한국어",
        "pl" to "Polski", "nl" to "Nederlands", "ro" to "Română", "vi" to "Tiếng Việt", "th" to "ไทย"
    )

    /** Languages ML Kit Translate supports offline (subset we offer). */
    private val MLKIT = setOf("ar", "en", "tr", "ru", "de", "fr", "es", "pt", "it", "id", "ms", "uk", "hi", "ur", "fa",
        "zh", "ja", "ko", "pl", "nl", "ro", "vi", "th")

    /** Closest offline substitute for languages ML Kit lacks. */
    private val FALLBACK = mapOf("az" to "tr", "kk" to "tr", "uz" to "tr")

    fun base(tag: String): String = tag.substringBefore('-').substringBefore('_').lowercase().let { if (it == "in") "id" else it }

    fun isOnlineSupported(tag: String) = ALL.any { it.first == base(tag) }

    /** Offline engine language for [tag], or null if impossible. */
    fun offlineFor(tag: String): String? = base(tag).let { b -> if (b in MLKIT) b else FALLBACK[b] }

    /** True when the offline result will be in a different language than asked (e.g. az -> tr). */
    fun offlineIsSubstitute(tag: String): Boolean = offlineFor(tag).let { it != null && it != base(tag) }

    fun name(tag: String): String = ALL.firstOrNull { it.first == base(tag) }?.second ?: tag

    /** Default target: the app language if offered, else Azerbaijani. */
    fun defaultTarget(appLang: String?): String = appLang?.let { base(it) }?.takeIf { l -> ALL.any { it.first == l } } ?: "az"
}
