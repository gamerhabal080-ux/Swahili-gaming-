package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ZenoPayOrderRequest(
    @Json(name = "order_id") val orderId: String,
    @Json(name = "buyer_email") val buyerEmail: String,
    @Json(name = "buyer_name") val buyerName: String,
    @Json(name = "buyer_phone") val buyerPhone: String,
    @Json(name = "amount") val amount: Int,
)

@JsonClass(generateAdapter = true)
data class ZenoPayOrderResponse(
    @Json(name = "status") val status: String? = null,
    @Json(name = "resultcode") val resultCode: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "order_id") val orderId: String? = null,
)

@JsonClass(generateAdapter = true)
data class ZenoPayOrderDataItem(
    @Json(name = "order_id") val orderId: String? = null,
    @Json(name = "payment_status") val paymentStatus: String? = null,
    @Json(name = "amount") val amount: String? = null,
    @Json(name = "transid") val transactionId: String? = null,
    @Json(name = "channel") val channel: String? = null,
)

@JsonClass(generateAdapter = true)
data class ZenoPayStatusResponse(
    @Json(name = "result") val result: String? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "data") val data: List<ZenoPayOrderDataItem>? = null,
)

interface ZenoPayApi {
    @POST("api/payments/mobile_money_tanzania")
    suspend fun createMobileMoneyOrder(
        @Header("x-api-key") apiKey: String,
        @Body request: ZenoPayOrderRequest,
    ): Response<ZenoPayOrderResponse>

    @GET("api/payments/order-status")
    suspend fun getOrderStatus(
        @Header("x-api-key") apiKey: String,
        @Query("order_id") orderId: String,
    ): Response<ZenoPayStatusResponse>
}
