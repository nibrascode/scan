// Google Play Real-time developer notifications (Pub/Sub push) for Nibras Scan → scan_purchases.
// Play Console → Monetization setup → Real-time developer notifications: create a Pub/Sub topic and a PUSH
// subscription whose endpoint is
//   https://rbnhwyvpuobdmgqjdiyj.supabase.co/functions/v1/scan-google-notify?key=<SCAN_NOTIFY_KEY>
// Deployed with verify_jwt = false. Only a trigger: the subscription is re-read with the Play Developer API.
import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import {
  adminClient, env, googleRow, googleSubscription, hasGoogleCredentials, json, logNotification, PACKAGE_NAME, safeEqual, savePurchase,
} from "../_shared/scan.ts";

Deno.serve(async (req) => {
  if (req.method !== "POST") return json({ error: "method not allowed" }, 405);
  const key = env("SCAN_NOTIFY_KEY");
  if (!key || !safeEqual(new URL(req.url).searchParams.get("key") ?? "", key)) return json({ error: "unauthorized" }, 401);
  let msg: { message?: { data?: string } };
  try { msg = await req.json(); } catch { return json({ error: "bad json" }, 400); }
  let note: { packageName?: string; subscriptionNotification?: { notificationType?: number; purchaseToken?: string; subscriptionId?: string }; testNotification?: unknown };
  try { note = JSON.parse(atob(msg.message?.data ?? "")); } catch { return json({ ok: true, ignored: true }); }
  if (note.testNotification) { await logNotification("google", "test", null, null, null, "test", note); return json({ ok: true }); }
  if (note.packageName !== PACKAGE_NAME || !note.subscriptionNotification?.purchaseToken) return json({ ok: true, ignored: true });
  const s = note.subscriptionNotification;
  const token = s.purchaseToken!;
  const log = (r: string) => logNotification("google", "subscription", s.notificationType ?? null, token, s.subscriptionId ?? null, r, note);

  const { data: rows, error } = await adminClient().from("scan_purchases").select("install_id").eq("store", "google").eq("purchase_token", token);
  if (error) { console.error(error.message); return json({ error: "db" }, 500); }
  if (!rows?.length) { await log("unknown purchase"); return json({ ok: true, unknown: true }); }
  if (!hasGoogleCredentials()) { await log("not configured"); return json({ ok: true }); }
  try {
    const row = googleRow(rows[0].install_id, token, await googleSubscription(token));
    if (row) await savePurchase(row);
    await log(row ? "updated" : "no matching product");
    return json({ ok: true });
  } catch (e) {
    console.error(String(e));
    await log(`error: ${String(e).slice(0, 200)}`);
    return json({ error: "update failed" }, 500);
  }
});
