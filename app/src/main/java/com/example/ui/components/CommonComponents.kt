package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SampleCatalog
import com.example.data.model.GameItem
import com.example.data.model.GamePlatform
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.IndigoGlow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletSecondary

@Composable
fun SwahiliGamesTopBar(
    isRefreshing: Boolean,
    isAdminSignedIn: Boolean,
    onRefreshClick: () -> Unit,
    onAdminClick: () -> Unit,
    modifier: Modifier = Modifier,
    showAdminButton: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(VioletSecondary.copy(alpha = 0.30f), CyanPrimary.copy(alpha = 0.22f)),
                    ),
                )
                .border(1.dp, VioletSecondary.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = VioletSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.brand_first),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = stringResource(R.string.brand_second),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            color = CyanPrimary,
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onRefreshClick,
            enabled = !isRefreshing,
            modifier = Modifier.testTag("top_refresh_button"),
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = CyanPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.refresh_cd),
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        if (showAdminButton) {
            IconButton(
                onClick = onAdminClick,
                modifier = Modifier.testTag("top_admin_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = stringResource(R.string.nav_admin),
                    tint = if (isAdminSignedIn) CyanPrimary else TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun PlatformFilterChip(
    platform: GamePlatform,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(listOf(VioletSecondary, IndigoGlow, CyanPrimary))
    } else {
        Brush.horizontalGradient(listOf(CardSurface, CardSurface))
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(bgBrush, shape)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else CardBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .testTag("filter_chip_${platform.name.lowercase()}"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = platform.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
fun PlatformBadge(
    platform: GamePlatform,
    modifier: Modifier = Modifier,
) {
    val badgeColor = platform.badgeColor
    Surface(
        modifier = modifier,
        color = badgeColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = if (platform == GamePlatform.SWITCH) "Switch" else platform.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (platform == GamePlatform.PC || platform == GamePlatform.ANDROID || platform == GamePlatform.XBOX_360) {
                ObsidianBg
            } else {
                Color.White
            },
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun GameCard(
    game: GameItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fallbackRes = SampleCatalog.fallbackDrawableFor(game.fallbackArt)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    val imageModel: Any = game.coverUrl?.takeIf { it.startsWith("http") } ?: fallbackRes

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}"),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.86f)
                    .background(ObsidianBg),
            ) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = game.title,
                    placeholder = previewPainter ?: painterResource(fallbackRes),
                    error = painterResource(fallbackRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Top scrim so view pill & platform badge always stay legible
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBg.copy(alpha = 0.72f), Color.Transparent),
                            ),
                        ),
                )
                // Subtle bottom blend into card footer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, CardSurface.copy(alpha = 0.90f)),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = game.views.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                            )
                        }
                    }
                    PlatformBadge(platform = game.platformEnum)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = Color(0xFFD99B66),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = game.sizeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun GiftDonationFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(58.dp)
            .shadow(10.dp, CircleShape, ambientColor = VioletSecondary, spotColor = VioletSecondary)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(VioletSecondary, VioletDeep)))
            .clickable(onClick = onClick)
            .testTag("donate_fab"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.CardGiftcard,
            contentDescription = stringResource(R.string.donate_fab_cd),
            tint = Color.White,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(CyanPrimary, IndigoGlow, VioletSecondary))
    } else {
        Brush.horizontalGradient(listOf(CardBorder, CardBorder))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(brush, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            leadingIcon?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                color = if (enabled) Color.White else TextSecondary,
            )
        }
    }
}
