package com.nibras.scan.billing

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import com.nibras.scan.R

/** Pro features. [label] is the string shown in "X is a Pro feature". */
enum class ProFeature(val label: Int) {
    DOCX(R.string.export_docx),
    SEARCHABLE_PDF(R.string.searchable_pdf),
    SMART_FOLDERS(R.string.cat_smart_title),
}

object ProGate {
    /** Runs [action] when the user is Pro, otherwise explains and offers the paywall. */
    fun require(a: Activity, feature: ProFeature, action: () -> Unit) {
        if (ProManager.isPro(a)) { action(); return }
        prompt(a, a.getString(R.string.pro_locked, a.getString(feature.label)))
    }

    fun prompt(a: Activity, message: String) {
        if (a.isFinishing) return
        AlertDialog.Builder(a)
            .setTitle(R.string.paywall_title)
            .setMessage(message)
            .setPositiveButton(R.string.paywall_subscribe) { _, _ -> openPaywall(a) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    fun openPaywall(a: Activity) = a.startActivity(Intent(a, PaywallActivity::class.java))
}
