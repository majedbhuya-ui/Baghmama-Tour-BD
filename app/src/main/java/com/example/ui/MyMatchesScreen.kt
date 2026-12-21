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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchRoom
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.UiState
import com.example.localization.AppStrings
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyanInfo
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeLight
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun MyMatchesScreen(
    registrationsState: UiState<List<Registration>>,
    approvedRooms: Map<String, MatchRoom>,
    strings: AppStrings,
    onCopyToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Text(
                text = strings.myMatchesTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        when (registrationsState) {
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
                        icon = Icons.Filled.SportsEsports,
                        title = "Error",
                        body = registrationsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (registrationsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.SportsEsports,
                            title = strings.noMyMatchesTitle,
                            body = strings.noMyMatchesBody
                        )
                    }
                } else {
                    items(registrationsState.data, key = { it.id }) { reg ->
                        RegistrationCard(
                            registration = reg,
                            room = approvedRooms[reg.tournamentId],
                            strings = strings,
                            onCopyToast = onCopyToast
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun RegistrationCard(
    registration: Registration,
    room: MatchRoom?,
    strings: AppStrings,
    onCopyToast: () -> Unit
) {
    val context = LocalContext.current
    val isBn = strings.language.code == "bn"
    val status = registration.statusEnum

    val (statusColor, statusBg) = when (status) {
        RegistrationStatus.APPROVED -> EmeraldLive to EmeraldDark
        RegistrationStatus.PENDING -> AmberPending to AmberDark
        RegistrationStatus.REJECTED -> CrimsonError to CrimsonDark
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (status == RegistrationStatus.APPROVED) EmeraldLive.copy(alpha = 0.55f) else CardBorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_match_card_${registration.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = registration.tournamentTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${registration.tournamentCategory} • ${registration.tournamentMap}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FireOrangeLight
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = CyanInfo,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = registration.tournamentSchedule,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = if (isBn) status.labelBn else status.labelEn,
                    color = statusColor,
                    backgroundColor = statusBg
                )
            }

            // Player / Payment summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CharcoalSurfaceHigh)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${registration.ffName} (UID: ${registration.ffUid})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (registration.teamName.isNotBlank()) {
                        Text(
                            text = "Team: ${registration.teamName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VictoryGold
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${strings.bdtSymbol}${registration.entryFee}",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = VictoryGold
                    )
                    Text(
                        text = "Trx: ${registration.trxId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            // Protected Room ID & Password Section
            when (status) {
                RegistrationStatus.APPROVED -> {
                    Surface(
                        color = EmeraldDark.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LockOpen,
                                    contentDescription = strings.roomCredentialsTitle,
                                    tint = EmeraldLive,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.roomCredentialsTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldLive,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (room != null && (room.roomId.isNotBlank() || room.roomPassword.isNotBlank())) {
                                CredentialCopyRow(
                                    label = strings.roomIdLabel,
                                    value = room.roomId.ifBlank { "-" },
                                    onCopy = {
                                        copyTextToClipboard(context, "Room ID", room.roomId)
                                        onCopyToast()
                                    }
                                )
                                CredentialCopyRow(
                                    label = strings.roomPassLabel,
                                    value = room.roomPassword.ifBlank { "-" },
                                    onCopy = {
                                        copyTextToClipboard(context, "Room Password", room.roomPassword)
                                        onCopyToast()
                                    }
                                )
                                if (room.notice.isNotBlank()) {
                                    Text(
                                        text = room.notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VictoryGold
                                    )
                                }
                            } else {
                                Text(
                                    text = strings.roomApprovedNotReady,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                RegistrationStatus.PENDING -> {
                    Surface(
                        color = AmberDark.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberPending.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = strings.pending,
                                tint = AmberPending,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.roomPendingMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                RegistrationStatus.REJECTED -> {
                    Surface(
                        color = CrimsonDark.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = strings.rejected,
                                tint = CrimsonError,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (registration.rejectionReason.isNotBlank()) {
                                    "${strings.rejectionReasonLabel}: ${registration.rejectionReason}"
                                } else {
                                    strings.roomLockedNotice
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonError
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CharcoalSurface)
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = value,
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy $label",
                tint = EmeraldLive,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
