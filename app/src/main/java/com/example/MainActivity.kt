package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.DonationSheet
import com.example.ui.components.GameDetailSheet
import com.example.ui.components.GiftDonationFab
import com.example.ui.components.SwahiliGamesTopBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.NavBarBg
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SwahiliGamesTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SwahiliGamesViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_COMMUNITY = "community"
private const val ROUTE_ADMIN = "admin"

private data class BottomTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val mainTabs = listOf(
    BottomTab(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(ROUTE_SEARCH, R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search),
    BottomTab(ROUTE_COMMUNITY, R.string.nav_community, Icons.Rounded.Language, Icons.Outlined.Language),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwahiliGamesTheme {
                if (BuildConfig.IS_ADMIN_APP) {
                    SwahiliGamesAdminOnlyApp()
                } else {
                    SwahiliGamesApp()
                }
            }
        }
    }
}

@Composable
fun SwahiliGamesAdminOnlyApp(
    viewModel: SwahiliGamesViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CardSurface,
                    contentColor = TextPrimary,
                    actionColor = CyanPrimary,
                )
            }
        },
    ) { innerPadding ->
        AdminScreen(
            session = state.adminSession,
            authLoading = state.adminAuthLoading,
            authError = state.adminError,
            actionLoading = state.adminActionLoading,
            games = state.games,
            communityLinks = state.communityLinks,
            donations = state.donations,
            donationsLoading = state.donationsLoading,
            onBack = {},
            onSignIn = viewModel::signInAdmin,
            onSignOut = viewModel::signOutAdmin,
            onSaveGame = viewModel::saveGame,
            onDeleteGame = viewModel::deleteGame,
            onSaveCommunityLink = viewModel::saveCommunityLink,
            onRefreshDonations = viewModel::loadAdminDonations,
            isStandaloneAdminApp = true,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
fun SwahiliGamesApp(
    viewModel: SwahiliGamesViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val showChrome = currentRoute != ROUTE_ADMIN

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CardSurface,
                        contentColor = TextPrimary,
                        actionColor = CyanPrimary,
                    )
                }
            },
            floatingActionButton = {
                if (showChrome) {
                    GiftDonationFab(onClick = viewModel::openDonationSheet)
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    Column {
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.7f), thickness = 1.dp)
                        NavigationBar(
                            containerColor = NavBarBg,
                            contentColor = TextPrimary,
                            tonalElevation = 0.dp,
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanPrimary,
                                        selectedTextColor = CyanPrimary,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = CyanContainer.copy(alpha = 0.75f),
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = NavBarBg,
                        contentColor = TextPrimary,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CyanPrimary,
                                    selectedTextColor = CyanPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = CyanContainer.copy(alpha = 0.75f),
                                ),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (showChrome) {
                        SwahiliGamesTopBar(
                            isRefreshing = state.isRefreshing,
                            isAdminSignedIn = state.adminSession != null,
                            onRefreshClick = { viewModel.refreshCatalog(initial = false) },
                            onAdminClick = { navController.navigate(ROUTE_ADMIN) },
                            showAdminButton = false,
                        )
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.55f), thickness = 1.dp)
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    games = state.homeFilteredGames,
                                    selectedPlatform = state.selectedPlatform,
                                    isLoading = state.isLoading,
                                    isLiveFromSupabase = state.isLiveFromSupabase,
                                    onSelectPlatform = viewModel::selectPlatform,
                                    onGameClick = viewModel::openGameDetails,
                                )
                            }
                            composable(ROUTE_SEARCH) {
                                SearchScreen(
                                    query = state.searchQuery,
                                    results = state.searchFilteredGames,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onGameClick = viewModel::openGameDetails,
                                )
                            }
                            composable(ROUTE_COMMUNITY) {
                                CommunityScreen(
                                    links = state.communityLinks,
                                    onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                                    onLinkError = viewModel::showMessage,
                                    showAdminCard = false,
                                )
                            }
                            composable(ROUTE_ADMIN) {
                                AdminScreen(
                                    session = state.adminSession,
                                    authLoading = state.adminAuthLoading,
                                    authError = state.adminError,
                                    actionLoading = state.adminActionLoading,
                                    games = state.games,
                                    communityLinks = state.communityLinks,
                                    donations = state.donations,
                                    donationsLoading = state.donationsLoading,
                                    onBack = { navController.popBackStack() },
                                    onSignIn = viewModel::signInAdmin,
                                    onSignOut = viewModel::signOutAdmin,
                                    onSaveGame = viewModel::saveGame,
                                    onDeleteGame = viewModel::deleteGame,
                                    onSaveCommunityLink = viewModel::saveCommunityLink,
                                    onRefreshDonations = viewModel::loadAdminDonations,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    state.selectedGame?.let { game ->
        GameDetailSheet(
            game = game,
            onDismiss = viewModel::closeGameDetails,
            onDownloadClicked = viewModel::recordGameDownloadClick,
            onLinkError = viewModel::showMessage,
        )
    }

    if (state.isDonationSheetOpen) {
        DonationSheet(
            state = state.donationState,
            onDismiss = viewModel::closeDonationSheet,
            onSubmit = viewModel::submitDonation,
            onCheckStatus = viewModel::checkDonationStatus,
            onReset = viewModel::resetDonationState,
        )
    }
}
