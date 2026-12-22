package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppBranding
import com.example.data.AppLanguage
import com.example.data.ImageUtils
import com.example.data.MatchCategory
import com.example.data.SponsorBanner
import com.example.data.Tournament
import com.example.data.TournamentStatus
import com.example.localization.AppStrings
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CharcoalSurfaceHighest
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeDark
import com.example.ui.theme.FireOrangeLight
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

fun mapDrawableFor(mapName: String): Int = when {
    mapName.contains("purgatory", ignoreCase = true) -> R.drawable.img_map_purgatory
    mapName.contains("kalahari", ignoreCase = true) -> R.drawable.img_map_kalahari
    mapName.contains("nexterra", ignoreCase = true) -> R.drawable.img_map_kalahari
    mapName.contains("alpine", ignoreCase = true) -> R.drawable.img_map_purgatory
    else -> R.drawable.img_map_bermuda
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun openExternalHttpsLink(context: Context, rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (!trimmed.startsWith("https://")) return false
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

@Composable
fun LiveLogoImage(
    logoUrl: String,
    contentDescription: String,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val dataBitmap = remember(logoUrl) {
        if (logoUrl.startsWith("data:image/")) ImageUtils.decodeDataImageToBitmap(logoUrl) else null
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF151C2C))
            .border(1.5.dp, FireOrange.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            dataBitmap != null -> {
                Image(
                    bitmap = dataBitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            logoUrl.startsWith("https://") -> {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.img_mascot_logo),
                    error = painterResource(R.drawable.img_mascot_logo),
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Image(
                    painter = painterResource(R.drawable.img_mascot_logo),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(CharcoalSurfaceHigh)
            .border(1.dp, CardBorderSubtle, RoundedCornerShape(24.dp))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { lang ->
            val selected = lang == language
            val bg by animateColorAsState(
                targetValue = if (selected) FireOrange else Color.Transparent,
                label = "langBg"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .clickable { onLanguageChange(lang) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("lang_toggle_${lang.code}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == AppLanguage.BN) "বাং" else "EN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) TextPrimary else TextSecondary
                )
            }
        }
    }
}

@Composable
fun TopBrandBar(
    branding: AppBranding,
    language: AppLanguage,
    isAdmin: Boolean,
    walletBalance: Long,
    userPhotoUrl: String,
    userDisplayName: String,
    strings: AppStrings,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavyBackground.copy(alpha = 0.96f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveLogoImage(
                logoUrl = branding.logoUrl,
                contentDescription = branding.appName,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = branding.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Admin",
                            tint = VictoryGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "ADMIN • BD",
                            style = MaterialTheme.typography.labelSmall,
                            color = VictoryGold,
                            maxLines = 1
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(EmeraldLive)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "FF ESPORTS BD",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
            // Wallet Balance Pill
            Surface(
                color = CharcoalSurfaceHigh,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onWalletClick() }
                    .testTag("top_wallet_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = strings.navWallet,
                        tint = VictoryGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${strings.bdtSymbol}$walletBalance",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = VictoryGold,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            LanguageTogglePill(
                language = language,
                onLanguageChange = onLanguageChange
            )
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.testTag("top_profile_button")
            ) {
                UserAvatar(
                    photoUrl = userPhotoUrl,
                    displayName = userDisplayName,
                    size = 34.dp,
                    borderColor = if (isAdmin) VictoryGold else FireOrange
                )
            }
        }
    }
}

@Composable
fun SponsorBannerCard(
    sponsor: SponsorBanner,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dataBitmap = remember(sponsor.imageUrl) {
        if (sponsor.imageUrl.startsWith("data:image/")) {
            ImageUtils.decodeDataImageToBitmap(sponsor.imageUrl)
        } else null
    }
    val hasLink = sponsor.linkUrl.startsWith("https://")

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = hasLink) { onClick() }
            .testTag("sponsor_banner_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                dataBitmap != null -> {
                    Image(
                        bitmap = dataBitmap.asImageBitmap(),
                        contentDescription = sponsor.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                sponsor.imageUrl.startsWith("https://") -> {
                    AsyncImage(
                        model = sponsor.imageUrl,
                        contentDescription = sponsor.title,
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.img_sponsor_banner),
                        error = painterResource(R.drawable.img_sponsor_banner),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(R.drawable.img_sponsor_banner),
                        contentDescription = sponsor.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Rich gradient scrim for crisp text legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xE60B0E17),
                                Color(0x990B0E17),
                                Color(0x220B0E17)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = FireOrange,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = strings.sponsorBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (hasLink) {
                        Surface(
                            color = CharcoalSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.sponsorTapToVisit,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 11.sp,
                                    color = FireOrangeLight
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = strings.sponsorTapToVisit,
                                    tint = FireOrangeLight,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                    if (sponsor.title.isNotBlank()) {
                        Text(
                            text = sponsor.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (sponsor.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = sponsor.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VictoryGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isRegistered: Boolean,
    strings: AppStrings,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = strings.language.code == "bn"
    val status = tournament.statusEnum
    val remaining = tournament.remainingSlots
    val progress = if (tournament.totalSlots > 0) {
        (tournament.filledSlots.toFloat() / tournament.totalSlots.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val categoryIcon: ImageVector = when (tournament.categoryEnum) {
        MatchCategory.SOLO -> Icons.Filled.Person
        MatchCategory.DUO -> Icons.Filled.Group
        MatchCategory.SQUAD -> Icons.Filled.SportsEsports
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (status == TournamentStatus.LIVE) FireOrange else CardBorderSubtle
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Map Header Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(mapDrawableFor(tournament.mapName)),
                    contentDescription = tournament.mapName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x550B0E17), Color(0xE6141926))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CharcoalSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = categoryIcon,
                                contentDescription = tournament.category,
                                tint = FireOrangeLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tournament.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }

                    when (status) {
                        TournamentStatus.LIVE -> StatusPill(
                            text = "● ${if (isBn) status.labelBn else status.labelEn}",
                            color = EmeraldLive,
                            backgroundColor = EmeraldDark
                        )
                        TournamentStatus.UPCOMING -> StatusPill(
                            text = if (isBn) status.labelBn else status.labelEn,
                            color = VictoryGold,
                            backgroundColor = Color(0xCC291F05)
                        )
                        TournamentStatus.COMPLETED -> StatusPill(
                            text = if (isBn) status.labelBn else status.labelEn,
                            color = TextMuted,
                            backgroundColor = CharcoalSurfaceHighest
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = strings.mapLabel,
                            tint = FireOrangeLight,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = tournament.mapName,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Schedule",
                            tint = CyanInfo,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tournament.scheduleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Metrics strip (Prize Pool, Per Kill, Entry Fee)
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CharcoalSurfaceHigh)
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricItem(
                        label = strings.prizePool,
                        value = "${strings.bdtSymbol}${tournament.prizePool}",
                        valueColor = VictoryGold,
                        icon = Icons.Filled.EmojiEvents
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(CardBorderSubtle)
                    )
                    MetricItem(
                        label = strings.perKill,
                        value = "${strings.bdtSymbol}${tournament.perKillPrize}",
                        valueColor = CyanInfo,
                        icon = Icons.Filled.FlashOn
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(CardBorderSubtle)
                    )
                    MetricItem(
                        label = strings.entryFee,
                        value = if (tournament.entryFee == 0L) strings.freeEntry else "${strings.bdtSymbol}${tournament.entryFee}",
                        valueColor = FireOrangeLight,
                        icon = Icons.Filled.SportsEsports
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Slot progress + Join CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (remaining == 0L) strings.slotFull else "$remaining ${strings.slotsLeft}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (remaining <= 5L) FireOrangeLight else EmeraldLive
                            )
                            Text(
                                text = "${tournament.filledSlots}/${tournament.totalSlots}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontFamily = RajdhaniFamily
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (remaining <= 5L) FireOrange else EmeraldLive,
                            trackColor = CharcoalSurfaceHighest
                        )
                    }

                    val canJoin = !isRegistered && status != TournamentStatus.COMPLETED && remaining > 0L
                    Button(
                        onClick = onJoinClick,
                        enabled = canJoin,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FireOrange,
                            contentColor = TextPrimary,
                            disabledContainerColor = if (isRegistered) EmeraldDark else CharcoalSurfaceHighest,
                            disabledContentColor = if (isRegistered) EmeraldLive else TextMuted
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("join_match_button_${tournament.id}")
                    ) {
                        Text(
                            text = when {
                                isRegistered -> strings.registered
                                status == TournamentStatus.COMPLETED -> strings.matchEnded
                                remaining == 0L -> strings.slotFull
                                else -> strings.joinNow
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    valueColor: Color,
    icon: ImageVector
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = valueColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = value,
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = valueColor
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(FireOrangeDark.copy(alpha = 0.25f))
                    .border(1.dp, FireOrange.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = FireOrangeLight,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
