package com.nibras.scan.capture

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.nibras.scan.CropActivity
import com.nibras.scan.R
import com.nibras.scan.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * "Take a photo or pick one" for the smart modes (receipts, ID card, translate).
 * The photo goes through the normal edge-detection crop screen and comes back as a file.
 * Must be created while the activity is initialising (it registers result launchers).
 */
class CaptureFlow(private val activity: AppCompatActivity, private val crop: Boolean = true) {

    private var onResult: ((File) -> Unit)? = null
    private var pendingCamera: File? = null

    private val cropLauncher = activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val path = r.data?.getStringExtra(CropActivity.EXTRA_RESULT_PATH)
        if (r.resultCode == Activity.RESULT_OK && path != null) onResult?.invoke(File(path))
    }

    private val takePicture = activity.registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = pendingCamera
        pendingCamera = null
        if (ok && f != null && f.length() > 0) deliver(f) else f?.delete()
    }

    private val pick = activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        activity.lifecycleScope.launch {
            val f = withContext(Dispatchers.IO) { FileUtils.copyUriToCache(activity, uri) }
            if (f == null) Toast.makeText(activity, R.string.import_failed, Toast.LENGTH_SHORT).show() else deliver(f)
        }
    }

    private val permission = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else Toast.makeText(activity, R.string.camera_permission_required, Toast.LENGTH_LONG).show()
    }

    /** Shows "Camera / Gallery", then calls [then] with the (cropped) image file. */
    fun start(title: Int, then: (File) -> Unit) {
        onResult = then
        AlertDialog.Builder(activity).setTitle(title)
            .setItems(arrayOf(activity.getString(R.string.source_camera), activity.getString(R.string.import_gallery))) { _, i ->
                if (i == 0) camera() else pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }.show()
    }

    private fun camera() {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchCamera()
        else com.nibras.scan.util.CameraRationale.show(activity,
            onContinue = { permission.launch(Manifest.permission.CAMERA) },
            onCancel = { Toast.makeText(activity, R.string.camera_permission_required, Toast.LENGTH_LONG).show() })
    }

    private fun launchCamera() {
        val f = File(activity.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
        pendingCamera = f
        val uri = FileProvider.getUriForFile(activity, activity.packageName + ".fileprovider", f)
        try { takePicture.launch(uri) } catch (_: Exception) {
            Toast.makeText(activity, R.string.camera_failed, Toast.LENGTH_LONG).show()
        }
    }

    private fun deliver(f: File) {
        if (!crop) { onResult?.invoke(f); return }
        cropLauncher.launch(Intent(activity, CropActivity::class.java)
            .putExtra(CropActivity.EXTRA_RAW_PATH, f.absolutePath)
            .putExtra(CropActivity.EXTRA_RETURN_RESULT, true))
    }
}
