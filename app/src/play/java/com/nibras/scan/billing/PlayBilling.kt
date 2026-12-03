package com.nibras.scan.billing

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/** Google Play Billing (v8) subscriptions. */
class PlayBilling(private val activity: Activity) : StoreBilling {
    override val storeId = "google"
    override val storeName = "Google Play"

    private var buyCb: ((Outcome, OwnedSub?) -> Unit)? = null

    private val listener = PurchasesUpdatedListener { result, purchases ->
        val cb = buyCb
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val p = purchases.orEmpty().firstOrNull { it.products.any { id -> id in ProProducts.ALL } }
                if (p == null) { buyCb = null; cb?.invoke(Outcome.FAILED, null) }
                else if (p.purchaseState == Purchase.PurchaseState.PENDING) { buyCb = null; cb?.invoke(Outcome.PENDING, null) }
                else { acknowledge(p); buyCb = null; cb?.invoke(Outcome.OK, toOwned(p)) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> { buyCb = null; cb?.invoke(Outcome.CANCELLED, null) }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> { buyCb = null; cb?.invoke(Outcome.OWNED, null) }
            else -> { buyCb = null; cb?.invoke(Outcome.FAILED, null) }
        }
    }

    private val client: BillingClient = BillingClient.newBuilder(activity.applicationContext)
        .setListener(listener)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    private fun withClient(onFail: () -> Unit, block: () -> Unit) {
        if (client.isReady) { block(); return }
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(r: BillingResult) {
                if (r.responseCode == BillingClient.BillingResponseCode.OK) block() else onFail()
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    override fun loadProducts(cb: (List<ProProduct>?) -> Unit) = withClient({ cb(null) }) {
        val params = QueryProductDetailsParams.newBuilder().setProductList(
            ProProducts.ALL.map {
                QueryProductDetailsParams.Product.newBuilder().setProductId(it).setProductType(BillingClient.ProductType.SUBS).build()
            }).build()
        client.queryProductDetailsAsync(params) { r, res ->
            if (r.responseCode != BillingClient.BillingResponseCode.OK) { cb(null); return@queryProductDetailsAsync }
            val list = res.productDetailsList.mapNotNull { d ->
                val offer = d.subscriptionOfferDetails?.firstOrNull() ?: return@mapNotNull null
                val phase = offer.pricingPhases.pricingPhaseList.lastOrNull() ?: return@mapNotNull null
                ProProduct(d.productId, phase.formattedPrice, d.productId == ProProducts.YEARLY, Pair(d, offer.offerToken))
            }.sortedBy { it.yearly }
            cb(list.ifEmpty { null })
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun buy(activity: Activity, product: ProProduct, cb: (Outcome, OwnedSub?) -> Unit) {
        val (details, token) = product.handle as? Pair<ProductDetails, String> ?: run { cb(Outcome.FAILED, null); return }
        val params = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details).setOfferToken(token).build())).build()
        buyCb = cb
        val r = client.launchBillingFlow(activity, params)
        if (r.responseCode != BillingClient.BillingResponseCode.OK) { buyCb = null; cb(Outcome.FAILED, null) }
    }

    override fun queryOwned(cb: (List<OwnedSub>?) -> Unit) = withClient({ cb(null) }) {
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()) { r, list ->
            if (r.responseCode != BillingClient.BillingResponseCode.OK) { cb(null); return@queryPurchasesAsync }
            list.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach(::acknowledge)
            cb(list.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.mapNotNull(::toOwned))
        }
    }

    private fun toOwned(p: Purchase): OwnedSub? {
        val id = p.products.firstOrNull { it in ProProducts.ALL } ?: return null
        return OwnedSub(id, p.purchaseToken)   // Play does not give an expiry on-device; the server resolves it
    }

    /** Subscriptions must be acknowledged within 3 days or Google refunds them. */
    private fun acknowledge(p: Purchase) {
        if (p.purchaseState != Purchase.PurchaseState.PURCHASED || p.isAcknowledged) return
        client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) { }
    }

    override fun manage(activity: Activity) {
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?package=${activity.packageName}")
        activity.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    override fun close() { try { client.endConnection() } catch (_: Throwable) {} }
}

object StoreBillingFactory {
    fun create(activity: Activity): StoreBilling = PlayBilling(activity)
}
