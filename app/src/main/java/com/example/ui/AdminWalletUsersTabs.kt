package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.data.WalletTxStatus
import com.example.localization.AppStrings
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonError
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
fun AdminWalletTxCard(
    tx: WalletTransaction,
    strings: AppStrings,
    isBusy: Boolean,
    onCopy: (String) -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDeductClick: (() -> Unit)? = null
) {
    val isBn = strings.language == AppLanguage.BN
    val status = tx.statusEnum
    val isCredit = tx.isCredit
    val (color, bg) = when (status) {
        WalletTxStatus.APPROVED -> EmeraldLive to EmeraldDark
        WalletTxStatus.PENDING -> AmberPending to AmberDark
        WalletTxStatus.REJECTED -> CrimsonError to CrimsonDark
    }
    val typeLabel = if (isBn) tx.typeEnum.labelBn else tx.typeEnum.labelEn

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, if (status == WalletTxStatus.PENDING) AmberPending.copy(alpha = 0.55f) else CardBorderSubtle),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$typeLabel • ${tx.userName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (tx.userEmail.isNotBlank()) {
                        Text(
                            text = tx.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${if (isCredit) "+" else "-"}${strings.bdtSymbol}${tx.amount}",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = if (isCredit) EmeraldLive else FireOrangeLight
                    )
                    StatusPill(text = status.name, color = color, backgroundColor = bg)
                }
            }

            if (tx.bkashNumber.isNotBlank() || tx.trxId.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CharcoalSurfaceHigh)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (tx.bkashNumber.isNotBlank()) {
                            Text("bKash: ${tx.bkashNumber}", style = MaterialTheme.typography.bodySmall, color = BkashPink)
                        }
                        if (tx.trxId.isNotBlank()) {
                            Text("TrxID: ${tx.trxId}", style = MaterialTheme.typography.bodyMedium, color = VictoryGold)
                        }
                    }
                    IconButton(
                        onClick = { onCopy(tx.trxId.ifBlank { tx.bkashNumber }) }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = strings.copy,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (tx.note.isNotBlank()) {
                Text(tx.note, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            if (status == WalletTxStatus.REJECTED && tx.rejectionReason.isNotBlank()) {
                Text("${strings.rejectionReasonLabel}: ${tx.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            if (status == WalletTxStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF071A10)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.approve, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, CrimsonError),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.reject, color = CrimsonError, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (status == WalletTxStatus.APPROVED && isCredit && onDeductClick != null) {
                OutlinedButton(
                    onClick = onDeductClick,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_tx_reverse_${tx.id}")
                ) {
                    Icon(Icons.Filled.RemoveCircle, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.reverseWithdrawBtn, color = CrimsonError, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun AdminUserCard(
    user: UserProfile,
    strings: AppStrings,
    isBusy: Boolean,
    isSelfAdmin: Boolean,
    onBanToggleClick: () -> Unit,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, if (user.banned) CrimsonError.copy(alpha = 0.7f) else CardBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_card_${user.userId}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    photoUrl = user.photoUrl,
                    displayName = user.displayName,
                    size = 44.dp,
                    borderColor = if (user.banned) CrimsonError else FireOrange
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.displayName.ifBlank { "Player" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusPill(
                            text = if (user.banned) strings.bannedBadge else strings.activeBadge,
                            color = if (user.banned) CrimsonError else EmeraldLive,
                            backgroundColor = if (user.banned) CrimsonDark else EmeraldDark
                        )
                    }
                    if (user.email.isNotBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (user.ffName.isNotBlank() || user.ffUid.isNotBlank()) {
                        Text(
                            text = "FF: ${user.ffName.ifBlank { "-" }} • UID: ${user.ffUid.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            if (user.banned && user.banReason.isNotBlank()) {
                Text(
                    text = "${strings.bannedReasonLabel}: ${user.banReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonError
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CharcoalSurfaceHigh)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = VictoryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.walletBalanceLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text(
                    text = "${strings.bdtSymbol}${user.walletBalance}",
                    fontFamily = RajdhaniFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = VictoryGold
                )
            }

            // Row 1: Direct Deposit & Withdraw wallet controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDepositClick,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color(0xFF071A10)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_deposit_btn_${user.userId}")
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.adminDepositBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = onWithdrawClick,
                    enabled = !isBusy && user.walletBalance > 0L,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonError,
                        contentColor = TextPrimary,
                        disabledContainerColor = CharcoalSurfaceHigh,
                        disabledContentColor = TextMuted
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_withdraw_btn_${user.userId}")
                ) {
                    Icon(Icons.Filled.RemoveCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (user.walletBalance > 0L) strings.adminWithdrawBtn else strings.balanceZeroHint,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Row 2: Wallet History & Ban/Unban
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onHistoryClick,
                    border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_history_btn_${user.userId}")
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = VictoryGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.walletHistoryBtn, color = VictoryGold, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                if (!isSelfAdmin) {
                    OutlinedButton(
                        onClick = onBanToggleClick,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, if (user.banned) EmeraldLive else CrimsonError),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_ban_btn_${user.userId}")
                    ) {
                        Icon(
                            imageVector = if (user.banned) Icons.Filled.CheckCircle else Icons.Filled.Block,
                            contentDescription = null,
                            tint = if (user.banned) EmeraldLive else CrimsonError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (user.banned) strings.unbanUser else strings.banUser,
                            color = if (user.banned) EmeraldLive else CrimsonError,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUserSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String
) {
    EsportsTextField(
        value = query,
        onValueChange = onQueryChange,
        label = placeholder,
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = FireOrangeLight)
        },
        tag = "admin_user_search_input"
    )
}
