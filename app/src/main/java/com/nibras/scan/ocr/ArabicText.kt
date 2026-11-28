package com.nibras.scan.ocr

/** Arabic script helpers: harakat (diacritics) detection/removal and digit normalisation. */
object ArabicText {

    /** Tashkeel: fathatan..sukun, superscript alef, Quranic marks, tatweel. */
    private val HARAKAT = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u08D3-\\u08FF]")

    fun isArabicChar(c: Char): Boolean =
        c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\u08A0'..'\u08FF' ||
            c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF'

    fun hasArabic(s: CharSequence): Boolean = s.any { isArabicChar(it) }

    fun hasHarakat(s: CharSequence): Boolean = HARAKAT.containsMatchIn(s)

    fun stripHarakat(s: String): String = HARAKAT.replace(s, "").replace("\u0640", "")

    /** Converts Arabic-Indic and Persian digits (and the Arabic decimal/thousands marks) to ASCII. */
    fun normalizeDigits(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) {
            sb.append(
                when (c) {
                    in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
                    in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
                    '\u066B' -> '.'
                    '\u066C' -> ','
                    else -> c
                }
            )
        }
        return sb.toString()
    }

    /** True if the word should be laid out right-to-left. */
    fun isRtlWord(s: String): Boolean {
        var rtl = 0; var ltr = 0
        for (c in s) {
            when {
                c.isLetter() && (isArabicChar(c) || c in '\u0590'..'\u05FF') -> rtl++
                c.isLetter() -> ltr++
            }
        }
        return rtl > ltr
    }

    /**
     * Reverses a word into visual order while keeping combining marks (harakat) attached
     * to their base letter. Used for the invisible text layer of searchable PDFs, where
     * PDF viewers expect right-to-left words stored in visual order.
     */
    fun toVisualOrder(word: String): String {
        val clusters = mutableListOf<String>()
        val cur = StringBuilder()
        for (c in word) {
            val combining = Character.getType(c) == Character.NON_SPACING_MARK.toInt()
            if (!combining && cur.isNotEmpty()) { clusters.add(cur.toString()); cur.clear() }
            cur.append(c)
        }
        if (cur.isNotEmpty()) clusters.add(cur.toString())
        return clusters.asReversed().joinToString("")
    }
}
