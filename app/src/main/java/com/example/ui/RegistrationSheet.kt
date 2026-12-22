package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppBranding
import com.example.data.AppLanguage
import com.example.data.MatchCategory
import com.example.data.PaymentMethod
import com.example.data.Tournament
import com.example.data.UserProfile
import com.example.localization.AppStrings
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkDark
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeLight
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationBottomSheet(
    tournament: Tournament,
    branding: AppBranding,
    userProfile: UserProfile?,
    strings: AppStrings,
    isBusy: Boolean,
    onCopyToast: () -> Unit,
    onGoToDeposit: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitBkash: (ffName: String, ffUid: String, teamName: String, bkashNumber: String, trxId: String) -> Unit,
    onSubmitWallet: (ffName: String, ffUid: String, teamName: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val walletBalance = userProfile?.walletBalance ?: 0L
    val canPayWithWallet = tournament.entryFee > 0L
    val hasEnoughBalance = walletBalance >= tournament.entryFee

    var paymentMethod by remember {
        mutableStateOf(
            if (canPayWithWallet && hasEnoughBalance) PaymentMethod.WALLET else PaymentMethod.BKASH
        )
    }
    var ffName by remember { mutableStateOf(userProfile?.ffName ?: "") }
    var ffUid by remember { mutableStateOf(userProfile?.ffUid ?: "") }
    var teamName by remember { mutableStateOf("") }
    var bkashNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                text = strings.regSheetTitle,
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
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tournament.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${tournament.category} • ${tournament.mapName} • ${tournament.scheduleText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = if (tournament.entryFee == 0L) strings.freeEntry else "${strings.bdtSymbol}${tournament.entryFee}",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = VictoryGold
                    )
                }
            }

            // Payment Method Switcher (Wallet vs bKash)
            if (canPayWithWallet) {
                Text(
                    text = strings.payMethodLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val walletSelected = paymentMethod == PaymentMethod.WALLET
                    val bkashSelected = paymentMethod == PaymentMethod.BKASH
                    FilterChip(
                        selected = walletSelected,
                        onClick = { paymentMethod = PaymentMethod.WALLET; validationError = null },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${strings.payWithWallet} (${strings.bdtSymbol}$walletBalance)", maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CharcoalSurfaceHigh,
                            labelColor = TextSecondary,
                            iconColor = VictoryGold,
                            selectedContainerColor = EmeraldLive,
                            selectedLabelColor = Color(0xFF071A10),
                            selectedLeadingIconColor = Color(0xFF071A10)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pay_method_wallet")
                    )
                    FilterChip(
                        selected = bkashSelected,
                        onClick = { paymentMethod = PaymentMethod.BKASH; validationError = null },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.payWithBkash, maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CharcoalSurfaceHigh,
                            labelColor = TextSecondary,
                            iconColor = BkashPink,
                            selectedContainerColor = BkashPink,
                            selectedLabelColor = TextPrimary,
                            selectedLeadingIconColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pay_method_bkash")
                    )
                }
            }

            if (paymentMethod == PaymentMethod.WALLET && canPayWithWallet) {
                Surface(
                    color = if (hasEnoughBalance) EmeraldDark else CharcoalSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (hasEnoughBalance) EmeraldLive.copy(alpha = 0.7f) else CrimsonError.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.walletBalanceLabel, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${strings.bdtSymbol}$walletBalance",
                                fontFamily = RajdhaniFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (hasEnoughBalance) EmeraldLive else CrimsonError
                            )
                        }
                        Text(
                            text = if (hasEnoughBalance) strings.walletInstantJoinNote else strings.insufficientBalance,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasEnoughBalance) TextSecondary else CrimsonError
                        )
                        if (!hasEnoughBalance) {
                            OutlinedButton(
                                onClick = onGoToDeposit,
                                border = BorderStroke(1.dp, FireOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reg_go_to_deposit_button")
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = FireOrangeLight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.goToWalletDeposit, color = FireOrangeLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Live bKash Payment Box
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
                                modifier = Modifier.testTag("copy_bkash_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = strings.copyNumber,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.copyNumber, color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            EsportsTextField(
                value = ffName,
                onValueChange = { ffName = it; validationError = null },
                label = strings.ffNameLabel,
                placeholder = strings.ffNameHint,
                tag = "reg_ff_name_input"
            )
            EsportsTextField(
                value = ffUid,
                onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }; validationError = null },
                label = strings.ffUidLabel,
                placeholder = strings.ffUidHint,
                keyboardType = KeyboardType.Number,
                tag = "reg_ff_uid_input"
            )
            if (tournament.categoryEnum != MatchCategory.SOLO) {
                EsportsTextField(
                    value = teamName,
                    onValueChange = { teamName = it; validationError = null },
                    label = strings.teamNameLabel,
                    placeholder = strings.teamNameHint,
                    tag = "reg_team_name_input"
                )
            }

            if (paymentMethod == PaymentMethod.BKASH || !canPayWithWallet) {
                EsportsTextField(
                    value = bkashNumber,
                    onValueChange = { bkashNumber = it.filter { ch -> ch.isDigit() || ch == '+' }; validationError = null },
                    label = strings.bkashNumberLabel,
                    placeholder = strings.bkashNumberHint,
                    keyboardType = KeyboardType.Phone,
                    leadingIcon = {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = BkashPink)
                    },
                    tag = "reg_bkash_input"
                )
                EsportsTextField(
                    value = trxId,
                    onValueChange = { trxId = it.uppercase(); validationError = null },
                    label = strings.trxIdLabel,
                    placeholder = strings.trxIdHint,
                    capitalization = KeyboardCapitalization.Characters,
                    leadingIcon = {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = FireOrangeLight)
                    },
                    tag = "reg_trxid_input"
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonError
                )
            }

            if (tournament.rulesText.isNotBlank()) {
                Surface(
                    color = CharcoalSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tournament.rulesText,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            val isWalletSubmit = paymentMethod == PaymentMethod.WALLET && canPayWithWallet
            Button(
                onClick = {
                    val cleanName = ffName.trim()
                    val cleanUid = ffUid.trim()
                    if (isWalletSubmit) {
                        when {
                            !hasEnoughBalance -> validationError = strings.insufficientBalance
                            cleanName.length !in 2..40 -> validationError = strings.invalidFfName
                            !cleanUid.matches(Regex("^[0-9]{5,20}$")) -> validationError = strings.invalidFfUid
                            else -> {
                                validationError = null
                                onSubmitWallet(cleanName, cleanUid, teamName.trim())
                            }
                        }
                    } else {
                        val cleanBkash = bkashNumber.trim()
                        val cleanTrx = trxId.trim()
                        when {
                            cleanName.length !in 2..40 -> validationError = strings.invalidFfName
                            !cleanUid.matches(Regex("^[0-9]{5,20}$")) -> validationError = strings.invalidFfUid
                            !cleanBkash.matches(Regex("^[0-9+]{11,15}$")) -> validationError = strings.invalidBkashNumber
                            cleanTrx.length !in 4..30 -> validationError = strings.invalidTrxId
                            else -> {
                                validationError = null
                                onSubmitBkash(cleanName, cleanUid, teamName.trim(), cleanBkash, cleanTrx)
                            }
                        }
                    }
                },
                enabled = !isBusy && (!isWalletSubmit || hasEnoughBalance),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWalletSubmit) EmeraldLive else FireOrange,
                    contentColor = if (isWalletSubmit) Color(0xFF071A10) else TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_registration_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = if (isWalletSubmit) Color(0xFF071A10) else TextPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.submitting, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (isWalletSubmit) {
                            "${strings.payWithWallet} (${strings.bdtSymbol}${tournament.entryFee})"
                        } else {
                            strings.submitRegistration
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EsportsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    singleLine: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    tag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        leadingIcon = leadingIcon,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization
        ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FireOrange,
            unfocusedBorderColor = CardBorderSubtle,
            focusedLabelColor = FireOrangeLight,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = FireOrange,
            focusedContainerColor = CharcoalSurfaceHigh,
            unfocusedContainerColor = CharcoalSurfaceHigh
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
    )
}
