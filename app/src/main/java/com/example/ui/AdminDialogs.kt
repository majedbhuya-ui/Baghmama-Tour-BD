package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AVAILABLE_MAPS
import com.example.data.MatchCategory
import com.example.data.MatchRoom
import com.example.data.Registration
import com.example.data.Tournament
import com.example.data.TournamentStatus
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.data.WalletTxType
import com.example.localization.AppStrings
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun MatchEditorDialog(
    initial: Tournament?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Tournament) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: MatchCategory.SOLO) }
    var mapName by remember { mutableStateOf(initial?.mapName ?: "Bermuda") }
    var scheduleText by remember { mutableStateOf(initial?.scheduleText ?: "") }
    var entryFee by remember { mutableStateOf((initial?.entryFee ?: 30L).toString()) }
    var prizePool by remember { mutableStateOf((initial?.prizePool ?: 1000L).toString()) }
    var perKill by remember { mutableStateOf((initial?.perKillPrize ?: 15L).toString()) }
    var totalSlots by remember { mutableStateOf((initial?.totalSlots ?: 48L).toString()) }
    var status by remember { mutableStateOf(initial?.statusEnum ?: TournamentStatus.UPCOMING) }
    var rulesText by remember { mutableStateOf(initial?.rulesText ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = if (initial == null) strings.createMatch else strings.editMatch,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EsportsTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = strings.matchTitleField
                )
                Text(strings.categoryField, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MatchCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CharcoalSurfaceHigh,
                                labelColor = TextSecondary,
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Text(strings.mapField, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AVAILABLE_MAPS.take(3).forEach { m ->
                        FilterChip(
                            selected = mapName == m,
                            onClick = { mapName = m },
                            label = { Text(m, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CharcoalSurfaceHigh,
                                labelColor = TextSecondary,
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                EsportsTextField(
                    value = scheduleText,
                    onValueChange = { scheduleText = it },
                    label = strings.scheduleField,
                    placeholder = "Today 9:00 PM"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = entryFee,
                            onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                            label = strings.entryFeeField,
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = prizePool,
                            onValueChange = { prizePool = it.filter { c -> c.isDigit() } },
                            label = strings.prizePoolField,
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = perKill,
                            onValueChange = { perKill = it.filter { c -> c.isDigit() } },
                            label = strings.perKillField,
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = totalSlots,
                            onValueChange = { totalSlots = it.filter { c -> c.isDigit() } },
                            label = strings.totalSlotsField,
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
                Text(strings.statusField, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.labelEn, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CharcoalSurfaceHigh,
                                labelColor = TextSecondary,
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                EsportsTextField(
                    value = rulesText,
                    onValueChange = { rulesText = it },
                    label = strings.rulesField,
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val slots = (totalSlots.toLongOrNull() ?: 48L).coerceIn(2L, 100L)
                    onSave(
                        Tournament(
                            id = initial?.id ?: "",
                            title = title.trim(),
                            category = category.name,
                            mapName = mapName,
                            scheduleText = scheduleText.trim().ifBlank { "TBA" },
                            entryFee = entryFee.toLongOrNull() ?: 0L,
                            prizePool = prizePool.toLongOrNull() ?: 0L,
                            perKillPrize = perKill.toLongOrNull() ?: 0L,
                            totalSlots = slots,
                            filledSlots = (initial?.filledSlots ?: 0L).coerceAtMost(slots),
                            status = status.name,
                            rulesText = rulesText.trim()
                        )
                    )
                },
                enabled = title.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.save, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun RoomEditorDialog(
    tournament: Tournament,
    initialRoom: MatchRoom?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (roomId: String, password: String, notice: String) -> Unit
) {
    var roomId by remember { mutableStateOf(initialRoom?.roomId ?: "") }
    var roomPassword by remember { mutableStateOf(initialRoom?.roomPassword ?: "") }
    var notice by remember { mutableStateOf(initialRoom?.notice ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = "${strings.updateRoom}: ${tournament.title}",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.roomLockedNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                EsportsTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = strings.roomIdLabel
                )
                EsportsTextField(
                    value = roomPassword,
                    onValueChange = { roomPassword = it },
                    label = strings.roomPassLabel
                )
                EsportsTextField(
                    value = notice,
                    onValueChange = { notice = it },
                    label = strings.roomNoticeField,
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(roomId.trim(), roomPassword.trim(), notice.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.save, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun RejectPaymentDialog(
    registration: Registration,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("${strings.reject}: ${registration.ffName}", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            EsportsTextField(
                value = reason,
                onValueChange = { reason = it },
                label = strings.rejectReasonPrompt,
                singleLine = false
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.reject, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun PublishResultDialog(
    tournaments: List<Tournament>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPublish: (Tournament, String, String, Long, Long, Long) -> Unit
) {
    var selectedTournament by remember { mutableStateOf(tournaments.firstOrNull()) }
    var playerName by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var rank by remember { mutableStateOf("1") }
    var kills by remember { mutableStateOf("0") }
    var prizeWon by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(strings.publishResult, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.selectTournament, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    tournaments.take(5).forEach { t ->
                        FilterChip(
                            selected = selectedTournament?.id == t.id,
                            onClick = { selectedTournament = t },
                            label = { Text(t.title, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CharcoalSurfaceHigh,
                                labelColor = TextSecondary,
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTournament?.id == t.id,
                                borderColor = CardBorderSubtle,
                                selectedBorderColor = FireOrange
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                    }
                }
                EsportsTextField(value = playerName, onValueChange = { playerName = it }, label = strings.playerNameField)
                EsportsTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() } },
                    label = strings.ffUidLabel,
                    keyboardType = KeyboardType.Number
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = rank,
                            onValueChange = { rank = it.filter { c -> c.isDigit() } },
                            label = strings.rankLabel,
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EsportsTextField(
                            value = kills,
                            onValueChange = { kills = it.filter { c -> c.isDigit() } },
                            label = strings.killsLabel,
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
                EsportsTextField(
                    value = prizeWon,
                    onValueChange = { prizeWon = it.filter { c -> c.isDigit() } },
                    label = strings.prizeWonField,
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = selectedTournament ?: return@Button
                    onPublish(
                        t,
                        playerName.trim(),
                        ffUid.trim(),
                        (rank.toLongOrNull() ?: 1L).coerceIn(1L, 100L),
                        (kills.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
                        (prizeWon.toLongOrNull() ?: 0L).coerceIn(0L, 10_000_000L)
                    )
                },
                enabled = selectedTournament != null && playerName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.save, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun RejectWalletTxDialog(
    txItem: WalletTransaction,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = "${strings.reject}: ${txItem.userName} (${strings.bdtSymbol}${txItem.amount})",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            EsportsTextField(
                value = reason,
                onValueChange = { reason = it },
                label = strings.rejectReasonPrompt,
                singleLine = false
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.reject, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun BanUserDialog(
    user: UserProfile,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (ban: Boolean, reason: String) -> Unit
) {
    val willBan = !user.banned
    var reason by remember { mutableStateOf(user.banReason) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = "${if (willBan) strings.banUser else strings.unbanUser}: ${user.displayName}",
                color = if (willBan) CrimsonError else EmeraldLive,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = user.email.ifBlank { user.userId },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (willBan) {
                    EsportsTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = strings.banReasonPrompt,
                        singleLine = false
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(willBan, reason.trim()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (willBan) CrimsonError else EmeraldLive,
                    contentColor = if (willBan) TextPrimary else androidx.compose.ui.graphics.Color(0xFF071A10)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (willBan) strings.banUser else strings.unbanUser, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun AdjustWalletDialog(
    userName: String,
    currentBalance: Long?,
    defaultType: WalletTxType = WalletTxType.ADMIN_CREDIT,
    defaultAmount: String = "",
    defaultNote: String = "",
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (type: WalletTxType, amount: Long, note: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(defaultType) }
    var amountText by remember { mutableStateOf(defaultAmount) }
    var note by remember { mutableStateOf(defaultNote) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val isDebit = selectedType == WalletTxType.ADMIN_DEBIT
    val projectedBalance = currentBalance?.let {
        if (isDebit) it - parsedAmount else it + parsedAmount
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = if (isDebit) "${strings.withdrawFromUserTitle}: $userName" else "${strings.adjustWallet}: $userName",
                color = if (isDebit) CrimsonError else VictoryGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentBalance != null) {
                    androidx.compose.material3.Surface(
                        color = CharcoalSurfaceHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.walletBalanceLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = "${strings.bdtSymbol}$currentBalance",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = VictoryGold
                                )
                            }
                            if (parsedAmount > 0L && projectedBalance != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(strings.newBalancePreview, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(
                                        text = "${strings.bdtSymbol}$projectedBalance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            projectedBalance < 0L -> CrimsonError
                                            isDebit -> com.example.ui.theme.FireOrangeLight
                                            else -> EmeraldLive
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Clear 2-column row for Deposit / Withdraw, plus Refund underneath
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        WalletTxType.ADMIN_CREDIT to strings.creditAdd,
                        WalletTxType.ADMIN_DEBIT to strings.debitDeduct
                    ).forEach { (type, label) ->
                        val selected = selectedType == type
                        FilterChip(
                            selected = selected,
                            onClick = { selectedType = type; errorMsg = null },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CharcoalSurfaceHigh,
                                labelColor = TextSecondary,
                                selectedContainerColor = if (type == WalletTxType.ADMIN_DEBIT) CrimsonError else EmeraldLive,
                                selectedLabelColor = if (type == WalletTxType.ADMIN_DEBIT) TextPrimary else androidx.compose.ui.graphics.Color(0xFF071A10)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }
                }
                FilterChip(
                    selected = selectedType == WalletTxType.REFUND,
                    onClick = { selectedType = WalletTxType.REFUND; errorMsg = null },
                    label = {
                        Text(
                            text = strings.refundToWallet,
                            maxLines = 1,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CharcoalSurfaceHigh,
                        labelColor = TextSecondary,
                        selectedContainerColor = VictoryGold,
                        selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF1F1600)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )

                // Quick amount buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(50L, 100L, 200L, 500L).forEach { amt ->
                        androidx.compose.material3.OutlinedButton(
                            onClick = { amountText = amt.toString(); errorMsg = null },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (amountText == amt.toString()) FireOrange else CardBorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "${strings.bdtSymbol}$amt",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (amountText == amt.toString()) com.example.ui.theme.FireOrangeLight else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Dedicated full-width zero-out action for anti-bug/exploit withdrawals
                if (isDebit && currentBalance != null && currentBalance > 0L) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { amountText = currentBalance.toString(); errorMsg = null },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "${strings.zeroOutBalanceBtn} (${strings.bdtSymbol}$currentBalance)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonError,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                EsportsTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = strings.amountLabel,
                    placeholder = strings.amountHint,
                    keyboardType = KeyboardType.Number
                )

                // Quick reason chips when withdrawing money from a user wallet
                if (isDebit) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            strings.reasonBugExploit,
                            strings.reasonCheatingPenalty,
                            strings.reasonWrongDeposit
                        ).forEach { quickReason ->
                            FilterChip(
                                selected = note == quickReason,
                                onClick = { note = quickReason },
                                label = {
                                    Text(
                                        text = quickReason,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CharcoalSurfaceHigh,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = CrimsonError.copy(alpha = 0.25f),
                                    selectedLabelColor = CrimsonError
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            )
                        }
                    }
                }

                EsportsTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = strings.noteReasonField,
                    singleLine = false
                )
                if (errorMsg != null) {
                    Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    when {
                        amt !in 1L..1_000_000L -> errorMsg = strings.invalidAmount
                        isDebit && currentBalance != null && amt > currentBalance ->
                            errorMsg = strings.insufficientBalance
                        else -> onConfirm(selectedType, amt, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedType) {
                        WalletTxType.ADMIN_DEBIT -> CrimsonError
                        WalletTxType.ADMIN_CREDIT -> EmeraldLive
                        else -> FireOrange
                    },
                    contentColor = if (selectedType == WalletTxType.ADMIN_CREDIT) {
                        androidx.compose.ui.graphics.Color(0xFF071A10)
                    } else TextPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                val actionText = when (selectedType) {
                    WalletTxType.ADMIN_CREDIT -> strings.adminDepositBtn
                    WalletTxType.ADMIN_DEBIT -> strings.adminWithdrawBtn
                    else -> strings.refundToWallet
                }
                Text(actionText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.cancel, color = TextSecondary)
            }
        }
    )
}

@Composable
fun UserWalletHistoryDialog(
    user: UserProfile,
    transactions: List<WalletTransaction>,
    strings: AppStrings,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = strings.language == com.example.data.AppLanguage.BN
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Column {
                Text(
                    text = user.displayName.ifBlank { user.email },
                    color = VictoryGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${strings.userTxHistoryTitle} • ${strings.bdtSymbol}${user.walletBalance}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDepositClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLive,
                            contentColor = androidx.compose.ui.graphics.Color(0xFF071A10)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(strings.adminDepositBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Button(
                        onClick = onWithdrawClick,
                        enabled = user.walletBalance > 0L,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonError,
                            contentColor = TextPrimary,
                            disabledContainerColor = CharcoalSurfaceHigh,
                            disabledContentColor = TextMuted
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(strings.adminWithdrawBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                if (transactions.isEmpty()) {
                    Text(
                        text = strings.noWalletTxTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        transactions.forEach { tx ->
                            val typeLabel = if (isBn) tx.typeEnum.labelBn else tx.typeEnum.labelEn
                            androidx.compose.material3.Surface(
                                color = CharcoalSurfaceHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$typeLabel (${tx.status})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val detail = listOfNotNull(
                                            tx.note.takeIf { it.isNotBlank() },
                                            tx.bkashNumber.takeIf { it.isNotBlank() }?.let { "bKash: $it" },
                                            tx.trxId.takeIf { it.isNotBlank() }?.let { "TrxID: $it" }
                                        ).joinToString(" • ")
                                        if (detail.isNotBlank()) {
                                            Text(
                                                text = detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${if (tx.isCredit) "+" else "-"}${strings.bdtSymbol}${tx.amount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tx.isCredit) EmeraldLive else com.example.ui.theme.FireOrangeLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.close, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
