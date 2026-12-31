// Supabase Edge Function: zenopay-create-order
// Deploy with:
//   supabase secrets set ZENOPAY_API_KEY=your_key_here
//   supabase functions deploy zenopay-create-order
//
// Keeps ZENOPAY_API_KEY on the server instead of inside the public Android APK.

import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

serve(async (req) => {
  if (req.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), { status: 405 });
  }

  try {
    const zenoApiKey = Deno.env.get("ZENOPAY_API_KEY") ?? "";
    const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
    if (!zenoApiKey || !supabaseUrl || !serviceRoleKey) {
      return new Response(JSON.stringify({ error: "Server secrets not configured" }), { status: 500 });
    }

    const body = await req.json();
    const amount = Number(body.amount);
    const buyerName = String(body.buyer_name ?? "").trim();
    const buyerEmail = String(body.buyer_email ?? "").trim();
    const buyerPhone = String(body.buyer_phone ?? "").replace(/\D/g, "");
    const orderId = crypto.randomUUID();

    if (!buyerName || !buyerEmail || !/^0[67]\d{8}$/.test(buyerPhone) || !Number.isFinite(amount) || amount < 500) {
      return new Response(JSON.stringify({ error: "Invalid donation input" }), { status: 400 });
    }

    const zenoRes = await fetch("https://zenoapi.com/api/payments/mobile_money_tanzania", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-api-key": zenoApiKey,
      },
      body: JSON.stringify({
        order_id: orderId,
        buyer_name: buyerName,
        buyer_email: buyerEmail,
        buyer_phone: buyerPhone,
        amount: Math.round(amount),
      }),
    });

    const zenoJson = await zenoRes.json();

    const supabase = createClient(supabaseUrl, serviceRoleKey);
    await supabase.from("donations").insert({
      order_id: orderId,
      donor_name: buyerName,
      donor_email: buyerEmail,
      donor_phone: buyerPhone,
      amount_tzs: Math.round(amount),
      status: zenoRes.ok ? "PENDING" : "FAILED",
    });

    return new Response(JSON.stringify({ order_id: orderId, ...zenoJson }), {
      status: zenoRes.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(JSON.stringify({ error: String(err) }), { status: 500 });
  }
});
