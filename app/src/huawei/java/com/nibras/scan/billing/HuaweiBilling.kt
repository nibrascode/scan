package com.nibras.scan.billing

import android.app.Activity
import android.content.Intent
import com.huawei.hms.iap.Iap
import com.huawei.hms.iap.IapApiException
import com.huawei.hms.iap.IapClient
import com.huawei.hms.iap.entity.OrderStatusCode
import com.huawei.hms.iap.entity.OwnedPurchasesReq
import com.huawei.hms.iap.entity.OwnedPurchasesResult
import com.huawei.hms.iap.entity.ProductInfoReq
import com.huawei.hms.iap.entity.PurchaseIntentReq
import com.huawei.hms.iap.entity.StartIapActivityReq
import org.json.JSONObject

/** HMS In-App Purchases for the AppGallery flavor (native Kotlin port of the Nibras QR HuaweiIapPlugin). */
class HuaweiBilling(private val activity: Activity) : StoreBilling {
    override val storeId = "huawei"
    override val storeName = "HUAWEI AppGallery"

    private val client: IapClient get() = Iap.getIapClient(activity)
    private var pendingBuy: ((Outcome, OwnedSub?) -> Unit)? = null
    private var pendingProduct: String? = null

    private fun code(e: Exception) = (e as? IapApiException)?.statusCode ?: OrderStatusCode.ORDER_STATE_FAILED

    override fun loadProducts(cb: (List<ProProduct>?) -> Unit) {
        client.isEnvReady.addOnSuccessListener {
            val req = ProductInfoReq().apply {
                priceType = IapClient.PriceType.IN_APP_SUBSCRIPTION
                productIds = ProProducts.ALL
            }
            client.obtainProductInfo(req)
                .addOnSuccessListener { r ->
                    val list = r.productInfoList.orEmpty()
                        .filter { it.productId in ProProducts.ALL }
                        .map { ProProduct(it.productId, it.price ?: "", it.productId == ProProducts.YEARLY) }
                        .sortedBy { it.yearly }
                    cb(list.ifEmpty { null })
                }
                .addOnFailureListener { cb(null) }
        }.addOnFailureListener { e ->
            // Not signed in with a HUAWEI ID yet: show the sign-in screen once, then the user taps again.
            val st = (e as? IapApiException)?.status
            if (code(e) == OrderStatusCode.ORDER_HWID_NOT_LOGIN && st?.hasResolution() == true) {
                try { st.startResolutionForResult(activity, REQ_ENV) } catch (_: Throwable) {}
            }
            cb(null)
        }
    }

    override fun buy(activity: Activity, product: ProProduct, cb: (Outcome, OwnedSub?) -> Unit) {
        val req = PurchaseIntentReq().apply {
            productId = product.id
            priceType = IapClient.PriceType.IN_APP_SUBSCRIPTION
        }
        client.createPurchaseIntent(req)
            .addOnSuccessListener { r ->
                val st = r.status
                if (st?.hasResolution() == true) {
                    pendingBuy = cb; pendingProduct = product.id
                    try { st.startResolutionForResult(activity, REQ_BUY) } catch (_: Throwable) { pendingBuy = null; cb(Outcome.FAILED, null) }
                } else cb(Outcome.FAILED, null)
            }
            .addOnFailureListener { e ->
                val c = code(e)
                when {
                    c == OrderStatusCode.ORDER_PRODUCT_OWNED -> cb(Outcome.OWNED, null)
                    c == OrderStatusCode.ORDER_HWID_NOT_LOGIN -> {
                        val st = (e as? IapApiException)?.status
                        if (st?.hasResolution() == true) try { st.startResolutionForResult(activity, REQ_ENV) } catch (_: Throwable) {}
                        cb(Outcome.CANCELLED, null)
                    }
                    else -> cb(Outcome.FAILED, null)
                }
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode == REQ_ENV) return true
        if (requestCode != REQ_BUY) return false
        val cb = pendingBuy ?: return true
        pendingBuy = null
        if (data == null) { cb(Outcome.CANCELLED, null); return true }
        val info = client.parsePurchaseResultInfoFromIntent(data)
        when (info.returnCode) {
            OrderStatusCode.ORDER_STATE_SUCCESS ->
                cb(Outcome.OK, toOwned(info.inAppPurchaseData, info.inAppDataSignature, info.signatureAlgorithm))
            OrderStatusCode.ORDER_STATE_CANCEL -> cb(Outcome.CANCELLED, null)
            OrderStatusCode.ORDER_PRODUCT_OWNED -> cb(Outcome.OWNED, null)
            else -> cb(Outcome.FAILED, null)
        }
        return true
    }

    override fun queryOwned(cb: (List<OwnedSub>?) -> Unit) = query(null, mutableListOf(), null, cb)

    private fun query(token: String?, acc: MutableList<OwnedSub>, alg: String?, cb: (List<OwnedSub>?) -> Unit) {
        val req = OwnedPurchasesReq().apply {
            priceType = IapClient.PriceType.IN_APP_SUBSCRIPTION
            if (token != null) continuationToken = token
        }
        client.obtainOwnedPurchases(req)
            .addOnSuccessListener { r: OwnedPurchasesResult ->
                val a = alg ?: r.signatureAlgorithm
                val data = r.inAppPurchaseDataList.orEmpty()
                val sigs = r.inAppSignature.orEmpty()
                data.forEachIndexed { i, d -> toOwned(d, sigs.getOrNull(i), a)?.let(acc::add) }
                val next = r.continuationToken
                if (!next.isNullOrEmpty()) query(next, acc, a, cb) else cb(acc)
            }
            .addOnFailureListener { cb(null) }
    }

    /** Parses InAppPurchaseData; returns null for purchases that are not an active Nibras Scan Pro subscription. */
    private fun toOwned(data: String?, sig: String?, alg: String?): OwnedSub? {
        if (data.isNullOrEmpty()) return null
        return try {
            val j = JSONObject(data)
            val pid = j.optString("productId")
            if (pid !in ProProducts.ALL) return null
            val exp = j.optLong("expirationDate", 0L).takeIf { it > 0 }
            val valid = j.optBoolean("subIsvalid", true) && j.optInt("purchaseState", 0) == 0 &&
                (exp == null || exp > System.currentTimeMillis())
            if (!valid) null else OwnedSub(pid, j.optString("purchaseToken"), exp, data, sig, alg)
        } catch (_: Throwable) { null }
    }

    override fun manage(activity: Activity) {
        val req = StartIapActivityReq().apply { type = StartIapActivityReq.TYPE_SUBSCRIBE_MANAGER_ACTIVITY }
        client.startIapActivity(req).addOnSuccessListener { it?.startActivity(activity) }
    }

    private companion object { const val REQ_ENV = 7101; const val REQ_BUY = 7102 }
}

object StoreBillingFactory {
    fun create(activity: Activity): StoreBilling = HuaweiBilling(activity)
}
