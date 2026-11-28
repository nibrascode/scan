package com.nibras.scan.security

import android.text.InputType
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.nibras.scan.R
import com.nibras.scan.tools.Ui

/** Biometric-or-PIN prompts used by private folders. */
object LockPrompt {

    private const val AUTH = BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun canUseBiometric(a: AppCompatActivity) =
        BiometricManager.from(a).canAuthenticate(AUTH) == BiometricManager.BIOMETRIC_SUCCESS

    /** Makes sure a PIN exists (asks to create one), then runs [then]. */
    fun ensurePin(a: AppCompatActivity, then: () -> Unit) {
        if (LockManager.hasPin(a)) { then(); return }
        createPin(a, then)
    }

    fun createPin(a: AppCompatActivity, then: () -> Unit) {
        val et = pinField(a)
        AlertDialog.Builder(a).setTitle(R.string.lock_create_pin).setMessage(R.string.lock_create_pin_desc)
            .setView(wrap(a, et))
            .setPositiveButton(R.string.save) { _, _ ->
                val pin = et.text.toString()
                if (!LockManager.isValidPin(pin)) { Toast.makeText(a, R.string.lock_pin_invalid, Toast.LENGTH_LONG).show(); return@setPositiveButton }
                val confirm = pinField(a)
                AlertDialog.Builder(a).setTitle(R.string.lock_confirm_pin).setView(wrap(a, confirm))
                    .setPositiveButton(R.string.save) { _, _ ->
                        if (confirm.text.toString() == pin) { LockManager.setPin(a, pin); then() }
                        else Toast.makeText(a, R.string.lock_pin_mismatch, Toast.LENGTH_LONG).show()
                    }.setNegativeButton(R.string.cancel, null).show()
            }.setNegativeButton(R.string.cancel, null).show()
    }

    /** Biometric first (if enabled and available), PIN as fallback. */
    fun unlock(a: AppCompatActivity, title: String, onOk: () -> Unit) {
        if (LockManager.useBiometric(a) && canUseBiometric(a)) {
            val prompt = BiometricPrompt(a, ContextCompat.getMainExecutor(a), object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onOk()
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON || errorCode == BiometricPrompt.ERROR_LOCKOUT ||
                        errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT || errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS) askPin(a, title, onOk)
                }
            })
            prompt.authenticate(BiometricPrompt.PromptInfo.Builder()
                .setTitle(title).setSubtitle(a.getString(R.string.lock_unlock_subtitle))
                .setNegativeButtonText(a.getString(R.string.lock_use_pin))
                .setAllowedAuthenticators(AUTH).build())
        } else askPin(a, title, onOk)
    }

    fun askPin(a: AppCompatActivity, title: String, onOk: () -> Unit) {
        if (!LockManager.hasPin(a)) { createPin(a, onOk); return }
        val et = pinField(a)
        AlertDialog.Builder(a).setTitle(title).setMessage(R.string.lock_enter_pin).setView(wrap(a, et))
            .setPositiveButton(R.string.lock_unlock) { _, _ ->
                if (LockManager.checkPin(a, et.text.toString())) onOk()
                else Toast.makeText(a, R.string.lock_wrong_pin, Toast.LENGTH_LONG).show()
            }.setNegativeButton(R.string.cancel, null).show()
    }

    private fun pinField(a: AppCompatActivity) = EditText(a).apply {
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        hint = a.getString(R.string.lock_pin_hint)
    }

    private fun wrap(a: AppCompatActivity, et: EditText) = FrameLayout(a).apply {
        setPadding(Ui.dp(a, 20), Ui.dp(a, 8), Ui.dp(a, 20), 0); addView(et)
    }
}
