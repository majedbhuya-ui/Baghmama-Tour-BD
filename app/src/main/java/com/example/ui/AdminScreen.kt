package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ADMIN_EMAIL
import com.example.data.AppBranding
import com.example.data.ImageUtils
import com.example.data.MatchResult
import com.example.data.MatchRoom
import com.example.data.PaymentMethod
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.SponsorBanner
import com.example.data.Tournament
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.data.WalletTxStatus
import com.example.data.WalletTxType
import com.example.localization.AppStrings
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BkashPink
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
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    branding: AppBranding,
    sponsor: SponsorBanner,
    tournaments: List<Tournament>,
    allRegistrations: List<Registration>,
    allUsers: List<UserProfile>,
    totalUsersCount: Int,
    allWalletTransactions: List<WalletTransaction>,
    allRooms: Map<String, MatchRoom>,
    results: List<MatchResult>,
    isBusy: Boolean,
    strings: AppStrings,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var subTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf(
        strings.adminTabOverview,
        strings.adminTabMatches,
        strings.adminTabPayments,
        strings.adminTabWallet,
        strings.adminTabUsers,
        strings.adminTabResults
    )

    var showMatchDialog by remember { mutableStateOf(false) }
    var editingTournament by remember { mutableStateOf<Tournament?>(null) }
    var roomEditingTournament by remember { mutableStateOf<Tournament?>(null) }
    var rejectingReg by remember { mutableStateOf<Registration?>(null) }
    var refundingReg by remember { mutableStateOf<Registration?>(null) }
    var rejectingWalletTx by remember { mutableStateOf<WalletTransaction?>(null) }
    var banTargetUser by remember { mutableStateOf<UserProfile?>(null) }
    var walletTargetAction by remember { mutableStateOf<AdminWalletAction?>(null) }
    var selectUserDialogMode by remember { mutableStateOf<WalletTxType?>(null) }
    var historyTargetUser by remember { mutableStateOf<UserProfile?>(null) }
    var showPublishResultDialog by remember { mutableStateOf(false) }

    var paymentFilter by remember { mutableStateOf<RegistrationStatus?>(RegistrationStatus.PENDING) }
    var walletStatusFilter by remember { mutableStateOf<WalletTxStatus?>(WalletTxStatus.PENDING) }
    var walletTypeFilter by remember { mutableStateOf<String>("ALL") }
    var userSearchQuery by remember { mutableStateOf("") }

    // Overview form state synced from Firestore
    var appName by remember { mutableStateOf(branding.appName) }
    var logoUrl by remember { mutableStateOf(branding.logoUrl) }
    var bkashNumber by remember { mutableStateOf(branding.bkashNumber) }
    var bkashInstrBn by remember { mutableStateOf(branding.bkashInstructionBn) }
    var bkashInstrEn by remember { mutableStateOf(branding.bkashInstructionEn) }

    var bannerEnabled by remember { mutableStateOf(sponsor.enabled) }
    var bannerTitle by remember { mutableStateOf(sponsor.title) }
    var bannerSubtitle by remember { mutableStateOf(sponsor.subtitle) }
    var bannerImageUrl by remember { mutableStateOf(sponsor.imageUrl) }
    var bannerLinkUrl by remember { mutableStateOf(sponsor.linkUrl) }

    LaunchedEffect(branding.appName, branding.bkashNumber, branding.logoUrl) {
        appName = branding.appName
        logoUrl = branding.logoUrl
        bkashNumber = branding.bkashNumber
        bkashInstrBn = branding.bkashInstructionBn
        bkashInstrEn = branding.bkashInstructionEn
    }
    LaunchedEffect(sponsor.enabled, sponsor.title, sponsor.subtitle, sponsor.imageUrl, sponsor.linkUrl) {
        bannerEnabled = sponsor.enabled
        bannerTitle = sponsor.title
        bannerSubtitle = sponsor.subtitle
        bannerImageUrl = sponsor.imageUrl
        bannerLinkUrl = sponsor.linkUrl
    }

    // Zero-permission Android Photo Picker for Logo & Sponsor Banner
    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = ImageUtils.encodeUriToDataImage(context, uri, maxDimensionPx = 280, maxChars = 220_000)
                res.onSuccess {
                    logoUrl = it
                    viewModel.showToast(strings.imageLoaded)
                }.onFailure {
                    viewModel.showToast(strings.imageTooLarge)
                }
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = ImageUtils.encodeUriToDataImage(context, uri, maxDimensionPx = 900, maxChars = 540_000)
                res.onSuccess {
                    bannerImageUrl = it
                    viewModel.showToast(strings.imageLoaded)
                }.onFailure {
                    viewModel.showToast(strings.imageTooLarge)
                }
            }
        }
    }

    val approvedRevenue = remember(allRegistrations) {
        allRegistrations.filter { it.statusEnum == RegistrationStatus.APPROVED }.sumOf { it.entryFee }
    }
    val pendingCount = remember(allRegistrations) {
        allRegistrations.count { it.statusEnum == RegistrationStatus.PENDING }
    }
    val pendingWalletCount = remember(allWalletTransactions) {
        allWalletTransactions.count { it.statusEnum == WalletTxStatus.PENDING }
    }
    val totalUsersBalance = remember(allUsers) {
        allUsers.sumOf { it.walletBalance }
    }
    val fundedUsersCount = remember(allUsers) {
        allUsers.count { it.walletBalance > 0L }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = strings.adminPanelTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = VictoryGold,
                fontWeight = FontWeight.Bold
            )
        }

        ScrollableTabRow(
            selectedTabIndex = subTab,
            containerColor = CharcoalSurface,
            contentColor = TextPrimary,
            edgePadding = 12.dp,
            indicator = { positions ->
                if (subTab < positions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[subTab]),
                        color = FireOrange,
                        height = 3.dp
                    )
                }
            }
        ) {
            subTabs.forEachIndexed { index, title ->
                val badge = when {
                    index == 2 && pendingCount > 0 -> " ($pendingCount)"
                    index == 3 && pendingWalletCount > 0 -> " ($pendingWalletCount)"
                    else -> ""
                }
                Tab(
                    selected = subTab == index,
                    onClick = { subTab = index },
                    text = {
                        Text(
                            text = "$title$badge",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (subTab == index) FireOrangeLight else TextSecondary
                        )
                    },
                    modifier = Modifier.testTag("admin_subtab_$index")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (subTab) {
                0 -> {
                    // KPI Dashboard
                    item(key = "kpis") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard(
                                    label = strings.kpiTotalPlayers,
                                    value = totalUsersCount.toString(),
                                    color = CyanInfo,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = strings.kpiTotalRevenue,
                                    value = "${strings.bdtSymbol}$approvedRevenue",
                                    color = EmeraldLive,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard(
                                    label = strings.kpiTotalMatches,
                                    value = tournaments.size.toString(),
                                    color = VictoryGold,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = strings.kpiPendingPayments,
                                    value = pendingCount.toString(),
                                    color = if (pendingCount > 0) AmberPending else TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard(
                                    label = strings.kpiPendingWallet,
                                    value = pendingWalletCount.toString(),
                                    color = if (pendingWalletCount > 0) AmberPending else TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    label = strings.bannedBadge,
                                    value = allUsers.count { it.banned }.toString(),
                                    color = CrimsonError,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Live Branding & bKash Config
                    item(key = "branding_cfg") {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.dp, CardBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LiveLogoImage(logoUrl = logoUrl, contentDescription = appName, size = 44.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.liveBrandingTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                }
                                EsportsTextField(
                                    value = appName,
                                    onValueChange = { appName = it },
                                    label = strings.appNameField,
                                    tag = "admin_app_name_input"
                                )
                                EsportsTextField(
                                    value = if (logoUrl.startsWith("data:image/")) "[Uploaded Image]" else logoUrl,
                                    onValueChange = { logoUrl = it },
                                    label = strings.logoUrlField
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            logoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.pickImage, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { logoUrl = "" },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(strings.clearImage)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.bkashConfigTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BkashPink
                                )
                                EsportsTextField(
                                    value = bkashNumber,
                                    onValueChange = { bkashNumber = it.filter { c -> c.isDigit() || c == '+' } },
                                    label = strings.bkashNumberField,
                                    keyboardType = KeyboardType.Phone
                                )
                                EsportsTextField(
                                    value = bkashInstrBn,
                                    onValueChange = { bkashInstrBn = it },
                                    label = strings.bkashInstrBnField,
                                    singleLine = false
                                )
                                EsportsTextField(
                                    value = bkashInstrEn,
                                    onValueChange = { bkashInstrEn = it },
                                    label = strings.bkashInstrEnField,
                                    singleLine = false
                                )
                                Button(
                                    onClick = {
                                        viewModel.saveBranding(
                                            appName, logoUrl, bkashNumber, bkashInstrBn, bkashInstrEn,
                                            strings.savedSuccessfully
                                        )
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_branding_button")
                                ) {
                                    Text(strings.saveBranding, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Live Sponsor Banner Config
                    item(key = "sponsor_cfg") {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.sponsorConfigTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FireOrangeLight
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.sponsorEnableLabel, color = TextPrimary)
                                    Switch(
                                        checked = bannerEnabled,
                                        onCheckedChange = { bannerEnabled = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = FireOrange)
                                    )
                                }
                                EsportsTextField(
                                    value = bannerTitle,
                                    onValueChange = { bannerTitle = it },
                                    label = strings.sponsorTitleField
                                )
                                EsportsTextField(
                                    value = bannerSubtitle,
                                    onValueChange = { bannerSubtitle = it },
                                    label = strings.sponsorSubtitleField
                                )
                                EsportsTextField(
                                    value = if (bannerImageUrl.startsWith("data:image/")) "[Uploaded Image]" else bannerImageUrl,
                                    onValueChange = { bannerImageUrl = it },
                                    label = strings.sponsorImageUrlField
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            bannerPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.pickImage, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { bannerImageUrl = "" },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(strings.clearImage)
                                    }
                                }
                                EsportsTextField(
                                    value = bannerLinkUrl,
                                    onValueChange = { bannerLinkUrl = it },
                                    label = strings.sponsorLinkUrlField,
                                    placeholder = "https://youtube.com/..."
                                )
                                Button(
                                    onClick = {
                                        viewModel.saveSponsor(
                                            bannerEnabled, bannerTitle, bannerSubtitle, bannerImageUrl, bannerLinkUrl,
                                            strings.savedSuccessfully
                                        )
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_sponsor_button")
                                ) {
                                    Text(strings.saveSponsor, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (tournaments.isEmpty()) {
                        item(key = "seed_card") {
                            EmptyStateCard(
                                icon = Icons.Filled.SportsEsports,
                                title = strings.noTournamentsTitle,
                                body = strings.adminSeedNote,
                                actionLabel = strings.createSampleMatches,
                                onAction = { viewModel.seedSampleTournaments(strings.savedSuccessfully) }
                            )
                        }
                    }
                }

                1 -> {
                    // Matches Tab
                    item(key = "add_match_btn") {
                        Button(
                            onClick = {
                                editingTournament = null
                                showMatchDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("admin_create_match_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.createMatch, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(tournaments, key = { it.id }) { t ->
                        val room = allRooms[t.id]
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.dp, CardBorderSubtle)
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
                                        Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            "${t.category} • ${t.mapName} • ${t.filledSlots}/${t.totalSlots} • ${strings.bdtSymbol}${t.entryFee}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        if (room != null && room.roomId.isNotBlank()) {
                                            Text(
                                                "Room: ${room.roomId} | Pass: ${room.roomPassword}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EmeraldLive
                                            )
                                        }
                                    }
                                    StatusPill(
                                        text = t.status,
                                        color = VictoryGold,
                                        backgroundColor = CharcoalSurfaceHigh
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { roomEditingTournament = t },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldLive)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.updateRoom, maxLines = 1, fontSize = 12.sp)
                                    }
                                    IconButton(
                                        onClick = {
                                            editingTournament = t
                                            showMatchDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = strings.edit, tint = CyanInfo)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteTournament(t.id, strings.deletedSuccessfully) }
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Payments Verification Tab
                    item(key = "pay_filters") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                RegistrationStatus.PENDING to strings.pending,
                                RegistrationStatus.APPROVED to strings.approved,
                                RegistrationStatus.REJECTED to strings.rejected
                            ).forEach { (st, label) ->
                                FilterChip(
                                    selected = paymentFilter == st,
                                    onClick = { paymentFilter = st },
                                    label = { Text(label, maxLines = 1) },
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
                    }

                    val filteredRegs = allRegistrations.filter { paymentFilter == null || it.statusEnum == paymentFilter }
                    if (filteredRegs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.People,
                                title = strings.noPaymentsFound,
                                body = ""
                            )
                        }
                    } else {
                        items(filteredRegs, key = { it.id }) { reg ->
                            AdminPaymentCard(
                                registration = reg,
                                strings = strings,
                                isBusy = isBusy,
                                onCopy = {
                                    copyTextToClipboard(context, "TrxID", reg.trxId)
                                    viewModel.showToast(strings.copied)
                                },
                                onApprove = {
                                    viewModel.approveRegistration(reg, strings.approvedSuccessfully)
                                },
                                onReject = { rejectingReg = reg },
                                onRefund = { refundingReg = reg }
                            )
                        }
                    }
                }

                3 -> {
                    // Wallet Health Summary + Direct Admin Deposit/Withdraw User Pickers
                    item(key = "wallet_summary_controls") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = VictoryGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = strings.totalUsersBalanceLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "$fundedUsersCount ${strings.fundedUsersCountLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${strings.bdtSymbol}$totalUsersBalance",
                                        fontFamily = RajdhaniFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        color = VictoryGold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { selectUserDialogMode = WalletTxType.ADMIN_CREDIT },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldLive,
                                            contentColor = Color(0xFF071A10)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_wallet_pick_deposit_btn")
                                    ) {
                                        Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.pickUserForDepositBtn, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { selectUserDialogMode = WalletTxType.ADMIN_DEBIT },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonError,
                                            contentColor = TextPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_wallet_pick_withdraw_btn")
                                    ) {
                                        Icon(Icons.Filled.RemoveCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.pickUserForWithdrawBtn, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Wallet Deposit/Withdraw Status & Type Filters
                    item(key = "wallet_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    WalletTxStatus.PENDING to strings.pending,
                                    WalletTxStatus.APPROVED to strings.approved,
                                    WalletTxStatus.REJECTED to strings.rejected
                                ).forEach { (st, label) ->
                                    FilterChip(
                                        selected = walletStatusFilter == st,
                                        onClick = { walletStatusFilter = st },
                                        label = { Text(label, maxLines = 1) },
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "ALL" to strings.filterAll,
                                    "DEPOSIT" to strings.filterDeposit,
                                    "WITHDRAW" to strings.filterWithdraw,
                                    "ADMIN" to strings.filterAdminAdjust
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = walletTypeFilter == key,
                                        onClick = { walletTypeFilter = key },
                                        label = { Text(label, maxLines = 1, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = CharcoalSurfaceHigh,
                                            labelColor = TextSecondary,
                                            selectedContainerColor = VictoryGold.copy(alpha = 0.25f),
                                            selectedLabelColor = VictoryGold
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }
                        }
                    }

                    val filteredTx = allWalletTransactions.filter { tx ->
                        val statusOk = walletStatusFilter == null || tx.statusEnum == walletStatusFilter
                        val typeOk = when (walletTypeFilter) {
                            "DEPOSIT" -> tx.typeEnum == WalletTxType.DEPOSIT
                            "WITHDRAW" -> tx.typeEnum == WalletTxType.WITHDRAW
                            "ADMIN" -> tx.typeEnum == WalletTxType.ADMIN_CREDIT ||
                                tx.typeEnum == WalletTxType.ADMIN_DEBIT ||
                                tx.typeEnum == WalletTxType.REFUND
                            else -> true
                        }
                        statusOk && typeOk
                    }
                    if (filteredTx.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.People,
                                title = strings.noWalletRequests,
                                body = ""
                            )
                        }
                    } else {
                        items(filteredTx, key = { it.id }) { tx ->
                            val matchingUser = allUsers.firstOrNull { it.userId == tx.userId }
                            AdminWalletTxCard(
                                tx = tx,
                                strings = strings,
                                isBusy = isBusy,
                                onCopy = { text ->
                                    copyTextToClipboard(context, "Wallet", text)
                                    viewModel.showToast(strings.copied)
                                },
                                onApprove = {
                                    viewModel.approveWalletTx(tx, strings.walletTxApprovedMsg)
                                },
                                onReject = { rejectingWalletTx = tx },
                                onDeductClick = if (matchingUser != null && matchingUser.walletBalance > 0L) {
                                    {
                                        val suggested = minOf(tx.amount, matchingUser.walletBalance)
                                        walletTargetAction = AdminWalletAction(
                                            user = matchingUser,
                                            defaultType = WalletTxType.ADMIN_DEBIT,
                                            defaultAmount = suggested.toString(),
                                            defaultNote = strings.reasonWrongDeposit
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }

                4 -> {
                    // All Users Management Tab (Ban/Unban + Wallet Control/Refund)
                    item(key = "user_search") {
                        AdminUserSearchField(
                            query = userSearchQuery,
                            onQueryChange = { userSearchQuery = it },
                            placeholder = strings.searchUsersHint
                        )
                    }

                    val cleanQuery = userSearchQuery.trim().lowercase()
                    val filteredUsers = if (cleanQuery.isEmpty()) {
                        allUsers
                    } else {
                        allUsers.filter {
                            it.displayName.lowercase().contains(cleanQuery) ||
                                it.email.lowercase().contains(cleanQuery) ||
                                it.ffName.lowercase().contains(cleanQuery) ||
                                it.ffUid.contains(cleanQuery)
                        }
                    }

                    if (filteredUsers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.People,
                                title = strings.noUsersFound,
                                body = ""
                            )
                        }
                    } else {
                        items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { u ->
                            AdminUserCard(
                                user = u,
                                strings = strings,
                                isBusy = isBusy,
                                isSelfAdmin = u.email.equals(ADMIN_EMAIL, ignoreCase = true),
                                onBanToggleClick = { banTargetUser = u },
                                onDepositClick = { walletTargetAction = AdminWalletAction(u, WalletTxType.ADMIN_CREDIT) },
                                onWithdrawClick = { walletTargetAction = AdminWalletAction(u, WalletTxType.ADMIN_DEBIT) },
                                onHistoryClick = { historyTargetUser = u }
                            )
                        }
                    }
                }

                5 -> {
                    // Results Tab
                    item(key = "publish_btn") {
                        Button(
                            onClick = { showPublishResultDialog = true },
                            enabled = tournaments.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.publishResult, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(results, key = { it.id }) { res ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.dp, CardBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "#${res.rank} ${res.playerName} • ${res.kills} ${strings.killsLabel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        "${res.tournamentTitle} • ${strings.bdtSymbol}${res.prizeWon}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VictoryGold
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteResult(res.id, strings.deletedSuccessfully) }
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    // Admin Dialogs
    if (showMatchDialog) {
        MatchEditorDialog(
            initial = editingTournament,
            strings = strings,
            onDismiss = { showMatchDialog = false },
            onSave = { t ->
                viewModel.saveTournament(t, strings.savedSuccessfully) {
                    showMatchDialog = false
                }
            }
        )
    }

    roomEditingTournament?.let { t ->
        RoomEditorDialog(
            tournament = t,
            initialRoom = allRooms[t.id],
            strings = strings,
            onDismiss = { roomEditingTournament = null },
            onSave = { roomId, pass, notice ->
                viewModel.saveMatchRoom(t.id, roomId, pass, notice, strings.savedSuccessfully) {
                    roomEditingTournament = null
                }
            }
        )
    }

    rejectingReg?.let { reg ->
        RejectPaymentDialog(
            registration = reg,
            strings = strings,
            onDismiss = { rejectingReg = null },
            onConfirm = { reason ->
                viewModel.rejectRegistration(reg, reason, strings.rejectedSuccessfully) {
                    rejectingReg = null
                }
            }
        )
    }

    refundingReg?.let { reg ->
        val matchingUser = allUsers.firstOrNull { it.userId == reg.userId }
        AdjustWalletDialog(
            userName = reg.userName.ifBlank { reg.ffName },
            currentBalance = matchingUser?.walletBalance,
            defaultType = WalletTxType.REFUND,
            defaultAmount = reg.entryFee.takeIf { it > 0L }?.toString() ?: "",
            defaultNote = "Refund: ${reg.tournamentTitle}",
            strings = strings,
            onDismiss = { refundingReg = null },
            onConfirm = { type, amount, note ->
                val msg = when (type) {
                    WalletTxType.ADMIN_CREDIT -> strings.adminCreditSuccessMsg
                    WalletTxType.ADMIN_DEBIT -> strings.adminDebitSuccessMsg
                    else -> strings.adminRefundSuccessMsg
                }
                viewModel.adjustUserWallet(
                    targetUserId = reg.userId,
                    targetUserName = reg.userName.ifBlank { reg.ffName },
                    targetUserEmail = reg.userEmail,
                    type = type,
                    amount = amount,
                    note = note,
                    tournamentId = reg.tournamentId,
                    successMsg = msg,
                    onDone = { refundingReg = null }
                )
            }
        )
    }

    rejectingWalletTx?.let { tx ->
        RejectWalletTxDialog(
            txItem = tx,
            strings = strings,
            onDismiss = { rejectingWalletTx = null },
            onConfirm = { reason ->
                viewModel.rejectWalletTx(tx, reason, strings.walletTxRejectedMsg) {
                    rejectingWalletTx = null
                }
            }
        )
    }

    banTargetUser?.let { target ->
        BanUserDialog(
            user = target,
            strings = strings,
            onDismiss = { banTargetUser = null },
            onConfirm = { ban, reason ->
                viewModel.setUserBan(
                    targetUser = target,
                    banned = ban,
                    reason = reason,
                    successMsg = if (ban) strings.userBannedMsg else strings.userUnbannedMsg,
                    onDone = { banTargetUser = null }
                )
            }
        )
    }

    selectUserDialogMode?.let { mode ->
        SelectUserWalletDialog(
            users = allUsers,
            mode = mode,
            strings = strings,
            onDismiss = { selectUserDialogMode = null },
            onUserSelected = { chosen ->
                selectUserDialogMode = null
                walletTargetAction = AdminWalletAction(user = chosen, defaultType = mode)
            }
        )
    }

    walletTargetAction?.let { action ->
        val latestUser = allUsers.firstOrNull { it.userId == action.user.userId } ?: action.user
        AdjustWalletDialog(
            userName = latestUser.displayName.ifBlank { latestUser.email },
            currentBalance = latestUser.walletBalance,
            defaultType = action.defaultType,
            defaultAmount = action.defaultAmount,
            defaultNote = action.defaultNote,
            strings = strings,
            onDismiss = { walletTargetAction = null },
            onConfirm = { type, amount, note ->
                val msg = when (type) {
                    WalletTxType.ADMIN_CREDIT -> strings.adminCreditSuccessMsg
                    WalletTxType.ADMIN_DEBIT -> strings.adminDebitSuccessMsg
                    else -> strings.adminRefundSuccessMsg
                }
                viewModel.adjustUserWallet(
                    targetUserId = latestUser.userId,
                    targetUserName = latestUser.displayName,
                    targetUserEmail = latestUser.email,
                    type = type,
                    amount = amount,
                    note = note,
                    successMsg = msg,
                    onDone = { walletTargetAction = null }
                )
            }
        )
    }

    historyTargetUser?.let { target ->
        val latestUser = allUsers.firstOrNull { it.userId == target.userId } ?: target
        val userTxs = remember(allWalletTransactions, latestUser.userId) {
            allWalletTransactions.filter { it.userId == latestUser.userId }
        }
        UserWalletHistoryDialog(
            user = latestUser,
            transactions = userTxs,
            strings = strings,
            onDepositClick = {
                historyTargetUser = null
                walletTargetAction = AdminWalletAction(latestUser, WalletTxType.ADMIN_CREDIT)
            },
            onWithdrawClick = {
                historyTargetUser = null
                walletTargetAction = AdminWalletAction(latestUser, WalletTxType.ADMIN_DEBIT)
            },
            onDismiss = { historyTargetUser = null }
        )
    }

    if (showPublishResultDialog) {
        PublishResultDialog(
            tournaments = tournaments,
            strings = strings,
            onDismiss = { showPublishResultDialog = false },
            onPublish = { t, name, uid, rank, kills, prize ->
                viewModel.publishResult(t, name, uid, rank, kills, prize, strings.publishedSuccessfully) {
                    showPublishResultDialog = false
                }
            }
        )
    }
}

private data class AdminWalletAction(
    val user: UserProfile,
    val defaultType: WalletTxType,
    val defaultAmount: String = "",
    val defaultNote: String = ""
)

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AdminPaymentCard(
    registration: Registration,
    strings: AppStrings,
    isBusy: Boolean,
    onCopy: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onRefund: () -> Unit
) {
    val status = registration.statusEnum
    val isWallet = registration.paymentMethodEnum == PaymentMethod.WALLET
    val (color, bg) = when (status) {
        RegistrationStatus.APPROVED -> EmeraldLive to EmeraldDark
        RegistrationStatus.PENDING -> AmberPending to AmberDark
        RegistrationStatus.REJECTED -> CrimsonError to CrimsonDark
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, CardBorderSubtle)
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
                    Text(registration.ffName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "${registration.tournamentTitle} • UID: ${registration.ffUid}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                StatusPill(text = status.name, color = color, backgroundColor = bg)
            }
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
                    Text(
                        text = if (isWallet) "Payment: ${strings.paidViaWalletBadge}" else "bKash: ${registration.bkashNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isWallet) EmeraldLive else BkashPink
                    )
                    Text("TrxID: ${registration.trxId} • ${strings.bdtSymbol}${registration.entryFee}", style = MaterialTheme.typography.bodyMedium, color = VictoryGold)
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = strings.copy, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
            if (status == RegistrationStatus.PENDING) {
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
            } else if (registration.entryFee > 0L) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRefund,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, VictoryGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(strings.refundToWallet, color = VictoryGold, fontWeight = FontWeight.Bold)
                    }
                    if (status == RegistrationStatus.APPROVED) {
                        OutlinedButton(
                            onClick = onReject,
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, CrimsonError),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(strings.reject, color = CrimsonError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
