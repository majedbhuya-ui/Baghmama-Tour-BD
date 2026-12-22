package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.isVerifiedAdmin
import com.example.data.AppLanguage
import com.example.data.LanguagePreferences
import com.example.data.RegistrationStatus
import com.example.data.Tournament
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.localization.stringsFor
import com.example.ui.AdminScreen
import com.example.ui.AuthScreen
import com.example.ui.BannedScreen
import com.example.ui.HomeScreen
import com.example.ui.LeaderboardScreen
import com.example.ui.MainViewModel
import com.example.ui.MyMatchesScreen
import com.example.ui.ProfileBottomSheet
import com.example.ui.RegistrationBottomSheet
import com.example.ui.TopBrandBar
import com.example.ui.WalletScreen
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeDark
import com.example.ui.theme.GopalbharTourTheme
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class AppTab(
    val routeId: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Filled.Home, Icons.Outlined.Home),
    MY_MATCHES("my_matches", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    WALLET("wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    LEADERBOARD("leaderboard", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    ADMIN("admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GopalbharTourTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePrefs = remember(context) { LanguagePreferences(context) }
    val language by languagePrefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.BN)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = language,
            onLanguageChange = { lang -> scope.launch { languagePrefs.setLanguage(lang) } },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedAppShell(
                user = user,
                languagePrefs = languagePrefs
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    user: FirebaseUser,
    languagePrefs: LanguagePreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isAdmin = remember(user.uid, user.email, user.isEmailVerified) { isVerifiedAdmin(user) }

    val vm: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = TournamentRepository(db),
                    languagePrefs = languagePrefs,
                    currentUser = user,
                    isAdmin = isAdmin
                )
            }
        }
    )

    val language by vm.language.collectAsStateWithLifecycle()
    val branding by vm.branding.collectAsStateWithLifecycle()
    val sponsor by vm.sponsor.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val tournamentsState by vm.tournamentsState.collectAsStateWithLifecycle()
    val myRegistrationsState by vm.myRegistrationsState.collectAsStateWithLifecycle()
    val approvedRooms by vm.approvedRooms.collectAsStateWithLifecycle()
    val resultsState by vm.resultsState.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val myWalletTransactionsState by vm.myWalletTransactionsState.collectAsStateWithLifecycle()
    val adminRegistrations by vm.adminRegistrations.collectAsStateWithLifecycle()
    val adminAllUsers by vm.adminAllUsers.collectAsStateWithLifecycle()
    val adminUsersCount by vm.adminUsersCount.collectAsStateWithLifecycle()
    val adminWalletTransactions by vm.adminWalletTransactions.collectAsStateWithLifecycle()
    val adminRooms by vm.adminRooms.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.toastEvent.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Hard ban gate: banned non-admin players cannot access matches, rooms, or wallet actions
    val currentProfile = userProfile
    if (currentProfile != null && currentProfile.banned && !isAdmin) {
        BannedScreen(
            userProfile = currentProfile,
            strings = strings,
            onSignOutClick = { com.example.auth.signOutUser(credentialManager, scope) }
        )
        return
    }

    val tabs = remember(isAdmin) {
        if (isAdmin) listOf(AppTab.HOME, AppTab.MY_MATCHES, AppTab.WALLET, AppTab.LEADERBOARD, AppTab.ADMIN)
        else listOf(AppTab.HOME, AppTab.MY_MATCHES, AppTab.WALLET, AppTab.LEADERBOARD)
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedTournamentToJoin by remember { mutableStateOf<Tournament?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }

    // Return to Home on back press when on secondary tabs
    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    val myRegistrations = (myRegistrationsState as? UiState.Success)?.data ?: emptyList()
    val allTournaments = (tournamentsState as? UiState.Success)?.data ?: emptyList()
    val allResults = (resultsState as? UiState.Success)?.data ?: emptyList()
    val effectiveDisplayName = userProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: user.displayName?.takeIf { it.isNotBlank() }
        ?: "Player"
    val effectivePhotoUrl = userProfile?.photoUrl?.takeIf { it.isNotBlank() }
        ?: user.photoUrl?.toString().orEmpty()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = NavyBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopBrandBar(
                    branding = branding,
                    language = language,
                    isAdmin = isAdmin,
                    walletBalance = userProfile?.walletBalance ?: 0L,
                    userPhotoUrl = effectivePhotoUrl,
                    userDisplayName = effectiveDisplayName,
                    strings = strings,
                    onWalletClick = { currentTab = AppTab.WALLET },
                    onProfileClick = { showProfileSheet = true },
                    onLanguageChange = { vm.setLanguage(it) }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CharcoalSurface,
                        tonalElevation = 4.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tabLabelFor(tab, strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = FireOrange,
                                    indicatorColor = FireOrangeDark,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CharcoalSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tabLabelFor(tab, strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = FireOrange,
                                    indicatorColor = FireOrangeDark,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                    ) {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                sponsor = sponsor,
                                tournamentsState = tournamentsState,
                                myRegistrations = myRegistrations,
                                strings = strings,
                                onSelectTournamentToJoin = { selectedTournamentToJoin = it },
                                onInvalidLinkToast = { vm.showToast("No valid sponsor link set.") }
                            )
                            AppTab.MY_MATCHES -> MyMatchesScreen(
                                registrationsState = myRegistrationsState,
                                approvedRooms = approvedRooms,
                                strings = strings,
                                onCopyToast = { vm.showToast(strings.copied) }
                            )
                            AppTab.WALLET -> WalletScreen(
                                branding = branding,
                                userProfile = userProfile,
                                transactionsState = myWalletTransactionsState,
                                isBusy = isBusy,
                                strings = strings,
                                onCopyToast = { vm.showToast(strings.copied) },
                                onDepositSubmit = { amount, bkashNumber, trxId, onDone ->
                                    vm.requestDeposit(amount, bkashNumber, trxId, strings.depositSuccessMsg, onDone)
                                },
                                onWithdrawSubmit = { amount, bkashNumber, onDone ->
                                    vm.requestWithdraw(amount, bkashNumber, strings.withdrawSuccessMsg, onDone)
                                }
                            )
                            AppTab.LEADERBOARD -> LeaderboardScreen(
                                leaderboard = leaderboard,
                                resultsState = resultsState,
                                strings = strings
                            )
                            AppTab.ADMIN -> if (isAdmin) {
                                AdminScreen(
                                    branding = branding,
                                    sponsor = sponsor,
                                    tournaments = allTournaments,
                                    allRegistrations = adminRegistrations,
                                    allUsers = adminAllUsers,
                                    totalUsersCount = adminUsersCount,
                                    allWalletTransactions = adminWalletTransactions,
                                    allRooms = adminRooms,
                                    results = allResults,
                                    isBusy = isBusy,
                                    strings = strings,
                                    viewModel = vm
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTournamentToJoin?.let { tournament ->
        RegistrationBottomSheet(
            tournament = tournament,
            branding = branding,
            userProfile = userProfile,
            strings = strings,
            isBusy = isBusy,
            onCopyToast = { vm.showToast(strings.copied) },
            onGoToDeposit = {
                selectedTournamentToJoin = null
                currentTab = AppTab.WALLET
            },
            onDismiss = { selectedTournamentToJoin = null },
            onSubmitBkash = { ffName, ffUid, teamName, bkashNumber, trxId ->
                vm.submitRegistration(
                    tournament = tournament,
                    ffName = ffName,
                    ffUid = ffUid,
                    teamName = teamName,
                    bkashNumber = bkashNumber,
                    trxId = trxId,
                    successMsg = strings.regSuccessMsg,
                    onSuccess = {
                        selectedTournamentToJoin = null
                        currentTab = AppTab.MY_MATCHES
                    }
                )
            },
            onSubmitWallet = { ffName, ffUid, teamName ->
                vm.registerWithWallet(
                    tournament = tournament,
                    ffName = ffName,
                    ffUid = ffUid,
                    teamName = teamName,
                    successMsg = strings.walletJoinSuccessMsg,
                    onSuccess = {
                        selectedTournamentToJoin = null
                        currentTab = AppTab.MY_MATCHES
                    }
                )
            }
        )
    }

    if (showProfileSheet) {
        ProfileBottomSheet(
            userProfile = userProfile,
            googleEmail = user.email.orEmpty(),
            googlePhotoUrl = user.photoUrl?.toString().orEmpty(),
            googleDisplayName = user.displayName.orEmpty(),
            totalMatchesJoined = myRegistrations.size,
            approvedMatchesCount = myRegistrations.count { it.statusEnum == RegistrationStatus.APPROVED },
            isBusy = isBusy,
            strings = strings,
            onToast = { vm.showToast(it) },
            onSaveProfile = { newName, newPhoto, newFfName, newFfUid ->
                vm.updateProfile(
                    displayName = newName,
                    photoUrl = newPhoto,
                    ffName = newFfName,
                    ffUid = newFfUid,
                    successMsg = strings.profileSavedMsg,
                    onSuccess = { showProfileSheet = false }
                )
            },
            onSignOut = {
                com.example.auth.signOutUser(credentialManager, scope)
            },
            onDismiss = { showProfileSheet = false }
        )
    }
}

private fun tabLabelFor(tab: AppTab, strings: com.example.localization.AppStrings): String = when (tab) {
    AppTab.HOME -> strings.navHome
    AppTab.MY_MATCHES -> strings.navMyMatches
    AppTab.WALLET -> strings.navWallet
    AppTab.LEADERBOARD -> strings.navLeaderboard
    AppTab.ADMIN -> strings.navAdmin
}
