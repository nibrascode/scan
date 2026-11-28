package com.nibras.scan.security

import android.content.Context
import android.util.Base64
import java.io.File
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Private folders. A folder is locked when it contains a ".nibraslock" marker. Its documents are
 * hidden from the library and from search until the user unlocks with biometrics or the app PIN.
 * The PIN is stored only as a salted PBKDF2-SHA256 hash. Unlocks expire after [UNLOCK_MS].
 */
object LockManager {

    const val MARKER = ".nibraslock"
    private const val PREFS = "nibras_lock"
    private const val UNLOCK_MS = 5 * 60 * 1000L
    private const val ITER = 120_000

    private val unlockedUntil = mutableMapOf<String, Long>()

    fun isLocked(folder: File) = File(folder, MARKER).exists()

    fun lock(folder: File) { File(folder, MARKER).writeText("1"); unlockedUntil.remove(folder.absolutePath) }

    fun removeLock(folder: File) { File(folder, MARKER).delete(); unlockedUntil.remove(folder.absolutePath) }

    fun isUnlocked(folder: File, now: Long = System.currentTimeMillis()): Boolean =
        !isLocked(folder) || (unlockedUntil[folder.absolutePath] ?: 0L) > now

    fun markUnlocked(folder: File, now: Long = System.currentTimeMillis()) { unlockedUntil[folder.absolutePath] = now + UNLOCK_MS }

    fun relockAll() = unlockedUntil.clear()

    /** Folders whose documents must stay hidden right now. */
    fun hiddenFolders(folders: List<File>): Set<String> = folders.filter { !isUnlocked(it) }.map { it.absolutePath }.toSet()

    // ------------------------------------------------------------------ PIN

    fun hasPin(c: Context) = prefs(c).contains("hash")

    fun setPin(c: Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs(c).edit().putString("salt", b64(salt)).putString("hash", b64(hash(pin, salt))).apply()
    }

    fun checkPin(c: Context, pin: String): Boolean {
        val p = prefs(c)
        val salt = p.getString("salt", null)?.let { unb64(it) } ?: return false
        val stored = p.getString("hash", null)?.let { unb64(it) } ?: return false
        return constantTimeEquals(hash(pin, salt), stored)
    }

    fun isValidPin(pin: String) = pin.length in 4..12 && pin.all { it.isDigit() }

    fun useBiometric(c: Context) = prefs(c).getBoolean("bio", true)
    fun setUseBiometric(c: Context, on: Boolean) = prefs(c).edit().putBoolean("bio", on).apply()

    internal fun hash(pin: String, salt: ByteArray): ByteArray =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(pin.toCharArray(), salt, ITER, 256)).encoded

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var r = 0
        for (i in a.indices) r = r or (a[i].toInt() xor b[i].toInt())
        return r == 0
    }

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun b64(b: ByteArray) = Base64.encodeToString(b, Base64.NO_WRAP)
    private fun unb64(s: String) = Base64.decode(s, Base64.NO_WRAP)
}
