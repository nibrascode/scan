package com.nibras.scan.billing

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.nibras.scan.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Pro entitlement of this install.
 *
 * Source of truth is the store (Play Billing / HMS IAP). After a purchase or a restore the purchases are sent to the
 * server (scan-verify edge function, keyed by an anonymous install id) and the cached entitlement is the later of the
 * on-device store state and the server answer. If the server is unreachable or not configured for the store, the
 * on-device store state alone is used, so a paying user is never locked out by a server problem.
 */
object ProManager {
    private const val PREFS = "nibras_pro"
    private const val KEY_UNTIL = "pro_until"
    private const val KEY_INSTALL = "install_id"
    private const val KEY_TR_DAY = "tr_day"
    private const val KEY_TR_COUNT = "tr_count"

    /** Free plan limits (documented in store/PRO_PLAN.md). */
    const val FREE_TRANSLATIONS_PER_DAY = 3
    const val FREE_BOOK_PAGES = 10
    const val FREE_BATCH_PAGES = 30

    /** How long a store-reported subscription keeps Pro without being re-checked (offline tolerance). */
    private const val GRACE_MS = 3L * 24 * 3600 * 1000

    private val main = Handler(Looper.getMainLooper())

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isPro(c: Context): Boolean = prefs(c).getLong(KEY_UNTIL, 0L) > System.currentTimeMillis()

    internal fun setUntil(c: Context, until: Long) { prefs(c).edit().putLong(KEY_UNTIL, until).apply() }

    fun installId(c: Context): String {
        val p = prefs(c)
        p.getString(KEY_INSTALL, null)?.let { return it }
        val id = UUID.randomUUID().toString()
        p.edit().putString(KEY_INSTALL, id).apply()
        return id
    }

    // ------------------------------------------------------------------ free-tier counters
    private fun today() = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    fun translationsLeft(c: Context): Int {
        if (isPro(c)) return Int.MAX_VALUE
        val p = prefs(c)
        val used = if (p.getString(KEY_TR_DAY, "") == today()) p.getInt(KEY_TR_COUNT, 0) else 0
        return (FREE_TRANSLATIONS_PER_DAY - used).coerceAtLeast(0)
    }

    fun consumeTranslation(c: Context) {
        if (isPro(c)) return
        val p = prefs(c)
        val used = if (p.getString(KEY_TR_DAY, "") == today()) p.getInt(KEY_TR_COUNT, 0) else 0
        p.edit().putString(KEY_TR_DAY, today()).putInt(KEY_TR_COUNT, used + 1).apply()
    }

    // ------------------------------------------------------------------ sync with the store
    /** Re-reads the store state, updates the cache, and reports whether the user is Pro (on the main thread). */
    fun refresh(c: Context, billing: StoreBilling, done: ((Boolean) -> Unit)? = null) {
        val app = c.applicationContext
        billing.queryOwned { owned -> onOwned(app, billing, owned, done) }
    }

    fun onOwned(app: Context, billing: StoreBilling, owned: List<OwnedSub>?, done: ((Boolean) -> Unit)? = null) {
        if (owned == null) { post(done, isPro(app)); return }          // store unavailable: keep the cached state
        if (owned.isEmpty()) { setUntil(app, 0L); post(done, false); return }
        val now = System.currentTimeMillis()
        val local = owned.maxOf { (it.expiresAt ?: now) .coerceAtLeast(now) } + GRACE_MS
        setUntil(app, local)
        post(done, true)
        Thread {
            val server = runCatching { verifyOnServer(app, billing, owned) }.getOrNull()
            if (server != null && server.first && server.second != null) {
                // The server saw the same subscription: keep the later of the two expiry dates.
                setUntil(app, maxOf(local, server.second!! + GRACE_MS))
            }
        }.start()
    }

    private fun post(done: ((Boolean) -> Unit)?, value: Boolean) {
        if (done != null) main.post { done(value) }
    }

    /** Returns (pro, expiresAtMillis) from the server, or null if it could not be reached/configured. */
    internal fun verifyOnServer(c: Context, billing: StoreBilling, owned: List<OwnedSub>): Pair<Boolean, Long?>? {
        val base = BuildConfig.SCAN_SUPABASE_URL
        val key = BuildConfig.SCAN_SUPABASE_KEY
        if (base.isEmpty() || key.isEmpty()) return null
        val items = JSONArray()
        for (o in owned) items.put(JSONObject().apply {
            if (billing.storeId == "google") { put("productId", o.productId); put("purchaseToken", o.purchaseToken) }
            else { put("purchaseData", o.purchaseData ?: return@apply); put("signature", o.signature ?: ""); put("signatureAlgorithm", o.signatureAlgorithm ?: "") }
        })
        val body = JSONObject().put("store", billing.storeId).put("install_id", installId(c)).put("purchases", items)
        val conn = (URL("$base/functions/v1/scan-verify").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 8000; readTimeout = 12000; doOutput = true
            setRequestProperty("content-type", "application/json")
            setRequestProperty("apikey", key); setRequestProperty("authorization", "Bearer $key")
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            if (conn.responseCode != 200) return null
            val res = JSONObject(conn.inputStream.bufferedReader().readText())
            val exp = res.optString("expiresAt").takeIf { it.isNotEmpty() && it != "null" }?.let(::parseIso)
            return res.optBoolean("pro") to exp
        } finally { conn.disconnect() }
    }

    internal fun parseIso(s: String): Long? = runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            .parse(s.substringBefore('.').substringBefore('+').removeSuffix("Z"))?.time
    }.getOrNull()
}
