package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettingsEntity
import com.example.data.MatchCategory
import com.example.data.PaymentMethod
import com.example.data.PlayerProfileEntity
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity
import com.example.data.TournamentMode
import com.example.data.TournamentRepository
import com.example.data.TournamentStatus
import com.example.data.WalletTransactionEntity
import com.example.data.WinnerEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArenaUiState(
    val settings: AppSettingsEntity? = null,
    val activeProfile: PlayerProfileEntity? = null,
    val allProfiles: List<PlayerProfileEntity> = emptyList(),
    val tournaments: List<TournamentEntity> = emptyList(),
    val allTournaments: List<TournamentEntity> = emptyList(),
    val userRegistrations: List<RegistrationEntity> = emptyList(),
    val allRegistrations: List<RegistrationEntity> = emptyList(),
    val userTransactions: List<WalletTransactionEntity> = emptyList(),
    val allTransactions: List<WalletTransactionEntity> = emptyList(),
    val winners: List<WinnerEntity> = emptyList(),
    val selectedCategoryFilter: MatchCategory? = null,
    val selectedModeFilter: TournamentMode? = null,
    val isLoading: Boolean = true
)

class ArenaViewModel(private val repository: TournamentRepository) : ViewModel() {

    private val _selectedCategoryFilter = MutableStateFlow<MatchCategory?>(null)
    private val _selectedModeFilter = MutableStateFlow<TournamentMode?>(null)

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val coreDataFlow = combine(
        repository.settings,
        repository.activeProfile,
        repository.allProfiles,
        repository.tournaments,
        repository.winners
    ) { settings, profile, profiles, tournaments, winners ->
        CoreBundle(settings, profile, profiles, tournaments, winners)
    }

    private val activityDataFlow = combine(
        repository.activeUserRegistrations,
        repository.allRegistrations,
        repository.activeUserTransactions,
        repository.allTransactions
    ) { userRegs, allRegs, userTx, allTx ->
        ActivityBundle(userRegs, allRegs, userTx, allTx)
    }

    val uiState: StateFlow<ArenaUiState> = combine(
        coreDataFlow,
        activityDataFlow,
        _selectedCategoryFilter,
        _selectedModeFilter
    ) { core, activity, catFilter, modeFilter ->
        val filtered = core.tournaments.filter { t ->
            (catFilter == null || t.category == catFilter.code) &&
                (modeFilter == null || t.mode == modeFilter.code)
        }
        ArenaUiState(
            settings = core.settings,
            activeProfile = core.profile,
            allProfiles = core.allProfiles,
            tournaments = filtered,
            allTournaments = core.tournaments,
            userRegistrations = activity.userRegs,
            allRegistrations = activity.allRegs,
            userTransactions = activity.userTx,
            allTransactions = activity.allTx,
            winners = core.winners,
            selectedCategoryFilter = catFilter,
            selectedModeFilter = modeFilter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ArenaUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
    }

    fun observeTournament(id: Long) = repository.observeTournament(id)

    fun observeTournamentRegistrations(tournamentId: Long) =
        repository.observeTournamentRegistrations(tournamentId)

    fun setCategoryFilter(category: MatchCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun setModeFilter(mode: TournamentMode?) {
        _selectedModeFilter.value = mode
    }

    fun showMessage(msg: String) {
        _feedbackMessage.value = msg
    }

    fun consumeMessage() {
        _feedbackMessage.value = null
    }

    fun joinFreeMatch(
        tournamentId: Long,
        ffIgn: String,
        teamName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.joinFreeMatch(tournamentId, ffIgn, teamName)
                .onSuccess {
                    _feedbackMessage.value = "সফলভাবে ফ্রি ম্যাচে জয়েন হয়েছেন!"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "জয়েন ব্যর্থ হয়েছে" }
        }
    }

    fun joinWithWallet(
        tournamentId: Long,
        ffIgn: String,
        teamName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.joinWithWallet(tournamentId, ffIgn, teamName)
                .onSuccess {
                    _feedbackMessage.value = "ওয়ালেট থেকে পেমেন্ট সফল! আপনার স্লট নিশ্চিত হয়েছে।"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "জয়েন করতে সমস্যা হয়েছে" }
        }
    }

    fun joinWithMfs(
        tournamentId: Long,
        ffIgn: String,
        teamName: String,
        method: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.joinWithMfs(
                tournamentId = tournamentId,
                ffIgn = ffIgn,
                teamName = teamName,
                method = method,
                senderNumber = senderNumber,
                transactionId = transactionId
            )
                .onSuccess {
                    _feedbackMessage.value = "${method.labelBn} পেমেন্ট জমা হয়েছে! অ্যাডমিন যাচাই করলেই স্লট কনফার্ম হবে।"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "পেমেন্ট জমা দিতে সমস্যা হয়েছে" }
        }
    }

    fun submitDeposit(
        method: PaymentMethod,
        amount: Int,
        senderNumber: String,
        transactionId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitDepositRequest(method, amount, senderNumber, transactionId)
                .onSuccess {
                    _feedbackMessage.value = "৳$amount ${method.labelBn} ডিপোজিট অনুরোধ জমা হয়েছে (যাচাই চলছে)।"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "ডিপোজিট ব্যর্থ হয়েছে" }
        }
    }

    fun submitWithdraw(
        method: PaymentMethod,
        amount: Int,
        receiverNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitWithdrawRequest(method, amount, receiverNumber)
                .onSuccess {
                    _feedbackMessage.value = "৳$amount উত্তোলন অনুরোধ জমা হয়েছে! শীঘ্রই ${method.labelBn}-এ পাঠানো হবে।"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "উত্তোলন অনুরোধ ব্যর্থ হয়েছে" }
        }
    }

    fun saveOrLoginProfile(
        playerName: String,
        ffIgn: String,
        ffUid: String,
        phoneNumber: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveOrLoginProfile(playerName, ffIgn, ffUid, phoneNumber)
                .onSuccess {
                    _feedbackMessage.value = "প্রোফাইল লগইন ও সেভ সম্পন্ন হয়েছে!"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "লগইন ব্যর্থ হয়েছে" }
        }
    }

    fun logoutPlayer() {
        viewModelScope.launch {
            repository.logoutPlayer()
            _feedbackMessage.value = "লগআউট সম্পন্ন হয়েছে।"
        }
    }

    fun updatePaymentNumbers(bkashNumber: String, nagadNumber: String) {
        viewModelScope.launch {
            repository.updatePaymentNumbers(bkashNumber, nagadNumber)
                .onSuccess { _feedbackMessage.value = "bKash ও Nagad পেমেন্ট নম্বর সেভ হয়েছে।" }
                .onFailure { _feedbackMessage.value = it.message ?: "নম্বর সেভ ব্যর্থ" }
        }
    }

    fun createTournament(
        title: String,
        category: MatchCategory,
        mode: TournamentMode,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        perKillReward: Int,
        maxSlots: Int,
        scheduleText: String,
        rulesText: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createTournament(
                title, category, mode, mapName, entryFee, prizePool, perKillReward, maxSlots, scheduleText, rulesText
            )
                .onSuccess {
                    _feedbackMessage.value = "নতুন ম্যাচ তৈরি হয়েছে!"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "ম্যাচ তৈরি করা যায়নি" }
        }
    }

    fun approveRegistration(registrationId: Long) {
        viewModelScope.launch {
            repository.approveRegistration(registrationId)
                .onSuccess { _feedbackMessage.value = "প্লেয়ারের এন্ট্রি অনুমোদিত হয়েছে!" }
                .onFailure { _feedbackMessage.value = it.message ?: "অনুমোদন ব্যর্থ" }
        }
    }

    fun rejectRegistration(registrationId: Long) {
        viewModelScope.launch {
            repository.rejectRegistration(registrationId)
                .onSuccess { _feedbackMessage.value = "এন্ট্রি বাতিল করা হয়েছে।" }
                .onFailure { _feedbackMessage.value = it.message ?: "বাতিল ব্যর্থ" }
        }
    }

    fun resolveWalletTransaction(txId: Long, approve: Boolean) {
        viewModelScope.launch {
            repository.resolveWalletTransaction(txId, approve)
                .onSuccess {
                    _feedbackMessage.value = if (approve) "লেনদেন সফলভাবে অনুমোদিত হয়েছে!" else "লেনদেন বাতিল ও রিফান্ড করা হয়েছে।"
                }
                .onFailure { _feedbackMessage.value = it.message ?: "প্রক্রিয়াজাতকরণ ব্যর্থ" }
        }
    }

    fun publishWinnerAndRoom(
        tournamentId: Long,
        winnerUid: String,
        kills: Int,
        prizeAmount: Int,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.publishWinnerAndRoom(
                tournamentId = tournamentId,
                winnerUid = winnerUid,
                kills = kills,
                prizeAmount = prizeAmount,
                roomId = roomId,
                roomPassword = roomPassword,
                status = status
            )
                .onSuccess {
                    _feedbackMessage.value = "Winner ও Room Details প্রকাশ হয়েছে!"
                    onSuccess()
                }
                .onFailure { _feedbackMessage.value = it.message ?: "প্রকাশ করা যায়নি" }
        }
    }

    private data class CoreBundle(
        val settings: AppSettingsEntity?,
        val profile: PlayerProfileEntity?,
        val allProfiles: List<PlayerProfileEntity>,
        val tournaments: List<TournamentEntity>,
        val winners: List<WinnerEntity>
    )

    private data class ActivityBundle(
        val userRegs: List<RegistrationEntity>,
        val allRegs: List<RegistrationEntity>,
        val userTx: List<WalletTransactionEntity>,
        val allTx: List<WalletTransactionEntity>
    )

    companion object {
        fun factory(repository: TournamentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ArenaViewModel(repository) as T
                }
            }
    }
}
