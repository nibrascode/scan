package com.nibras.scan.util

object AppConfig {
    const val SUPPORT_EMAIL = "nibrascode@gmail.com"
    const val WEBSITE_URL = "https://nibrascode.com"

    /** Public store page used when sharing the app and as the rate fallback (per flavor, see StoreLinks). */
    val PLAY_STORE_URL: String get() = StoreLinks.STORE_URL

    /** Store app deep link used by "Rate app" (per flavor, see StoreLinks). */
    val PLAY_MARKET_URI: String get() = StoreLinks.MARKET_URI
}
