package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {

    // --- App Settings ---
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("UPDATE app_settings SET activePlayerUid = :uid WHERE id = 1")
    suspend fun setActivePlayerUid(uid: String?)

    @Query("UPDATE app_settings SET bkashMerchantNumber = :bkash, nagadMerchantNumber = :nagad WHERE id = 1")
    suspend fun updatePaymentNumbers(bkash: String, nagad: String)

    // --- Player Profiles ---
    @Query("SELECT * FROM player_profiles WHERE ffUid = :uid")
    fun observeProfile(uid: String): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles WHERE ffUid = :uid")
    suspend fun getProfileOnce(uid: String): PlayerProfileEntity?

    @Query("SELECT * FROM player_profiles ORDER BY createdAt DESC")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("UPDATE player_profiles SET walletBalance = walletBalance + :delta WHERE ffUid = :uid")
    suspend fun adjustWalletBalance(uid: String, delta: Int)

    @Query("UPDATE player_profiles SET walletBalance = walletBalance + :amount, totalWinnings = totalWinnings + :amount, matchesWon = matchesWon + 1 WHERE ffUid = :uid")
    suspend fun creditPrize(uid: String, amount: Int)

    // --- Tournaments ---
    @Query("SELECT * FROM tournaments ORDER BY CASE status WHEN 'LIVE' THEN 0 WHEN 'UPCOMING' THEN 1 ELSE 2 END, id DESC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id")
    fun observeTournamentById(id: Long): Flow<TournamentEntity?>

    @Query("SELECT * FROM tournaments WHERE id = :id")
    suspend fun getTournamentOnce(id: Long): TournamentEntity?

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun getTournamentCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournaments(tournaments: List<TournamentEntity>)

    @Query("UPDATE tournaments SET roomId = :roomId, roomPassword = :roomPassword, status = :status WHERE id = :id")
    suspend fun updateRoomAndStatus(id: Long, roomId: String, roomPassword: String, status: String)

    @Query("UPDATE tournaments SET filledSlots = filledSlots + 1 WHERE id = :id AND filledSlots < maxSlots")
    suspend fun incrementFilledSlots(id: Long): Int

    // --- Registrations ---
    @Query("SELECT * FROM registrations ORDER BY createdAt DESC")
    fun observeAllRegistrations(): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE ffUid = :uid ORDER BY createdAt DESC")
    fun observeRegistrationsForUser(uid: String): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId ORDER BY slotNumber ASC, createdAt DESC")
    fun observeRegistrationsForTournament(tournamentId: Long): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE id = :id")
    suspend fun getRegistrationOnce(id: Long): RegistrationEntity?

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId AND ffUid = :uid AND paymentStatus != 'REJECTED' LIMIT 1")
    suspend fun getActiveRegistrationForUser(tournamentId: Long, uid: String): RegistrationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: RegistrationEntity): Long

    @Query("UPDATE registrations SET paymentStatus = :status WHERE id = :id")
    suspend fun updateRegistrationStatus(id: Long, status: String)

    @Query("UPDATE registrations SET killsScored = :kills, prizeWon = prizeWon + :prize WHERE id = :id")
    suspend fun updateRegistrationPrize(id: Long, kills: Int, prize: Int)

    // --- Wallet Transactions ---
    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE playerUid = :uid ORDER BY createdAt DESC")
    fun observeTransactionsForUser(uid: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE id = :id")
    suspend fun getTransactionOnce(id: Long): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity): Long

    @Query("UPDATE wallet_transactions SET status = :status WHERE id = :id")
    suspend fun updateTransactionStatus(id: Long, status: String)

    @Query("UPDATE wallet_transactions SET status = :status WHERE transactionId = :trxId")
    suspend fun markTransactionByTrxId(trxId: String, status: String)

    // --- Winners ---
    @Query("SELECT * FROM winners ORDER BY createdAt DESC")
    fun observeWinners(): Flow<List<WinnerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWinner(winner: WinnerEntity): Long

    // --- Atomic Business Transactions ---
    @Transaction
    suspend fun joinFreeMatchAtomic(
        tournamentId: Long,
        playerUid: String,
        ffIgn: String,
        teamName: String
    ): Result<Long> {
        val profile = getProfileOnce(playerUid)
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        val tournament = getTournamentOnce(tournamentId)
            ?: return Result.failure(IllegalStateException("টুর্নামেন্ট পাওয়া যায়নি"))
        if (tournament.status == TournamentStatus.COMPLETED.code) {
            return Result.failure(IllegalStateException("এই ম্যাচ ইতিমধ্যে শেষ হয়েছে"))
        }
        if (tournament.category == MatchCategory.PAID_TOURNAMENT.code && tournament.entryFee > 0) {
            return Result.failure(IllegalStateException("এটি পেইড ম্যাচ; এন্ট্রি ফি পেমেন্ট প্রয়োজন"))
        }
        if (tournament.filledSlots >= tournament.maxSlots) {
            return Result.failure(IllegalStateException("সবগুলো স্লট পূর্ণ হয়ে গেছে"))
        }
        if (getActiveRegistrationForUser(tournamentId, playerUid) != null) {
            return Result.failure(IllegalStateException("আপনি ইতিমধ্যে এই ম্যাচে জয়েন করেছেন"))
        }
        val incremented = incrementFilledSlots(tournamentId)
        if (incremented == 0) {
            return Result.failure(IllegalStateException("স্লট পূর্ণ হয়ে গেছে"))
        }
        val slotNumber = tournament.filledSlots + 1
        val regId = insertRegistration(
            RegistrationEntity(
                tournamentId = tournamentId,
                tournamentTitle = tournament.title,
                playerName = profile.playerName,
                ffIgn = ffIgn,
                ffUid = playerUid,
                teamName = teamName,
                phoneNumber = profile.phoneNumber,
                paymentMethod = PaymentMethod.FREE.code,
                senderNumber = profile.phoneNumber,
                transactionId = "FREE-${System.currentTimeMillis().toString().takeLast(6)}",
                amountPaid = 0,
                paymentStatus = PaymentStatus.CONFIRMED.code,
                slotNumber = slotNumber
            )
        )
        return Result.success(regId)
    }

    @Transaction
    suspend fun joinTournamentWithWalletAtomic(
        tournamentId: Long,
        playerUid: String,
        ffIgn: String,
        teamName: String
    ): Result<Long> {
        val profile = getProfileOnce(playerUid)
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        val tournament = getTournamentOnce(tournamentId)
            ?: return Result.failure(IllegalStateException("টুর্নামেন্ট পাওয়া যায়নি"))
        if (tournament.status == TournamentStatus.COMPLETED.code) {
            return Result.failure(IllegalStateException("এই টুর্নামেন্ট ইতিমধ্যে শেষ হয়েছে"))
        }
        if (tournament.filledSlots >= tournament.maxSlots) {
            return Result.failure(IllegalStateException("সবগুলো স্লট পূর্ণ হয়ে গেছে"))
        }
        if (getActiveRegistrationForUser(tournamentId, playerUid) != null) {
            return Result.failure(IllegalStateException("আপনি ইতিমধ্যে এই টুর্নামেন্টে জয়েন করেছেন"))
        }
        if (profile.walletBalance < tournament.entryFee) {
            return Result.failure(IllegalStateException("ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই"))
        }
        val incremented = incrementFilledSlots(tournamentId)
        if (incremented == 0) {
            return Result.failure(IllegalStateException("স্লট পূর্ণ হয়ে গেছে"))
        }
        adjustWalletBalance(playerUid, -tournament.entryFee)
        val slotNumber = tournament.filledSlots + 1
        val txRef = "WLT-${System.currentTimeMillis().toString().takeLast(6)}"
        val regId = insertRegistration(
            RegistrationEntity(
                tournamentId = tournamentId,
                tournamentTitle = tournament.title,
                playerName = profile.playerName,
                ffIgn = ffIgn,
                ffUid = playerUid,
                teamName = teamName,
                phoneNumber = profile.phoneNumber,
                paymentMethod = PaymentMethod.WALLET.code,
                senderNumber = profile.phoneNumber,
                transactionId = txRef,
                amountPaid = tournament.entryFee,
                paymentStatus = PaymentStatus.CONFIRMED.code,
                slotNumber = slotNumber
            )
        )
        insertTransaction(
            WalletTransactionEntity(
                playerUid = playerUid,
                playerName = profile.playerName,
                type = TxType.ENTRY_FEE.code,
                method = PaymentMethod.WALLET.code,
                amount = tournament.entryFee,
                accountNumber = profile.phoneNumber,
                transactionId = txRef,
                status = TxStatus.APPROVED.code,
                note = "এন্ট্রি ফি: ${tournament.title}"
            )
        )
        return Result.success(regId)
    }

    @Transaction
    suspend fun joinTournamentWithMfsAtomic(
        tournamentId: Long,
        playerUid: String,
        ffIgn: String,
        teamName: String,
        method: PaymentMethod,
        senderNumber: String,
        transactionId: String
    ): Result<Long> {
        val profile = getProfileOnce(playerUid)
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        val tournament = getTournamentOnce(tournamentId)
            ?: return Result.failure(IllegalStateException("টুর্নামেন্ট পাওয়া যায়নি"))
        if (tournament.status == TournamentStatus.COMPLETED.code) {
            return Result.failure(IllegalStateException("এই টুর্নামেন্ট ইতিমধ্যে শেষ হয়েছে"))
        }
        if (tournament.filledSlots >= tournament.maxSlots) {
            return Result.failure(IllegalStateException("সবগুলো স্লট পূর্ণ হয়ে গেছে"))
        }
        if (getActiveRegistrationForUser(tournamentId, playerUid) != null) {
            return Result.failure(IllegalStateException("আপনি ইতিমধ্যে এই টুর্নামেন্টে আবেদন করেছেন"))
        }
        val slotNumber = tournament.filledSlots + 1
        val regId = insertRegistration(
            RegistrationEntity(
                tournamentId = tournamentId,
                tournamentTitle = tournament.title,
                playerName = profile.playerName,
                ffIgn = ffIgn,
                ffUid = playerUid,
                teamName = teamName,
                phoneNumber = profile.phoneNumber,
                paymentMethod = method.code,
                senderNumber = senderNumber,
                transactionId = transactionId,
                amountPaid = tournament.entryFee,
                paymentStatus = PaymentStatus.PENDING.code,
                slotNumber = slotNumber
            )
        )
        insertTransaction(
            WalletTransactionEntity(
                playerUid = playerUid,
                playerName = profile.playerName,
                type = TxType.ENTRY_FEE.code,
                method = method.code,
                amount = tournament.entryFee,
                accountNumber = senderNumber,
                transactionId = transactionId,
                status = TxStatus.PENDING.code,
                note = "এন্ট্রি পেমেন্ট (${method.labelBn}): ${tournament.title}"
            )
        )
        return Result.success(regId)
    }

    @Transaction
    suspend fun requestWithdrawAtomic(
        playerUid: String,
        method: PaymentMethod,
        amount: Int,
        accountNumber: String
    ): Result<Long> {
        val profile = getProfileOnce(playerUid)
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        if (amount < 50) {
            return Result.failure(IllegalStateException("সর্বনিম্ন উত্তোলন ৳৫০"))
        }
        if (profile.walletBalance < amount) {
            return Result.failure(IllegalStateException("পর্যাপ্ত ব্যালেন্স নেই"))
        }
        adjustWalletBalance(playerUid, -amount)
        val ref = "WDR-${System.currentTimeMillis().toString().takeLast(6)}"
        val txId = insertTransaction(
            WalletTransactionEntity(
                playerUid = playerUid,
                playerName = profile.playerName,
                type = TxType.WITHDRAW.code,
                method = method.code,
                amount = amount,
                accountNumber = accountNumber,
                transactionId = ref,
                status = TxStatus.PENDING.code,
                note = "${method.labelBn} উত্তোলন অনুরোধ"
            )
        )
        return Result.success(txId)
    }

    @Transaction
    suspend fun approveRegistrationAtomic(registrationId: Long): Result<Unit> {
        val reg = getRegistrationOnce(registrationId) ?: return Result.failure(IllegalStateException("তথ্য পাওয়া যায়নি"))
        if (reg.paymentStatus != PaymentStatus.PENDING.code) {
            return Result.failure(IllegalStateException("এটি ইতিমধ্যে প্রক্রিয়াজাত হয়েছে"))
        }
        val incremented = incrementFilledSlots(reg.tournamentId)
        if (incremented == 0) {
            return Result.failure(IllegalStateException("টুর্নামেন্টের স্লট পূর্ণ"))
        }
        updateRegistrationStatus(registrationId, PaymentStatus.CONFIRMED.code)
        markTransactionByTrxId(reg.transactionId, TxStatus.APPROVED.code)
        return Result.success(Unit)
    }

    @Transaction
    suspend fun rejectRegistrationAtomic(registrationId: Long): Result<Unit> {
        val reg = getRegistrationOnce(registrationId) ?: return Result.failure(IllegalStateException("তথ্য পাওয়া যায়নি"))
        if (reg.paymentStatus != PaymentStatus.PENDING.code) {
            return Result.failure(IllegalStateException("এটি ইতিমধ্যে প্রক্রিয়াজাত হয়েছে"))
        }
        updateRegistrationStatus(registrationId, PaymentStatus.REJECTED.code)
        markTransactionByTrxId(reg.transactionId, TxStatus.REJECTED.code)
        return Result.success(Unit)
    }

    @Transaction
    suspend fun resolveWalletTransactionAtomic(txId: Long, approve: Boolean): Result<Unit> {
        val tx = getTransactionOnce(txId) ?: return Result.failure(IllegalStateException("লেনদেন পাওয়া যায়নি"))
        if (tx.status != TxStatus.PENDING.code) {
            return Result.failure(IllegalStateException("এটি ইতিমধ্যে প্রক্রিয়াজাত হয়েছে"))
        }
        if (approve) {
            updateTransactionStatus(txId, TxStatus.APPROVED.code)
            if (tx.type == TxType.DEPOSIT.code) {
                adjustWalletBalance(tx.playerUid, tx.amount)
            }
        } else {
            updateTransactionStatus(txId, TxStatus.REJECTED.code)
            if (tx.type == TxType.WITHDRAW.code) {
                adjustWalletBalance(tx.playerUid, tx.amount)
            }
        }
        return Result.success(Unit)
    }

    @Transaction
    suspend fun publishWinnerAndRoomAtomic(
        tournamentId: Long,
        winnerUid: String,
        kills: Int,
        prizeAmount: Int,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ): Result<Unit> {
        val tournament = getTournamentOnce(tournamentId)
            ?: return Result.failure(IllegalStateException("ম্যাচ পাওয়া যায়নি"))

        updateRoomAndStatus(tournamentId, roomId.trim(), roomPassword.trim(), status.code)

        if (winnerUid.isBlank()) {
            return Result.success(Unit)
        }

        val player = getProfileOnce(winnerUid.trim())
            ?: return Result.failure(IllegalStateException("এই UID-এর Player Profile পাওয়া যায়নি"))

        if (tournament.category == MatchCategory.FREE_STYLE.code && prizeAmount > 0) {
            return Result.failure(IllegalStateException("FREE STYLE ম্যাচে কোনো Prize দেওয়া যাবে না"))
        }

        val effectivePrize = if (tournament.category == MatchCategory.FREE_STYLE.code) 0 else prizeAmount.coerceAtLeast(0)

        if (effectivePrize > 0) {
            creditPrize(player.ffUid, effectivePrize)
            insertTransaction(
                WalletTransactionEntity(
                    playerUid = player.ffUid,
                    playerName = player.playerName,
                    type = TxType.PRIZE.code,
                    method = PaymentMethod.WALLET.code,
                    amount = effectivePrize,
                    accountNumber = player.phoneNumber,
                    transactionId = "PRZ-${System.currentTimeMillis().toString().takeLast(6)}",
                    status = TxStatus.APPROVED.code,
                    note = "বিজয়ী পুরস্কার (${kills} কিল): ${tournament.title}"
                )
            )
            val reg = getActiveRegistrationForUser(tournamentId, player.ffUid)
            if (reg != null) {
                updateRegistrationPrize(reg.id, kills, effectivePrize)
            }
        }

        insertWinner(
            WinnerEntity(
                tournamentId = tournamentId,
                tournamentTitle = tournament.title,
                playerName = player.playerName,
                ffUid = player.ffUid,
                kills = kills.coerceAtLeast(0),
                prizeAmount = effectivePrize
            )
        )
        return Result.success(Unit)
    }
}
