package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "majedbhuya@gmail.com"
const val DEFAULT_APP_NAME = "Bagh Mama Tour BD"
const val DEFAULT_BKASH_NUMBER = "01700000000"

enum class AppLanguage(val code: String, val label: String) {
    BN("bn", "বাংলা"),
    EN("en", "EN")
}

enum class MatchCategory(val labelEn: String, val labelBn: String, val maxTeamSize: Int) {
    SOLO("Solo", "সোলো", 1),
    DUO("Duo", "ডুও", 2),
    SQUAD("Squad", "স্কোয়াড", 4);

    companion object {
        fun safeValueOf(raw: String?): MatchCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SOLO
    }
}

enum class TournamentStatus(val labelEn: String, val labelBn: String) {
    UPCOMING("UPCOMING", "আসন্ন"),
    LIVE("LIVE", "লাইভ"),
    COMPLETED("COMPLETED", "সমাপ্ত");

    companion object {
        fun safeValueOf(raw: String?): TournamentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class RegistrationStatus(val labelEn: String, val labelBn: String) {
    PENDING("PENDING", "যাচাই চলছে"),
    APPROVED("APPROVED", "অনুমোদিত"),
    REJECTED("REJECTED", "বাতিল");

    companion object {
        fun safeValueOf(raw: String?): RegistrationStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class PaymentMethod(val labelEn: String, val labelBn: String) {
    BKASH("bKash", "বিকাশ"),
    WALLET("Wallet", "ওয়ালেট");

    companion object {
        fun safeValueOf(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BKASH
    }
}

enum class WalletTxType(val labelEn: String, val labelBn: String) {
    DEPOSIT("Deposit", "ডিপোজিট"),
    WITHDRAW("Withdraw", "উইথড্র"),
    MATCH_ENTRY("Match Entry", "ম্যাচ এন্ট্রি"),
    REFUND("Refund", "রিফান্ড"),
    ADMIN_CREDIT("Admin Deposit", "অ্যাডমিন ডিপোজিট"),
    ADMIN_DEBIT("Admin Withdraw", "অ্যাডমিন উইথড্র");

    companion object {
        fun safeValueOf(raw: String?): WalletTxType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DEPOSIT
    }
}

enum class WalletTxStatus(val labelEn: String, val labelBn: String) {
    PENDING("PENDING", "যাচাই চলছে"),
    APPROVED("APPROVED", "সম্পন্ন"),
    REJECTED("REJECTED", "বাতিল");

    companion object {
        fun safeValueOf(raw: String?): WalletTxStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

val AVAILABLE_MAPS = listOf("Bermuda", "Purgatory", "Kalahari", "Alpine", "NeXTerra")

@Keep
@IgnoreExtraProperties
data class AppBranding(
    val appName: String = DEFAULT_APP_NAME,
    val logoUrl: String = "",
    val bkashNumber: String = DEFAULT_BKASH_NUMBER,
    val bkashInstructionEn: String = "Send Money (Personal) to the bKash number above, then submit your bKash number & TrxID below.",
    val bkashInstructionBn: String = "উপরের বিকাশ নম্বরে Send Money করুন, তারপর আপনার বিকাশ নম্বর ও TrxID নিচে জমা দিন।",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SponsorBanner(
    val enabled: Boolean = true,
    val imageUrl: String = "",
    val linkUrl: String = "",
    val title: String = "Bagh Mama Esports Arena",
    val subtitle: String = "Daily Free Fire Cash Tournaments",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val ffName: String = "",
    val ffUid: String = "",
    val walletBalance: Long = 0L,
    val banned: Boolean = false,
    val banReason: String = "",
    val lastWalletTxId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = MatchCategory.SOLO.name,
    val mapName: String = "Bermuda",
    val scheduleText: String = "",
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKillPrize: Long = 0L,
    val totalSlots: Long = 48L,
    val filledSlots: Long = 0L,
    val status: String = TournamentStatus.UPCOMING.name,
    val rulesText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: MatchCategory get() = MatchCategory.safeValueOf(category)
    val statusEnum: TournamentStatus get() = TournamentStatus.safeValueOf(status)
    val remainingSlots: Long get() = (totalSlots - filledSlots).coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class Registration(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val tournamentCategory: String = MatchCategory.SOLO.name,
    val tournamentMap: String = "Bermuda",
    val tournamentSchedule: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val ffName: String = "",
    val ffUid: String = "",
    val teamName: String = "",
    val paymentMethod: String = PaymentMethod.BKASH.name,
    val bkashNumber: String = "",
    val trxId: String = "",
    val entryFee: Long = 0L,
    val status: String = RegistrationStatus.PENDING.name,
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: RegistrationStatus get() = RegistrationStatus.safeValueOf(status)
    val categoryEnum: MatchCategory get() = MatchCategory.safeValueOf(tournamentCategory)
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.safeValueOf(paymentMethod)
}

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val type: String = WalletTxType.DEPOSIT.name,
    val amount: Long = 0L,
    val status: String = WalletTxStatus.PENDING.name,
    val bkashNumber: String = "",
    val trxId: String = "",
    val note: String = "",
    val rejectionReason: String = "",
    val tournamentId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val typeEnum: WalletTxType get() = WalletTxType.safeValueOf(type)
    val statusEnum: WalletTxStatus get() = WalletTxStatus.safeValueOf(status)
    val isCredit: Boolean
        get() = typeEnum == WalletTxType.DEPOSIT ||
            typeEnum == WalletTxType.REFUND ||
            typeEnum == WalletTxType.ADMIN_CREDIT
}

@Keep
@IgnoreExtraProperties
data class MatchRoom(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val notice: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchResult(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val category: String = MatchCategory.SOLO.name,
    val playerName: String = "",
    val ffUid: String = "",
    val rank: Long = 1L,
    val kills: Long = 0L,
    val prizeWon: Long = 0L,
    @ServerTimestamp val publishedAt: Timestamp? = null
) {
    val categoryEnum: MatchCategory get() = MatchCategory.safeValueOf(category)
}

data class LeaderboardPlayer(
    val playerName: String,
    val ffUid: String,
    val totalPrize: Long,
    val totalKills: Long,
    val wins: Int,
    val matchesPlayed: Int
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
