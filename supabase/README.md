# Nibras Scan – online translation backend

`functions/nibras-scan-translate` is a **new, self-contained** Supabase Edge Function used by the
"Online · AI" engine of Scan & translate (app 1.2.0+). It imports nothing from other functions and creates
no tables, so deploying it does not change any existing object (Lemon / Nibras QR functions stay untouched).

The app works without it: if the function is missing or fails, the app falls back to the offline
ML Kit engine automatically.

## Deploy (one time)

```bash
cd supabase
npx supabase login                      # or SUPABASE_ACCESS_TOKEN in the env
npx supabase secrets set GEMINI_API_KEY=<your key> --project-ref <ref>
npx supabase functions deploy nibras-scan-translate --no-verify-jwt --project-ref <ref>
```

The 1.2.0 build points at `https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/nibras-scan-translate`
(the Nibras project used for the Huawei QR functions). To use a different project, rebuild with
`./gradlew assembleRelease -PtranslateUrl=https://<ref>.supabase.co/functions/v1/nibras-scan-translate`.

Optional secrets: `SCAN_TRANSLATE_MODELS` (comma list, default `gemini-3.5-flash,gemini-3.6-flash,gemini-2.5-flash`),
`SCAN_TRANSLATE_PER_IP` (requests per 10 min, default 40), `SCAN_TRANSLATE_DAILY_CHARS` (per instance, default 3,000,000).

Test:
```bash
curl -s https://<ref>.supabase.co/functions/v1/nibras-scan-translate \
  -H 'content-type: application/json' -d '{"text":"بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ","target":"az"}'
```

Rollback: `npx supabase functions delete nibras-scan-translate --project-ref <ref>` and
`npx supabase secrets unset GEMINI_API_KEY --project-ref <ref>` (only if no other function uses that secret).
