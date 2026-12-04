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
