// Nibras Scan: the app sends the subscription purchases the store reports for this device; each one is verified
// with the store (Google Play Developer API / Huawei IAP signature + Subscription API) and stored in
// public.scan_purchases keyed by an anonymous install id. Returns the Pro state of that install id.
// Called with the project's public anon key (verify_jwt on); no personal data is sent.
//
// POST { store: "google" | "huawei", install_id: string,
//        purchases?: [ google: { productId, purchaseToken }
//                      huawei: { purchaseData, signature, signatureAlgorithm? } ] }
// An empty purchases list just returns the current state.
import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import {
  adminClient, cors, googleRow, googleSubscription, hasGoogleCredentials, hasHuaweiPublicKey, hasHuaweiServerCredentials,
  huaweiRow, huaweiVerifySignature, huaweiVerifyWithServer, isInstallId, json, PACKAGE_NAME, PRODUCT_IDS, proState,
  savePurchase, env, type InAppPurchaseData,
} from "../_shared/scan.ts";

type Result = { productId: string | null; ok: boolean; active?: boolean; error?: string };

async function google(installId: string, item: Record<string, unknown>): Promise<Result> {
  const productId = typeof item.productId === "string" ? item.productId : null;
  const token = typeof item.purchaseToken === "string" ? item.purchaseToken : null;
  if (!productId || !token) return { productId, ok: false, error: "bad item" };
  if (!PRODUCT_IDS.includes(productId)) return { productId, ok: false, error: "unknown product" };
  if (!hasGoogleCredentials()) return { productId, ok: false, error: "not configured" };
  const sub = await googleSubscription(token);
  const row = googleRow(installId, token, sub);
  if (!row || row.product_id !== productId) return { productId, ok: false, error: "mismatch" };
  await savePurchase(row); // the store confirmed ownership, so a restored token moves to the new install id
  return { productId, ok: true, active: row.is_active };
}

async function huawei(installId: string, item: Record<string, unknown>): Promise<Result> {
  if (typeof item.purchaseData !== "string" || typeof item.signature !== "string") return { productId: null, ok: false, error: "bad item" };
  let d: InAppPurchaseData;
  try { d = JSON.parse(item.purchaseData) as InAppPurchaseData; } catch { return { productId: null, ok: false, error: "bad purchaseData" }; }
  const productId = d.productId ?? null;
  const alg = typeof item.signatureAlgorithm === "string" ? item.signatureAlgorithm : null;
  const signed = await huaweiVerifySignature(item.purchaseData, item.signature, alg);
  if ((await hasHuaweiPublicKey()) && !signed) return { productId, ok: false, error: "signature" };
  if (!signed && !hasHuaweiServerCredentials()) return { productId, ok: false, error: "not configured" };
  if (d.packageName && d.packageName !== PACKAGE_NAME) return { productId, ok: false, error: "package" };
  const appId = env("SCAN_HUAWEI_APP_ID");
  if (appId && d.applicationId !== undefined && String(d.applicationId) !== appId) return { productId, ok: false, error: "application" };
  if (!productId || !PRODUCT_IDS.includes(productId)) return { productId, ok: false, error: "unknown product" };
  if (!d.purchaseToken || !d.subscriptionId) return { productId, ok: false, error: "no token" };
  if (d.kind !== undefined && d.kind !== 2) return { productId, ok: false, error: "not a subscription" };
  let data = d;
  let by: "server" | "signature" = "signature";
  if (hasHuaweiServerCredentials()) {
    try { data = { ...d, ...(await huaweiVerifyWithServer(d)) }; by = "server"; }
    catch (e) { console.error(String(e)); if (!signed) return { productId, ok: false, error: "huawei verify failed" }; }
  }
  if (data.productId !== d.productId || data.purchaseToken !== d.purchaseToken) return { productId, ok: false, error: "mismatch" };
  const row = huaweiRow(installId, data, by);
  await savePurchase(row);
  return { productId, ok: true, active: row.is_active };
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return json({ error: "method not allowed" }, 405, cors);
  let body: { store?: string; install_id?: unknown; purchases?: Record<string, unknown>[] };
  try { body = await req.json(); } catch { return json({ error: "bad json" }, 400, cors); }
  if (!isInstallId(body.install_id)) return json({ error: "bad install_id" }, 400, cors);
  if (body.store !== "google" && body.store !== "huawei") return json({ error: "bad store" }, 400, cors);
  const installId = body.install_id;
  const items = Array.isArray(body.purchases) ? body.purchases.slice(0, 10) : [];

  const results: Result[] = [];
  for (const item of items) {
    try { results.push(body.store === "google" ? await google(installId, item) : await huawei(installId, item)); }
    catch (e) { console.error(String(e)); results.push({ productId: null, ok: false, error: "server error" }); }
  }
  try {
    const s = await proState(installId);
    return json({ pro: s.isPro, expiresAt: s.expiresAt, results }, 200, cors);
  } catch (e) {
    console.error(String(e));
    return json({ error: "state failed", results }, 500, cors);
  }
});
void adminClient;
