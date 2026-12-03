package com.nibras.scan.util

import android.content.Context
import com.nibras.scan.receipt.ReceiptStore
import com.nibras.scan.repo.ScanSession
import com.nibras.scan.security.LockManager
import com.nibras.scan.tools.QrHistory
import java.io.File

/** "Delete all data": removes everything the app stored for the user on this device. */
object DataWiper {

    /** Preference files holding user data or choices. The consent record and OCR-data flag are kept. */
    val PREF_FILES = listOf("nibras_lock", "nibras_session", "nibras_qr", "nibras_settings", "nibras_pro")

    fun wipeAll(c: Context) {
        FileUtils.documentsDir(c).listFiles()?.forEach { it.deleteRecursively() }
        FileUtils.pagesDir(c).listFiles()?.forEach { it.deleteRecursively() }
        ReceiptStore.dir(c).deleteRecursively()
        File(c.filesDir, "signatures").deleteRecursively()
        QrHistory.clear(c)
        ScanSession.clear()
        LockManager.relockAll()
        PREF_FILES.forEach { c.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
        c.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        c.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
    }
}
