package com.example.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class TournamentRepository(private val dao: TournamentDao) {

    val settings: Flow<AppSettingsEntity?> = dao.observeSettings()

    val activeProfile: Flow<PlayerProfileEntity?> = settings.flatMapLatest { s ->
        val uid = s?.activePlayerUid
        if (uid.isNullOrBlank()) flowOf(null) else dao.observeProfile(uid)
    }

    val allProfiles: Flow<List<PlayerProfileEntity>> = dao.observeAllProfiles()
    val tournaments: Flow<List<TournamentEntity>> = dao.observeTournaments()
    val allRegistrations: Flow<List<RegistrationEntity>> = dao.observeAllRegistrations()
    val allTransactions: Flow<List<WalletTransactionEntity>> = dao.observeAllTransactions()
    val winners: Flow<List<WinnerEntity>> = dao.observeWinners()

    val activeUserRegistrations: Flow<List<RegistrationEntity>> = settings.flatMapLatest { s ->
        val uid = s?.activePlayerUid
        if (uid.isNullOrBlank()) flowOf(emptyList()) else dao.observeRegistrationsForUser(uid)
    }

    val activeUserTransactions: Flow<List<WalletTransactionEntity>> = settings.flatMapLatest { s ->
        val uid = s?.activePlayerUid
        if (uid.isNullOrBlank()) flowOf(emptyList()) else dao.observeTransactionsForUser(uid)
    }

    fun observeTournament(id: Long): Flow<TournamentEntity?> = dao.observeTournamentById(id)

    fun observeTournamentRegistrations(tournamentId: Long): Flow<List<RegistrationEntity>> =
        dao.observeRegistrationsForTournament(tournamentId)

    suspend fun ensureSeeded() {
        val defaultUid = "2489175032"
        if (dao.getSettingsOnce() == null) {
            dao.upsertSettings(
                AppSettingsEntity(
                    id = 1,
                    activePlayerUid = defaultUid,
                    bkashMerchantNumber = "01755842910",
                    nagadMerchantNumber = "01844739205",
                    adminPin = "1234"
                )
            )
        }
        if (dao.getProfileOnce(defaultUid) == null) {
            dao.upsertProfile(
                PlayerProfileEntity(
                    ffUid = defaultUid,
                    playerName = "রাকিন আহমেদ",
                    ffIgn = "RK・RAKIN_FF",
                    phoneNumber = "01712345678",
                    walletBalance = 120,
                    totalWinnings = 350,
                    matchesWon = 2
                )
            )
        }
        if (dao.getTournamentCount() == 0) {
            val now = System.currentTimeMillis()
            val seededTournaments = listOf(
                TournamentEntity(
                    title = "রাকিন ডেইলি স্কোয়াড কাপ #১৪",
                    category = MatchCategory.PAID_TOURNAMENT.code,
                    mode = TournamentMode.SQUAD.code,
                    mapName = "Bermuda",
                    entryFee = 100,
                    prizePool = 1000,
                    perKillReward = 20,
                    firstPrize = 550,
                    secondPrize = 300,
                    thirdPrize = 150,
                    maxSlots = 12,
                    filledSlots = 9,
                    scheduleText = "আজ রাত ৯:০০ টা",
                    status = TournamentStatus.LIVE.code,
                    roomId = "8492017",
                    roomPassword = "RAKIN77",
                    rulesText = "১. শুধুমাত্র মোবাইল প্লেয়াররা খেলতে পারবেন (ইমুলেটর নিষিদ্ধ)।\n২. হ্যাক বা থার্ড-পার্টি প্যানেল ব্যবহার করলে সাথে সাথে ব্যান করা হবে।\n৩. ম্যাচ শুরুর ১০ মিনিট আগে রুম আইডি ও পাসওয়ার্ড প্রকাশ করা হবে।",
                    createdAt = now
                ),
                TournamentEntity(
                    title = "সোলো ফ্রি ব্যাটেল #০৮",
                    category = MatchCategory.FREE_TOURNAMENT.code,
                    mode = TournamentMode.SOLO.code,
                    mapName = "Bermuda",
                    entryFee = 0,
                    prizePool = 500,
                    perKillReward = 10,
                    firstPrize = 250,
                    secondPrize = 150,
                    thirdPrize = 100,
                    maxSlots = 48,
                    filledSlots = 31,
                    scheduleText = "আজ রাত ১০:০০ টা",
                    status = TournamentStatus.UPCOMING.code,
                    roomId = "",
                    roomPassword = "",
                    rulesText = "১. সম্পূর্ণ ফ্রি এন্ট্রি! কোনো টাকা ছাড়াই জয়েন করুন।\n২. টিম-আপ নিষিদ্ধ এবং লেভেল ৩০+ বাধ্যতামূলক।",
                    createdAt = now - 1000
                ),
                TournamentEntity(
                    title = "ক্ল্যাশ স্কোয়াড ৪ভি৪ শোডাউন",
                    category = MatchCategory.PAID_TOURNAMENT.code,
                    mode = TournamentMode.CLASH_SQUAD.code,
                    mapName = "Bermuda CS",
                    entryFee = 150,
                    prizePool = 1200,
                    perKillReward = 0,
                    firstPrize = 900,
                    secondPrize = 300,
                    thirdPrize = 0,
                    maxSlots = 8,
                    filledSlots = 5,
                    scheduleText = "আজ রাত ১০:৩০ টা",
                    status = TournamentStatus.UPCOMING.code,
                    roomId = "",
                    roomPassword = "",
                    rulesText = "১. ৪ভি৪ নকআউট ফরম্যাট, আনলিমিটেড অ্যামো।\n২. ডাবল ভেক্টর ও গ্রেনেড নিষিদ্ধ।",
                    createdAt = now - 2000
                ),
                TournamentEntity(
                    title = "প্র্যাকটিস কাস্টম এরিনা",
                    category = MatchCategory.FREE_STYLE.code,
                    mode = TournamentMode.SOLO.code,
                    mapName = "Purgatory",
                    entryFee = 0,
                    prizePool = 0,
                    perKillReward = 0,
                    firstPrize = 0,
                    secondPrize = 0,
                    thirdPrize = 0,
                    maxSlots = 48,
                    filledSlots = 18,
                    scheduleText = "আজ বিকাল ৫:৩০ টা",
                    status = TournamentStatus.UPCOMING.code,
                    roomId = "",
                    roomPassword = "",
                    rulesText = "১. শুধু অনুশীলন ও বিনোদনের জন্য ফ্রি স্টাইল কাস্টম রুম।\n২. কোনো এন্ট্রি ফি বা পুরস্কার নেই।",
                    createdAt = now - 3000
                )
            )
            dao.insertTournaments(seededTournaments)

            dao.insertRegistration(
                RegistrationEntity(
                    tournamentId = 1L,
                    tournamentTitle = "রাকিন ডেইলি স্কোয়াড কাপ #১৪",
                    playerName = "রাকিন আহমেদ",
                    ffIgn = "RK・RAKIN_FF",
                    ffUid = defaultUid,
                    teamName = "Team Rakin",
                    phoneNumber = "01712345678",
                    paymentMethod = PaymentMethod.BKASH.code,
                    senderNumber = "01712345678",
                    transactionId = "BKA9X48K2P",
                    amountPaid = 100,
                    paymentStatus = PaymentStatus.CONFIRMED.code,
                    slotNumber = 9,
                    createdAt = now - 3600_000L
                )
            )

            dao.insertTransaction(
                WalletTransactionEntity(
                    playerUid = defaultUid,
                    playerName = "রাকিন আহমেদ",
                    type = TxType.DEPOSIT.code,
                    method = PaymentMethod.BKASH.code,
                    amount = 220,
                    accountNumber = "01712345678",
                    transactionId = "BKA7M19Q4L",
                    status = TxStatus.APPROVED.code,
                    note = "বিকাশ সেন্ড মানি জমা",
                    createdAt = now - 7200_000L
                )
            )
            dao.insertTransaction(
                WalletTransactionEntity(
                    playerUid = defaultUid,
                    playerName = "রাকিন আহমেদ",
                    type = TxType.PRIZE.code,
                    method = PaymentMethod.NAGAD.code,
                    amount = 350,
                    accountNumber = "01712345678",
                    transactionId = "PRZ-884120",
                    status = TxStatus.APPROVED.code,
                    note = "বুইয়া পুরস্কার জয় (ডেইলি সোলো #১২)",
                    createdAt = now - 86400_000L
                )
            )

            dao.insertWinner(
                WinnerEntity(
                    tournamentId = 1L,
                    tournamentTitle = "ডেইলি সোলো কাপ #১২",
                    playerName = "রাকিন আহমেদ",
                    ffUid = defaultUid,
                    kills = 9,
                    prizeAmount = 350,
                    createdAt = now - 86400_000L
                )
            )
            dao.insertWinner(
                WinnerEntity(
                    tournamentId = 2L,
                    tournamentTitle = "রাকিন স্কোয়াড চ্যাম্পিয়নশিপ #১১",
                    playerName = "তানভীর হাসান",
                    ffUid = "1938472610",
                    kills = 12,
                    prizeAmount = 550,
                    createdAt = now - 172800_000L
                )
            )
        }
    }

    suspend fun saveOrLoginProfile(
        playerName: String,
        ffIgn: String,
        ffUid: String,
        phoneNumber: String
    ): Result<Unit> {
        val cleanUid = ffUid.trim()
        val cleanName = playerName.trim()
        val cleanIgn = ffIgn.trim().ifBlank { cleanName }
        val cleanPhone = phoneNumber.trim()

        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("আপনার নাম লিখুন"))
        }
        if (!isValidFfUid(cleanUid)) {
            return Result.failure(IllegalArgumentException("সঠিক Free Fire UID দিন (৫ থেকে ২০ সংখ্যার)"))
        }
        if (!isValidBdPhone(cleanPhone)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন (01XXXXXXXXX)"))
        }

        val existing = dao.getProfileOnce(cleanUid)
        if (existing != null) {
            dao.upsertProfile(
                existing.copy(
                    playerName = cleanName,
                    ffIgn = cleanIgn,
                    phoneNumber = cleanPhone
                )
            )
        } else {
            dao.upsertProfile(
                PlayerProfileEntity(
                    ffUid = cleanUid,
                    playerName = cleanName,
                    ffIgn = cleanIgn,
                    phoneNumber = cleanPhone,
                    walletBalance = 0,
                    totalWinnings = 0,
                    matchesWon = 0
                )
            )
        }
        dao.setActivePlayerUid(cleanUid)
        return Result.success(Unit)
    }

    suspend fun logoutPlayer() {
        dao.setActivePlayerUid(null)
    }

    suspend fun updatePaymentNumbers(bkashNumber: String, nagadNumber: String): Result<Unit> {
        if (bkashNumber.isNotBlank() && !isValidBdPhone(bkashNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার বিকাশ নম্বর দিন"))
        }
        if (nagadNumber.isNotBlank() && !isValidBdPhone(nagadNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার নগদ নম্বর দিন"))
        }
        dao.updatePaymentNumbers(bkashNumber.trim(), nagadNumber.trim())
        return Result.success(Unit)
    }

    suspend fun submitDepositRequest(
        method: PaymentMethod,
        amount: Int,
        senderNumber: String,
        transactionId: String
    ): Result<Long> {
        val activeUid = dao.getSettingsOnce()?.activePlayerUid
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        val profile = dao.getProfileOnce(activeUid)
            ?: return Result.failure(IllegalStateException("প্রোফাইল পাওয়া যায়নি"))
        if (method != PaymentMethod.BKASH && method != PaymentMethod.NAGAD) {
            return Result.failure(IllegalArgumentException("বিকাশ অথবা নগদ নির্বাচন করুন"))
        }
        if (amount < 20 || amount > 50000) {
            return Result.failure(IllegalArgumentException("জমার পরিমাণ ৳২০ থেকে ৳৫০,০০০ এর মধ্যে হতে হবে"))
        }
        if (!isValidBdPhone(senderNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার প্রেরক নম্বর দিন (01XXXXXXXXX)"))
        }
        if (!isValidTrxId(transactionId)) {
            return Result.failure(IllegalArgumentException("সঠিক Transaction ID (TrxID) লিখুন"))
        }
        val id = dao.insertTransaction(
            WalletTransactionEntity(
                playerUid = activeUid,
                playerName = profile.playerName,
                type = TxType.DEPOSIT.code,
                method = method.code,
                amount = amount,
                accountNumber = senderNumber.trim(),
                transactionId = transactionId.trim().uppercase(),
                status = TxStatus.PENDING.code,
                note = "${method.labelBn} অ্যাড মানি অনুরোধ"
            )
        )
        return Result.success(id)
    }

    suspend fun submitWithdrawRequest(
        method: PaymentMethod,
        amount: Int,
        receiverNumber: String
    ): Result<Long> {
        val activeUid = dao.getSettingsOnce()?.activePlayerUid
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        if (method != PaymentMethod.BKASH && method != PaymentMethod.NAGAD) {
            return Result.failure(IllegalArgumentException("বিকাশ অথবা নগদ নির্বাচন করুন"))
        }
        if (!isValidBdPhone(receiverNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার ${method.labelBn} নম্বর দিন"))
        }
        return dao.requestWithdrawAtomic(activeUid, method, amount, receiverNumber.trim())
    }

    suspend fun joinFreeMatch(
        tournamentId: Long,
        ffIgn: String,
        teamName: String
    ): Result<Long> {
        val activeUid = dao.getSettingsOnce()?.activePlayerUid
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        if (ffIgn.isBlank()) {
            return Result.failure(IllegalArgumentException("আপনার Free Fire IGN দিন"))
        }
        return dao.joinFreeMatchAtomic(
            tournamentId = tournamentId,
            playerUid = activeUid,
            ffIgn = ffIgn.trim(),
            teamName = teamName.trim().ifBlank { ffIgn.trim() }
        )
    }

    suspend fun joinWithWallet(
        tournamentId: Long,
        ffIgn: String,
        teamName: String
    ): Result<Long> {
        val activeUid = dao.getSettingsOnce()?.activePlayerUid
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        if (ffIgn.isBlank()) {
            return Result.failure(IllegalArgumentException("সঠিক Free Fire IGN দিন"))
        }
        return dao.joinTournamentWithWalletAtomic(
            tournamentId = tournamentId,
            playerUid = activeUid,
            ffIgn = ffIgn.trim(),
            teamName = teamName.trim().ifBlank { ffIgn.trim() }
        )
    }

    suspend fun joinWithMfs(
        tournamentId: Long,
        ffIgn: String,
        teamName: String,
        method: PaymentMethod,
        senderNumber: String,
        transactionId: String
    ): Result<Long> {
        val activeUid = dao.getSettingsOnce()?.activePlayerUid
            ?: return Result.failure(IllegalStateException("আগে Profile থেকে লগইন করুন"))
        if (method != PaymentMethod.BKASH && method != PaymentMethod.NAGAD) {
            return Result.failure(IllegalArgumentException("বিকাশ অথবা নগদ নির্বাচন করুন"))
        }
        if (ffIgn.isBlank()) {
            return Result.failure(IllegalArgumentException("সঠিক Free Fire IGN দিন"))
        }
        if (!isValidBdPhone(senderNumber)) {
            return Result.failure(IllegalArgumentException("সঠিক ১১ সংখ্যার প্রেরক নম্বর দিন (01XXXXXXXXX)"))
        }
        if (!isValidTrxId(transactionId)) {
            return Result.failure(IllegalArgumentException("সঠিক Transaction ID (TrxID) দিন"))
        }
        return dao.joinTournamentWithMfsAtomic(
            tournamentId = tournamentId,
            playerUid = activeUid,
            ffIgn = ffIgn.trim(),
            teamName = teamName.trim().ifBlank { ffIgn.trim() },
            method = method,
            senderNumber = senderNumber.trim(),
            transactionId = transactionId.trim().uppercase()
        )
    }

    suspend fun createTournament(
        title: String,
        category: MatchCategory,
        mode: TournamentMode,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        perKillReward: Int,
        maxSlots: Int,
        scheduleText: String,
        rulesText: String
    ): Result<Long> {
        if (title.isBlank() || scheduleText.isBlank()) {
            return Result.failure(IllegalArgumentException("টুর্নামেন্টের নাম ও সময় লিখুন"))
        }
        if (maxSlots < 2) {
            return Result.failure(IllegalArgumentException("সঠিক স্লট সংখ্যা দিন (কমপক্ষে ২)"))
        }
        if (category != MatchCategory.PAID_TOURNAMENT && entryFee > 0) {
            return Result.failure(IllegalArgumentException("এই বিভাগে এন্ট্রি ফি নেওয়া যাবে না"))
        }
        val finalFee = if (category == MatchCategory.PAID_TOURNAMENT) entryFee.coerceAtLeast(1) else 0
        val finalPrize = if (category == MatchCategory.FREE_STYLE) 0 else prizePool.coerceAtLeast(0)
        val finalKill = if (category == MatchCategory.FREE_STYLE) 0 else perKillReward.coerceAtLeast(0)
        val first = (finalPrize * 0.55).toInt()
        val second = (finalPrize * 0.30).toInt()
        val third = (finalPrize - first - second).coerceAtLeast(0)

        val id = dao.insertTournament(
            TournamentEntity(
                title = title.trim(),
                category = category.code,
                mode = mode.code,
                mapName = mapName.trim(),
                entryFee = finalFee,
                prizePool = finalPrize,
                perKillReward = finalKill,
                firstPrize = first,
                secondPrize = second,
                thirdPrize = third,
                maxSlots = maxSlots,
                filledSlots = 0,
                scheduleText = scheduleText.trim(),
                status = TournamentStatus.UPCOMING.code,
                roomId = "",
                roomPassword = "",
                rulesText = rulesText.trim().ifBlank { "হ্যাক বা টিম-আপ নিষিদ্ধ। রুম আইডি ১০ মিনিট আগে দেওয়া হবে।" }
            )
        )
        return Result.success(id)
    }

    suspend fun approveRegistration(registrationId: Long): Result<Unit> =
        dao.approveRegistrationAtomic(registrationId)

    suspend fun rejectRegistration(registrationId: Long): Result<Unit> =
        dao.rejectRegistrationAtomic(registrationId)

    suspend fun resolveWalletTransaction(txId: Long, approve: Boolean): Result<Unit> =
        dao.resolveWalletTransactionAtomic(txId, approve)

    suspend fun publishWinnerAndRoom(
        tournamentId: Long,
        winnerUid: String,
        kills: Int,
        prizeAmount: Int,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ): Result<Unit> =
        dao.publishWinnerAndRoomAtomic(
            tournamentId = tournamentId,
            winnerUid = winnerUid,
            kills = kills,
            prizeAmount = prizeAmount,
            roomId = roomId,
            roomPassword = roomPassword,
            status = status
        )

    companion object {
        private val BD_PHONE_REGEX = Regex("^01[3-9]\\d{8}$")
        private val TRX_ID_REGEX = Regex("^[A-Za-z0-9]{6,20}$")
        private val FF_UID_REGEX = Regex("^\\d{5,20}$")

        fun isValidBdPhone(phone: String): Boolean = BD_PHONE_REGEX.matches(phone.trim())
        fun isValidTrxId(trxId: String): Boolean = TRX_ID_REGEX.matches(trxId.trim())
        fun isValidFfUid(uid: String): Boolean = FF_UID_REGEX.matches(uid.trim())
    }
}
