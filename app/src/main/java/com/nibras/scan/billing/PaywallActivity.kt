package com.nibras.scan.billing

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import com.nibras.scan.R
import com.nibras.scan.tools.Ui

/**
 * Nibras Scan Pro paywall: plans with store prices, subscribe, restore, manage, and the subscription disclosure
 * (auto-renewal, how to cancel) with terms and privacy links. Never blocks the free tools.
 */
class PaywallActivity : ComponentActivity() {
    private lateinit var billing: StoreBilling
    private lateinit var plans: LinearLayout
    private lateinit var status: TextView
    private var products: List<ProProduct> = emptyList()
    private var selected: String = ProProducts.YEARLY
    private lateinit var subscribeBtn: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        billing = StoreBillingFactory.create(this)
        val (root, _) = Ui.screen(this, getString(R.string.paywall_title))
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(Ui.dp(this@PaywallActivity, 16), Ui.dp(this@PaywallActivity, 16), Ui.dp(this@PaywallActivity, 16), Ui.dp(this@PaywallActivity, 24)) }
        scroll.addView(col, LinearLayout.LayoutParams(-1, -2))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        col.addView(TextView(this).apply {
            text = getString(R.string.paywall_subtitle); textSize = 16f
            setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_dark_navy))
        })
        val feats = Ui.card(this)
        listOf(
            getString(R.string.pro_feat_book),
            getString(R.string.pro_feat_export),
            getString(R.string.pro_feat_translate),
            getString(R.string.pro_feat_search),
            getString(R.string.pro_feat_batch, ProManager.FREE_BATCH_PAGES),
        ).forEach { f ->
            feats.addView(TextView(this).apply {
                text = "✓  $f"; textSize = 15f; setPadding(0, Ui.dp(this@PaywallActivity, 5), 0, Ui.dp(this@PaywallActivity, 5))
                setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_dark_navy))
            })
        }
        col.addView(feats, Ui.lp(-1, -2).apply { topMargin = Ui.dp(this@PaywallActivity, 14) })

        plans = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(plans, Ui.lp(-1, -2).apply { topMargin = Ui.dp(this@PaywallActivity, 14) })

        status = TextView(this).apply {
            textSize = 14f; gravity = Gravity.CENTER; text = getString(R.string.paywall_loading)
            setPadding(0, Ui.dp(this@PaywallActivity, 8), 0, Ui.dp(this@PaywallActivity, 8))
        }
        col.addView(status, Ui.lp(-1, -2))

        subscribeBtn = Ui.primaryButton(this, getString(R.string.paywall_subscribe)) { subscribe() }
        subscribeBtn.visibility = View.GONE
        col.addView(subscribeBtn, Ui.lp(-1, Ui.dp(this, 50)))

        col.addView(Ui.secondaryButton(this, getString(R.string.paywall_restore)) { restore() },
            Ui.lp(-1, Ui.dp(this, 46)).apply { topMargin = Ui.dp(this@PaywallActivity, 10) })
        col.addView(Ui.secondaryButton(this, getString(R.string.paywall_manage)) { billing.manage(this) },
            Ui.lp(-1, Ui.dp(this, 46)).apply { topMargin = Ui.dp(this@PaywallActivity, 10) })

        col.addView(TextView(this).apply {
            text = getString(R.string.paywall_disclosure, billing.storeName); textSize = 12f
            setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.gray_dark))
            setPadding(0, Ui.dp(this@PaywallActivity, 14), 0, Ui.dp(this@PaywallActivity, 6))
        })
        val links = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        links.addView(link(R.string.paywall_terms, TERMS_URL))
        links.addView(link(R.string.paywall_privacy, PRIVACY_URL))
        col.addView(links, Ui.lp(-1, -2))

        showActiveIfPro()
        billing.loadProducts { list -> runOnUiThread { onProducts(list) } }
        ProManager.refresh(this, billing) { showActiveIfPro() }
    }

    private fun link(res: Int, url: String) = TextView(this).apply {
        text = getString(res); textSize = 13f; setTypeface(typeface, Typeface.BOLD)
        setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_bright_blue))
        setPadding(Ui.dp(this@PaywallActivity, 12), Ui.dp(this@PaywallActivity, 10), Ui.dp(this@PaywallActivity, 12), Ui.dp(this@PaywallActivity, 10))
        setOnClickListener { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Throwable) {} }
    }

    private fun showActiveIfPro() {
        if (ProManager.isPro(this)) { status.text = getString(R.string.paywall_active); status.setTextColor(Color.parseColor("#2E7D32")) }
    }

    private fun onProducts(list: List<ProProduct>?) {
        if (isFinishing) return
        if (list == null) {
            if (!ProManager.isPro(this)) status.text = getString(R.string.paywall_unavailable)
            return
        }
        products = list
        if (!ProManager.isPro(this)) status.text = ""
        subscribeBtn.visibility = View.VISIBLE
        renderPlans()
    }

    private fun renderPlans() {
        plans.removeAllViews()
        products.forEach { p ->
            val on = p.id == selected
            val row = Ui.card(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                if (on) setBackgroundResource(R.drawable.bg_card_selected)
                setOnClickListener { selected = p.id; renderPlans() }
            }
            val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            left.addView(TextView(this).apply {
                text = getString(if (p.yearly) R.string.paywall_yearly else R.string.paywall_monthly)
                textSize = 16f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_dark_navy))
            })
            if (p.yearly) left.addView(TextView(this).apply {
                text = getString(R.string.paywall_best_value); textSize = 12f
                setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_bright_blue))
            })
            row.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply {
                text = p.price; textSize = 16f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@PaywallActivity, R.color.nibras_dark_navy))
            })
            plans.addView(row, Ui.lp(-1, -2).apply { bottomMargin = Ui.dp(this@PaywallActivity, 8) })
        }
    }

    private fun subscribe() {
        val p = products.firstOrNull { it.id == selected } ?: return
        billing.buy(this, p) { outcome, owned ->
            runOnUiThread {
                when (outcome) {
                    Outcome.OK -> ProManager.onOwned(this, billing, listOfNotNull(owned)) { showActiveIfPro(); Toast.makeText(this, R.string.paywall_active, Toast.LENGTH_LONG).show() }
                    Outcome.OWNED -> restore()
                    Outcome.PENDING, Outcome.CANCELLED -> {}
                    Outcome.FAILED -> Toast.makeText(this, R.string.paywall_purchase_failed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun restore() {
        billing.queryOwned { owned ->
            runOnUiThread {
                if (owned == null) { Toast.makeText(this, R.string.paywall_unavailable, Toast.LENGTH_LONG).show(); return@runOnUiThread }
                ProManager.onOwned(this, billing, owned) { pro ->
                    showActiveIfPro()
                    Toast.makeText(this, if (pro) R.string.paywall_restored else R.string.paywall_nothing_to_restore, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Deprecated("HMS checkout returns through onActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        billing.onActivityResult(requestCode, resultCode, data)
    }

    override fun onDestroy() { billing.close(); super.onDestroy() }

    companion object {
        const val TERMS_URL = "https://nibrascode.com/terms"
        /** Up-to-date 1.3.0 policy (en/az/zh). The nibrascode.com page still shows the 1.1.0 text. */
        const val PRIVACY_URL = "https://nibrascode.github.io/scan/privacy-policy.html"
    }
}
