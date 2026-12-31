package com.example.data.repository

import android.util.Patterns
import com.example.data.remote.AppConfig
import com.example.data.remote.DonationInsertPayload
import com.example.data.remote.DonationStatusPatch
import com.example.data.remote.NetworkModule
import com.example.data.remote.ZenoPayOrderRequest
import java.util.UUID

sealed interface ZenoPaySubmitResult {
    data class Pending(val orderId: String, val normalizedPhone: String, val message: String) : ZenoPaySubmitResult
    data class Failed(val message: String) : ZenoPaySubmitResult
}

sealed interface ZenoPayStatusResult {
    data class Completed(val orderId: String) : ZenoPayStatusResult
    data class StillPending(val orderId: String, val message: String) : ZenoPayStatusResult
    data class Failed(val message: String) : ZenoPayStatusResult
}

class ZenoPayRepository {

    fun normalizeTanzaniaPhone(raw: String): String? {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 && (digits.startsWith("06") || digits.startsWith("07")) -> digits
            digits.length == 12 && (digits.startsWith("2556") || digits.startsWith("2557")) -> "0${digits.substring(3)}"
            else -> null
        }
    }

    suspend fun initiateDonation(
        name: String,
        email: String,
        phone: String,
        amountTzs: Int,
    ): ZenoPaySubmitResult {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val normalizedPhone = normalizeTanzaniaPhone(phone)
            ?: return ZenoPaySubmitResult.Failed("Weka namba sahihi ya simu ya Tanzania (mfano 0744963858).")

        if (cleanName.length < 2) {
            return ZenoPaySubmitResult.Failed("Weka jina lako kamili.")
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return ZenoPaySubmitResult.Failed("Weka barua pepe (email) sahihi.")
        }
        if (amountTzs < 500 || amountTzs > 10_000_000) {
            return ZenoPaySubmitResult.Failed("Kiasi kiwe kati ya TZS 500 na TZS 10,000,000.")
        }
        if (!AppConfig.isZenoPayConfigured) {
            return ZenoPaySubmitResult.Failed(
                "ZENOPAY_API_KEY haijawekwa bado kwenye AI Studio Secrets. Weka key yako ya ZenoPay au tumia Edge Function iliyopo kwenye supabase/functions/.",
            )
        }

        val orderId = UUID.randomUUID().toString()
        return try {
            val response = NetworkModule.zenoPayApi.createMobileMoneyOrder(
                apiKey = AppConfig.zenoPayApiKey,
                request = ZenoPayOrderRequest(
                    orderId = orderId,
                    buyerEmail = cleanEmail,
                    buyerName = cleanName,
                    buyerPhone = normalizedPhone,
                    amount = amountTzs,
                ),
            )
            val body = response.body()
            if (response.isSuccessful && (body?.status.equals("success", ignoreCase = true) || body?.resultCode == "000")) {
                logDonationBestEffort(
                    orderId = body?.orderId ?: orderId,
                    name = cleanName,
                    email = cleanEmail,
                    phone = normalizedPhone,
                    amountTzs = amountTzs,
                    status = "PENDING",
                )
                ZenoPaySubmitResult.Pending(
                    orderId = body?.orderId ?: orderId,
                    normalizedPhone = normalizedPhone,
                    message = body?.message ?: "Ombi la malipo limetumwa kwenye simu yako.",
                )
            } else {
                val msg = body?.message?.takeIf { it.isNotBlank() }
                    ?: "ZenoPay imekataa ombi (HTTP ${response.code()}). Hakikisha key na namba viko sahihi."
                ZenoPaySubmitResult.Failed(msg)
            }
        } catch (_: Exception) {
            ZenoPaySubmitResult.Failed("Imeshindwa kuwasiliana na ZenoPay. Angalia mtandao wako.")
        }
    }

    suspend fun checkDonationStatus(orderId: String): ZenoPayStatusResult {
        if (!AppConfig.isZenoPayConfigured) {
            return ZenoPayStatusResult.Failed("ZENOPAY_API_KEY haijawekwa kwenye Secrets.")
        }
        return try {
            val response = NetworkModule.zenoPayApi.getOrderStatus(
                apiKey = AppConfig.zenoPayApiKey,
                orderId = orderId,
            )
            val body = response.body()
            if (!response.isSuccessful || body == null) {
                return ZenoPayStatusResult.Failed("Imeshindwa kuangalia hali ya malipo (HTTP ${response.code()}).")
            }
            val item = body.data?.firstOrNull()
            val status = item?.paymentStatus?.uppercase().orEmpty()
            when (status) {
                "COMPLETED", "SUCCESS", "PAID" -> {
                    updateDonationStatusBestEffort(orderId, "COMPLETED")
                    ZenoPayStatusResult.Completed(orderId)
                }
                "FAILED", "CANCELLED", "EXPIRED" -> {
                    updateDonationStatusBestEffort(orderId, status)
                    ZenoPayStatusResult.Failed("Malipo hayakukamilika ($status). Tafadhali jaribu tena.")
                }
                else -> ZenoPayStatusResult.StillPending(
                    orderId = orderId,
                    message = body.message ?: "Malipo bado yanasubiri uthibitisho kwenye simu yako.",
                )
            }
        } catch (_: Exception) {
            ZenoPayStatusResult.Failed("Imeshindwa kuangalia hali ya malipo. Jaribu tena.")
        }
    }

    private suspend fun logDonationBestEffort(
        orderId: String,
        name: String,
        email: String,
        phone: String,
        amountTzs: Int,
        status: String,
    ) {
        val api = NetworkModule.supabaseApi() ?: return
        try {
            api.logDonation(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${AppConfig.supabaseAnonKey}",
                payload = DonationInsertPayload(
                    orderId = orderId,
                    donorName = name,
                    donorEmail = email,
                    donorPhone = phone,
                    amountTzs = amountTzs,
                    status = status,
                ),
            )
        } catch (_: Exception) {
            // Non-blocking audit log
        }
    }

    private suspend fun updateDonationStatusBestEffort(orderId: String, status: String) {
        val api = NetworkModule.supabaseApi() ?: return
        try {
            api.updateDonationStatus(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${AppConfig.supabaseAnonKey}",
                orderIdFilter = "eq.$orderId",
                patch = DonationStatusPatch(status = status),
            )
        } catch (_: Exception) {
            // Non-blocking; server webhook/edge function is the source of truth in production
        }
    }
}
