package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardPlayer
import com.example.data.MatchResult
import com.example.data.UiState
import com.example.localization.AppStrings
import com.example.ui.theme.BronzeRank
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.FireOrange
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.SilverRank
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun LeaderboardScreen(
    leaderboard: List<LeaderboardPlayer>,
    resultsState: UiState<List<MatchResult>>,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.tabTopPlayers, strings.tabMatchResults)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.leaderboardTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = FireOrange,
                                activeContentColor = TextPrimary,
                                inactiveContainerColor = CharcoalSurfaceHigh,
                                inactiveContentColor = TextSecondary,
                                activeBorderColor = FireOrange,
                                inactiveBorderColor = CardBorderSubtle
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("leaderboard_tab_$index")
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        when (resultsState) {
            is UiState.Loading -> {
                item {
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
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Leaderboard,
                        title = "Error",
                        body = resultsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (resultsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.EmojiEvents,
                            title = strings.noResultsTitle,
                            body = strings.noResultsBody
                        )
                    }
                } else if (selectedTab == 0) {
                    if (leaderboard.size >= 3) {
                        item(key = "podium") {
                            PodiumSection(topThree = leaderboard.take(3), strings = strings)
                        }
                    }
                    itemsIndexed(leaderboard, key = { idx, p -> "${idx}_${p.playerName}" }) { idx, player ->
                        LeaderboardRowCard(rank = idx + 1, player = player, strings = strings)
                    }
                } else {
                    items(resultsState.data, key = { it.id }) { res ->
                        MatchResultCard(result = res, strings = strings)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PodiumSection(
    topThree: List<LeaderboardPlayer>,
    strings: AppStrings
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumSpot(
            rank = 2,
            player = topThree[1],
            color = SilverRank,
            strings = strings,
            heightDp = 128,
            modifier = Modifier.weight(1f)
        )
        PodiumSpot(
            rank = 1,
            player = topThree[0],
            color = VictoryGold,
            strings = strings,
            heightDp = 152,
            modifier = Modifier.weight(1.1f)
        )
        PodiumSpot(
            rank = 3,
            player = topThree[2],
            color = BronzeRank,
            strings = strings,
            heightDp = 118,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PodiumSpot(
    rank: Int,
    player: LeaderboardPlayer,
    color: Color,
    strings: AppStrings,
    heightDp: Int,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.7f)),
        modifier = modifier.height(heightDp.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.18f))
                    .border(1.5.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    fontFamily = RajdhaniFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = player.playerName,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${strings.bdtSymbol}${player.totalPrize}",
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = color
            )
            Text(
                text = "${player.totalKills} ${strings.killsLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    player: LeaderboardPlayer,
    strings: AppStrings
) {
    val rankColor = when (rank) {
        1 -> VictoryGold
        2 -> SilverRank
        3 -> BronzeRank
        else -> TextSecondary
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, if (rank <= 3) rankColor.copy(alpha = 0.45f) else CardBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(rankColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    fontFamily = RajdhaniFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = rankColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${player.wins} ${strings.winsLabel} • ${player.totalKills} ${strings.killsLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanInfo
                )
            }
            Text(
                text = "${strings.bdtSymbol}${player.totalPrize}",
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = VictoryGold
            )
        }
    }
}

@Composable
private fun MatchResultCard(
    result: MatchResult,
    strings: AppStrings
) {
    val rankColor = when (result.rank) {
        1L -> VictoryGold
        2L -> SilverRank
        3L -> BronzeRank
        else -> TextSecondary
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CharcoalSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Rank ${result.rank}",
                    tint = rankColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${result.playerName} • ${strings.rankLabel} #${result.rank}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${result.tournamentTitle} (${result.category})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${result.kills} ${strings.killsLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanInfo
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${strings.bdtSymbol}${result.prizeWon}",
                    fontFamily = RajdhaniFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = VictoryGold
                )
                Text(
                    text = strings.wonLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}
