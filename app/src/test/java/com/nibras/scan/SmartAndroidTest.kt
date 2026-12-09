package com.nibras.scan

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import androidx.test.core.app.ApplicationProvider
import com.nibras.scan.idcard.IdCardComposer
import com.nibras.scan.ocr.OcrWord
import com.nibras.scan.ocr.SearchablePdf
import com.nibras.scan.security.LockManager
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class SmartAndroidTest {

    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Test fun searchablePdfHasSelectableAzerbaijaniArabicAndCyrillicText() {
        PDFBoxResourceLoader.init(ctx)
        val out = File(ctx.cacheDir, "s.pdf")
        val words = listOf(
            OcrWord("Azərbaycan", Rect(40, 40, 300, 80)),
            OcrWord("Привет", Rect(40, 120, 260, 160)),
            OcrWord("كِتَابٌ", Rect(300, 200, 520, 250))
        )
        SearchablePdf.forContext(ctx).write(1, out, 80) {
            SearchablePdf.PageInput(Bitmap.createBitmap(600, 848, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }, words)
        }
        PDDocument.load(out).use { doc ->
            assertEquals(1, doc.numberOfPages)
            val text = PDFTextStripper().getText(doc)
            assertTrue(text, text.contains("Azərbaycan"))
            assertTrue(text, text.contains("Привет"))
            // Arabic is stored in visual order; extraction yields the letters (order depends on the viewer).
            assertTrue(text, text.contains("ك") && text.contains("ب"))
        }
    }

    @Test fun idCardOnA4AndRedactionBurnsPixels() {
        val card = Bitmap.createBitmap(856, 540, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
        val red = IdCardComposer.redact(card, listOf(android.graphics.RectF(100f, 100f, 300f, 160f)))
        assertEquals(Color.BLACK, red.getPixel(200, 130))
        assertEquals(Color.WHITE, red.getPixel(600, 400))
        val page = IdCardComposer.compose(red, card)
        assertEquals(IdCardComposer.PAGE_W, page.width)
        assertEquals(IdCardComposer.PAGE_H, page.height)
        // Real ID-1 size at 250 dpi.
        assertEquals(843.0, IdCardComposer.CARD_W.toDouble(), 2.0)
    }

    @Test fun pinHashAndPrivateFolders() {
        assertFalse(LockManager.isValidPin("12a4"))
        assertTrue(LockManager.isValidPin("2468"))
        LockManager.setPin(ctx, "2468")
        assertTrue(LockManager.checkPin(ctx, "2468"))
        assertFalse(LockManager.checkPin(ctx, "2469"))
        val dir = File(ctx.filesDir, "docs/Private").apply { mkdirs() }
        LockManager.lock(dir)
        assertTrue(LockManager.isLocked(dir))
        assertFalse(LockManager.isUnlocked(dir))
        assertEquals(setOf(dir.absolutePath), LockManager.hiddenFolders(listOf(dir)))
        LockManager.markUnlocked(dir, now = 1000)
        assertTrue(LockManager.isUnlocked(dir, now = 2000))
        assertFalse(LockManager.isUnlocked(dir, now = 1000 + 6 * 60 * 1000))
        LockManager.removeLock(dir)
        assertTrue(LockManager.isUnlocked(dir))
    }

    @Test fun newScreensLaunch() {
        Robolectric.buildActivity(com.nibras.scan.receipt.ReceiptsActivity::class.java).setup().get().let { assertFalse(it.isFinishing) }
        Robolectric.buildActivity(com.nibras.scan.idcard.IdCardActivity::class.java).setup().get().let { assertFalse(it.isFinishing) }
        Robolectric.buildActivity(com.nibras.scan.OnboardingActivity::class.java).setup().get().let { assertFalse(it.isFinishing) }
        Robolectric.buildActivity(com.nibras.scan.translate.TranslateActivity::class.java,
            android.content.Intent(ctx, com.nibras.scan.translate.TranslateActivity::class.java)
                .putExtra(com.nibras.scan.translate.TranslateActivity.EXTRA_TEXT, "مرحبا")).setup().get().let { assertFalse(it.isFinishing) }
        Robolectric.buildActivity(com.nibras.scan.billing.PaywallActivity::class.java).setup().get().let { assertFalse(it.isFinishing) }
        Robolectric.buildActivity(MainActivity::class.java).setup().get().let { a ->
            val modes = a.findViewById<android.widget.LinearLayout>(R.id.smartModes)
            assertEquals(8, modes.childCount)   // book, Word, translate, Arabic OCR, receipts, ID, private, Pro
        }
    }
}
