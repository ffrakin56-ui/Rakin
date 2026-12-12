package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MatchCategory(val code: String, val labelEn: String, val labelBn: String) {
    FREE_STYLE("FREE_STYLE", "FREE STYLE", "ফ্রি স্টাইল (অনুশীলন)"),
    FREE_TOURNAMENT("FREE_TOURNAMENT", "FREE TOURNAMENT", "ফ্রি টুর্নামেন্ট"),
    PAID_TOURNAMENT("PAID_TOURNAMENT", "PAID TOURNAMENT", "পেইড টুর্নামেন্ট");

    companion object {
        fun fromCode(code: String): MatchCategory =
            entries.firstOrNull { it.code == code } ?: PAID_TOURNAMENT
    }
}

enum class TournamentMode(val code: String, val labelBn: String, val maxTeamSize: Int) {
    SOLO("SOLO", "সোলো (Solo)", 1),
    DUO("DUO", "ডুও (Duo)", 2),
    SQUAD("SQUAD", "স্কোয়াড (Squad)", 4),
    CLASH_SQUAD("CLASH_SQUAD", "ক্ল্যাশ স্কোয়াড (4v4)", 4);

    companion object {
        fun fromCode(code: String): TournamentMode =
            entries.firstOrNull { it.code == code } ?: SOLO
    }
}

enum class TournamentStatus(val code: String, val labelBn: String) {
    UPCOMING("UPCOMING", "আসন্ন"),
    LIVE("LIVE", "লাইভ"),
    COMPLETED("COMPLETED", "সম্পন্ন");

    companion object {
        fun fromCode(code: String): TournamentStatus =
            entries.firstOrNull { it.code == code } ?: UPCOMING
    }
}

enum class PaymentMethod(val code: String, val labelBn: String) {
    BKASH("BKASH", "বিকাশ (bKash)"),
    NAGAD("NAGAD", "নগদ (Nagad)"),
    WALLET("WALLET", "ওয়ালেট ব্যালেন্স"),
    FREE("FREE", "ফ্রি এন্ট্রি");

    companion object {
        fun fromCode(code: String): PaymentMethod =
            entries.firstOrNull { it.code == code } ?: BKASH
    }
}

enum class PaymentStatus(val code: String, val labelBn: String) {
    CONFIRMED("CONFIRMED", "নিশ্চিত"),
    PENDING("PENDING", "যাচাই চলছে"),
    REJECTED("REJECTED", "বাতিল");

    companion object {
        fun fromCode(code: String): PaymentStatus =
            entries.firstOrNull { it.code == code } ?: PENDING
    }
}

enum class TxType(val code: String, val labelBn: String) {
    DEPOSIT("DEPOSIT", "টাকা যোগ"),
    WITHDRAW("WITHDRAW", "টাকা উত্তোলন"),
    ENTRY_FEE("ENTRY_FEE", "টুর্নামেন্ট এন্ট্রি"),
    PRIZE("PRIZE", "পুরস্কার জয়");

    companion object {
        fun fromCode(code: String): TxType =
            entries.firstOrNull { it.code == code } ?: DEPOSIT
    }
}

enum class TxStatus(val code: String, val labelBn: String) {
    PENDING("PENDING", "অপেক্ষমান"),
    APPROVED("APPROVED", "সফল"),
    REJECTED("REJECTED", "বাতিল");

    companion object {
        fun fromCode(code: String): TxStatus =
            entries.firstOrNull { it.code == code } ?: PENDING
    }
}

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activePlayerUid: String?,
    val bkashMerchantNumber: String,
    val nagadMerchantNumber: String,
    val adminPin: String = "1234"
)

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val ffUid: String,
    val playerName: String,
    val ffIgn: String,
    val phoneNumber: String,
    val walletBalance: Int = 0,
    val totalWinnings: Int = 0,
    val matchesWon: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val mode: String,
    val mapName: String,
    val entryFee: Int,
    val prizePool: Int,
    val perKillReward: Int,
    val firstPrize: Int,
    val secondPrize: Int,
    val thirdPrize: Int,
    val maxSlots: Int,
    val filledSlots: Int,
    val scheduleText: String,
    val status: String,
    val roomId: String,
    val roomPassword: String,
    val rulesText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "registrations")
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Long,
    val tournamentTitle: String,
    val playerName: String,
    val ffIgn: String,
    val ffUid: String,
    val teamName: String,
    val phoneNumber: String,
    val paymentMethod: String,
    val senderNumber: String,
    val transactionId: String,
    val amountPaid: Int,
    val paymentStatus: String,
    val slotNumber: Int,
    val killsScored: Int = 0,
    val prizeWon: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerUid: String,
    val playerName: String,
    val type: String,
    val method: String,
    val amount: Int,
    val accountNumber: String,
    val transactionId: String,
    val status: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "winners")
data class WinnerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Long,
    val tournamentTitle: String,
    val playerName: String,
    val ffUid: String,
    val kills: Int,
    val prizeAmount: Int,
    val createdAt: Long = System.currentTimeMillis()
)
