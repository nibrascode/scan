package com.nibras.scan.util

import java.util.Locale

/** Smart folders: documents sorted on the device into these groups. Nothing leaves the phone. */
enum class DocCategory(val key: String) {
    DOCUMENT("document"), ID("id"), RECEIPT("receipt"), BOOK("book");

    companion object {
        fun fromKey(k: String?): DocCategory? = values().firstOrNull { it.key == k?.trim() }
    }
}

object SmartCategory {
    const val BOOK_PREFIX = "Book"
    const val ID_PREFIX = "ID_"

    // Words are folded with Library.normalize-like rules (lower case, no diacritics, ə→e, ı→i), see fold().
    private val receiptWords = listOf(
        "total", "subtotal", "vat", "tax", "receipt", "invoice", "cashier", "change due", "visa", "mastercard",
        "qebz", "cek", "mebleg", "endirim", "umumi", "toplam", "fis", "kdv", "fatura", "nakit", "tutar",
        "итого", "чек", "ндс", "касса", "сумма", "наличные", "кассир",
        "إيصال", "فاتورة", "المجموع", "ضريبة", "الإجمالي", "اجمالي",
        "总计", "合计", "收据", "发票", "小票", "金额", "税"
    ).map(::fold)

    private val idWords = listOf(
        "passport", "identity card", "id card", "date of birth", "nationality", "surname", "given names", "expiry",
        "valid until", "vesiqe", "shexsiyyet", "fin kod", "dogum", "uyruk", "kimlik", "soyadi", "ata adi",
        "паспорт", "удостоверение", "дата рождения", "гражданство", "фамилия",
        "بطاقة الهوية", "جواز سفر", "الجنسية", "تاريخ الميلاد", "بطاقة شخصية",
        "身份证", "护照", "出生", "国籍"
    ).map(::fold)

    private val money = Regex("\\d+[.,]\\d{2}(?!\\d)")
    private val mrz = Regex("[A-Z0-9<]{25,}<<[A-Z0-9<]*")

    /**
     * [stored] is the category written beside the PDF when the app itself created it (ID copy, book mode);
     * otherwise the name and the OCR text decide.
     */
    fun classify(name: String, text: String, stored: String? = null): DocCategory {
        DocCategory.fromKey(stored)?.let { return it }
        if (name.startsWith(ID_PREFIX)) return DocCategory.ID
        if (name.startsWith(BOOK_PREFIX + "_")) return DocCategory.BOOK
        if (text.isBlank()) return DocCategory.DOCUMENT
        val f = fold(text)
        val ids = idWords.count { f.contains(it) }
        if (ids >= 2 || mrz.containsMatchIn(text.uppercase(Locale.ROOT).replace(" ", ""))) return DocCategory.ID
        val rec = receiptWords.count { f.contains(it) }
        if (rec >= 2 && money.containsMatchIn(text)) return DocCategory.RECEIPT
        return DocCategory.DOCUMENT
    }

    internal fun fold(s: String): String {
        val lower = s.lowercase(Locale.ROOT).replace('ı', 'i').replace('ə', 'e')
        return java.text.Normalizer.normalize(lower, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "").replace(Regex("\\s+"), " ")
    }
}
