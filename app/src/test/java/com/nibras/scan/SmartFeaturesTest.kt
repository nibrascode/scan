package com.nibras.scan

import com.nibras.scan.book.BookProcessor
import com.nibras.scan.idcard.Redactor
import com.nibras.scan.ocr.ArabicText
import com.nibras.scan.receipt.ReceiptCategory
import com.nibras.scan.receipt.ReceiptParser
import com.nibras.scan.receipt.ReceiptStore
import com.nibras.scan.receipt.Receipt
import com.nibras.scan.translate.TranslateLangs
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.sin

/** Pure-JVM tests for the 1.2.0 features (no Android runtime needed). */
class SmartFeaturesTest {

    // ------------------------------------------------------------------ Arabic

    @Test fun harakatDetectStripAndVisualOrder() {
        val w = "بِسْمِ اللَّهِ"
        assertTrue(ArabicText.hasHarakat(w))
        assertEquals("بسم الله", ArabicText.stripHarakat(w))
        assertEquals("2025.50", ArabicText.normalizeDigits("٢٠٢٥٫٥٠"))
        assertTrue(ArabicText.isRtlWord("كِتَابٌ"))
        assertFalse(ArabicText.isRtlWord("Bakı"))
        assertFalse(ArabicText.isRtlWord("١٢٣"))
        // Clusters reversed, each harakah stays on its letter.
        assertEquals("بتُكُ", ArabicText.toVisualOrder("كُتُب"))
        assertEquals("كُتُب", ArabicText.toVisualOrder(ArabicText.toVisualOrder("كُتُب")))
    }

    // ------------------------------------------------------------------ receipts

    private val azReceipt = """
        BRAVO SUPERMARKET
        Bakı ş., Nizami küç. 12
        VÖEN 1234567891
        Tarix: 14.11.2026 18:42
        Çörək 1 x 0.80
        Süd 2 x 1.95 3.90
        Pendir 7.45
        Ara cəm 12.15
        ƏDV 18% 1.85
        CƏMİ: 12.15 AZN
        Nağd 20.00
        Qalıq 7.85
    """.trimIndent()

    @Test fun parsesAzerbaijaniReceipt() {
        assertTrue(ReceiptParser.looksLikeReceipt(azReceipt))
        val r = ReceiptParser.parse(azReceipt)
        assertEquals("BRAVO SUPERMARKET", r.merchant)
        assertEquals(12.15, r.amount!!, 0.001)
        assertEquals("AZN", r.currency)
        assertEquals(ReceiptCategory.GROCERY, r.category)
        val c = Calendar.getInstance().apply { timeInMillis = r.dateMillis!! }
        assertEquals(2026, c.get(Calendar.YEAR)); assertEquals(Calendar.NOVEMBER, c.get(Calendar.MONTH)); assertEquals(14, c.get(Calendar.DAY_OF_MONTH))
    }

    @Test fun parsesArabicReceiptWithArabicDigits() {
        val t = """
            مطعم البيك
            الرياض
            الرقم الضريبي ٣٠٠١٢٣٤٥٦٧٨٩٠٠٣
            التاريخ ٢٠٢٦/١١/٠٣
            وجبة دجاج ٢٢٫٠٠
            المجموع ٤٥٫٥٠ ر.س
        """.trimIndent()
        assertTrue(ReceiptParser.looksLikeReceipt(t))
        val r = ReceiptParser.parse(t)
        assertEquals(45.50, r.amount!!, 0.001)
        assertEquals("SAR", r.currency)
        assertEquals(ReceiptCategory.RESTAURANT, r.category)
        assertEquals("مطعم البيك", r.merchant)
    }

    @Test fun parsesEnglishAndRussianTotals() {
        assertEquals(1250.0, ReceiptParser.total(listOf("Item 1,000.00", "Subtotal 1,100.00", "TOTAL 1,250.00"))!!, 0.001)
        assertEquals(399.9, ReceiptParser.total(listOf("Хлеб 39,90", "ИТОГО", "399,90"))!!, 0.001)
        assertEquals(1234.5, ReceiptParser.parseAmount("1 234,50")!!, 0.001)
        assertEquals(7.0, ReceiptParser.parseAmount("7")!!, 0.001)
        assertFalse(ReceiptParser.looksLikeReceipt("Dear Ali, see you tomorrow at the library."))
    }

    @Test fun receiptStoreMonthlyTotalsAndCsv() {
        val cal = Calendar.getInstance().apply { clear(); set(2026, Calendar.NOVEMBER, 5, 12, 0) }
        val list = listOf(
            Receipt(merchant = "Bravo", dateMillis = cal.timeInMillis, amount = 10.0, currency = "AZN", category = ReceiptCategory.GROCERY),
            Receipt(merchant = "Socar \"A\"", dateMillis = cal.timeInMillis, amount = 30.5, currency = "AZN", category = ReceiptCategory.TRANSPORT),
            Receipt(merchant = "Lulu", dateMillis = cal.timeInMillis, amount = 5.0, currency = "SAR", category = ReceiptCategory.GROCERY)
        )
        val key = ReceiptStore.monthKey(cal.timeInMillis)
        assertEquals(3, ReceiptStore.inMonth(list, key).size)
        assertEquals(40.5, ReceiptStore.totals(list)["AZN"]!!, 0.001)
        assertEquals(30.5, ReceiptStore.byCategory(list, "AZN")[ReceiptCategory.TRANSPORT]!!, 0.001)
        val csv = ReceiptStore.csv(list) { it.name }
        assertTrue(csv.startsWith("\uFEFFDate,Merchant"))
        assertTrue(csv.contains("\"Socar \"\"A\"\"\""))
        assertEquals(list, ReceiptStore.parse(ReceiptStore.serialize(list)))
    }

    // ------------------------------------------------------------------ ID card redaction

    @Test fun redactorFindsPersonalNumbersOnly() {
        listOf("AZE1234567", "5ZXK2L9", "12.03.1990", "IDAZE12345678<<<<<<<<", "AA1234567", "0501234567").forEach {
            assertTrue(it, Redactor.isSensitive(it))
        }
        listOf("AZƏRBAYCAN", "RESPUBLİKASI", "ƏLİYEV", "Mahir", "SURNAME", "M", "AZE").forEach {
            assertFalse(it, Redactor.isSensitive(it))
        }
    }

    // ------------------------------------------------------------------ bilingual PDF wrap

    @Test fun bilingualPdfWrapsWordsAndKeepsParagraphs() {
        val lines = com.nibras.scan.translate.BilingualPdf.wrap(
            "one two three four\n\nHello",
            { s -> s.length * 10f },
            80f
        )
        assertEquals(listOf("one two", "three", "four", "", "Hello"), lines)
    }

    // ------------------------------------------------------------------ translation routing

    @Test fun offlineFallbacksForMissingLanguages() {
        assertEquals("tr", TranslateLangs.offlineFor("az"))
        assertTrue(TranslateLangs.offlineIsSubstitute("az"))
        assertEquals("ar", TranslateLangs.offlineFor("ar"))
        assertFalse(TranslateLangs.offlineIsSubstitute("ru"))
        assertEquals("id", TranslateLangs.offlineFor("in"))
        assertEquals("zh", TranslateLangs.offlineFor("zh-TW"))
        assertEquals("az", TranslateLangs.defaultTarget("az"))
        assertEquals("az", TranslateLangs.defaultTarget("xx"))
        assertEquals("ru", TranslateLangs.defaultTarget("ru"))
    }

    // ------------------------------------------------------------------ book mode

    private fun page(w: Int, h: Int, curl: (Double) -> Double, spineAt: Int? = null): BookProcessor.Gray {
        val px = IntArray(w * h) { 245 }
        // Text lines every 24 px, bent by curl(x).
        for (x in 20 until w - 20) {
            if (spineAt != null && abs(x - spineAt) < 30) continue
            val dy = curl(x.toDouble() / w)
            var base = 40
            while (base < h - 40) {
                val y = (base + dy).toInt()
                for (t in 0 until 5) if (y + t in 0 until h) px[(y + t) * w + x] = 30
                base += 24
            }
        }
        if (spineAt != null) for (y in 0 until h) for (x in spineAt - 6..spineAt + 6) px[y * w + x] = 70
        return BookProcessor.Gray(w, h, px)
    }

    @Test fun findsSpineOffCentre() {
        val g = page(800, 600, { 0.0 }, spineAt = 430)
        assertEquals(430.0, BookProcessor.findSpine(g).toDouble(), 12.0)
    }

    @Test fun dewarpStraightensCurvedLines() {
        val curl = { t: Double -> 14.0 * sin(t * Math.PI) } // lines bow down 14 px in the middle
        val g = page(600, 600, curl)
        val off = BookProcessor.estimateCurl(g)
        // Offsets should follow the curve (relative to the reference strip).
        val rel = (0 until 600 step 50).map { x -> off[x] - curl(x / 600.0) }
        val spread = rel.maxOrNull()!! - rel.minOrNull()!!
        assertTrue("residual curl $spread px", spread < 5.0)
        val flat = BookProcessor.dewarpGray(g, off)
        // After dewarping, a text line found at the left edge sits at the same height in the middle.
        fun firstInkRow(gr: BookProcessor.Gray, x: Int) = (0 until gr.h).first { gr.px[it * gr.w + x] < 128 }
        assertEquals(firstInkRow(flat, 60).toDouble(), firstInkRow(flat, 300).toDouble(), 3.0)
        assertTrue(abs(firstInkRow(g, 60) - firstInkRow(g, 300)) > 8)
    }

    @Test fun polyFitRecoversCubic() {
        val xs = (0..10).map { it / 10.0 }
        val ys = xs.map { 1 + 2 * it - 3 * it * it + 0.5 * it * it * it }
        val c = BookProcessor.polyFit(xs, ys, xs.map { 1.0 }, 3)!!
        assertArrayEquals(doubleArrayOf(1.0, 2.0, -3.0, 0.5), c, 1e-6)
    }
}
