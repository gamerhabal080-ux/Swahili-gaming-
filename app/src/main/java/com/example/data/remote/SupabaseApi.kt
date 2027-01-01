package com.example.data.remote

import com.example.data.model.CommunityLink
import com.example.data.model.DonationRecord
import com.example.data.model.GameItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class SupabaseLoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthUser(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseLoginResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "user") val user: SupabaseAuthUser,
)

@JsonClass(generateAdapter = true)
data class IncrementViewsRequest(
    @Json(name = "game_id_param") val gameId: String,
)

@JsonClass(generateAdapter = true)
data class DonationInsertPayload(
    @Json(name = "order_id") val orderId: String,
    @Json(name = "donor_name") val donorName: String,
    @Json(name = "donor_email") val donorEmail: String,
    @Json(name = "donor_phone") val donorPhone: String,
    @Json(name = "amount_tzs") val amountTzs: Int,
    @Json(name = "status") val status: String,
)

@JsonClass(generateAdapter = true)
data class DonationStatusPatch(
    @Json(name = "status") val status: String,
)

@JsonClass(generateAdapter = true)
data class CommunityLinkPatch(
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "url") val url: String,
)

interface SupabaseApi {

    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithPassword(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseLoginRequest,
    ): Response<SupabaseLoginResponse>

    @GET("rest/v1/games")
    suspend fun getGames(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String?,
        @Query("select") select: String = "*",
        @Query("order") order: String = "views.desc,created_at.desc",
    ): Response<List<GameItem>>

    @POST("rest/v1/games")
    suspend fun createGame(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body game: GameItem,
    ): Response<List<GameItem>>

    @PATCH("rest/v1/games")
    suspend fun updateGame(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") idFilter: String,
        @Body game: GameItem,
    ): Response<List<GameItem>>

    @DELETE("rest/v1/games")
    suspend fun deleteGame(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("id") idFilter: String,
    ): Response<Unit>

    @POST("rest/v1/rpc/increment_game_views")
    suspend fun incrementGameViews(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String?,
        @Body body: IncrementViewsRequest,
    ): Response<Unit>

    @GET("rest/v1/community_links")
    suspend fun getCommunityLinks(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String?,
        @Query("select") select: String = "*",
        @Query("order") order: String = "sort_order.asc",
    ): Response<List<CommunityLink>>

    @PATCH("rest/v1/community_links")
    suspend fun updateCommunityLink(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") idFilter: String,
        @Body patch: CommunityLinkPatch,
    ): Response<List<CommunityLink>>

    @POST("rest/v1/donations")
    suspend fun logDonation(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String?,
        @Header("Prefer") prefer: String = "return=minimal",
        @Body payload: DonationInsertPayload,
    ): Response<Unit>

    @PATCH("rest/v1/donations")
    suspend fun updateDonationStatus(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String?,
        @Query("order_id") orderIdFilter: String,
        @Body patch: DonationStatusPatch,
    ): Response<Unit>

    @GET("rest/v1/donations")
    suspend fun getDonations(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 100,
    ): Response<List<DonationRecord>>
}
