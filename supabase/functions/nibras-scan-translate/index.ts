// Nibras Scan – scan-to-translate (online engine).
//
// POST /functions/v1/nibras-scan-translate
//   { "text": "...", "target": "az", "source"?: "ar", "client"?: "nibras-scan/1.2.0" }
// → { "translation": "...", "source": "ar", "model": "..." }
//
// * The app ships NO key. The AI key lives only here, as a Supabase secret (GEMINI_API_KEY).
// * Deployed with verify_jwt = false (the app has no Supabase login); abuse is limited by
//   size caps, a per-IP rate limit and a per-instance daily budget below.
// * Nothing is stored: no table, no log of the text.
// * Self-contained: imports nothing from other functions in the project (does not touch Lemon / QR objects).
import "jsr:@supabase/functions-js/edge-runtime.d.ts";

const MAX_CHARS = 6000;
const PER_IP_PER_10_MIN = Number(Deno.env.get("SCAN_TRANSLATE_PER_IP") ?? "40");
const DAILY_BUDGET_CHARS = Number(Deno.env.get("SCAN_TRANSLATE_DAILY_CHARS") ?? "3000000");
const MODELS = (Deno.env.get("SCAN_TRANSLATE_MODELS") ?? "gemini-3.5-flash,gemini-3.6-flash,gemini-2.5-flash")
  .split(",").map((s) => s.trim()).filter(Boolean);

const LANGS: Record<string, string> = {
  az: "Azerbaijani (Latin script, as used in Azerbaijan)", ar: "Arabic", en: "English", tr: "Turkish", ru: "Russian",
  de: "German", fr: "French", es: "Spanish", pt: "Portuguese", it: "Italian", id: "Indonesian", ms: "Malay",
  uk: "Ukrainian", kk: "Kazakh (Cyrillic)", uz: "Uzbek (Latin script)", hi: "Hindi", ur: "Urdu", fa: "Persian",
  zh: "Chinese (Simplified)", ja: "Japanese", ko: "Korean", pl: "Polish", nl: "Dutch", ro: "Romanian",
  vi: "Vietnamese", th: "Thai",
};

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "content-type, x-nibras-client",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};
const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { ...cors, "Content-Type": "application/json; charset=utf-8" } });

// In-memory limits (per edge instance). Good enough to stop casual abuse; see README for stricter options.
const hits = new Map<string, number[]>();
let day = new Date().toISOString().slice(0, 10);
let usedToday = 0;

function rateLimited(ip: string): boolean {
  const now = Date.now();
  const recent = (hits.get(ip) ?? []).filter((t) => now - t < 10 * 60 * 1000);
  recent.push(now);
  hits.set(ip, recent);
  if (hits.size > 5000) hits.clear();
  return recent.length > PER_IP_PER_10_MIN;
}

function budgetExceeded(chars: number): boolean {
  const today = new Date().toISOString().slice(0, 10);
  if (today !== day) { day = today; usedToday = 0; }
  if (usedToday + chars > DAILY_BUDGET_CHARS) return true;
  usedToday += chars;
  return false;
}

function prompt(text: string, target: string, source?: string): string {
  const from = source && LANGS[source] ? `from ${LANGS[source]} ` : "";
  return [
    `Translate the following text ${from}into ${LANGS[target]}.`,
    "The text was recognised from a scanned page (OCR) and may contain line breaks, small OCR errors or Arabic diacritics (harakat).",
    "Rules: keep the meaning faithful; keep line breaks and numbering; keep names, numbers and dates; keep Qur'an verses, hadith and religious terms accurate and respectful (you may keep well-known Arabic terms in transliteration);",
    "fix obvious OCR mistakes silently; output ONLY the translation, no notes, no quotes, no explanations.",
    "",
    "TEXT:",
    text,
  ].join("\n");
}

async function gemini(model: string, text: string, key: string): Promise<string> {
  const url = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${key}`;
  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      contents: [{ role: "user", parts: [{ text }] }],
      generationConfig: { temperature: 0.2, maxOutputTokens: 8192 },
    }),
  });
  if (!res.ok) throw new Error(`${model}: HTTP ${res.status}`);
  const data = await res.json();
  const out = (data?.candidates?.[0]?.content?.parts ?? []).map((p: { text?: string }) => p.text ?? "").join("").trim();
  if (!out) throw new Error(`${model}: empty`);
  return out;
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return json({ error: "method" }, 405);
  const key = Deno.env.get("GEMINI_API_KEY");
  if (!key) return json({ error: "not_configured" }, 503);

  let body: { text?: string; target?: string; source?: string };
  try { body = await req.json(); } catch { return json({ error: "bad_json" }, 400); }
  const text = (body.text ?? "").toString().slice(0, MAX_CHARS).trim();
  const target = (body.target ?? "").toString().toLowerCase().split("-")[0];
  const source = body.source ? body.source.toString().toLowerCase().split("-")[0] : undefined;
  if (!text) return json({ error: "empty" }, 400);
  if (!LANGS[target]) return json({ error: "unsupported_target" }, 400);

  const ip = (req.headers.get("x-forwarded-for") ?? "").split(",")[0].trim() || "unknown";
  if (rateLimited(ip)) return json({ error: "rate_limited" }, 429);
  if (budgetExceeded(text.length)) return json({ error: "daily_budget" }, 429);

  let lastErr = "";
  for (const model of MODELS) {
    try {
      const translation = await gemini(model, prompt(text, target, source), key);
      return json({ translation, source: source ?? null, model });
    } catch (e) {
      lastErr = String(e);
    }
  }
  console.error("translate failed", lastErr); // no user text is logged
  return json({ error: "upstream" }, 502);
});
