// HUAWEI IAP subscription notifications (v2) for Nibras Scan → scan_purchases.
// AppGallery Connect → Nibras Scan → In-App Purchases → Settings → Subscription notification URL:
//   https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/scan-huawei-notify?key=<SCAN_NOTIFY_KEY>
// Deployed with verify_jwt = false. The notification is only a trigger: the purchase is re-read from Huawei's
// server API (or taken from the signed receipt) and the row is updated.
import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import {
  adminClient, env, hasHuaweiServerCredentials, huaweiRow, huaweiVerifySignature, huaweiVerifyWithServer, json,
  logNotification, safeEqual, savePurchase, type InAppPurchaseData,
} from "../_shared/scan.ts";

type StatusUpdate = {
  notificationType?: number; subscriptionId?: string; purchaseToken?: string; productId?: string;
  latestReceiptInfo?: string; latestReceiptInfoSignature?: string; signatureAlgorithm?: string;
};

Deno.serve(async (req) => {
  if (req.method !== "POST") return json({ error: "method not allowed" }, 405);
  const key = env("SCAN_NOTIFY_KEY");
  if (!key || !safeEqual(new URL(req.url).searchParams.get("key") ?? "", key)) return json({ error: "unauthorized" }, 401);
  let body: { eventType?: string; subNotification?: { statusUpdateNotification?: string; notificationSignature?: string; signatureAlgorithm?: string } };
  try { body = await req.json(); } catch { return json({ error: "bad json" }, 400); }
  const n = body.subNotification;
  if (body.eventType !== "SUBSCRIPTION" || !n?.statusUpdateNotification) return json({ ok: true, ignored: true });
  if (!(await huaweiVerifySignature(n.statusUpdateNotification, n.notificationSignature ?? "", n.signatureAlgorithm))) {
    return json({ error: "signature" }, 401);
  }
  const s = JSON.parse(n.statusUpdateNotification) as StatusUpdate;
  const token = s.purchaseToken ?? null;
  const log = (result: string) => logNotification("huawei", body.eventType ?? null, s.notificationType ?? null, token, s.productId ?? null, result, body);
  if (!token) { await log("no token"); return json({ ok: true }); }

  const { data: rows, error } = await adminClient().from("scan_purchases")
    .select("install_id, purchase_token, subscription_id, product_id, raw").eq("store", "huawei").eq("purchase_token", token);
  if (error) { console.error(error.message); return json({ error: "db" }, 500); }
  if (!rows?.length) { await log("unknown purchase"); return json({ ok: true, unknown: true }); }

  let signed: InAppPurchaseData | null = null;
  if (s.latestReceiptInfo && (await huaweiVerifySignature(s.latestReceiptInfo, s.latestReceiptInfoSignature ?? "", s.signatureAlgorithm))) {
    signed = JSON.parse(s.latestReceiptInfo) as InAppPurchaseData;
  }
  try {
    for (const r of rows) {
      const base: InAppPurchaseData = { ...(r.raw as InAppPurchaseData), purchaseToken: r.purchase_token, subscriptionId: r.subscription_id ?? undefined, productId: r.product_id };
      let data: InAppPurchaseData | null = null;
      let by: "server" | "signature" = "signature";
      if (hasHuaweiServerCredentials()) { data = { ...base, ...(await huaweiVerifyWithServer(base)) }; by = "server"; }
      else if (signed && signed.purchaseToken === r.purchase_token) data = { ...base, ...signed };
      if (data) await savePurchase(huaweiRow(r.install_id, data, by));
    }
    await log(`updated ${rows.length}`);
    return json({ ok: true });
  } catch (e) {
    console.error(String(e));
    await log(`error: ${String(e).slice(0, 200)}`);
    return json({ error: "update failed" }, 500);
  }
});
