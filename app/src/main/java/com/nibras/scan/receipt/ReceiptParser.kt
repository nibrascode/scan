package com.nibras.scan.receipt

import com.nibras.scan.ocr.ArabicText
import java.util.Calendar
import java.util.Locale

enum class ReceiptCategory { GROCERY, RESTAURANT, TRANSPORT, HEALTH, SHOPPING, UTILITIES, OTHER }

data class ParsedReceipt(
    val merchant: String,
    val dateMillis: Long?,
    val amount: Double?,
    val currency: String?,
    val category: ReceiptCategory
)

/**
 * Offline receipt understanding from OCR text (Azerbaijani, Turkish, English, Russian, Arabic, and
 * common European words): is it a receipt, the total, the date, the merchant and a category.
 */
object ReceiptParser {

    private val TOTAL_WORDS = listOf(
        "cəmi", "cemi", "yekun", "ümumi məbləğ", "umumi mebleg", "ödəniləcək", "odenilecek", "ödənildi", "toplam",
        "genel toplam", "total", "grand total", "amount due", "total due", "balance due", "итого", "итог", "всего",
        "к оплате", "сумма", "المجموع", "الإجمالي", "الاجمالي", "الصافي", "المبلغ", "الإجمالى", "summe", "gesamt",
        "montant", "total ttc", "importe", "totale", "suma", "razem", "totaal", "jumlah", "合計", "合计", "总计", "총액", "합계"
    )
    private val SUBTOTAL_WORDS = listOf("subtotal", "sub total", "ara cəm", "ara toplam", "промежуточ", "المجموع الفرعي", "zwischensumme", "sous-total")
    private val RECEIPT_HINTS = listOf(
        "qəbz", "qebz", "çek", "cek", "kassa", "fiskal", "vöen", "voen", "ədv", "edv", "fiş", "fis", "kdv", "receipt", "invoice",
        "cashier", "vat", "tax", "чек", "касса", "ндс", "инн", "فاتورة", "إيصال", "ايصال", "ضريبة", "الرقم الضريبي", "كاشير",
        "quittung", "beleg", "mwst", "reçu", "ticket", "recibo", "ricevuta", "paragon", "kwitansi", "struk"
    ) + TOTAL_WORDS
    private val CURRENCIES = listOf(
        "AZN" to listOf("azn", "₼", "manat", "man."),
        "SAR" to listOf("sar", "ر.س", "ريال", "رس"),
        "AED" to listOf("aed", "د.إ", "درهم"),
        "TRY" to listOf("try", "₺", " tl", "tl "),
        "RUB" to listOf("rub", "₽", "руб"),
        "USD" to listOf("usd", "$"),
        "EUR" to listOf("eur", "€"),
        "GBP" to listOf("gbp", "£"),
        "KZT" to listOf("kzt", "₸", "тг"),
        "UZS" to listOf("uzs", "so'm", "сум")
    )
    private val CATEGORY_WORDS = mapOf(
        ReceiptCategory.GROCERY to listOf("market", "supermarket", "bazar", "bravo", "araz", "bolmart", "grocery", "bakkal", "migros",
            "bim", "a101", "şok", "carrefour", "lulu", "panda", "othaim", "danube", "tamimi", "магазин", "продукт", "пятерочка",
            "магнит", "بقالة", "هايبر", "سوبر ماركت", "تموينات", "lidl", "aldi", "rewe", "edeka", "tesco", "walmart"),
        ReceiptCategory.RESTAURANT to listOf("restoran", "restaurant", "cafe", "café", "kafe", "coffee", "kofe", "kahve", "pizza", "burger",
            "kfc", "mcdonald", "starbucks", "doner", "dönər", "şaurma", "shawarma", "ресторан", "кафе", "кофе", "مطعم", "مقهى",
            "كافيه", "قهوة", "bistro", "lokanta"),
        ReceiptCategory.TRANSPORT to listOf("azpetrol", "socar", "lukoil", "fuel", "benzin", "yanacaq", "taxi", "taksi", "bolt", "uber",
            "petrol", "aral", "shell", "opet", "careem", "metro", "parking", "parkinq", "бензин", "азс", "такси", "وقود", "محطة",
            "بنزين", "تاكسي", "aldrees", "sasco"),
        ReceiptCategory.HEALTH to listOf("aptek", "apteka", "pharmacy", "eczane", "klinika", "clinic", "hospital", "xəstəxana", "аптека",
            "клиника", "صيدلية", "مستشفى", "عيادة", "nahdi", "dawaa", "apotheke", "pharmacie"),
        ReceiptCategory.SHOPPING to listOf("mall", "store", "geyim", "fashion", "zara", "lc waikiki", "ikea", "electronics", "irshad",
            "kontakt", "bakuelectronics", "defacto", "h&m", "одежда", "ملابس", "extra", "jarir", "boutique"),
        ReceiptCategory.UTILITIES to listOf("azercell", "bakcell", "nar mobile", "azərişıq", "azerisiq", "azəriqaz", "azeriqaz", "azersu",
            "internet", "elektrik", "kommunal", "turkcell", "vodafone", "stc", "mobily", "zain", "электро", "связь", "коммунал",
            "كهرباء", "مياه", "اتصالات")
    )

    private val MONEY = Regex("(?<![\\d.,])(\\d{1,3}(?:[ ,.\\u00A0]\\d{3})+(?:[.,]\\d{1,2})|\\d+[.,]\\d{1,2}|\\d+)(?![\\d])")
    private val DATE_DMY = Regex("(?<!\\d)(\\d{1,2})[./\\-](\\d{1,2})[./\\-](\\d{4}|\\d{2})(?!\\d)")
    private val DATE_YMD = Regex("(?<!\\d)(\\d{4})[./\\-](\\d{1,2})[./\\-](\\d{1,2})(?!\\d)")

    private fun norm(text: String) = ArabicText.normalizeDigits(text).lowercase(Locale.ROOT)

    fun looksLikeReceipt(text: String): Boolean {
        val t = norm(text)
        if (t.length < 20) return false
        var score = 0
        if (TOTAL_WORDS.any { t.contains(it) }) score += 2
        score += RECEIPT_HINTS.count { t.contains(it) }.coerceAtMost(3)
        val amounts = Regex("\\d+[.,]\\d{2}(?!\\d)").findAll(t).count()
        if (amounts >= 3) score += 2 else if (amounts >= 1) score += 1
        if (parseDate(t) != null) score += 1
        return score >= 4
    }

    fun parse(text: String): ParsedReceipt {
        val normalized = ArabicText.normalizeDigits(text)
        val lines = normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val lower = normalized.lowercase(Locale.ROOT)
        return ParsedReceipt(
            merchant = merchant(lines),
            dateMillis = parseDate(lower),
            amount = total(lines),
            currency = currency(lower),
            category = category(lower)
        )
    }

    fun parseAmount(raw: String): Double? {
        var s = raw.replace("\u00A0", " ").trim()
        if (s.isEmpty()) return null
        val lastSep = maxOf(s.lastIndexOf('.'), s.lastIndexOf(','))
        s = if (lastSep >= 0 && s.length - lastSep - 1 in 1..2) {
            s.substring(0, lastSep).replace(Regex("[ .,]"), "") + "." + s.substring(lastSep + 1)
        } else s.replace(Regex("[ .,]"), "")
        return s.toDoubleOrNull()
    }

    private fun amountsIn(line: String): List<Double> =
        MONEY.findAll(line).mapNotNull { m ->
            val v = m.groupValues[1]
            // Ignore long digit runs (phone numbers, tax ids) and bare small integers like quantities.
            if (v.count { it.isDigit() } > 9) null else parseAmount(v)
        }.toList()

    fun total(lines: List<String>): Double? {
        val low = lines.map { it.lowercase(Locale.ROOT) }
        // Prefer the LAST "total" line that is not a subtotal (grand total comes last).
        for (i in low.indices.reversed()) {
            val l = low[i]
            if (TOTAL_WORDS.none { l.contains(it) } || SUBTOTAL_WORDS.any { l.contains(it) }) continue
            val here = amountsIn(lines[i]).filter { it > 0 }
            if (here.isNotEmpty()) return here.last()
            if (i + 1 < lines.size) amountsIn(lines[i + 1]).filter { it > 0 }.lastOrNull()?.let { return it }
        }
        // Fallback: the largest decimal amount on the receipt.
        return lines.flatMap { l -> MONEY.findAll(l).map { it.groupValues[1] }.filter { Regex("[.,]\\d{2}$").containsMatchIn(it) }.mapNotNull { parseAmount(it) }.toList() }
            .maxOrNull()
    }

    fun parseDate(text: String): Long? {
        val t = ArabicText.normalizeDigits(text)
        DATE_YMD.find(t)?.let { m ->
            val (y, mo, d) = m.destructured
            toMillis(y.toInt(), mo.toInt(), d.toInt())?.let { return it }
        }
        for (m in DATE_DMY.findAll(t)) {
            val (d, mo, yRaw) = m.destructured
            var y = yRaw.toInt(); if (yRaw.length == 2) y += 2000
            toMillis(y, mo.toInt(), d.toInt())?.let { return it }
            // US style mm/dd/yyyy
            toMillis(y, d.toInt(), mo.toInt())?.let { return it }
        }
        return null
    }

    private fun toMillis(y: Int, m: Int, d: Int): Long? {
        if (y !in 2000..2100 || m !in 1..12 || d !in 1..31) return null
        return Calendar.getInstance().apply {
            clear(); set(y, m - 1, d, 12, 0, 0)
            isLenient = false
        }.let { runCatching { it.timeInMillis }.getOrNull() }
    }

    fun currency(lower: String): String? {
        var best: String? = null; var bestCount = 0
        for ((code, marks) in CURRENCIES) {
            val c = marks.sumOf { m -> Regex(Regex.escape(m)).findAll(lower).count() }
            if (c > bestCount) { bestCount = c; best = code }
        }
        return best
    }

    fun category(lower: String): ReceiptCategory {
        var best = ReceiptCategory.OTHER; var bestCount = 0
        for ((cat, words) in CATEGORY_WORDS) {
            val c = words.count { lower.contains(it) }
            if (c > bestCount) { bestCount = c; best = cat }
        }
        return best
    }

    private val NOT_MERCHANT = listOf("qəbz", "çek", "kassa", "tel", "vöen", "voen", "receipt", "invoice", "tarix", "date", "чек",
        "касса", "инн", "فاتورة", "الرقم الضريبي", "www", "http", "fiskal", "fiş", "no:", "№")

    fun merchant(lines: List<String>): String {
        for (l in lines.take(6)) {
            val letters = l.count { it.isLetter() }
            val digits = l.count { it.isDigit() }
            if (letters < 3 || digits > letters) continue
            val low = l.lowercase(Locale.ROOT)
            if (NOT_MERCHANT.any { low.contains(it) }) continue
            if (DATE_DMY.containsMatchIn(l) || DATE_YMD.containsMatchIn(l)) continue
            return l.trim().take(60)
        }
        return ""
    }
}
