package com.example.data.repository

import com.example.data.local.CatalogCacheDao
import com.example.data.local.SampleCatalog
import com.example.data.local.toEntity
import com.example.data.local.toModel
import com.example.data.model.AdminSession
import com.example.data.model.CommunityLink
import com.example.data.model.DonationRecord
import com.example.data.model.GameItem
import com.example.data.remote.AppConfig
import com.example.data.remote.CommunityLinkPatch
import com.example.data.remote.IncrementViewsRequest
import com.example.data.remote.NetworkModule
import com.example.data.remote.SupabaseLoginRequest

data class CatalogResult<T>(
    val items: List<T>,
    val isLiveFromSupabase: Boolean,
    val errorMessage: String? = null,
)

class GamesRepository(
    private val cacheDao: CatalogCacheDao,
) {

    suspend fun fetchGames(): CatalogResult<GameItem> {
        val api = NetworkModule.supabaseApi()
        if (api == null) {
            val cached = cacheDao.getAllGames().map { it.toModel() }
            return CatalogResult(
                items = if (cached.isNotEmpty()) cached else SampleCatalog.previewGames,
                isLiveFromSupabase = false,
            )
        }
        return try {
            val bearer = "Bearer ${AppConfig.supabaseAnonKey}"
            val response = api.getGames(AppConfig.supabaseAnonKey, bearer)
            if (response.isSuccessful) {
                val remote = response.body().orEmpty()
                cacheDao.clearGames()
                cacheDao.upsertGames(remote.map { it.toEntity() })
                CatalogResult(items = remote, isLiveFromSupabase = true)
            } else {
                val cached = cacheDao.getAllGames().map { it.toModel() }
                CatalogResult(
                    items = if (cached.isNotEmpty()) cached else SampleCatalog.previewGames,
                    isLiveFromSupabase = false,
                    errorMessage = "Imeshindwa kusoma games kwenye Supabase (HTTP ${response.code()}).",
                )
            }
        } catch (e: Exception) {
            val cached = cacheDao.getAllGames().map { it.toModel() }
            CatalogResult(
                items = if (cached.isNotEmpty()) cached else SampleCatalog.previewGames,
                isLiveFromSupabase = false,
                errorMessage = "Mtandao haupatikani. Inaonyesha data iliyohifadhiwa.",
            )
        }
    }

    suspend fun fetchCommunityLinks(): CatalogResult<CommunityLink> {
        val api = NetworkModule.supabaseApi()
        if (api == null) {
            val cached = cacheDao.getAllCommunityLinks().map { it.toModel() }
            return CatalogResult(
                items = if (cached.isNotEmpty()) cached else SampleCatalog.previewCommunityLinks,
                isLiveFromSupabase = false,
            )
        }
        return try {
            val bearer = "Bearer ${AppConfig.supabaseAnonKey}"
            val response = api.getCommunityLinks(AppConfig.supabaseAnonKey, bearer)
            if (response.isSuccessful) {
                val remote = response.body().orEmpty()
                if (remote.isNotEmpty()) {
                    cacheDao.clearCommunityLinks()
                    cacheDao.upsertCommunityLinks(remote.map { it.toEntity() })
                }
                CatalogResult(
                    items = if (remote.isNotEmpty()) remote else SampleCatalog.previewCommunityLinks,
                    isLiveFromSupabase = true,
                )
            } else {
                val cached = cacheDao.getAllCommunityLinks().map { it.toModel() }
                CatalogResult(
                    items = if (cached.isNotEmpty()) cached else SampleCatalog.previewCommunityLinks,
                    isLiveFromSupabase = false,
                )
            }
        } catch (_: Exception) {
            val cached = cacheDao.getAllCommunityLinks().map { it.toModel() }
            CatalogResult(
                items = if (cached.isNotEmpty()) cached else SampleCatalog.previewCommunityLinks,
                isLiveFromSupabase = false,
            )
        }
    }

    suspend fun incrementViews(gameId: String) {
        val api = NetworkModule.supabaseApi() ?: return
        try {
            val bearer = "Bearer ${AppConfig.supabaseAnonKey}"
            api.incrementGameViews(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = bearer,
                body = IncrementViewsRequest(gameId),
            )
        } catch (_: Exception) {
            // Best-effort analytics call
        }
    }

    suspend fun signInAdmin(email: String, password: String): Result<AdminSession> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa bado. Weka SUPABASE_URL na SUPABASE_ANON_KEY kwenye AI Studio Secrets."))

        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Weka email na nenosiri la Admin."))
        }
        return try {
            val response = api.signInWithPassword(
                apiKey = AppConfig.supabaseAnonKey,
                request = SupabaseLoginRequest(cleanEmail, password),
            )
            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(IllegalStateException("Jibu la Supabase haliko sahihi."))
                val authedEmail = body.user.email.orEmpty().ifBlank { cleanEmail }
                if (!AppConfig.isAdminEmailAllowed(authedEmail)) {
                    return Result.failure(SecurityException("Akaunti hii ($authedEmail) haina ruhusa ya Admin."))
                }
                Result.success(
                    AdminSession(
                        accessToken = body.accessToken,
                        email = authedEmail,
                        userId = body.user.id,
                    ),
                )
            } else {
                Result.failure(IllegalStateException("Email au nenosiri si sahihi (HTTP ${response.code()})."))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Imeshindwa kuwasiliana na Supabase Auth."))
        }
    }

    suspend fun createGame(session: AdminSession, game: GameItem): Result<GameItem> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa."))
        if (!AppConfig.isSafeExternalUrl(game.downloadUrl)) {
            return Result.failure(IllegalArgumentException("Download URL lazima ianze na https:// au http://"))
        }
        return try {
            val response = api.createGame(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${session.accessToken}",
                game = game,
            )
            if (response.isSuccessful) {
                val saved = response.body()?.firstOrNull() ?: game
                cacheDao.upsertGames(listOf(saved.toEntity()))
                Result.success(saved)
            } else {
                Result.failure(IllegalStateException("Imeshindwa kuongeza game (HTTP ${response.code()}). Hakikisha RLS admin policy imewekwa."))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Hitilafu ya mtandao wakati wa kuhifadhi game."))
        }
    }

    suspend fun updateGame(session: AdminSession, game: GameItem): Result<GameItem> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa."))
        if (!AppConfig.isSafeExternalUrl(game.downloadUrl)) {
            return Result.failure(IllegalArgumentException("Download URL lazima ianze na https:// au http://"))
        }
        return try {
            val response = api.updateGame(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${session.accessToken}",
                idFilter = "eq.${game.id}",
                game = game,
            )
            if (response.isSuccessful) {
                val saved = response.body()?.firstOrNull() ?: game
                cacheDao.upsertGames(listOf(saved.toEntity()))
                Result.success(saved)
            } else {
                Result.failure(IllegalStateException("Imeshindwa kusasisha game (HTTP ${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Hitilafu ya mtandao wakati wa kusasisha game."))
        }
    }

    suspend fun deleteGame(session: AdminSession, gameId: String): Result<Unit> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa."))
        return try {
            val response = api.deleteGame(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${session.accessToken}",
                idFilter = "eq.$gameId",
            )
            if (response.isSuccessful) {
                cacheDao.deleteGameById(gameId)
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Imeshindwa kufuta game (HTTP ${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Hitilafu ya mtandao wakati wa kufuta game."))
        }
    }

    suspend fun updateCommunityLink(
        session: AdminSession,
        link: CommunityLink,
    ): Result<CommunityLink> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa."))
        if (!AppConfig.isSafeExternalUrl(link.url)) {
            return Result.failure(IllegalArgumentException("Link lazima ianze na https:// au http://"))
        }
        return try {
            val response = api.updateCommunityLink(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${session.accessToken}",
                idFilter = "eq.${link.id}",
                patch = CommunityLinkPatch(
                    title = link.title.trim(),
                    description = link.description.trim(),
                    url = link.url.trim(),
                ),
            )
            if (response.isSuccessful) {
                val saved = response.body()?.firstOrNull() ?: link
                cacheDao.upsertCommunityLinks(listOf(saved.toEntity()))
                Result.success(saved)
            } else {
                Result.failure(IllegalStateException("Imeshindwa kusasisha link (HTTP ${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Hitilafu ya mtandao wakati wa kusasisha link."))
        }
    }

    suspend fun fetchDonations(session: AdminSession): Result<List<DonationRecord>> {
        val api = NetworkModule.supabaseApi()
            ?: return Result.failure(IllegalStateException("Supabase haijaunganishwa."))
        return try {
            val response = api.getDonations(
                apiKey = AppConfig.supabaseAnonKey,
                bearer = "Bearer ${session.accessToken}",
            )
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(IllegalStateException("Imeshindwa kupata orodha ya michango (HTTP ${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Hitilafu ya mtandao wakati wa kupata michango."))
        }
    }
}
