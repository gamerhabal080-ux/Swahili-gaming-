package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BadgeAndroid
import com.example.ui.theme.BadgePc
import com.example.ui.theme.BadgePs2
import com.example.ui.theme.BadgePs3
import com.example.ui.theme.BadgePsp
import com.example.ui.theme.BadgeSwitch
import com.example.ui.theme.BadgeXbox
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class GamePlatform(val label: String, val badgeColor: Color) {
    ALL("All", BadgePs2),
    PSP("PSP", BadgePsp),
    PS2("PS2", BadgePs2),
    PS3("PS3", BadgePs3),
    SWITCH("Nintendo Switch", BadgeSwitch),
    XBOX_360("Xbox 360", BadgeXbox),
    PC("PC", BadgePc),
    ANDROID("Android", BadgeAndroid);

    companion object {
        val filterTabs = listOf(ALL, PSP, PS2, PS3, SWITCH, XBOX_360, PC, ANDROID)
        val selectablePlatforms = listOf(PC, ANDROID, PSP, PS2, PS3, SWITCH, XBOX_360)

        fun fromRaw(raw: String): GamePlatform {
            val norm = raw.trim().lowercase()
            return entries.firstOrNull {
                it != ALL && (it.label.lowercase() == norm || it.name.lowercase() == norm)
            } ?: ANDROID
        }
    }
}

@JsonClass(generateAdapter = true)
data class GameRequirement(
    @Json(name = "name") val name: String,
    @Json(name = "subtitle") val subtitle: String = "",
    @Json(name = "url") val url: String,
)

@JsonClass(generateAdapter = true)
data class GameItem(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "platform") val platform: String,
    @Json(name = "size_label") val sizeLabel: String,
    @Json(name = "views") val views: Int = 0,
    @Json(name = "cover_url") val coverUrl: String? = null,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "requirements") val requirements: List<GameRequirement> = emptyList(),
    @Json(name = "description") val description: String = "",
    @Json(name = "fallback_art") val fallbackArt: String = "racing",
    @Json(name = "created_at") val createdAt: String? = null,
) {
    val platformEnum: GamePlatform
        get() = GamePlatform.fromRaw(platform)
}

@JsonClass(generateAdapter = true)
data class CommunityLink(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "platform_key") val platformKey: String,
    @Json(name = "url") val url: String,
    @Json(name = "sort_order") val sortOrder: Int = 0,
)

@JsonClass(generateAdapter = true)
data class DonationRecord(
    @Json(name = "id") val id: String? = null,
    @Json(name = "order_id") val orderId: String,
    @Json(name = "donor_name") val donorName: String,
    @Json(name = "donor_email") val donorEmail: String,
    @Json(name = "donor_phone") val donorPhone: String,
    @Json(name = "amount_tzs") val amountTzs: Int,
    @Json(name = "status") val status: String = "PENDING",
    @Json(name = "created_at") val createdAt: String? = null,
)

data class AdminSession(
    val accessToken: String,
    val email: String,
    val userId: String,
)

sealed interface DonationUiState {
    data object Idle : DonationUiState
    data object Submitting : DonationUiState
    data class Pending(val orderId: String, val phone: String, val message: String) : DonationUiState
    data class Checking(val orderId: String, val phone: String) : DonationUiState
    data class Completed(val orderId: String, val amountTzs: Int) : DonationUiState
    data class Error(val message: String, val canRetryStatus: String? = null) : DonationUiState
}
