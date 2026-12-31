package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdminSession
import com.example.data.model.CommunityLink
import com.example.data.model.DonationRecord
import com.example.data.model.GameItem
import com.example.data.model.GamePlatform
import com.example.data.model.GameRequirement
import com.example.data.remote.AppConfig
import com.example.ui.components.GradientActionButton
import com.example.ui.components.PlatformBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletSecondary
import java.util.UUID

@Composable
fun AdminScreen(
    session: AdminSession?,
    authLoading: Boolean,
    authError: String?,
    actionLoading: Boolean,
    games: List<GameItem>,
    communityLinks: List<CommunityLink>,
    donations: List<DonationRecord>,
    donationsLoading: Boolean,
    onBack: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onSignOut: () -> Unit,
    onSaveGame: (GameItem, isEdit: Boolean) -> Unit,
    onDeleteGame: (String) -> Unit,
    onSaveCommunityLink: (CommunityLink) -> Unit,
    onRefreshDonations: () -> Unit,
    modifier: Modifier = Modifier,
    isStandaloneAdminApp: Boolean = false,
) {
    if (!isStandaloneAdminApp) {
        BackHandler(onBack = onBack)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingGame by remember { mutableStateOf<GameItem?>(null) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var editingCommunity by remember { mutableStateOf<CommunityLink?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Admin Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isStandaloneAdminApp) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("admin_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Rudi",
                        tint = TextPrimary,
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.admin_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                if (session != null) {
                    Text(
                        text = session.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanPrimary,
                    )
                }
            }
            if (session != null) {
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("admin_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.admin_sign_out),
                        tint = StatusError,
                    )
                }
            }
        }

        if (session == null) {
            AdminLoginView(
                authLoading = authLoading,
                authError = authError,
                onSignIn = onSignIn,
            )
        } else {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianSurface,
                contentColor = CyanPrimary,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.admin_tab_games)) },
                    modifier = Modifier.testTag("admin_tab_games"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.admin_tab_community)) },
                    modifier = Modifier.testTag("admin_tab_community"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = {
                        selectedTab = 2
                        onRefreshDonations()
                    },
                    text = { Text(stringResource(R.string.admin_tab_donations)) },
                    modifier = Modifier.testTag("admin_tab_donations"),
                )
            }

            when (selectedTab) {
                0 -> AdminGamesTab(
                    games = games,
                    busy = actionLoading,
                    onAddClick = {
                        editingGame = null
                        showAddGameDialog = true
                    },
                    onEditClick = { game ->
                        editingGame = game
                        showAddGameDialog = true
                    },
                    onDeleteClick = onDeleteGame,
                )
                1 -> AdminCommunityTab(
                    links = communityLinks,
                    onEditClick = { editingCommunity = it },
                )
                2 -> AdminDonationsTab(
                    donations = donations,
                    loading = donationsLoading,
                    onRefresh = onRefreshDonations,
                )
            }
        }
    }

    if (showAddGameDialog) {
        GameEditorDialog(
            initial = editingGame,
            onDismiss = { showAddGameDialog = false },
            onSave = { item, isEdit ->
                onSaveGame(item, isEdit)
                showAddGameDialog = false
            },
        )
    }

    editingCommunity?.let { link ->
        CommunityEditorDialog(
            initial = link,
            onDismiss = { editingCommunity = null },
            onSave = { updated ->
                onSaveCommunityLink(updated)
                editingCommunity = null
            },
        )
    }
}

@Composable
private fun AdminLoginView(
    authLoading: Boolean,
    authError: String?,
    onSignIn: (String, String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = VioletSecondary.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, VioletSecondary.copy(alpha = 0.45f)),
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.admin_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.admin_login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        if (!AppConfig.isSupabaseConfigured) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = StatusWarning.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = stringResource(R.string.admin_supabase_missing),
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusWarning,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        if (!authError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StatusError.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = authError,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusError,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        val colors = adminFieldColors()
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.admin_email_label)) },
            singleLine = true,
            enabled = !authLoading,
            colors = colors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_email_input"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.admin_password_label)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            enabled = !authLoading,
            colors = colors,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_password_input"),
        )
        Spacer(modifier = Modifier.height(22.dp))
        GradientActionButton(
            text = if (authLoading) "Inaingia…" else stringResource(R.string.admin_sign_in),
            enabled = !authLoading,
            onClick = { onSignIn(email, password) },
            leadingIcon = if (authLoading) {
                {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                }
            } else {
                null
            },
            modifier = Modifier.testTag("admin_sign_in_button"),
        )
    }
}

@Composable
private fun AdminGamesTab(
    games: List<GameItem>,
    busy: Boolean,
    onAddClick: () -> Unit,
    onEditClick: (GameItem) -> Unit,
    onDeleteClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GradientActionButton(
                text = stringResource(R.string.admin_add_game),
                enabled = !busy,
                onClick = onAddClick,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                    )
                },
                modifier = Modifier.testTag("admin_add_game_button"),
            )
        }
        items(games, key = { it.id }) { game ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        PlatformBadge(platform = game.platformEnum)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${game.sizeLabel} • ${game.views} views • ${game.requirements.size} reqs",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(onClick = { onEditClick(game) }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.admin_edit_game),
                            tint = CyanPrimary,
                        )
                    }
                    IconButton(onClick = { onDeleteClick(game.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.admin_delete_game),
                            tint = StatusError,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCommunityTab(
    links: List<CommunityLink>,
    onEditClick: (CommunityLink) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(links, key = { it.id }) { link ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = link.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = link.url,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanPrimary,
                            maxLines = 1,
                        )
                    }
                    IconButton(onClick = { onEditClick(link) }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Hariri",
                            tint = CyanPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDonationsTab(
    donations: List<DonationRecord>,
    loading: Boolean,
    onRefresh: () -> Unit,
) {
    val completedTotal = donations
        .filter { it.status.equals("COMPLETED", ignoreCase = true) }
        .sumOf { it.amountTzs }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurfaceElevated,
                border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = StatusSuccess,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Jumla ya Michango (Completed)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "TZS $completedTotal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = StatusSuccess,
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh_cd),
                            tint = CyanPrimary,
                        )
                    }
                }
            }
        }
        if (loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = CyanPrimary)
                }
            }
        } else if (donations.isEmpty()) {
            item {
                Text(
                    text = "Hakuna michango iliyorekodiwa bado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            items(donations, key = { it.orderId }) { d ->
                val isPaid = d.status.equals("COMPLETED", ignoreCase = true)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = d.donorName,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${d.donorPhone} • ${d.orderId.take(10)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "TZS ${d.amountTzs}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = d.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPaid) StatusSuccess else StatusWarning,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameEditorDialog(
    initial: GameItem?,
    onDismiss: () -> Unit,
    onSave: (GameItem, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var platform by remember { mutableStateOf(initial?.platformEnum ?: GamePlatform.PC) }
    var sizeLabel by remember { mutableStateOf(initial?.sizeLabel.orEmpty()) }
    var coverUrl by remember { mutableStateOf(initial?.coverUrl.orEmpty()) }
    var downloadUrl by remember { mutableStateOf(initial?.downloadUrl.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var reqName by remember { mutableStateOf(initial?.requirements?.firstOrNull()?.name.orEmpty()) }
    var reqSubtitle by remember { mutableStateOf(initial?.requirements?.firstOrNull()?.subtitle.orEmpty()) }
    var reqUrl by remember { mutableStateOf(initial?.requirements?.firstOrNull()?.url.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val colors = adminFieldColors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = if (initial == null) stringResource(R.string.admin_add_game) else stringResource(R.string.admin_edit_game),
                color = TextPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Jina la Game") },
                    singleLine = true,
                    colors = colors,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GamePlatform.selectablePlatforms.forEach { p ->
                        FilterChip(
                            selected = platform == p,
                            onClick = { platform = p },
                            label = { Text(if (p == GamePlatform.SWITCH) "Switch" else p.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VioletSecondary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = sizeLabel,
                    onValueChange = { sizeLabel = it },
                    label = { Text("Ukubwa (mfano 1.9GB)") },
                    singleLine = true,
                    colors = colors,
                )
                OutlinedTextField(
                    value = downloadUrl,
                    onValueChange = { downloadUrl = it },
                    label = { Text("Download URL (https://...)") },
                    singleLine = true,
                    colors = colors,
                )
                OutlinedTextField(
                    value = coverUrl,
                    onValueChange = { coverUrl = it },
                    label = { Text("Cover Image URL (hiari)") },
                    singleLine = true,
                    colors = colors,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Maelezo mafupi") },
                    colors = colors,
                )
                Text("Requirement (hiari)", style = MaterialTheme.typography.labelMedium, color = CyanPrimary)
                OutlinedTextField(
                    value = reqName,
                    onValueChange = { reqName = it },
                    label = { Text("Jina (mfano Winlator)") },
                    singleLine = true,
                    colors = colors,
                )
                OutlinedTextField(
                    value = reqSubtitle,
                    onValueChange = { reqSubtitle = it },
                    label = { Text("Lebo (mfano Best)") },
                    singleLine = true,
                    colors = colors,
                )
                OutlinedTextField(
                    value = reqUrl,
                    onValueChange = { reqUrl = it },
                    label = { Text("Link ya Requirement") },
                    singleLine = true,
                    colors = colors,
                )
                if (!validationError.isNullOrBlank()) {
                    Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || sizeLabel.isBlank() || !AppConfig.isSafeExternalUrl(downloadUrl)) {
                        validationError = "Jaza jina, ukubwa na Download URL sahihi (https://...)."
                        return@Button
                    }
                    val reqs = if (reqName.isNotBlank() && AppConfig.isSafeExternalUrl(reqUrl)) {
                        listOf(GameRequirement(reqName.trim(), reqSubtitle.trim(), reqUrl.trim())) +
                            (initial?.requirements?.drop(1).orEmpty())
                    } else {
                        initial?.requirements.orEmpty()
                    }
                    val game = GameItem(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        title = title.trim(),
                        platform = platform.label,
                        sizeLabel = sizeLabel.trim(),
                        views = initial?.views ?: 0,
                        coverUrl = coverUrl.trim().takeIf { it.isNotEmpty() },
                        downloadUrl = downloadUrl.trim(),
                        requirements = reqs,
                        description = description.trim(),
                        fallbackArt = initial?.fallbackArt ?: "action",
                        createdAt = initial?.createdAt,
                    )
                    onSave(game, initial != null)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = ObsidianBg),
            ) {
                Text(stringResource(R.string.admin_save))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_cancel), color = TextSecondary)
            }
        },
    )
}

@Composable
private fun CommunityEditorDialog(
    initial: CommunityLink,
    onDismiss: () -> Unit,
    onSave: (CommunityLink) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var url by remember { mutableStateOf(initial.url) }
    var error by remember { mutableStateOf<String?>(null) }
    val colors = adminFieldColors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Hariri ${initial.title}", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Jina") }, colors = colors)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Maelezo") }, colors = colors)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL (https://...)") }, colors = colors)
                if (!error.isNullOrBlank()) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!AppConfig.isSafeExternalUrl(url)) {
                        error = "URL lazima ianze na https:// au http://"
                        return@Button
                    }
                    onSave(initial.copy(title = title.trim(), description = description.trim(), url = url.trim()))
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = ObsidianBg),
            ) {
                Text(stringResource(R.string.admin_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_cancel), color = TextSecondary)
            }
        },
    )
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CyanPrimary,
    unfocusedBorderColor = CardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = CyanPrimary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = CyanPrimary,
    focusedContainerColor = CardSurface,
    unfocusedContainerColor = CardSurface,
)
