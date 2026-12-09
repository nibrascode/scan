# Nibras Scan — Google Play hazırlıq siyahısı

## 0. Əlaqə məlumatları (artıq doldurulub)
- E-poçt: nibrascode@gmail.com
- Rəsmi sayt: https://nibrascode.com (Play Console → Store listing → "Sayt" sahəsinə bunu yaz)

## 1. Mütləq əvvəl dəyişdir
- `app/src/main/java/com/nibras/scan/util/AppConfig.kt` → `SUPPORT_EMAIL`
- `docs/privacy-policy.html` və `app/src/main/assets/privacy_policy_*.html` içində `nibrascode@gmail.com` → öz e-poçtun
- Developer adı ("Nibras Code") düzgündürmü yoxla.
- Məxfilik siyasətini hüquqi məsləhət kimi qəbul etmə; yayımlamazdan əvvəl özün oxu.

## 2. Məxfilik siyasəti üçün ictimai URL (Play Console tələb edir)
1. GitHub repo → Settings → Pages → Branch: `main`, folder: `/docs` → Save.
2. URL belə olacaq: `https://<istifadəçi>.github.io/<repo>/privacy-policy.html`
3. Play Console → App content → Privacy policy sahəsinə bu URL-i yaz.

## 3. İmza açarı (bir dəfə)
```
keytool -genkey -v -keystore release.jks -alias nibras -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 release.jks     # çıxışı kopyala
```
GitHub repo → Settings → Secrets and variables → Actions → yeni secret-lər:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` (nibras), `KEY_PASSWORD`.
`release.jks` faylını və parolları ehtiyatda saxla — itirsən yeniləmə verə bilməzsən.
Workflow işləyəndə Artifacts-da `NibrasScan-release-aab` çıxacaq → Play Console-a bunu yüklə (APK yox, AAB).

## 3.1 Texniki tələblər (2026)
- targetSdk **36** (layihədə qoyulub; 31 Avqust 2026-dan yeni tətbiqlər üçün məcburi).
- AAB formatı, Play App Signing (Play Console-da qəbul et).
- 16 KB page size: Tesseract4Android 4.9.0 istifadə olunur. Play Console pre-launch report və ya Android Studio → APK Analyzer ilə yoxla; ML Kit xəbərdarlıq versə, `text-recognition` versiyasını yenilə.
- Yeni fərdi developer hesabları üçün Play qapalı test tələbi (testerlər + müddət) ola bilər — Console-da "Testing requirements"ə bax.

## 4. Store listing (1.3.0)
Hazır mətnlər **22 dildə**: `python3 tools/store_texts.py` → `store/listings/listing_<dil>.txt` (Google Play) və `appgallery_<dil>.txt` (Huawei; **zh-CN məcburidir**). Dillər: en, az, tr, ru, ar, zh-CN, zh-TW, de, fr, es, pt-BR, it, id, ms, hi, ur, fa, uk, kk, uz, ko, ja. Limitlər skriptdə yoxlanılır (ad ≤30, qısa ≤80, tam ≤4000, yeniliklər ≤500).
**Kateqoriya:** Productivity. **Qrafika:** `store/icon-512.png`, `store/feature-graphic-1024x500.png`.

### Nə üçün fərqlənir (Play "minimum functionality / spam" rədd səbəbinə cavab)
Mağaza səhifəsində və ilk screenshot-larda bunları göstərin (hamısı cihazda işləyir):
1. **Kitab rejimi** – açıq kitab, yayılma avtomatik 2 səhifəyə bölünür, bütöv kitab bir PDF.
2. **Mətn → Word (DOCX) + axtarıla bilən PDF**, ərəb OCR (hərəkələr aydın çap olunubsa).
3. **Cihazda tərcümə** az/en/tr/ru ↔ ar.
4. **Ağıllı qovluqlar** (qəbz, vəsiqə, kitab, sənəd) + tam mətn axtarışı.
Qadağa: Qurani-Kərimlə bağlı heç bir mətn/iddia yoxdur (OCR dəqiq çıxarmır).

### Screenshot planı (telefon, 1080×1920, ən azı 5)
1. Ana səhifə: "Skan et → Word", "Kitab rejimi", "Tərcümə" kartları (başlıq: *Book scanner, OCR, Word*)
2. Kitab rejimi: açıq kitab çəkilişi və bölünmüş iki səhifə
3. OCR nəticəsi: mətn + **Word (DOCX)** düyməsi (ərəb nümunəsi sağdan-sola)
4. Tərcümə ekranı (az → ar) və ikidilli PDF
5. Ağıllı qovluqlar çipləri (Qəbzlər / Vəsiqələr / Kitablar / Sənədlər) və axtarış
6. Paywall (Pro: qiymət, yenilənmə şərtləri, bərpa) – yalnız bir screenshot, Pro olduğunu gizlətməyin
Screenshot-larda real şəxsi sənəd göstərməyin (nümunə mətn istifadə edin).

## 5. Data safety (Play Console → App content → Data safety) — 1.3.0 üçün cavablar
- **Data collected: Yes** (yalnız Pro abunəlik təsdiqi üçün):
  - *Purchase history* (alış tokeni, məhsul, sifariş nömrəsi, bitmə tarixi) — App functionality, **collected, not shared**, not optional only if subscribing.
  - *Device or other IDs* → təsadüfi **anonim quraşdırma identifikatoru** (reklam ID deyil) — App functionality.
- **Data shared: No.** Skanlar, şəkillər, mətn, tərcümələr, qəbzlər, vəsiqə surətləri, imza, PIN cihazdan çıxmır.
- Encrypted in transit: **Yes** (HTTPS). Deletion: tətbiqdə "Bütün məlumatları sil" (cihaz) + abunəlik qeydi üçün e-poçtla sorğu.
- İnternet icazəsi: yalnız könüllü ML Kit tərcümə dil paketləri və Pro təsdiqi üçün.
- ML Kit: https://developers.google.com/ml-kit/android-data-disclosure — cavabı uyğunlaşdırın.

## 5a. Pro abunəlik (Play Console → Monetize → Subscriptions)
- `nibras_scan_pro_monthly` — aylıq, **1,99 EUR**; `nibras_scan_pro_yearly` — illik, **9,99 EUR** (təfsilat: `store/PRO_PLAN.md`).
- Grace period + account hold aktiv; RTDN üçün Pub/Sub topic → push endpoint `scan-google-notify` (`supabase/README.md`).
- Supabase `SCAN_GOOGLE_SERVICE_ACCOUNT_JSON` secret-i qoyulana qədər tətbiq cihazdakı Play Billing vəziyyətinə güvənir.
- Pulsuz/Pro bölgüsü: `store/PRO_PLAN.md`. Paywall-da qiymət, yenilənmə, ləğv, bərpa, şərtlər/məxfilik keçidləri var.
- Huawei: `docs/huawei.md`.

## 6. Digər App content bəyanları
- Ads: **No**
- App access: bütün funksiyalar login olmadan açıqdır
- Target audience: **18+ / 13+** (uşaqlara yönəlməyib)
- Content rating (IARC sorğusu): zorakılıq/cinsi/qumar və s. yoxdur → adətən "Everyone"
- Permissions: yalnız Camera (skan üçün əsas funksiya). Ayrıca "sensitive permission" deklarasiyası tələb olunmur.
- Government app / News / Health / Financial: **No**

## 7. Yayımdan əvvəl test
- Real cihazda: kamera icazəsi (izahat dialoqu) → skan → künc düzəlt → PDF → paylaş → OCR (Latın + Ərəb) → Word (DOCX) → kitab rejimi → tərcümə → ağıllı qovluqlar → Ayarlar → məlumatları sil.
- Play: license tester ilə abunə ol / bərpa et / ləğv et; Huawei: sandbox hesabla eyni.
- Android 15/16 cihaz və ya emulyatorda edge-to-edge (status/naviqasiya paneli) düzgün görünürmü yoxla.
- Play Console → Internal testing-də yüklə, pre-launch report-a bax.
