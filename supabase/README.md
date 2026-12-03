# Nibras Scan Pro — server side (Supabase)

Project: **NibrasQR** (`rbnhwyvpuobdmgqjdiyj`), shared with Nibras QR (the free plan allows 2 active projects). Everything is prefixed `scan_`.
**Do not run `supabase db push`** here: migration timestamps differ from the QR repo. Apply SQL through the management API / psql.

## Database (`migrations/20261203200000_scan_pro.sql`, already applied)
`scan_purchases`, `scan_notifications`, function `scan_pro_state(install_id)`. RLS on, anon/authenticated have no access; only the service role (edge functions) reads/writes.

## Edge Functions
| Function | JWT | Called by | Purpose |
|---|---|---|---|
| `scan-verify` | yes (anon key) | the app, after purchase / restore | verifies the purchase with Google or Huawei, stores it, returns `{pro, expiresAt}` |
| `scan-huawei-notify` | no, `?key=SCAN_NOTIFY_KEY` | HUAWEI IAP subscription notifications | updates status |
| `scan-google-notify` | no, `?key=SCAN_NOTIFY_KEY` | Google Pub/Sub push (RTDN) | updates status |

Deploy (never `db push`): `supabase functions deploy <name> --remote=rbnhwyvpuobdmgqjdiyj --use-api --yes`.

## Secrets (Project Settings → Edge Functions → Secrets)
| Name | Status | What |
|---|---|---|
| `SCAN_NOTIFY_KEY` | **set** | random key appended to the two notify URLs |
| `SCAN_GOOGLE_SERVICE_ACCOUNT_JSON` | **missing** | Google Cloud service-account JSON with Play Console access (Users & permissions → *View financial data* + *Manage orders and subscriptions*), Android Publisher API enabled |
| `SCAN_HUAWEI_CLIENT_ID`, `SCAN_HUAWEI_CLIENT_SECRET` | **missing** | AGC API client (Connect API → Credentials) with IAP access |
| `SCAN_HUAWEI_IAP_PUBLIC_KEY` | **missing** | AGC → Earn → In-App Purchases → Settings → public key (verifies the signed receipt) |
| `SCAN_HUAWEI_APP_ID` | optional | AGC app id of Nibras Scan |
| `SCAN_HUAWEI_IAP_SITES` | optional | comma-separated IAP site domains if not the default |

Until the Google/Huawei secrets exist `scan-verify` answers `"not configured"` for that store and the app trusts the on-device store state (Play Billing / HMS IAP), so purchases still work.

## Endpoints
* Verify: `https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/scan-verify` (app, anon key, public by design)
* Huawei notifications URL (AGC): `https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/scan-huawei-notify?key=<SCAN_NOTIFY_KEY>`
* Google RTDN push endpoint (Pub/Sub subscription): `https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/scan-google-notify?key=<SCAN_NOTIFY_KEY>`
