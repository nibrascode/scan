# Huawei AppGallery build (`huawei` flavor)

* IAP: HMS IAP 6.16.6.306 (`billing/HuaweiBilling.kt`), subscription products `nibras_scan_pro_monthly|yearly`.
* AppGallery update check: `billing/HuaweiAppUpdate.kt` (`com.huawei.hms:appservice` 6.16.2.300), called from `MainActivity`. It must never be obfuscated: `app/proguard-huawei.pro`.
* App id: `-PhmsAppId=<id>` or env `HMS_APP_ID` (GitHub repo variable `HMS_APP_ID`) → manifest meta-data `com.huawei.hms.client.appid`.
* Maven repo `https://developer.huawei.com/repo/` is declared in `settings.gradle`.
* ML Kit (translate model download, language-id) behaviour on phones without Google Play services is **untested**: verify on a real Huawei device before submitting (OCR for Latin/Arabic uses bundled models/Tesseract).
* Privacy policy in Simplified Chinese: `privacy_policy_zh.html`; store texts: `store/listings/appgallery_*.txt` (zh-CN required).
* Build: `./gradlew assembleHuaweiRelease -ParmOnly -PhmsAppId=<id>` (+ signing env, see `.github/workflows/build.yml`).
