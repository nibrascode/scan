// Shared helpers for the Nibras Scan Pro edge functions (scan-verify, scan-huawei-notify, scan-google-notify).
//
// Function secrets (Supabase → Edge Functions → Secrets). Everything is prefixed SCAN_ because the project is
// shared with Nibras QR, whose HUAWEI_* / REVENUECAT_* secrets must not be reused:
//   SCAN_NOTIFY_KEY                 required ?key=… on the two notify endpoints (set)
//   SCAN_GOOGLE_SERVICE_ACCOUNT_JSON  Play Console → API access → service account JSON (needs "View financial data" +
//                                   "Manage orders and subscriptions"). Without it Google purchases cannot be verified
//                                   on the server and the app falls back to the on-device Play Billing state.
//   SCAN_HUAWEI_CLIENT_ID / SCAN_HUAWEI_CLIENT_SECRET  AppGallery Connect → API client of the Nibras Scan project
//   SCAN_HUAWEI_IAP_PUBLIC_KEY      AppGallery Connect → Nibras Scan → Operate → In-App Purchases → Settings → public key
//   SCAN_HUAWEI_APP_ID              optional, AGC app id to check against purchaseData.applicationId
//   SCAN_HUAWEI_IAP_SITES           optional, order of IAP sites (default "dra,dre,drru,drcn")
import { createClient, type SupabaseClient } from "npm:@supabase/supabase-js@2";
import catalogue from "./scan-products.json" with { type: "json" };

export const PACKAGE_NAME = "com.nibras.scan";
export const PRODUCT_IDS = (catalogue.products as { id: string }[]).map((p) => p.id);
export const env = (k: string) => Deno.env.get(k)?.trim() || null;

export const cors = {
  "access-control-allow-origin": "*",
  "access-control-allow-headers": "authorization, x-client-info, apikey, content-type",
  "access-control-allow-methods": "POST, OPTIONS",
};
export const json = (body: unknown, status = 200, headers: Record<string, string> = {}) =>
  new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json", ...headers } });

export function safeEqual(a: string, b: string): boolean {
  const ea = new TextEncoder().encode(a);
  const eb = new TextEncoder().encode(b);
  let diff = ea.length ^ eb.length;
  for (let i = 0; i < Math.max(ea.length, eb.length); i++) diff |= (ea[i] ?? 0) ^ (eb[i] ?? 0);
  return diff === 0;
}

let admin: SupabaseClient | null = null;
export function adminClient(): SupabaseClient {
  admin ??= createClient(Deno.env.get("SUPABASE_URL")!, Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  return admin;
}

export const isInstallId = (s: unknown): s is string => typeof s === "string" && /^[A-Za-z0-9-]{16,64}$/.test(s);

// ------------------------------------------------------------------ rows
export type PurchaseRow = {
  install_id: string;
  store: "google" | "huawei";
  product_id: string;
  purchase_token: string;
  order_id: string | null;
  subscription_id: string | null;
  status: string;
  is_active: boolean;
  expires_at: string | null;
  auto_renewing: boolean | null;
  sandbox: boolean;
  verified_by: "server" | "signature";
  raw: unknown;
  verified_at: string;
  updated_at: string;
};

export async function savePurchase(row: PurchaseRow): Promise<void> {
  const { error } = await adminClient().from("scan_purchases").upsert(row, { onConflict: "store,purchase_token" });
  if (error) throw new Error(`scan_purchases: ${error.message}`);
}

export async function proState(installId: string): Promise<{ isPro: boolean; expiresAt: string | null }> {
  const { data, error } = await adminClient().rpc("scan_pro_state", { p_install_id: installId }).single();
  if (error) throw new Error(`scan_pro_state: ${error.message}`);
  const row = (data ?? {}) as { is_pro?: boolean; expires_at?: string | null };
  return { isPro: !!row.is_pro, expiresAt: row.is_pro ? (row.expires_at ?? null) : null };
}

export async function logNotification(store: string, eventType: string | null, notificationType: number | null,
  token: string | null, productId: string | null, result: string, payload: unknown) {
  await adminClient().from("scan_notifications").insert({
    store, event_type: eventType, notification_type: notificationType, purchase_token: token, product_id: productId, result, payload,
  });
}

// ================================================================== Google Play
export type GoogleSub = {
  subscriptionState?: string;
  latestOrderId?: string;
  testPurchase?: unknown;
  acknowledgementState?: string;
  lineItems?: { productId?: string; expiryTime?: string; autoRenewingPlan?: { autoRenewEnabled?: boolean } }[];
};

export const hasGoogleCredentials = () => Boolean(env("SCAN_GOOGLE_SERVICE_ACCOUNT_JSON"));

const b64url = (b: ArrayBuffer | Uint8Array | string) => {
  const bytes = typeof b === "string" ? new TextEncoder().encode(b) : new Uint8Array(b);
  let s = "";
  bytes.forEach((c) => (s += String.fromCharCode(c)));
  return btoa(s).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
};

let gToken: { value: string; until: number } | null = null;
async function googleAccessToken(): Promise<string> {
  if (gToken && gToken.until > Date.now()) return gToken.value;
  const sa = JSON.parse(env("SCAN_GOOGLE_SERVICE_ACCOUNT_JSON") ?? "{}") as { client_email?: string; private_key?: string };
  if (!sa.client_email || !sa.private_key) throw new Error("service account JSON incomplete");
  const now = Math.floor(Date.now() / 1000);
  const head = b64url(JSON.stringify({ alg: "RS256", typ: "JWT" }));
  const claims = b64url(JSON.stringify({
    iss: sa.client_email, scope: "https://www.googleapis.com/auth/androidpublisher",
    aud: "https://oauth2.googleapis.com/token", iat: now, exp: now + 3600,
  }));
  const der = Uint8Array.from(atob(sa.private_key.replace(/-----[^-]+-----|\s+/g, "")), (c) => c.charCodeAt(0));
  const key = await crypto.subtle.importKey("pkcs8", der, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]);
  const sig = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", key, new TextEncoder().encode(`${head}.${claims}`));
  const res = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "content-type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer", assertion: `${head}.${claims}.${b64url(sig)}` }),
  });
  const body = (await res.json().catch(() => ({}))) as { access_token?: string; expires_in?: number };
  if (!res.ok || !body.access_token) throw new Error(`Google OAuth ${res.status}`);
  gToken = { value: body.access_token, until: Date.now() + Math.max(60, (body.expires_in ?? 3600) - 300) * 1000 };
  return gToken.value;
}

/** purchases.subscriptionsv2.get — the authoritative state of a Play subscription token. */
export async function googleSubscription(token: string): Promise<GoogleSub> {
  const at = await googleAccessToken();
  const url = `https://androidpublisher.googleapis.com/androidpublisher/v3/applications/${PACKAGE_NAME}/purchases/subscriptionsv2/tokens/${encodeURIComponent(token)}`;
  const res = await fetch(url, { headers: { authorization: `Bearer ${at}` } });
  if (!res.ok) throw new Error(`Google subscriptionsv2 ${res.status}`);
  return (await res.json()) as GoogleSub;
}

export function googleRow(installId: string, token: string, s: GoogleSub): PurchaseRow | null {
  const item = s.lineItems?.find((l) => l.productId && PRODUCT_IDS.includes(l.productId));
  if (!item?.productId) return null;
  const expiry = item.expiryTime ? Date.parse(item.expiryTime) : NaN;
  const state = s.subscriptionState ?? "";
  // ACTIVE and IN_GRACE_PERIOD keep access; CANCELED keeps access until the paid period ends.
  const valid = (state === "SUBSCRIPTION_STATE_ACTIVE" || state === "SUBSCRIPTION_STATE_IN_GRACE_PERIOD" ||
    state === "SUBSCRIPTION_STATE_CANCELED") && (!Number.isFinite(expiry) || expiry > Date.now());
  const status = valid ? "active" : state === "SUBSCRIPTION_STATE_PENDING" ? "pending" : state.includes("EXPIRED") ? "expired" : "inactive";
  const now = new Date().toISOString();
  return {
    install_id: installId, store: "google", product_id: item.productId, purchase_token: token,
    order_id: s.latestOrderId ?? null, subscription_id: item.productId, status, is_active: valid,
    expires_at: Number.isFinite(expiry) ? new Date(expiry).toISOString() : null,
    auto_renewing: item.autoRenewingPlan?.autoRenewEnabled ?? null, sandbox: s.testPurchase !== undefined,
    verified_by: "server", raw: s, verified_at: now, updated_at: now,
  };
}

// ================================================================== Huawei
export type InAppPurchaseData = {
  applicationId?: number | string; packageName?: string; productId?: string; purchaseToken?: string; orderId?: string;
  subscriptionId?: string; kind?: number; purchaseState?: number; subIsvalid?: boolean; expirationDate?: number;
  autoRenewing?: boolean; purchaseType?: number; developerPayload?: string; accountFlag?: number;
};

let keys: Promise<{ pss: CryptoKey; pkcs1: CryptoKey } | null> | null = null;
function publicKeys() {
  keys ??= (async () => {
    const b64 = env("SCAN_HUAWEI_IAP_PUBLIC_KEY");
    if (!b64) return null;
    const der = Uint8Array.from(atob(b64.replace(/-----[^-]+-----|\s+/g, "")), (c) => c.charCodeAt(0));
    const [pss, pkcs1] = await Promise.all([
      crypto.subtle.importKey("spki", der, { name: "RSA-PSS", hash: "SHA-256" }, false, ["verify"]),
      crypto.subtle.importKey("spki", der, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["verify"]),
    ]);
    return { pss, pkcs1 };
  })();
  return keys;
}
export const hasHuaweiPublicKey = async () => (await publicKeys()) !== null;

export async function huaweiVerifySignature(data: string, signature: string, algorithm?: string | null): Promise<boolean> {
  const k = await publicKeys();
  if (!k || !signature) return false;
  let sig: Uint8Array<ArrayBuffer>;
  try { sig = Uint8Array.from(atob(signature), (c) => c.charCodeAt(0)); } catch { return false; }
  const bytes = new TextEncoder().encode(data);
  const pss = () => crypto.subtle.verify({ name: "RSA-PSS", saltLength: 32 }, k.pss, sig, bytes);
  const pkcs1 = () => crypto.subtle.verify({ name: "RSASSA-PKCS1-v1_5" }, k.pkcs1, sig, bytes);
  try {
    if (algorithm && /pss/i.test(algorithm)) return await pss();
    if (algorithm && /rsa/i.test(algorithm)) return await pkcs1();
    return (await pss()) || (await pkcs1());
  } catch { return false; }
}

export const hasHuaweiServerCredentials = () => Boolean(env("SCAN_HUAWEI_CLIENT_ID") && env("SCAN_HUAWEI_CLIENT_SECRET"));

let hToken: { value: string; until: number } | null = null;
async function huaweiAccessToken(): Promise<string> {
  if (hToken && hToken.until > Date.now()) return hToken.value;
  const res = await fetch("https://oauth-login.cloud.huawei.com/oauth2/v3/token", {
    method: "POST",
    headers: { "content-type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ grant_type: "client_credentials", client_id: env("SCAN_HUAWEI_CLIENT_ID") ?? "", client_secret: env("SCAN_HUAWEI_CLIENT_SECRET") ?? "" }),
  });
  const body = (await res.json().catch(() => ({}))) as { access_token?: string; expires_in?: number };
  if (!res.ok || !body.access_token) throw new Error(`Huawei OAuth ${res.status}`);
  hToken = { value: body.access_token, until: Date.now() + Math.max(60, (body.expires_in ?? 3600) - 300) * 1000 };
  return hToken.value;
}

const TLD: Record<string, string> = { drcn: "com.cn", dre: "eu", dra: "asia", drru: "ru" };
const hSites = (accountFlag?: number) => accountFlag === 1 ? ["at-dre"] :
  (env("SCAN_HUAWEI_IAP_SITES") ?? "dra,dre,drru,drcn").split(",").map((s) => s.trim()).filter((s) => TLD[s]);
const hRoot = (site: string) => site === "at-dre" ? "https://subscr-at-dre.iap.cloud.huawei.eu" : `https://subscr-${site}.iap.cloud.huawei.${TLD[site]}`;

export async function huaweiVerifyWithServer(d: InAppPurchaseData): Promise<InAppPurchaseData> {
  if (!d.purchaseToken || !d.subscriptionId) throw new Error("token/subscriptionId missing");
  const at = await huaweiAccessToken();
  const auth = `Basic ${btoa(`APPAT:${at}`)}`;
  let last = "no site";
  for (const site of hSites(d.accountFlag)) {
    try {
      const res = await fetch(hRoot(site) + "/sub/applications/v2/purchases/get", {
        method: "POST",
        headers: { authorization: auth, "content-type": "application/json; charset=UTF-8", accept: "application/json" },
        body: JSON.stringify({ subscriptionId: d.subscriptionId, purchaseToken: d.purchaseToken }),
      });
      const j = (await res.json().catch(() => ({}))) as { responseCode?: string; responseMessage?: string; inappPurchaseData?: string };
      if (j.responseCode === "0") return JSON.parse(String(j.inappPurchaseData ?? "{}")) as InAppPurchaseData;
      last = `${j.responseCode} ${j.responseMessage ?? ""}`;
    } catch (e) { last = String(e); }
  }
  throw new Error(`Huawei subscr API: ${last}`);
}

export function huaweiStatus(d: InAppPurchaseData, now = Date.now()): { status: string; active: boolean } {
  if (d.purchaseState === 2) return { status: "refunded", active: false };
  if (d.purchaseState !== undefined && d.purchaseState !== 0) return { status: "cancelled", active: false };
  if (d.kind !== undefined && d.kind !== 2) return { status: "invalid", active: false };
  if (d.subIsvalid === false) return { status: "expired", active: false };
  if (typeof d.expirationDate === "number" && d.expirationDate <= now) return { status: "expired", active: false };
  return { status: "active", active: true };
}

export function huaweiRow(installId: string, d: InAppPurchaseData, by: "server" | "signature"): PurchaseRow {
  const { status, active } = huaweiStatus(d);
  const now = new Date().toISOString();
  return {
    install_id: installId, store: "huawei", product_id: d.productId ?? "", purchase_token: d.purchaseToken ?? "",
    order_id: d.orderId ?? null, subscription_id: d.subscriptionId ?? null, status, is_active: active,
    expires_at: typeof d.expirationDate === "number" ? new Date(d.expirationDate).toISOString() : null,
    auto_renewing: typeof d.autoRenewing === "boolean" ? d.autoRenewing : null, sandbox: d.purchaseType === 0,
    verified_by: by, raw: d, verified_at: now, updated_at: now,
  };
}
