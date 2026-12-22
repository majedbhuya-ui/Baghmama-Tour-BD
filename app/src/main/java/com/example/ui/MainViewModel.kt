package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppBranding
import com.example.data.AppLanguage
import com.example.data.LanguagePreferences
import com.example.data.LeaderboardPlayer
import com.example.data.MatchResult
import com.example.data.MatchRoom
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.SponsorBanner
import com.example.data.Tournament
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.data.WalletTxType
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: TournamentRepository,
    private val languagePrefs: LanguagePreferences,
    private val currentUser: FirebaseUser,
    val isAdmin: Boolean
) : ViewModel() {

    private val uid = currentUser.uid

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val language: StateFlow<AppLanguage> = languagePrefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.BN)

    val branding: StateFlow<AppBranding> = repository.observeBranding(uid)
        .unwrapFirestoreErrors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppBranding())

    val sponsor: StateFlow<SponsorBanner> = repository.observeSponsor(uid)
        .unwrapFirestoreErrors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SponsorBanner())

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(uid)
        .unwrapFirestoreErrors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val tournamentsState: StateFlow<UiState<List<Tournament>>> = repository.observeTournaments(uid)
        .toUiState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myRegistrationsState: StateFlow<UiState<List<Registration>>> = repository.observeMyRegistrations(uid)
        .toUiState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // Strictly listens to match_rooms ONLY for tournaments where THIS user has APPROVED status
    val approvedRooms: StateFlow<Map<String, MatchRoom>> = myRegistrationsState
        .flatMapLatest { state ->
            val approvedIds = if (state is UiState.Success) {
                state.data
                    .filter { it.statusEnum == RegistrationStatus.APPROVED }
                    .map { it.tournamentId }
                    .distinct()
            } else emptyList()

            if (approvedIds.isEmpty()) {
                flowOf(emptyMap())
            } else {
                val roomFlows = approvedIds.map { tid ->
                    repository.observeMatchRoom(tid, uid)
                        .map { room -> tid to room }
                        .catch { error ->
                            val fe = findFirestoreException(error)
                            if (fe == null && error is CancellationException) throw error
                            emit(tid to null)
                        }
                }
                combine(roomFlows) { pairs ->
                    pairs.mapNotNull { (tid, room) ->
                        room?.let { tid to it }
                    }.toMap()
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val resultsState: StateFlow<UiState<List<MatchResult>>> = repository.observeResults(uid)
        .toUiState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboard: StateFlow<List<LeaderboardPlayer>> = resultsState
        .map { state ->
            if (state !is UiState.Success) return@map emptyList()
            state.data
                .groupBy { it.playerName.trim().lowercase() }
                .map { (_, entries) ->
                    LeaderboardPlayer(
                        playerName = entries.first().playerName,
                        ffUid = entries.firstOrNull { it.ffUid.isNotBlank() }?.ffUid ?: "",
                        totalPrize = entries.sumOf { it.prizeWon },
                        totalKills = entries.sumOf { it.kills },
                        wins = entries.count { it.rank == 1L },
                        matchesPlayed = entries.size
                    )
                }
                .sortedWith(
                    compareByDescending<LeaderboardPlayer> { it.totalPrize }
                        .thenByDescending { it.totalKills }
                        .thenByDescending { it.wins }
                )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myWalletTransactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeMyWalletTransactions(uid)
            .toUiState()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // Admin-only streams (only attached when verified admin!)
    val adminRegistrations: StateFlow<List<Registration>> = (if (isAdmin) {
        repository.observeAllRegistrations(uid).unwrapFirestoreErrors()
    } else flowOf(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAllUsers: StateFlow<List<UserProfile>> = (if (isAdmin) {
        repository.observeAllUsers(uid).unwrapFirestoreErrors()
    } else flowOf(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminUsersCount: StateFlow<Int> = adminAllUsers
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val adminWalletTransactions: StateFlow<List<WalletTransaction>> = (if (isAdmin) {
        repository.observeAllWalletTransactions(uid).unwrapFirestoreErrors()
    } else flowOf(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminRooms: StateFlow<Map<String, MatchRoom>> = (if (isAdmin) {
        repository.observeAllMatchRooms(uid)
            .map { list -> list.associateBy { it.tournamentId.ifBlank { it.id } } }
            .unwrapFirestoreErrors()
    } else flowOf(emptyMap()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    init {
        viewModelScope.launch {
            repository.upsertCurrentUserProfile(currentUser)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { languagePrefs.setLanguage(lang) }
    }

    fun showToast(msg: String) {
        _toastEvent.tryEmit(msg)
    }

    fun submitRegistration(
        tournament: Tournament,
        ffName: String,
        ffUid: String,
        teamName: String,
        bkashNumber: String,
        trxId: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitRegistration(
                tournament, ffName, ffUid, teamName, bkashNumber, trxId
            )
            _isBusy.value = false
            result.onSuccess {
                showToast(successMsg)
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Registration failed.")
            }
        }
    }

    fun registerWithWallet(
        tournament: Tournament,
        ffName: String,
        ffUid: String,
        teamName: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerWithWallet(tournament, ffName, ffUid, teamName)
            _isBusy.value = false
            result.onSuccess {
                showToast(successMsg)
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Wallet registration failed.")
            }
        }
    }

    fun requestDeposit(
        amount: Long,
        bkashNumber: String,
        trxId: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.requestDeposit(amount, bkashNumber, trxId)
            _isBusy.value = false
            result.onSuccess {
                showToast(successMsg)
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Deposit request failed.")
            }
        }
    }

    fun requestWithdraw(
        amount: Long,
        bkashNumber: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.requestWithdraw(amount, bkashNumber)
            _isBusy.value = false
            result.onSuccess {
                showToast(successMsg)
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Withdraw request failed.")
            }
        }
    }

    fun updateProfile(
        displayName: String,
        photoUrl: String,
        ffName: String,
        ffUid: String,
        successMsg: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateCurrentUserProfile(displayName, photoUrl, ffName, ffUid)
            _isBusy.value = false
            result.onSuccess {
                showToast(successMsg)
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Profile update failed.")
            }
        }
    }

    // ---- ADMIN ACTIONS ----

    fun saveBranding(
        appName: String,
        logoUrl: String,
        bkashNumber: String,
        instrBn: String,
        instrEn: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBranding(appName, logoUrl, bkashNumber, instrBn, instrEn)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save branding.") }
        }
    }

    fun saveSponsor(
        enabled: Boolean,
        title: String,
        subtitle: String,
        imageUrl: String,
        linkUrl: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveSponsorBanner(enabled, title, subtitle, imageUrl, linkUrl)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save banner.") }
        }
    }

    fun saveTournament(tournament: Tournament, successMsg: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveTournament(tournament)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Failed to save match.") }
        }
    }

    fun deleteTournament(tournamentId: String, successMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteTournament(tournamentId)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Delete failed.") }
        }
    }

    fun approveRegistration(registration: Registration, successMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.approveRegistration(registration)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Approval failed.") }
        }
    }

    fun rejectRegistration(registration: Registration, reason: String, successMsg: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.rejectRegistration(registration, reason)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Rejection failed.") }
        }
    }

    fun saveMatchRoom(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        notice: String,
        successMsg: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveMatchRoom(tournamentId, roomId, roomPassword, notice)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Room update failed.") }
        }
    }

    fun publishResult(
        tournament: Tournament,
        playerName: String,
        ffUid: String,
        rank: Long,
        kills: Long,
        prizeWon: Long,
        successMsg: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.publishResult(tournament, playerName, ffUid, rank, kills, prizeWon)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Publish failed.") }
        }
    }

    fun deleteResult(resultId: String, successMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteResult(resultId)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Delete failed.") }
        }
    }

    fun approveWalletTx(txItem: WalletTransaction, successMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminApproveWalletTx(txItem)
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Approval failed.") }
        }
    }

    fun rejectWalletTx(txItem: WalletTransaction, reason: String, successMsg: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminRejectWalletTx(txItem, reason)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Rejection failed.") }
        }
    }

    fun setUserBan(targetUser: UserProfile, banned: Boolean, reason: String, successMsg: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSetUserBan(targetUser, banned, reason)
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Failed to update user status.") }
        }
    }

    fun adjustUserWallet(
        targetUserId: String,
        targetUserName: String,
        targetUserEmail: String,
        type: WalletTxType,
        amount: Long,
        note: String,
        tournamentId: String? = null,
        successMsg: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminAdjustUserWallet(
                targetUserId = targetUserId,
                targetUserName = targetUserName,
                targetUserEmail = targetUserEmail,
                type = type,
                amount = amount,
                note = note,
                tournamentId = tournamentId
            )
            _isBusy.value = false
            res.onSuccess {
                showToast(successMsg)
                onDone()
            }.onFailure { showToast(it.localizedMessage ?: "Wallet adjustment failed.") }
        }
    }

    fun seedSampleTournaments(successMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedSampleTournaments()
            _isBusy.value = false
            res.onSuccess { showToast(successMsg) }
                .onFailure { showToast(it.localizedMessage ?: "Failed to create sample matches.") }
        }
    }

    // ---- FLOW ERROR HELPERS ----

    private fun findFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun <T> Flow<T>.toUiState(): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fe = findFirestoreException(error)
                if (fe == null && error is CancellationException) throw error
                val root = fe ?: error
                emit(UiState.Error(root.localizedMessage ?: "Unable to load data."))
            }

    private fun <T> Flow<T>.unwrapFirestoreErrors(): Flow<T> =
        catch { error ->
            val fe = findFirestoreException(error)
            if (fe == null && error is CancellationException) throw error
            // Keep default value alive instead of crashing collectors on transient permission/offline issues
        }
}
