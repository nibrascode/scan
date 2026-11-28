package com.nibras.scan.receipt

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.nibras.scan.R
import com.nibras.scan.capture.CaptureFlow
import com.nibras.scan.ocr.OcrEngine
import com.nibras.scan.tools.Ui
import com.nibras.scan.util.FileUtils
import com.nibras.scan.util.InsetsUtil
import com.nibras.scan.util.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Receipt archive: scan → amount/date/merchant extracted on-device → monthly report, CSV and PDF export. */
class ReceiptsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TEXT = "ocr_text"
        const val EXTRA_IMAGE = "image"
        const val EXTRA_CAPTURE = "capture"
        val CURRENCIES = listOf("AZN", "SAR", "USD", "EUR", "TRY", "RUB", "AED", "GBP", "KZT", "UZS")
    }

    private val capture = CaptureFlow(this)
    private lateinit var monthLabel: TextView
    private lateinit var summary: LinearLayout
    private lateinit var list: LinearLayout
    private lateinit var progress: ProgressBar
    private var month = ReceiptStore.monthKey(System.currentTimeMillis())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val (root, header) = Ui.screen(this, getString(R.string.receipts_title))
        setContentView(root); InsetsUtil.apply(root, header)
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(24)) }
        scroll.addView(col); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val rtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
        nav.addView(navBtn(if (rtl) "›" else "‹") { month--; refresh() }, LinearLayout.LayoutParams(dp(48), dp(48)))
        monthLabel = TextView(this).apply {
            gravity = Gravity.CENTER; textSize = 18f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
        }
        nav.addView(monthLabel, LinearLayout.LayoutParams(0, -2, 1f))
        nav.addView(navBtn(if (rtl) "‹" else "›") { month++; refresh() }, LinearLayout.LayoutParams(dp(48), dp(48)))
        col.addView(nav)

        summary = Ui.card(this)
        col.addView(summary, Ui.lp(-1, -2).apply { topMargin = dp(8) })

        col.addView(Ui.primaryButton(this, "+  " + getString(R.string.receipt_add)) { add() }, Ui.lp(-1, dp(50)).apply { topMargin = dp(14) })
        val exports = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        exports.addView(Ui.secondaryButton(this, getString(R.string.receipt_export_csv)) { exportCsv() }, LinearLayout.LayoutParams(0, dp(44), 1f))
        exports.addView(Ui.secondaryButton(this, getString(R.string.receipt_export_pdf)) { exportPdf() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginStart = dp(8) })
        col.addView(exports, Ui.lp(-1, -2).apply { topMargin = dp(10) })

        progress = ProgressBar(this).apply { visibility = View.GONE }
        col.addView(progress, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(10) })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(list, Ui.lp(-1, -2).apply { topMargin = dp(10) })
        col.addView(TextView(this).apply {
            setText(R.string.receipt_private_note); textSize = 12f; setTextColor(ContextCompat.getColor(context, R.color.gray_medium))
            setPadding(dp(4), dp(14), dp(4), 0)
        })

        refresh()
        if (savedInstanceState == null) {
            intent.getStringExtra(EXTRA_TEXT)?.let { text ->
                val img = intent.getStringExtra(EXTRA_IMAGE)?.let { File(it) }?.takeIf { it.exists() }
                edit(fromParsed(ReceiptParser.parse(text), img), isNew = true)
            }
            if (intent.getBooleanExtra(EXTRA_CAPTURE, false)) add()
        }
    }

    private fun dp(v: Int) = Ui.dp(this, v)

    private fun navBtn(t: String, onClick: () -> Unit) = TextView(this).apply {
        text = t; textSize = 26f; gravity = Gravity.CENTER; setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
        setOnClickListener { onClick() }
    }

    fun categoryName(c: ReceiptCategory) = getString(when (c) {
        ReceiptCategory.GROCERY -> R.string.cat_grocery
        ReceiptCategory.RESTAURANT -> R.string.cat_restaurant
        ReceiptCategory.TRANSPORT -> R.string.cat_transport
        ReceiptCategory.HEALTH -> R.string.cat_health
        ReceiptCategory.SHOPPING -> R.string.cat_shopping
        ReceiptCategory.UTILITIES -> R.string.cat_utilities
        ReceiptCategory.OTHER -> R.string.cat_other
    })

    private fun catColor(c: ReceiptCategory) = when (c) {
        ReceiptCategory.GROCERY -> 0xFF2ECC71.toInt(); ReceiptCategory.RESTAURANT -> 0xFFF08C00.toInt()
        ReceiptCategory.TRANSPORT -> 0xFF2F80ED.toInt(); ReceiptCategory.HEALTH -> 0xFFE53935.toInt()
        ReceiptCategory.SHOPPING -> 0xFF8E6CEF.toInt(); ReceiptCategory.UTILITIES -> 0xFF00A884.toInt()
        ReceiptCategory.OTHER -> 0xFF9AA5B1.toInt()
    }

    private fun monthStart(key: Int) = Calendar.getInstance().apply { clear(); set(key / 12, key % 12, 1) }.timeInMillis

    private fun money(v: Double, cur: String) = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(v) + " " + cur

    private fun refresh() {
        monthLabel.text = SimpleDateFormat("LLLL yyyy", resources.configuration.locales[0]).format(Date(monthStart(month)))
        val items = ReceiptStore.inMonth(ReceiptStore.load(this), month)
        summary.removeAllViews()
        val totals = ReceiptStore.totals(items)
        if (totals.isEmpty()) {
            summary.addView(TextView(this).apply { setText(R.string.receipt_empty_month); setTextColor(ContextCompat.getColor(context, R.color.gray_medium)) })
        } else {
            summary.addView(TextView(this).apply {
                setText(R.string.receipt_month_total); setTextColor(ContextCompat.getColor(context, R.color.gray_medium)); textSize = 13f
            })
            totals.entries.sortedByDescending { it.value }.forEach { (cur, v) ->
                summary.addView(TextView(this).apply {
                    text = money(v, cur); textSize = 24f; setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
                })
            }
            val main = totals.maxByOrNull { it.value }!!.key
            val byCat = ReceiptStore.byCategory(items, main)
            val max = byCat.values.maxOrNull() ?: 1.0
            byCat.entries.sortedByDescending { it.value }.forEach { (cat, v) ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, 0) }
                row.addView(TextView(this).apply { text = categoryName(cat) + " · " + money(v, main); textSize = 13f
                    setTextColor(ContextCompat.getColor(context, R.color.gray_dark)) })
                val bar = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(4).toFloat(); setColor(catColor(cat)) } }
                val track = LinearLayout(this)
                track.addView(bar, LinearLayout.LayoutParams(0, dp(8), (v / max).toFloat().coerceAtLeast(0.02f)))
                track.addView(View(this), LinearLayout.LayoutParams(0, dp(8), (1 - v / max).toFloat().coerceAtLeast(0f)))
                row.addView(track, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(4) })
                summary.addView(row)
            }
        }
        list.removeAllViews()
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM, resources.configuration.locales[0])
        items.forEach { r ->
            val row = Ui.card(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setOnClickListener { edit(r, false) }
                setOnLongClickListener { confirmDelete(r); true }
            }
            row.addView(View(this).apply { background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(catColor(r.category)) } },
                LinearLayout.LayoutParams(dp(12), dp(12)))
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
            texts.addView(TextView(this).apply { text = r.merchant.ifBlank { getString(R.string.receipt_unknown_merchant) }; textSize = 15f
                setTypeface(typeface, Typeface.BOLD); setTextColor(ContextCompat.getColor(context, R.color.gray_dark)) })
            texts.addView(TextView(this).apply { text = df.format(Date(r.dateMillis)) + " · " + categoryName(r.category); textSize = 12.5f
                setTextColor(ContextCompat.getColor(context, R.color.gray_medium)) })
            row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply { text = money(r.amount, r.currency); textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue)) })
            list.addView(row, Ui.lp(-1, -2).apply { topMargin = dp(8) })
        }
    }

    private fun fromParsed(p: ParsedReceipt, image: File?): Receipt {
        val stored = image?.let { src ->
            runCatching { File(ReceiptStore.dir(this), "r_${System.currentTimeMillis()}.jpg").also { src.copyTo(it, true) }.absolutePath }.getOrNull()
        }
        return Receipt(merchant = p.merchant, dateMillis = p.dateMillis ?: System.currentTimeMillis(), amount = p.amount ?: 0.0,
            currency = p.currency ?: defaultCurrency(), category = p.category, imagePath = stored)
    }

    private fun defaultCurrency(): String {
        val last = ReceiptStore.load(this).maxByOrNull { it.createdAt }?.currency
        return last ?: when (resources.configuration.locales[0].country) {
            "SA" -> "SAR"; "TR" -> "TRY"; "RU" -> "RUB"; "AE" -> "AED"; "US" -> "USD"; "GB" -> "GBP"; "KZ" -> "KZT"; "UZ" -> "UZS"
            "DE", "FR", "ES", "IT", "NL", "PT" -> "EUR"; else -> "AZN"
        }
    }

    private fun add() {
        capture.start(R.string.receipt_add) { file ->
            progress.visibility = View.VISIBLE
            lifecycleScope.launch {
                val text = withContext(Dispatchers.Default) {
                    runCatching {
                        val bmp = FileUtils.decodeSampled(file.absolutePath, 2400) ?: return@runCatching ""
                        try {
                            val pref = SettingsManager.getOcrLanguage(this@ReceiptsActivity)
                            var t = OcrEngine.recognize(this@ReceiptsActivity, bmp, pref).text
                            if (!ReceiptParser.looksLikeReceipt(t)) {
                                // Try the other main script (e.g. an Arabic receipt in Riyadh).
                                val alt = if (pref == SettingsManager.OcrLanguage.ARABIC) SettingsManager.OcrLanguage.LATIN else SettingsManager.OcrLanguage.ARABIC
                                val t2 = OcrEngine.recognize(this@ReceiptsActivity, bmp, alt).text
                                if (ReceiptParser.looksLikeReceipt(t2) || t2.length > t.length * 2) t = t2
                            }
                            t
                        } finally { bmp.recycle() }
                    }.getOrDefault("")
                }
                progress.visibility = View.GONE
                if (text.isNotBlank() && !ReceiptParser.looksLikeReceipt(text)) {
                    Toast.makeText(this@ReceiptsActivity, R.string.receipt_not_detected, Toast.LENGTH_LONG).show()
                }
                edit(fromParsed(ReceiptParser.parse(text), file), isNew = true)
                file.delete()
            }
        }
    }

    private fun edit(r: Receipt, isNew: Boolean) {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun label(res: Int) = TextView(this).apply { setText(res); textSize = 12f; setTextColor(ContextCompat.getColor(context, R.color.gray_medium)); setPadding(0, dp(8), 0, 0) }
        val merchant = EditText(this).apply { setText(r.merchant); setSingleLine() }
        val amount = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(if (r.amount > 0) String.format(Locale.ROOT, "%.2f", r.amount) else "")
        }
        val cur = Spinner(this).apply {
            val items = (CURRENCIES + r.currency).distinct()
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, items); setSelection(items.indexOf(r.currency))
        }
        val cats = ReceiptCategory.values()
        val cat = Spinner(this).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, cats.map { categoryName(it) }); setSelection(r.category.ordinal)
        }
        var date = r.dateMillis
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM, resources.configuration.locales[0])
        val dateBtn = TextView(this).apply {
            text = df.format(Date(date)); textSize = 16f; setPadding(0, dp(10), 0, dp(10))
            setTextColor(ContextCompat.getColor(context, R.color.nibras_deep_blue))
            setOnClickListener {
                val c = Calendar.getInstance().apply { timeInMillis = date }
                DatePickerDialog(this@ReceiptsActivity, { _, y, m, d ->
                    date = Calendar.getInstance().apply { clear(); set(y, m, d, 12, 0) }.timeInMillis; text = df.format(Date(date))
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        val note = EditText(this).apply { setText(r.note); setSingleLine() }
        form.addView(label(R.string.receipt_merchant)); form.addView(merchant)
        form.addView(label(R.string.receipt_amount))
        val amountRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        amountRow.addView(amount, LinearLayout.LayoutParams(0, -2, 1f)); amountRow.addView(cur, LinearLayout.LayoutParams(-2, -2))
        form.addView(amountRow)
        form.addView(label(R.string.receipt_date)); form.addView(dateBtn)
        form.addView(label(R.string.receipt_category)); form.addView(cat)
        form.addView(label(R.string.receipt_note)); form.addView(note)
        val scroll = ScrollView(this).apply { addView(form) }
        AlertDialog.Builder(this).setTitle(if (isNew) R.string.receipt_check_title else R.string.receipt_edit_title)
            .setView(scroll)
            .setPositiveButton(R.string.save) { _, _ ->
                val v = ReceiptParser.parseAmount(amount.text.toString())
                if (v == null || v <= 0) { Toast.makeText(this, R.string.receipt_amount_invalid, Toast.LENGTH_LONG).show(); return@setPositiveButton }
                val updated = r.copy(merchant = merchant.text.toString().trim(), amount = v, currency = cur.selectedItem as String,
                    category = cats[cat.selectedItemPosition], dateMillis = date, note = note.text.toString().trim())
                ReceiptStore.upsert(this, updated)
                month = ReceiptStore.monthKey(date); refresh()
            }
            .setNegativeButton(R.string.cancel) { _, _ -> if (isNew) r.imagePath?.let { File(it).delete() } }
            .apply { if (!isNew) setNeutralButton(R.string.delete) { _, _ -> confirmDelete(r) } }
            .show()
    }

    private fun confirmDelete(r: Receipt) {
        AlertDialog.Builder(this).setMessage(R.string.receipt_delete_confirm)
            .setPositiveButton(R.string.delete) { _, _ -> ReceiptStore.delete(this, r.id); refresh() }
            .setNegativeButton(R.string.cancel, null).show()
    }

    private fun monthItems() = ReceiptStore.inMonth(ReceiptStore.load(this), month)

    private fun fileStem() = "Receipts_" + SimpleDateFormat("yyyy-MM", Locale.ROOT).format(Date(monthStart(month)))

    private fun exportCsv() {
        val items = monthItems()
        if (items.isEmpty()) { Toast.makeText(this, R.string.receipt_empty_month, Toast.LENGTH_SHORT).show(); return }
        val dir = File(cacheDir, "export_receipts").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val f = File(dir, fileStem() + ".csv").apply { writeText(ReceiptStore.csv(items) { categoryName(it) }) }
        shareFile(f, "text/csv")
    }

    private fun exportPdf() {
        val items = monthItems()
        if (items.isEmpty()) { Toast.makeText(this, R.string.receipt_empty_month, Toast.LENGTH_SHORT).show(); return }
        val dir = File(cacheDir, "export_receipts").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val f = File(dir, fileStem() + ".pdf")
        val doc = PdfDocument()
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 18f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF0D1B3E.toInt() }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10.5f; color = Color.DKGRAY }
        val bold = Paint(body).apply { typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK }
        val df = DateFormat.getDateInstance(DateFormat.SHORT, resources.configuration.locales[0])
        var pageNo = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNo).create())
        var c = page.canvas
        var y = 50f
        c.drawText(getString(R.string.receipts_title) + " — " + monthLabel.text, 40f, y, title); y += 26f
        ReceiptStore.totals(items).forEach { (cur, v) -> c.drawText(getString(R.string.receipt_month_total) + ": " + money(v, cur), 40f, y, bold); y += 16f }
        y += 6f
        val main = ReceiptStore.totals(items).maxByOrNull { it.value }!!.key
        ReceiptStore.byCategory(items, main).entries.sortedByDescending { it.value }.forEach { (cat, v) ->
            c.drawText("• " + categoryName(cat) + ": " + money(v, main), 48f, y, body); y += 14f
        }
        y += 14f
        fun header() {
            c.drawText(getString(R.string.receipt_date), 40f, y, bold); c.drawText(getString(R.string.receipt_merchant), 120f, y, bold)
            c.drawText(getString(R.string.receipt_category), 330f, y, bold); c.drawText(getString(R.string.receipt_amount), 460f, y, bold)
            y += 6f; c.drawLine(40f, y, 555f, y, body); y += 14f
        }
        header()
        items.sortedBy { it.dateMillis }.forEach { r ->
            if (y > 800f) {
                doc.finishPage(page); pageNo++
                page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNo).create()); c = page.canvas; y = 50f; header()
            }
            c.drawText(df.format(Date(r.dateMillis)), 40f, y, body)
            c.drawText(r.merchant.ifBlank { "—" }.take(34), 120f, y, body)
            c.drawText(categoryName(r.category).take(20), 330f, y, body)
            c.drawText(money(r.amount, r.currency), 460f, y, body)
            y += 15f
        }
        c.drawText("Nibras Scan", 40f, 825f, body)
        doc.finishPage(page)
        FileOutputStream(f).use { doc.writeTo(it) }
        doc.close()
        shareFile(f, "application/pdf")
    }

    private fun shareFile(f: File, mime: String) {
        val uri = FileUtils.shareUriFor(this, f)
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = mime; putExtra(Intent.EXTRA_STREAM, uri)
            clipData = android.content.ClipData.newRawUri(f.name, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }, getString(R.string.share)))
    }
}
