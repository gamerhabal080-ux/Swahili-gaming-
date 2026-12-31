package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CommunityLink
import com.example.data.remote.AppConfig
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.InstagramPink
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokMagenta
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed

@Composable
fun CommunityScreen(
    links: List<CommunityLink>,
    onOpenAdmin: () -> Unit,
    onLinkError: (String) -> Unit,
    modifier: Modifier = Modifier,
    showAdminCard: Boolean = true,
) {
    val context = LocalContext.current
    val invalidLinkMsg = stringResource(R.string.invalid_link_error)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("community_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.community_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.community_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        items(links, key = { it.id }) { item ->
            CommunityPlatformCard(
                link = item,
                onClick = {
                    if (!AppConfig.openSafeExternalUrl(context, item.url)) {
                        onLinkError(invalidLinkMsg)
                    }
                },
            )
        }

        if (showAdminCard) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenAdmin)
                        .testTag("community_open_admin_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, VioletSecondary.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(VioletSecondary, VioletDeep))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.community_admin_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.community_admin_card_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.community_admin_open),
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityPlatformCard(
    link: CommunityLink,
    onClick: () -> Unit,
) {
    val visual = communityVisualFor(link.platformKey)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("community_card_${link.platformKey}"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(visual.brush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = link.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.community_open),
                style = MaterialTheme.typography.labelLarge,
                color = CyanPrimary,
            )
        }
    }
}

private data class CommunityVisual(
    val icon: ImageVector,
    val brush: Brush,
)

private fun communityVisualFor(key: String): CommunityVisual = when (key.lowercase()) {
    "whatsapp" -> CommunityVisual(
        icon = Icons.Rounded.ChatBubbleOutline,
        brush = Brush.linearGradient(listOf(WhatsAppGreen, Color(0xFF16A34A))),
    )
    "telegram" -> CommunityVisual(
        icon = Icons.AutoMirrored.Rounded.Send,
        brush = Brush.linearGradient(listOf(TelegramBlue, Color(0xFF0284C7))),
    )
    "youtube" -> CommunityVisual(
        icon = Icons.Rounded.PlayArrow,
        brush = Brush.linearGradient(listOf(YouTubeRed, Color(0xFFDC2626))),
    )
    "tiktok" -> CommunityVisual(
        icon = Icons.Rounded.MusicNote,
        brush = Brush.linearGradient(listOf(TikTokMagenta, VioletSecondary)),
    )
    "instagram" -> CommunityVisual(
        icon = Icons.Rounded.PhotoCamera,
        brush = Brush.linearGradient(listOf(InstagramPink, Color(0xFFF97316))),
    )
    else -> CommunityVisual(
        icon = Icons.Rounded.Language,
        brush = Brush.linearGradient(listOf(CyanPrimary, VioletSecondary)),
    )
}
