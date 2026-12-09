package com.nibras.scan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.nibras.scan.receipt.ReceiptStore
import com.nibras.scan.tools.QrHistory
import com.nibras.scan.util.DataWiper
import com.nibras.scan.util.FileUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataWiperTest {

    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Test fun wipeAllRemovesFilesAndPreferences() {
        File(FileUtils.documentsDir(ctx), "a.pdf").writeText("x")
        File(FileUtils.documentsDir(ctx), "folder").mkdirs()
        File(FileUtils.documentsDir(ctx), "folder/.nibraslock").writeText("1")
        File(ReceiptStore.dir(ctx), "r.json").writeText("{}")
        File(ctx.filesDir, "signatures").mkdirs()
        File(ctx.filesDir, "signatures/signature.png").writeText("png")
        File(ctx.cacheDir, "capture_1.jpg").writeText("jpg")
        QrHistory.add(ctx, QrHistory.Entry("https://nibrascode.com", "QR", 1))
        ctx.getSharedPreferences("nibras_lock", Context.MODE_PRIVATE).edit().putString("pin_hash", "h").putBoolean("biometric", true).commit()
        ctx.getSharedPreferences("nibras_settings", Context.MODE_PRIVATE).edit().putString("default_filter", "GRAY").commit()
        ctx.getSharedPreferences("nibras_privacy", Context.MODE_PRIVATE).edit().putBoolean("accepted", true).commit()

        DataWiper.wipeAll(ctx)

        assertTrue(FileUtils.documentsDir(ctx).listFiles().isNullOrEmpty())
        assertFalse(File(ReceiptStore.dir(ctx), "r.json").exists())
        assertFalse(File(ctx.filesDir, "signatures").exists())
        assertTrue(ctx.cacheDir.listFiles().isNullOrEmpty())
        assertTrue(QrHistory.load(ctx).isEmpty())
        for (name in DataWiper.PREF_FILES) assertEquals(name, 0, ctx.getSharedPreferences(name, Context.MODE_PRIVATE).all.size)
        // the consent record is not user content and is kept
        assertTrue(ctx.getSharedPreferences("nibras_privacy", Context.MODE_PRIVATE).getBoolean("accepted", false))
    }
}
