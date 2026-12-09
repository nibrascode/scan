# Nibras Scan (Android, Kotlin) — 1.0.0

Website: https://nibrascode.com/apps/nibras-scan

Sənəd skaneri: kamera və ya qalereya → kənar düzəltmə → filtr → çoxsəhifəli PDF → OCR.

## 1.0.0 sürət
- Kəsim Skia `setPolyToPoly` ilə gedir (köhnə piksel döngüsü yoxdur).
- Çəkiliş `MINIMIZE_LATENCY`; ölçü PDF keyfiyyətinə uyğundur.
- Ağ-qara filtr ən çoxu 1600px üzərində, sonra böyüdülür.
- Səhifə önizləməsi keşlənir.
- Sənəd siyahısı thumbnail-i diskdə saxlayır.

## 1.1
OpenCV və ehtiyat kənar tapma, qalereya, flaş, yarımçıq skanın saxlanması, axtarış, tam çözünürlüklü PDF.

## 1.2.0 (versionCode 4) — fərqləndirici funksiyalar
- **Hərəkəli ərəb OCR** (Tesseract *best* `ara`), Azərbaycan/Latın (ML Kit), Kiril (`rus`); mətndə axtarış, kopyala/paylaş, hərəkələri göstər/gizlət; **axtarıla bilən PDF** (görünməz mətn qatı, Noto şriftləri daxildir).
- **Kitab rejimi**: açıq kitabın bir şəkli → onurğa tapılır, iki səhifəyə bölünür, əyri sətirlər düzləndirilir (`book/BookProcessor.kt`).
- **Skan et və tərcümə et**: yalnız telefonda (ML Kit). Dil paketi bir dəfə yüklənir (susmaya görə Wi-Fi). Azərbaycan, qazax və özbək dilləri oflayn modellərdə olmadığı üçün o istiqamət türkcəyə düşür və tətbiq bunu deyir. Nəticəni **ikidilli PDF** kimi saxlamaq olar.
- **Qəbz arxivi**: qəbzi tanıma, mağaza/tarix/məbləğ/valyuta/kateqoriya, aylıq hesabat, CSV və PDF ixrac.
- **Vəsiqə rejimi**: ön + arxa real ölçüdə bir A4-də, avtomatik + əl ilə qaralama (piksellər silinir).
- **Məxfi qovluqlar**: barmaq izi/üz və ya PIN (PBKDF2), kilidli qovluqlar axtarışda görünmür; backup söndürülüb; ML Kit telemetriyası çıxarılıb.
- Yeni onboarding, ana səhifədə "Ağıllı rejimlər", 30 interfeys dili (`tools/i18n/build_strings.py`).

## 1.3.0 (versionCode 5) — store compliance + Pro
Replaces the unreleased 1.2.1. Everything below runs on the device unless stated.

**Compliance (from 1.2.1)**
- Camera: in-app explanation before the system permission prompt (`util/CameraRationale.kt`) in the scanner, QR scanner and smart-mode capture.
- Settings → Delete all data removes documents, receipts, saved signature, QR history, PIN/biometric choice, session, Pro cache and settings (`util/DataWiper.kt`).
- ID-card copy screen: personal-use-only notice.
- Policies (in-app az/en/zh and `docs/privacy-policy.html`), `store/PLAY_STORE_GUIDE.md` and store texts updated.

**Features that set the app apart**
- Book mode: spreads auto-split into flat pages, batch scan, whole book into one PDF (`Book_…`, filed under Books).
- OCR to editable text → Word (DOCX, RTL kept, `ocr/DocxWriter.kt`) and searchable PDF; Latin, Cyrillic and Arabic (Arabic with diacritics when clearly printed).
- On-device translation az/en/tr/ru ↔ ar (+20 languages; az uses Turkish models and says so).
- Smart folders (receipts, IDs, books, documents; `util/SmartCategory.kt`) + full-text search in OCR text.
- "Scan to Word" card on the first screen.

**Pro subscription** (flavors `play` / `huawei`, same applicationId) — see `store/PRO_PLAN.md`
- Play Billing 8 (`play`), HMS IAP + AppGallery update check (`huawei`); products `nibras_scan_pro_monthly` (EUR 1.99) and `nibras_scan_pro_yearly` (EUR 9.99).
- Paywall with restore, manage, auto-renew disclosure, terms and privacy links (`billing/PaywallActivity.kt`).
- Server verification on Supabase (`supabase/`), falls back to on-device store state.
- Build: `./gradlew assemblePlayDebug assembleHuaweiDebug testPlayDebugUnitTest`; release: `bundlePlayRelease`, `assembleHuaweiRelease -ParmOnly -PhmsAppId=<AGC app id>`.

New strings: `tools/i18n/add_121_strings.py`, `tools/i18n/add_130_strings.py` (hand-translated az/en/tr/ru/ar/zh/de/fr/es/pt/it/id; other locales show English until reviewed).
Store listings in 22 languages: `python3 tools/store_texts.py` → `store/listings/`.
