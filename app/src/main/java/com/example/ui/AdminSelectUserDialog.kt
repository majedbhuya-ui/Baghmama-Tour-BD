package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.data.WalletTxType
import com.example.localization.AppStrings
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CharcoalSurfaceHigh
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeLight
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun SelectUserWalletDialog(
    users: List<UserProfile>,
    mode: WalletTxType,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onUserSelected: (UserProfile) -> Unit
) {
    val isWithdraw = mode == WalletTxType.ADMIN_DEBIT
    var query by remember { mutableStateOf("") }

    val filtered = remember(users, query, isWithdraw) {
        val clean = query.trim().lowercase()
        users
            .filter { !isWithdraw || it.walletBalance > 0L }
            .filter {
                clean.isEmpty() ||
                    it.displayName.lowercase().contains(clean) ||
                    it.email.lowercase().contains(clean) ||
                    it.ffName.lowercase().contains(clean) ||
                    it.ffUid.contains(clean)
            }
            .sortedByDescending { it.walletBalance }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Column {
                Text(
                    text = if (isWithdraw) strings.withdrawFromUserTitle else strings.pickUserForDepositBtn,
                    color = if (isWithdraw) CrimsonError else EmeraldLive,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.selectUserTitle,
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
                EsportsTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = strings.searchUsersHint,
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = FireOrangeLight)
                    },
                    tag = "admin_pick_user_search"
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = if (isWithdraw) strings.noUsersWithBalance else strings.noUsersFound,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.userId.ifBlank { it.id } }) { u ->
                            Surface(
                                color = CharcoalSurfaceHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUserSelected(u) }
                                    .testTag("pick_user_row_${u.userId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(
                                        photoUrl = u.photoUrl,
                                        displayName = u.displayName,
                                        size = 38.dp,
                                        borderColor = if (isWithdraw) CrimsonError else EmeraldLive
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = u.displayName.ifBlank { "Player" },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (u.email.isNotBlank()) {
                                            Text(
                                                text = u.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (u.ffUid.isNotBlank()) {
                                            Text(
                                                text = "UID: ${u.ffUid}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${strings.bdtSymbol}${u.walletBalance}",
                                        fontFamily = RajdhaniFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = if (isWithdraw) CrimsonError else VictoryGold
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
