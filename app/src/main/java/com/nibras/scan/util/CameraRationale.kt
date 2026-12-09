package com.nibras.scan.util

import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.nibras.scan.R

/**
 * Prominent in-context explanation shown right before the system CAMERA permission prompt:
 * what the camera is used for and that nothing is uploaded.
 */
object CameraRationale {
    fun show(activity: AppCompatActivity, onContinue: () -> Unit, onCancel: () -> Unit) {
        if (activity.isFinishing) return
        var decided = false
        AlertDialog.Builder(activity)
            .setTitle(R.string.camera_rationale_title)
            .setMessage(R.string.camera_rationale_message)
            .setCancelable(true)
            .setPositiveButton(R.string.camera_rationale_continue) { _, _ -> decided = true; onContinue() }
            .setNegativeButton(R.string.cancel) { _, _ -> decided = true; onCancel() }
            .setOnDismissListener { if (!decided) onCancel() }
            .show()
    }
}
