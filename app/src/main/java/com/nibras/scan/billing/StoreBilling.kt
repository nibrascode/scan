package com.nibras.scan.billing

import android.app.Activity
import android.content.Intent

/** Pro subscription product ids. Identical in Google Play Console and AppGallery Connect. */
object ProProducts {
    const val MONTHLY = "nibras_scan_pro_monthly"
    const val YEARLY = "nibras_scan_pro_yearly"
    val ALL = listOf(MONTHLY, YEARLY)
}

/** A subscription offered in the paywall; [price] is the store-localised price string. */
data class ProProduct(val id: String, val price: String, val yearly: Boolean, val handle: Any? = null)

/** A subscription the store reports as currently owned. [expiresAt] is epoch millis when the store tells us. */
data class OwnedSub(
    val productId: String,
    val purchaseToken: String,
    val expiresAt: Long? = null,
    val purchaseData: String? = null,      // Huawei: signed InAppPurchaseData JSON
    val signature: String? = null,         // Huawei: its signature
    val signatureAlgorithm: String? = null,
)

enum class Outcome { OK, CANCELLED, OWNED, PENDING, FAILED }

/** Store-specific purchases. The play and huawei source sets each provide [StoreBillingFactory]. */
interface StoreBilling {
    /** "google" or "huawei" (sent to the server). */
    val storeId: String
    /** Human readable store name for the disclosure text. */
    val storeName: String

    /** Products with localised prices; null when the store is unavailable on this device. */
    fun loadProducts(cb: (List<ProProduct>?) -> Unit)

    fun buy(activity: Activity, product: ProProduct, cb: (Outcome, OwnedSub?) -> Unit)

    /** Active subscriptions owned by the store account; null when the store could not be queried. */
    fun queryOwned(cb: (List<OwnedSub>?) -> Unit)

    fun manage(activity: Activity)

    /** Huawei checkout / sign-in screens return here. True when the result belonged to this backend. */
    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean = false

    fun close() {}
}
