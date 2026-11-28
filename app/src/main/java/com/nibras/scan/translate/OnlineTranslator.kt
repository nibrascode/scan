package com.nibras.scan.translate

import com.nibras.scan.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Calls the Nibras translate Edge Function (Supabase). The app holds NO API key: the function
 * owns the AI provider key as a server secret and applies size and rate limits.
 * Only the text the user chose to translate is sent; nothing is stored server-side.
 */
object OnlineTranslator {

    const val MAX_CHARS = 6000

    class Result(val text: String, val detectedSource: String?)

    fun isConfigured() = BuildConfig.TRANSLATE_URL.startsWith("https://")

    /** Blocking; throws on any network/server error so the caller can fall back to offline. */
    fun translate(text: String, source: String?, target: String, appVersion: String): Result {
        val body = JSONObject().apply {
            put("text", text.take(MAX_CHARS))
            put("target", target)
            if (!source.isNullOrBlank() && source != "und") put("source", source)
            put("client", "nibras-scan/$appVersion")
        }.toString()
        val conn = (URL(BuildConfig.TRANSLATE_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("X-Nibras-Client", "scan")
        }
        try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val resp = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val o = JSONObject(resp)
            val out = o.optString("translation")
            if (out.isBlank()) throw IllegalStateException("empty")
            return Result(out, o.optString("source").ifBlank { null })
        } finally {
            conn.disconnect()
        }
    }
}
