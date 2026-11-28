package com.nibras.scan.receipt

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.UUID

data class Receipt(
    val id: String = UUID.randomUUID().toString(),
    val merchant: String,
    val dateMillis: Long,
    val amount: Double,
    val currency: String,
    val category: ReceiptCategory,
    val imagePath: String? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/** Receipts live only on the device, in one JSON file inside the app's private storage. */
object ReceiptStore {

    fun dir(c: Context) = File(c.filesDir, "receipts").apply { mkdirs() }
    private fun file(c: Context) = File(dir(c), "receipts.json")

    @Synchronized
    fun load(c: Context): List<Receipt> = runCatching { parse(file(c).readText()) }.getOrDefault(emptyList())

    @Synchronized
    fun save(c: Context, list: List<Receipt>) {
        val f = file(c); val tmp = File(f.path + ".tmp")
        tmp.writeText(serialize(list)); if (!tmp.renameTo(f)) { f.writeText(tmp.readText()); tmp.delete() }
    }

    fun upsert(c: Context, r: Receipt) = save(c, load(c).filter { it.id != r.id } + r)

    fun delete(c: Context, id: String) {
        val all = load(c)
        all.find { it.id == id }?.imagePath?.let { File(it).delete() }
        save(c, all.filter { it.id != id })
    }

    fun serialize(list: List<Receipt>): String = JSONArray().apply {
        list.forEach { r ->
            put(JSONObject().apply {
                put("id", r.id); put("merchant", r.merchant); put("date", r.dateMillis); put("amount", r.amount)
                put("currency", r.currency); put("category", r.category.name); put("image", r.imagePath ?: "")
                put("note", r.note); put("created", r.createdAt)
            })
        }
    }.toString()

    fun parse(json: String): List<Receipt> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Receipt(
                id = o.getString("id"), merchant = o.optString("merchant"), dateMillis = o.getLong("date"),
                amount = o.getDouble("amount"), currency = o.optString("currency", "AZN"),
                category = runCatching { ReceiptCategory.valueOf(o.getString("category")) }.getOrDefault(ReceiptCategory.OTHER),
                imagePath = o.optString("image").ifEmpty { null }, note = o.optString("note"), createdAt = o.optLong("created")
            )
        }
    }

    /** yyyy*12+month key. */
    fun monthKey(millis: Long): Int = Calendar.getInstance().run { timeInMillis = millis; get(Calendar.YEAR) * 12 + get(Calendar.MONTH) }

    fun inMonth(list: List<Receipt>, key: Int) = list.filter { monthKey(it.dateMillis) == key }.sortedByDescending { it.dateMillis }

    /** Totals per currency. */
    fun totals(list: List<Receipt>): Map<String, Double> = list.groupBy { it.currency }.mapValues { e -> e.value.sumOf { it.amount } }

    /** Totals per category (for one currency). */
    fun byCategory(list: List<Receipt>, currency: String): Map<ReceiptCategory, Double> =
        list.filter { it.currency == currency }.groupBy { it.category }.mapValues { e -> e.value.sumOf { it.amount } }

    fun csv(list: List<Receipt>, categoryName: (ReceiptCategory) -> String): String {
        fun q(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
        val df = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT)
        val sb = StringBuilder("\uFEFFDate,Merchant,Category,Amount,Currency,Note\n")
        list.sortedBy { it.dateMillis }.forEach { r ->
            sb.append(df.format(java.util.Date(r.dateMillis))).append(',').append(q(r.merchant)).append(',')
                .append(q(categoryName(r.category))).append(',').append(String.format(java.util.Locale.ROOT, "%.2f", r.amount))
                .append(',').append(r.currency).append(',').append(q(r.note)).append('\n')
        }
        return sb.toString()
    }
}
