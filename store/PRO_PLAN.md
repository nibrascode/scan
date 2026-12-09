# Nibras Scan Pro — plan, products, free/Pro split

## Free vs Pro
| Free (always) | Pro (subscription) |
|---|---|
| Camera/gallery scan, edge detection, crop, filters, multi-page PDF (up to **30 pages per document**) | Large batches: **more than 30 pages** per document |
| OCR (Latin, Cyrillic, Arabic): view, search, copy, share, **TXT** | **Word (DOCX) export** and **searchable PDF** (text layer) |
| Book mode: spread split, flat pages, up to **10 pages per book scan** | **Unlimited book mode**: whole book in one PDF |
| On-device translation: **3 per day** | **Unlimited** translation |
| Folders, name + full-text search, private (PIN/biometric) folders | **Smart folders** (Receipts / IDs / Books / Documents, automatic) |
| Merge, edit pages, sign, compress, watermark, password, JPG export, QR/barcode, receipts archive, ID-card copy | — |

Constants live in `billing/ProManager.kt` (`FREE_TRANSLATIONS_PER_DAY`, `FREE_BOOK_PAGES`, `FREE_BATCH_PAGES`). No scan is ever deleted: over the limit the user is asked to remove pages or subscribe.

## Products (identical in both stores)
| Product id | Type | Period | Price (base) |
|---|---|---|---|
| `nibras_scan_pro_monthly` | Auto-renewing subscription | 1 month (P1M) | EUR 1.99 |
| `nibras_scan_pro_yearly` | Auto-renewing subscription | 1 year (P1Y) | EUR 9.99 |

**Google Play Console** → Monetize → Subscriptions → create subscription `nibras_scan_pro_monthly` / `nibras_scan_pro_yearly`, each with one base plan (auto-renewing, monthly / yearly), grace period + account hold on, activate. Link a Pub/Sub topic for real-time developer notifications (RTDN) pointing at the `scan-google-notify` push endpoint (see `supabase/README.md`).

**AppGallery Connect** → My apps → Nibras Scan → Earn → In-App Purchases → Products → add *Auto-renewable subscription group* "Nibras Scan Pro" containing `nibras_scan_pro_monthly` (1 month) and `nibras_scan_pro_yearly` (1 year). Copy the IAP **public key** (Earn → In-App Purchases → Settings), set the notification URL to `scan-huawei-notify`, and give the app id to the build (`HMS_APP_ID`).

## Review notes
- Paywall shows price, period, auto-renewal terms, cancel instructions, restore, terms and privacy links. Free tools never sit behind the paywall.
- Play Data safety: declares *Purchase history* / *Device or other IDs* (anonymous install id) collected for app functionality, encrypted in transit, deletion on request; no data shared; photos/documents processed on device only.
