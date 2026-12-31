package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SampleCatalog
import com.example.data.local.SwahiliGamesDatabase
import com.example.data.model.AdminSession
import com.example.data.model.CommunityLink
import com.example.data.model.DonationRecord
import com.example.data.model.DonationUiState
import com.example.data.model.GameItem
import com.example.data.model.GamePlatform
import com.example.data.repository.GamesRepository
import com.example.data.repository.ZenoPayRepository
import com.example.data.repository.ZenoPayStatusResult
import com.example.data.repository.ZenoPaySubmitResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLiveFromSupabase: Boolean = false,
    val games: List<GameItem> = SampleCatalog.previewGames,
    val communityLinks: List<CommunityLink> = SampleCatalog.previewCommunityLinks,
    val selectedPlatform: GamePlatform = GamePlatform.ALL,
    val searchQuery: String = "",
    val selectedGame: GameItem? = null,
    val isDonationSheetOpen: Boolean = false,
    val donationState: DonationUiState = DonationUiState.Idle,
    val lastDonationAmount: Int = 2000,
    val adminSession: AdminSession? = null,
    val adminAuthLoading: Boolean = false,
    val adminError: String? = null,
    val adminActionLoading: Boolean = false,
    val donations: List<DonationRecord> = emptyList(),
    val donationsLoading: Boolean = false,
    val snackbarMessage: String? = null,
) {
    val homeFilteredGames: List<GameItem>
        get() = if (selectedPlatform == GamePlatform.ALL) {
            games
        } else {
            games.filter { it.platformEnum == selectedPlatform }
        }

    val searchFilteredGames: List<GameItem>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return games
            return games.filter {
                it.title.lowercase().contains(q) ||
                    it.platform.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }
        }
}

class SwahiliGamesViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SwahiliGamesDatabase.getInstance(application)
    private val gamesRepository = GamesRepository(database.catalogCacheDao())
    private val zenoPayRepository = ZenoPayRepository()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshCatalog(initial = true)
    }

    fun refreshCatalog(initial: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial,
                    isRefreshing = !initial,
                )
            }
            val gamesResult = gamesRepository.fetchGames()
            val communityResult = gamesRepository.fetchCommunityLinks()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    isLiveFromSupabase = gamesResult.isLiveFromSupabase,
                    games = gamesResult.items,
                    communityLinks = communityResult.items,
                    snackbarMessage = if (!initial) gamesResult.errorMessage else it.snackbarMessage,
                )
            }
        }
    }

    fun selectPlatform(platform: GamePlatform) {
        _uiState.update { it.copy(selectedPlatform = platform) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openGameDetails(game: GameItem) {
        _uiState.update { it.copy(selectedGame = game) }
    }

    fun closeGameDetails() {
        _uiState.update { it.copy(selectedGame = null) }
    }

    fun recordGameDownloadClick(game: GameItem) {
        _uiState.update { state ->
            val bumped = state.games.map {
                if (it.id == game.id) it.copy(views = it.views + 1) else it
            }
            val bumpedSelected = state.selectedGame?.let {
                if (it.id == game.id) it.copy(views = it.views + 1) else it
            }
            state.copy(games = bumped, selectedGame = bumpedSelected)
        }
        viewModelScope.launch {
            gamesRepository.incrementViews(game.id)
        }
    }

    fun openDonationSheet() {
        _uiState.update {
            it.copy(
                isDonationSheetOpen = true,
                donationState = DonationUiState.Idle,
            )
        }
    }

    fun closeDonationSheet() {
        _uiState.update { it.copy(isDonationSheetOpen = false) }
    }

    fun submitDonation(name: String, email: String, phone: String, amountTzs: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    donationState = DonationUiState.Submitting,
                    lastDonationAmount = amountTzs,
                )
            }
            when (val result = zenoPayRepository.initiateDonation(name, email, phone, amountTzs)) {
                is ZenoPaySubmitResult.Pending -> {
                    _uiState.update {
                        it.copy(
                            donationState = DonationUiState.Pending(
                                orderId = result.orderId,
                                phone = result.normalizedPhone,
                                message = result.message,
                            ),
                        )
                    }
                }
                is ZenoPaySubmitResult.Failed -> {
                    _uiState.update {
                        it.copy(donationState = DonationUiState.Error(result.message))
                    }
                }
            }
        }
    }

    fun checkDonationStatus(orderId: String, phone: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(donationState = DonationUiState.Checking(orderId = orderId, phone = phone))
            }
            when (val result = zenoPayRepository.checkDonationStatus(orderId)) {
                is ZenoPayStatusResult.Completed -> {
                    _uiState.update {
                        it.copy(
                            donationState = DonationUiState.Completed(
                                orderId = result.orderId,
                                amountTzs = it.lastDonationAmount,
                            ),
                        )
                    }
                }
                is ZenoPayStatusResult.StillPending -> {
                    _uiState.update {
                        it.copy(
                            donationState = DonationUiState.Pending(
                                orderId = result.orderId,
                                phone = phone,
                                message = result.message,
                            ),
                        )
                    }
                }
                is ZenoPayStatusResult.Failed -> {
                    _uiState.update {
                        it.copy(
                            donationState = DonationUiState.Error(
                                message = result.message,
                                canRetryStatus = orderId,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun resetDonationState() {
        _uiState.update { it.copy(donationState = DonationUiState.Idle) }
    }

    fun signInAdmin(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(adminAuthLoading = true, adminError = null) }
            val result = gamesRepository.signInAdmin(email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            adminAuthLoading = false,
                            adminSession = session,
                            adminError = null,
                            snackbarMessage = "Karibu Admin (${session.email})",
                        )
                    }
                    loadAdminDonations()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            adminAuthLoading = false,
                            adminError = error.message ?: "Imeshindwa kuingia.",
                        )
                    }
                },
            )
        }
    }

    fun signOutAdmin() {
        _uiState.update {
            it.copy(
                adminSession = null,
                donations = emptyList(),
                adminError = null,
                snackbarMessage = "Umetoka kwenye akaunti ya Admin.",
            )
        }
    }

    fun loadAdminDonations() {
        val session = _uiState.value.adminSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(donationsLoading = true) }
            val result = gamesRepository.fetchDonations(session)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(donationsLoading = false, donations = list) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            donationsLoading = false,
                            snackbarMessage = err.message,
                        )
                    }
                },
            )
        }
    }

    fun saveGame(game: GameItem, isEdit: Boolean) {
        val session = _uiState.value.adminSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(adminActionLoading = true) }
            val result = if (isEdit) {
                gamesRepository.updateGame(session, game)
            } else {
                gamesRepository.createGame(session, game)
            }
            result.fold(
                onSuccess = { saved ->
                    _uiState.update { state ->
                        val updatedList = if (isEdit) {
                            state.games.map { if (it.id == saved.id) saved else it }
                        } else {
                            listOf(saved) + state.games
                        }
                        state.copy(
                            adminActionLoading = false,
                            games = updatedList,
                            snackbarMessage = if (isEdit) "Game imesasishwa." else "Game imeongezwa!",
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            adminActionLoading = false,
                            snackbarMessage = err.message ?: "Imeshindwa kuhifadhi game.",
                        )
                    }
                },
            )
        }
    }

    fun deleteGame(gameId: String) {
        val session = _uiState.value.adminSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(adminActionLoading = true) }
            val result = gamesRepository.deleteGame(session, gameId)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            adminActionLoading = false,
                            games = state.games.filterNot { it.id == gameId },
                            snackbarMessage = "Game imefutwa.",
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            adminActionLoading = false,
                            snackbarMessage = err.message ?: "Imeshindwa kufuta game.",
                        )
                    }
                },
            )
        }
    }

    fun saveCommunityLink(link: CommunityLink) {
        val session = _uiState.value.adminSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(adminActionLoading = true) }
            val result = gamesRepository.updateCommunityLink(session, link)
            result.fold(
                onSuccess = { saved ->
                    _uiState.update { state ->
                        state.copy(
                            adminActionLoading = false,
                            communityLinks = state.communityLinks.map {
                                if (it.id == saved.id) saved else it
                            },
                            snackbarMessage = "${saved.title} imesasishwa.",
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            adminActionLoading = false,
                            snackbarMessage = err.message ?: "Imeshindwa kusasisha link.",
                        )
                    }
                },
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
