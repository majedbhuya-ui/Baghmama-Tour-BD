package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchCategory
import com.example.data.Registration
import com.example.data.SponsorBanner
import com.example.data.Tournament
import com.example.data.TournamentStatus
import com.example.data.UiState
import com.example.localization.AppStrings
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun HomeScreen(
    sponsor: SponsorBanner,
    tournamentsState: UiState<List<Tournament>>,
    myRegistrations: List<Registration>,
    strings: AppStrings,
    onSelectTournamentToJoin: (Tournament) -> Unit,
    onInvalidLinkToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<MatchCategory?>(null) }

    val registeredIds = remember(myRegistrations) {
        myRegistrations.map { it.tournamentId }.toSet()
    }

    val allTournaments = (tournamentsState as? UiState.Success)?.data ?: emptyList()
    val filteredTournaments = remember(allTournaments, selectedCategory) {
        if (selectedCategory == null) allTournaments
        else allTournaments.filter { it.categoryEnum == selectedCategory }
    }

    val activeCount = allTournaments.count { it.statusEnum != TournamentStatus.COMPLETED }
    val totalPrizePool = allTournaments.filter { it.statusEnum != TournamentStatus.COMPLETED }.sumOf { it.prizePool }
    val totalFilled = allTournaments.sumOf { it.filledSlots }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. BIG SPONSOR BANNER RIGHT AT THE TOP (controlled live from Admin!)
        if (sponsor.enabled) {
            item(key = "sponsor_banner") {
                SponsorBannerCard(
                    sponsor = sponsor,
                    strings = strings,
                    onClick = {
                        if (!openExternalHttpsLink(context, sponsor.linkUrl)) {
                            onInvalidLinkToast()
                        }
                    }
                )
            }
        }

        // 2. Quick Esports Stats Row
        item(key = "stats_strip") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CharcoalSurface)
                    .borderLine()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HomeStatBox(
                    value = activeCount.toString(),
                    label = strings.activeMatchesLabel,
                    accent = EmeraldLive
                )
                HomeStatBox(
                    value = "${strings.bdtSymbol}$totalPrizePool",
                    label = strings.totalPrizeLabel,
                    accent = VictoryGold
                )
                HomeStatBox(
                    value = totalFilled.toString(),
                    label = strings.livePlayersLabel,
                    accent = CyanInfo
                )
            }
        }

        // 3. Section Header & Category Filter Chips (All / Solo / Duo / Squad)
        item(key = "filters") {
            Column {
                Text(
                    text = strings.tournamentsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CategoryFilterChip(
                            label = strings.all,
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            tag = "filter_all"
                        )
                    }
                    items(MatchCategory.entries) { cat ->
                        val label = when (cat) {
                            MatchCategory.SOLO -> strings.solo
                            MatchCategory.DUO -> strings.duo
                            MatchCategory.SQUAD -> strings.squad
                        }
                        CategoryFilterChip(
                            label = label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            tag = "filter_${cat.name.lowercase()}"
                        )
                    }
                }
            }
        }

        // 4. Tournaments Feed
        when (tournamentsState) {
            is UiState.Loading -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FireOrange)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "error") {
                    EmptyStateCard(
                        icon = Icons.Filled.SportsEsports,
                        title = "Error",
                        body = tournamentsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (filteredTournaments.isEmpty()) {
                    item(key = "empty") {
                        EmptyStateCard(
                            icon = Icons.Filled.SportsEsports,
                            title = strings.noTournamentsTitle,
                            body = strings.noTournamentsBody
                        )
                    }
                } else {
                    items(filteredTournaments, key = { it.id }) { tournament ->
                        TournamentCard(
                            tournament = tournament,
                            isRegistered = tournament.id in registeredIds,
                            strings = strings,
                            onJoinClick = { onSelectTournamentToJoin(tournament) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private fun Modifier.borderLine(): Modifier = this.then(
    Modifier.background(CharcoalSurface, RoundedCornerShape(16.dp))
)

@Composable
private fun HomeStatBox(
    value: String,
    label: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = RajdhaniFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CharcoalSurfaceHigh,
            labelColor = TextSecondary,
            selectedContainerColor = FireOrange,
            selectedLabelColor = TextPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = CardBorderSubtle,
            selectedBorderColor = FireOrange
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(tag)
    )
}
