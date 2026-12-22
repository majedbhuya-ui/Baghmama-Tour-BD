package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TournamentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // ---- LIVE CONFIG STREAMS ----

    fun observeBranding(uid: String): Flow<AppBranding> = flow {
        val path = "app_config/branding"
        emitAll(
            db.collection("app_config").document("branding")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(AppBranding::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppBranding()
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeSponsor(uid: String): Flow<SponsorBanner> = flow {
        val path = "app_config/sponsor"
        emitAll(
            db.collection("app_config").document("sponsor")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(SponsorBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: SponsorBanner()
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    // ---- USER PROFILE ----

    suspend fun upsertCurrentUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "Player"),
                    "email" to (user.email ?: ""),
                    "photoUrl" to (user.photoUrl?.toString() ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val update = mapOf(
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: existing.getString("displayName") ?: "Player"),
                    "email" to (user.email ?: ""),
                    "photoUrl" to (user.photoUrl?.toString() ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(update).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeAllUsersCount(adminUid: String): Flow<Int> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.size() }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, adminUid)
                    throw error
                }
        )
    }

    // ---- TOURNAMENTS ----

    fun observeTournaments(uid: String): Flow<List<Tournament>> = flow {
        val path = "tournaments"
        emitAll(
            db.collection("tournaments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<Tournament> {
                                when (it.statusEnum) {
                                    TournamentStatus.LIVE -> 0
                                    TournamentStatus.UPCOMING -> 1
                                    TournamentStatus.COMPLETED -> 2
                                }
                            }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    // ---- REGISTRATIONS ----

    fun observeMyRegistrations(uid: String): Flow<List<Registration>> = flow {
        val path = "registrations"
        emitAll(
            db.collection("registrations")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeAllRegistrations(adminUid: String): Flow<List<Registration>> = flow {
        val path = "registrations"
        emitAll(
            db.collection("registrations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, adminUid)
                    throw error
                }
        )
    }

    suspend fun submitRegistration(
        tournament: Tournament,
        ffName: String,
        ffUid: String,
        teamName: String,
        bkashNumber: String,
        trxId: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val regId = "${tournament.id}_${uid ?: "anon"}"
        val path = "registrations/$regId"
        return try {
            val currentUser = auth.currentUser ?: error("User not signed in")
            val cleanFfName = ffName.trim()
            val cleanFfUid = ffUid.trim()
            val cleanTeamName = teamName.trim()
            val cleanBkash = bkashNumber.trim()
            val cleanTrx = trxId.trim().uppercase()

            require(tournament.id.isNotBlank()) { "Invalid tournament ID" }
            require(cleanFfName.length in 2..40) { "Free Fire name must be 2–40 chars" }
            require(cleanFfUid.matches(Regex("^[0-9]{5,20}$"))) { "Free Fire UID must be 5–20 digits" }
            require(cleanBkash.matches(Regex("^[0-9+]{11,15}$"))) { "bKash number must be 11–15 digits" }
            require(cleanTrx.length in 4..30) { "TrxID must be 4–30 chars" }

            val payload = mutableMapOf<String, Any>(
                "tournamentId" to tournament.id,
                "tournamentTitle" to tournament.title.take(80),
                "tournamentCategory" to tournament.category,
                "tournamentMap" to tournament.mapName.take(40),
                "tournamentSchedule" to tournament.scheduleText.take(80),
                "userId" to currentUser.uid,
                "userEmail" to (currentUser.email ?: "").take(150),
                "userName" to (currentUser.displayName?.takeIf { it.isNotBlank() } ?: cleanFfName).take(80),
                "ffName" to cleanFfName,
                "ffUid" to cleanFfUid,
                "bkashNumber" to cleanBkash,
                "trxId" to cleanTrx,
                "entryFee" to tournament.entryFee,
                "status" to RegistrationStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanTeamName.isNotEmpty()) {
                payload["teamName"] = cleanTeamName.take(40)
            }

            db.collection("registrations").document(regId).set(payload).await()

            // Save FF name/UID on user profile for faster future registrations
            db.collection("users").document(currentUser.uid).update(
                mapOf(
                    "ffName" to cleanFfName,
                    "ffUid" to cleanFfUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- PROTECTED MATCH ROOMS ----

    fun observeMatchRoom(tournamentId: String, uid: String): Flow<MatchRoom?> = flow {
        val path = "match_rooms/$tournamentId"
        emitAll(
            db.collection("match_rooms").document(tournamentId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeAllMatchRooms(adminUid: String): Flow<List<MatchRoom>> = flow {
        val path = "match_rooms"
        emitAll(
            db.collection("match_rooms")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, adminUid)
                    throw error
                }
        )
    }

    // ---- LEADERBOARD / RESULTS ----

    fun observeResults(uid: String): Flow<List<MatchResult>> = flow {
        val path = "results"
        emitAll(
            db.collection("results")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<MatchResult> { it.publishedAt ?: Timestamp(0, 0) }
                                .thenBy { it.rank }
                        )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    // ---- ADMIN OPERATIONS ----

    suspend fun saveBranding(
        appName: String,
        logoUrl: String,
        bkashNumber: String,
        instructionBn: String,
        instructionEn: String
    ): Result<Unit> {
        val path = "app_config/branding"
        return try {
            requireUserId()
            val cleanName = appName.trim()
            val cleanBkash = bkashNumber.trim()
            require(cleanName.length in 2..50) { "App name must be 2–50 characters" }
            require(cleanBkash.length in 11..15) { "bKash number must be 11–15 digits" }

            val payload = mapOf(
                "appName" to cleanName,
                "logoUrl" to logoUrl.trim(),
                "bkashNumber" to cleanBkash,
                "bkashInstructionBn" to instructionBn.trim().take(500),
                "bkashInstructionEn" to instructionEn.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("branding").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSponsorBanner(
        enabled: Boolean,
        title: String,
        subtitle: String,
        imageUrl: String,
        linkUrl: String
    ): Result<Unit> {
        val path = "app_config/sponsor"
        return try {
            requireUserId()
            val cleanLink = linkUrl.trim()
            if (cleanLink.isNotEmpty() && !cleanLink.startsWith("https://")) {
                return Result.failure(IllegalArgumentException("Sponsor link must start with https://"))
            }
            val payload = mapOf(
                "enabled" to enabled,
                "title" to title.trim().take(80),
                "subtitle" to subtitle.trim().take(120),
                "imageUrl" to imageUrl.trim(),
                "linkUrl" to cleanLink.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("sponsor").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTournament(tournament: Tournament): Result<Unit> {
        val isNew = tournament.id.isBlank()
        val docRef = if (isNew) {
            db.collection("tournaments").document()
        } else {
            db.collection("tournaments").document(tournament.id)
        }
        return try {
            requireUserId()
            require(tournament.title.trim().length in 2..80) { "Title must be 2–80 characters" }
            require(tournament.totalSlots in 2..100) { "Total slots must be 2–100" }
            val safeFilled = tournament.filledSlots.coerceIn(0L, tournament.totalSlots)
            if (isNew) {
                val payload = mapOf(
                    "title" to tournament.title.trim(),
                    "category" to tournament.category,
                    "mapName" to tournament.mapName.trim().take(40),
                    "scheduleText" to tournament.scheduleText.trim().take(80),
                    "entryFee" to tournament.entryFee.coerceIn(0L, 100_000L),
                    "prizePool" to tournament.prizePool.coerceIn(0L, 10_000_000L),
                    "perKillPrize" to tournament.perKillPrize.coerceIn(0L, 100_000L),
                    "totalSlots" to tournament.totalSlots,
                    "filledSlots" to safeFilled,
                    "status" to tournament.status,
                    "rulesText" to tournament.rulesText.trim().take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val update = mapOf(
                    "title" to tournament.title.trim(),
                    "category" to tournament.category,
                    "mapName" to tournament.mapName.trim().take(40),
                    "scheduleText" to tournament.scheduleText.trim().take(80),
                    "entryFee" to tournament.entryFee.coerceIn(0L, 100_000L),
                    "prizePool" to tournament.prizePool.coerceIn(0L, 10_000_000L),
                    "perKillPrize" to tournament.perKillPrize.coerceIn(0L, 100_000L),
                    "totalSlots" to tournament.totalSlots,
                    "filledSlots" to safeFilled,
                    "status" to tournament.status,
                    "rulesText" to tournament.rulesText.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(update).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournamentId: String): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            db.collection("tournaments").document(tournamentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun approveRegistration(registration: Registration): Result<Unit> {
        val regPath = "registrations/${registration.id}"
        return try {
            requireUserId()
            val regRef = db.collection("registrations").document(registration.id)
            val tourRef = db.collection("tournaments").document(registration.tournamentId)
            db.runTransaction { tx ->
                val regSnap = tx.get(regRef)
                val tourSnap = tx.get(tourRef)
                val oldStatus = regSnap.getString("status") ?: RegistrationStatus.PENDING.name
                val currentFilled = tourSnap.getLong("filledSlots") ?: 0L
                val totalSlots = tourSnap.getLong("totalSlots") ?: 48L

                if (oldStatus != RegistrationStatus.APPROVED.name) {
                    check(currentFilled < totalSlots) { "Tournament slots are already full." }
                    tx.update(
                        tourRef,
                        mapOf(
                            "filledSlots" to currentFilled + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    regRef,
                    mapOf(
                        "status" to RegistrationStatus.APPROVED.name,
                        "rejectionReason" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, regPath)
            Result.failure(e)
        }
    }

    suspend fun rejectRegistration(registration: Registration, reason: String): Result<Unit> {
        val regPath = "registrations/${registration.id}"
        return try {
            requireUserId()
            val regRef = db.collection("registrations").document(registration.id)
            val tourRef = db.collection("tournaments").document(registration.tournamentId)
            db.runTransaction { tx ->
                val regSnap = tx.get(regRef)
                val tourSnap = tx.get(tourRef)
                val oldStatus = regSnap.getString("status") ?: RegistrationStatus.PENDING.name
                val currentFilled = tourSnap.getLong("filledSlots") ?: 0L

                if (oldStatus == RegistrationStatus.APPROVED.name && currentFilled > 0L) {
                    tx.update(
                        tourRef,
                        mapOf(
                            "filledSlots" to currentFilled - 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    regRef,
                    mapOf(
                        "status" to RegistrationStatus.REJECTED.name,
                        "rejectionReason" to reason.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, regPath)
            Result.failure(e)
        }
    }

    suspend fun saveMatchRoom(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        notice: String
    ): Result<Unit> {
        val path = "match_rooms/$tournamentId"
        return try {
            requireUserId()
            val payload = mapOf(
                "tournamentId" to tournamentId,
                "roomId" to roomId.trim().take(50),
                "roomPassword" to roomPassword.trim().take(50),
                "notice" to notice.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("match_rooms").document(tournamentId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishResult(
        tournament: Tournament,
        playerName: String,
        ffUid: String,
        rank: Long,
        kills: Long,
        prizeWon: Long
    ): Result<Unit> {
        val docRef = db.collection("results").document()
        return try {
            requireUserId()
            val cleanName = playerName.trim()
            require(cleanName.length in 1..50) { "Player name required" }
            val payload = mapOf(
                "tournamentId" to tournament.id,
                "tournamentTitle" to tournament.title.take(80),
                "category" to tournament.category,
                "playerName" to cleanName,
                "ffUid" to ffUid.trim().take(20),
                "rank" to rank.coerceIn(1L, 100L),
                "kills" to kills.coerceIn(0L, 100L),
                "prizeWon" to prizeWon.coerceIn(0L, 10_000_000L),
                "publishedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteResult(resultId: String): Result<Unit> {
        val path = "results/$resultId"
        return try {
            requireUserId()
            db.collection("results").document(resultId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedSampleTournaments(): Result<Unit> {
        val samples = listOf(
            Tournament(
                title = "Bagh Mama Solo Rush #1",
                category = MatchCategory.SOLO.name,
                mapName = "Bermuda",
                scheduleText = "Today • 8:30 PM",
                entryFee = 30L,
                prizePool = 1000L,
                perKillPrize = 15L,
                totalSlots = 48L,
                filledSlots = 0L,
                status = TournamentStatus.UPCOMING.name,
                rulesText = "No hacks, no emulator, no teaming. Join room 10 minutes before match time."
            ),
            Tournament(
                title = "Purgatory Duo Showdown",
                category = MatchCategory.DUO.name,
                mapName = "Purgatory",
                scheduleText = "Tonight • 10:00 PM",
                entryFee = 60L,
                prizePool = 2000L,
                perKillPrize = 25L,
                totalSlots = 24L,
                filledSlots = 0L,
                status = TournamentStatus.UPCOMING.name,
                rulesText = "Mobile players only. Captain registers with team name and bKash TrxID."
            ),
            Tournament(
                title = "Kalahari Squad Royale",
                category = MatchCategory.SQUAD.name,
                mapName = "Kalahari",
                scheduleText = "Tomorrow • 9:00 PM",
                entryFee = 120L,
                prizePool = 4000L,
                perKillPrize = 30L,
                totalSlots = 12L,
                filledSlots = 0L,
                status = TournamentStatus.UPCOMING.name,
                rulesText = "Full 4-player squad mandatory. Prize sent to captain bKash after result verification."
            )
        )
        return try {
            for (t in samples) {
                val res = saveTournament(t)
                if (res.isFailure) return res
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
