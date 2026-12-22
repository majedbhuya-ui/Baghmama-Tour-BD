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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppBranding
import com.example.data.AppLanguage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.data.WalletTxStatus
import com.example.data.WalletTxType
import com.example.localization.AppStrings
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkDark
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonError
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

@Composable
fun WalletScreen(
    branding: AppBranding,
    userProfile: UserProfile?,
    transactionsState: UiState<List<WalletTransaction>>,
    isBusy: Boolean,
    strings: AppStrings,
    onCopyToast: () -> Unit,
    onDepositSubmit: (amount: Long, bkashNumber: String, trxId: String, onDone: () -> Unit) -> Unit,
    onWithdrawSubmit: (amount: Long, bkashNumber: String, onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val balance = userProfile?.walletBalance ?: 0L
    var showDepositSheet by remember { mutableStateOf(false) }
    var showWithdrawSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "wallet_header") {
            Text(
                text = strings.walletTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        // Balance Hero Card
        item(key = "wallet_balance_card") {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_balance_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF28160B),
                                    CharcoalSurface,
                                    Color(0xFF1A2233)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.walletBalanceLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${strings.bdtSymbol}$balance",
                                    fontFamily = RajdhaniFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 42.sp,
                                    color = VictoryGold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FireOrangeDark.copy(alpha = 0.45f))
                                    .border(1.dp, FireOrange.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = strings.walletTitle,
                                    tint = FireOrangeLight,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showDepositSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF071A10)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_deposit_button")
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.depositButton, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Button(
                                onClick = { showWithdrawSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BkashPink, contentColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_withdraw_button")
                            ) {
                                Icon(Icons.Filled.RemoveCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.withdrawButton, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item(key = "wallet_history_title") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = FireOrangeLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.walletHistoryTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        when (transactionsState) {
            is UiState.Loading -> {
                item(key = "wallet_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FireOrange)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "wallet_error") {
                    EmptyStateCard(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = strings.walletHistoryTitle,
                        body = transactionsState.message
                    )
                }
            }
            is UiState.Success -> {
                val txs = transactionsState.data
                if (txs.isEmpty()) {
                    item(key = "wallet_empty") {
                        EmptyStateCard(
                            icon = Icons.Filled.AccountBalanceWallet,
                            title = strings.noWalletTxTitle,
                            body = strings.noWalletTxBody,
                            actionLabel = strings.depositButton,
                            onAction = { showDepositSheet = true }
                        )
                    }
                } else {
                    items(txs, key = { it.id }) { tx ->
                        WalletTransactionCard(tx = tx, strings = strings)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }

    if (showDepositSheet) {
        DepositBottomSheet(
            branding = branding,
            strings = strings,
            isBusy = isBusy,
            onCopyToast = onCopyToast,
            onDismiss = { showDepositSheet = false },
            onSubmit = { amount, bkashNumber, trxId ->
                onDepositSubmit(amount, bkashNumber, trxId) {
                    showDepositSheet = false
                }
            }
        )
    }

    if (showWithdrawSheet) {
        WithdrawBottomSheet(
            currentBalance = balance,
            strings = strings,
            isBusy = isBusy,
            onDismiss = { showWithdrawSheet = false },
            onSubmit = { amount, bkashNumber ->
                onWithdrawSubmit(amount, bkashNumber) {
                    showWithdrawSheet = false
                }
            }
        )
    }
}

@Composable
private fun WalletTransactionCard(
    tx: WalletTransaction,
    strings: AppStrings
) {
    val isBn = strings.language == AppLanguage.BN
    val statusEnum = tx.statusEnum
    val isCredit = tx.isCredit
    val (statusColor, statusBg) = when (statusEnum) {
        WalletTxStatus.APPROVED -> EmeraldLive to EmeraldDark
        WalletTxStatus.PENDING -> AmberPending to AmberDark
        WalletTxStatus.REJECTED -> CrimsonError to CrimsonDark
    }
    val typeLabel = if (isBn) tx.typeEnum.labelBn else tx.typeEnum.labelEn
    val statusLabel = if (isBn) statusEnum.labelBn else statusEnum.labelEn

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isCredit) EmeraldDark else CrimsonDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = typeLabel,
                        tint = if (isCredit) EmeraldLive else CrimsonError,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    val subtitle = buildString {
                        if (tx.note.isNotBlank()) append(tx.note)
                        else if (tx.bkashNumber.isNotBlank()) append("bKash: ${tx.bkashNumber}")
                        if (tx.trxId.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(tx.trxId)
                        }
                    }
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${if (isCredit) "+" else "-"}${strings.bdtSymbol}${tx.amount}",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = if (isCredit) EmeraldLive else FireOrangeLight
                    )
                    StatusPill(text = statusLabel, color = statusColor, backgroundColor = statusBg)
                }
            }
            if (statusEnum == WalletTxStatus.REJECTED && tx.rejectionReason.isNotBlank()) {
                Text(
                    text = "${strings.rejectionReasonLabel}: ${tx.rejectionReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonError
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositBottomSheet(
    branding: AppBranding,
    strings: AppStrings,
    isBusy: Boolean,
    onCopyToast: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (amount: Long, bkashNumber: String, trxId: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var bkashNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val instruction = if (strings.language == AppLanguage.BN) {
        branding.bkashInstructionBn
    } else {
        branding.bkashInstructionEn
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.depositTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            // Admin bKash number card
            Surface(
                color = BkashPinkDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BkashPink.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.bkashSendMoneyTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFF86BA)
                            )
                            Text(
                                text = branding.bkashNumber,
                                fontFamily = RajdhaniFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = TextPrimary
                            )
                        }
                        TextButton(
                            onClick = {
                                copyTextToClipboard(context, "bKash", branding.bkashNumber)
                                onCopyToast()
                            },
                            modifier = Modifier.testTag("deposit_copy_bkash")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = strings.copyNumber, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.copyNumber, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(instruction, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            // Quick amount chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50L, 100L, 200L, 500L).forEach { amt ->
                    OutlinedButton(
                        onClick = { amountText = amt.toString(); errorMsg = null },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (amountText == amt.toString()) FireOrange else CardBorderSubtle
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "${strings.bdtSymbol}$amt",
                            fontFamily = RajdhaniFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (amountText == amt.toString()) FireOrangeLight else TextSecondary
                        )
                    }
                }
            }

            EsportsTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = strings.amountLabel,
                placeholder = strings.amountHint,
                keyboardType = KeyboardType.Number,
                tag = "deposit_amount_input"
            )
            EsportsTextField(
                value = bkashNumber,
                onValueChange = { bkashNumber = it.filter { ch -> ch.isDigit() || ch == '+' }; errorMsg = null },
                label = strings.bkashNumberLabel,
                placeholder = strings.bkashNumberHint,
                keyboardType = KeyboardType.Phone,
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = BkashPink) },
                tag = "deposit_bkash_input"
            )
            EsportsTextField(
                value = trxId,
                onValueChange = { trxId = it.uppercase(); errorMsg = null },
                label = strings.trxIdLabel,
                placeholder = strings.trxIdHint,
                capitalization = KeyboardCapitalization.Characters,
                leadingIcon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = FireOrangeLight) },
                tag = "deposit_trxid_input"
            )

            if (errorMsg != null) {
                Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    val cleanBkash = bkashNumber.trim()
                    val cleanTrx = trxId.trim()
                    when {
                        amt !in 10L..100_000L -> errorMsg = strings.invalidAmount
                        !cleanBkash.matches(Regex("^[0-9+]{11,15}$")) -> errorMsg = strings.invalidBkashNumber
                        cleanTrx.length !in 4..30 -> errorMsg = strings.invalidTrxId
                        else -> onSubmit(amt, cleanBkash, cleanTrx)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF071A10)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_deposit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = Color(0xFF071A10), strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(strings.submitDeposit, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WithdrawBottomSheet(
    currentBalance: Long,
    strings: AppStrings,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (amount: Long, bkashNumber: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var bkashNumber by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.withdrawTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Surface(
                color = CharcoalSurfaceHigh,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.walletBalanceLabel, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${strings.bdtSymbol}$currentBalance",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = VictoryGold
                    )
                }
            }
            Text(strings.withdrawNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

            EsportsTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                label = strings.amountLabel,
                placeholder = strings.amountHint,
                keyboardType = KeyboardType.Number,
                tag = "withdraw_amount_input"
            )
            EsportsTextField(
                value = bkashNumber,
                onValueChange = { bkashNumber = it.filter { ch -> ch.isDigit() || ch == '+' }; errorMsg = null },
                label = strings.bkashNumberLabel,
                placeholder = strings.bkashNumberHint,
                keyboardType = KeyboardType.Phone,
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = BkashPink) },
                tag = "withdraw_bkash_input"
            )

            if (errorMsg != null) {
                Text(errorMsg ?: "", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    val cleanBkash = bkashNumber.trim()
                    when {
                        amt !in 10L..100_000L -> errorMsg = strings.invalidAmount
                        amt > currentBalance -> errorMsg = strings.insufficientBalance
                        !cleanBkash.matches(Regex("^[0-9+]{11,15}$")) -> errorMsg = strings.invalidBkashNumber
                        else -> onSubmit(amt, cleanBkash)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = BkashPink, contentColor = TextPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_withdraw_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = TextPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(strings.submitWithdraw, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BannedScreen(
    userProfile: UserProfile,
    strings: AppStrings,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.5.dp, CrimsonError.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CrimsonDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = strings.bannedTitle,
                        tint = CrimsonError,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(
                    text = strings.bannedTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrimsonError,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.bannedSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                if (userProfile.banReason.isNotBlank()) {
                    Surface(
                        color = CrimsonDark.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.bannedReasonLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonError
                            )
                            Text(
                                text = userProfile.banReason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                Surface(
                    color = CharcoalSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.walletBalanceLabel, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${strings.bdtSymbol}${userProfile.walletBalance}",
                            fontFamily = RajdhaniFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = VictoryGold
                        )
                    }
                }
                Text(
                    text = strings.bannedContactAdmin,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onSignOutClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("banned_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.signOut, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
