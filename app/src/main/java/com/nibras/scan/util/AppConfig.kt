package com.nibras.scan.util

import com.nibras.scan.BuildConfig

object AppConfig {
    const val SUPPORT_EMAIL = "nibrascode@gmail.com"
    const val WEBSITE_URL = "https://nibrascode.com"

    /** True in the `huawei` (AppGallery) flavor: share/rate links must point to AppGallery, not Google Play. */
    private val IS_HUAWEI = BuildConfig.STORE == "huawei"

    /** AppGallery Connect app id of Nibras Scan. */
    private const val APPGALLERY_APP_ID = "119541895"

    /** Public store page used when sharing the app and as the rate fallback. */
    val PLAY_STORE_URL: String = if (IS_HUAWEI) "https://appgallery.huawei.com/app/C$APPGALLERY_APP_ID"
        else "https://play.google.com/store/apps/details?id=com.nibras.scan"

    /** Store app deep link used by "Rate app". */
    val PLAY_MARKET_URI: String = if (IS_HUAWEI) "appmarket://details?id=com.nibras.scan"
        else "market://details?id=com.nibras.scan"
}
