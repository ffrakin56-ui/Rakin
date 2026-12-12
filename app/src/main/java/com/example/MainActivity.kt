package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.PaymentStatus
import com.example.data.TournamentRepository
import com.example.data.TxStatus
import com.example.data.TxType
import com.example.ui.ArenaViewModel
import com.example.ui.screens.HostPanelScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileAndHostScreen
import com.example.ui.screens.TournamentDetailScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WinnersScreen
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.BlazeOrangeContainer
import com.example.ui.theme.RakinTourTheme
import com.example.ui.theme.TextMuted

enum class MainTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    TOURNAMENTS(R.string.nav_tournaments, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "tab_tournaments"),
    MY_MATCHES(R.string.nav_my_matches, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_my_matches"),
    WINNERS(R.string.nav_winners, Icons.Filled.MilitaryTech, Icons.Outlined.MilitaryTech, "tab_winners"),
    WALLET(R.string.nav_wallet, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "tab_wallet"),
    PROFILE(R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RakinTourTheme {
                RakinTourApp()
            }
        }
    }
}

@Composable
fun RakinTourApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        TournamentRepository(AppDatabase.getInstance(context).tournamentDao())
    }
    val viewModel: ArenaViewModel = viewModel(factory = ArenaViewModel.factory(repository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.TOURNAMENTS) }
    var selectedTournamentId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showHostPanel by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val pendingApprovalsCount = remember(uiState.allRegistrations, uiState.allTransactions) {
        uiState.allRegistrations.count { it.paymentStatus == PaymentStatus.PENDING.code } +
            uiState.allTransactions.count {
                it.status == TxStatus.PENDING.code &&
                    (it.type == TxType.DEPOSIT.code || it.type == TxType.WITHDRAW.code)
            }
    }

    val detailTournament = selectedTournamentId?.let { id ->
        val observed by viewModel.observeTournament(id).collectAsStateWithLifecycle(initialValue = null)
        observed
    }

    Scaffold(
        containerColor = ArenaObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (selectedTournamentId == null && !showHostPanel) {
                BoxWithConstraints {
                    if (maxWidth < 660.dp) {
                        NavigationBar(containerColor = ArenaSurface) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
                                        if (tab == MainTab.PROFILE && pendingApprovalsCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$pendingApprovalsCount") } }) {
                                                Icon(icon, contentDescription = stringResource(tab.titleRes))
                                            }
                                        } else {
                                            Icon(icon, contentDescription = stringResource(tab.titleRes))
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.titleRes),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BlazeOrange,
                                        selectedTextColor = BlazeOrange,
                                        indicatorColor = BlazeOrangeContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            showHostPanel -> {
                HostPanelScreen(
                    settings = uiState.settings,
                    tournaments = uiState.allTournaments,
                    registrations = uiState.allRegistrations,
                    transactions = uiState.allTransactions,
                    onBack = { showHostPanel = false },
                    onShowMessage = viewModel::showMessage,
                    onApproveRegistration = viewModel::approveRegistration,
                    onRejectRegistration = viewModel::rejectRegistration,
                    onResolveTransaction = viewModel::resolveWalletTransaction,
                    onUpdatePaymentNumbers = viewModel::updatePaymentNumbers,
                    onPublishWinnerAndRoom = { tId, wUid, kills, prize, roomId, roomPass, status ->
                        viewModel.publishWinnerAndRoom(tId, wUid, kills, prize, roomId, roomPass, status)
                    },
                    onCreateTournament = viewModel::createTournament
                )
            }
            detailTournament != null -> {
                val tourRegs by viewModel.observeTournamentRegistrations(detailTournament.id)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                TournamentDetailScreen(
                    tournament = detailTournament,
                    registrations = tourRegs,
                    profile = uiState.activeProfile,
                    settings = uiState.settings,
                    onBack = { selectedTournamentId = null },
                    onGoToProfile = {
                        selectedTournamentId = null
                        currentTab = MainTab.PROFILE
                    },
                    onCopied = viewModel::showMessage,
                    onJoinFree = { ign, team, onDone ->
                        viewModel.joinFreeMatch(detailTournament.id, ign, team, onDone)
                    },
                    onJoinWallet = { ign, team, onDone ->
                        viewModel.joinWithWallet(detailTournament.id, ign, team, onDone)
                    },
                    onJoinMfs = { ign, team, method, sender, trx, onDone ->
                        viewModel.joinWithMfs(detailTournament.id, ign, team, method, sender, trx, onDone)
                    }
                )
            }
            else -> {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val useRail = maxWidth >= 660.dp
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(containerColor = ArenaSurface) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.titleRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.titleRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = BlazeOrange,
                                            selectedTextColor = BlazeOrange,
                                            indicatorColor = BlazeOrangeContainer,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        when (currentTab) {
                            MainTab.TOURNAMENTS -> TournamentsScreen(
                                state = uiState,
                                onSelectCategory = viewModel::setCategoryFilter,
                                onSelectMode = viewModel::setModeFilter,
                                onTournamentClick = { selectedTournamentId = it.id },
                                onWalletQuickClick = { currentTab = MainTab.WALLET },
                                modifier = Modifier.weight(1f)
                            )
                            MainTab.MY_MATCHES -> MyMatchesScreen(
                                registrations = uiState.userRegistrations,
                                tournaments = uiState.allTournaments,
                                onOpenTournament = { selectedTournamentId = it },
                                onExploreTournaments = { currentTab = MainTab.TOURNAMENTS },
                                onCopied = viewModel::showMessage,
                                modifier = Modifier.weight(1f)
                            )
                            MainTab.WINNERS -> WinnersScreen(
                                winners = uiState.winners,
                                modifier = Modifier.weight(1f)
                            )
                            MainTab.WALLET -> WalletScreen(
                                profile = uiState.activeProfile,
                                settings = uiState.settings,
                                transactions = uiState.userTransactions,
                                onGoToProfile = { currentTab = MainTab.PROFILE },
                                onCopied = viewModel::showMessage,
                                onSubmitDeposit = viewModel::submitDeposit,
                                onSubmitWithdraw = viewModel::submitWithdraw,
                                modifier = Modifier.weight(1f)
                            )
                            MainTab.PROFILE -> ProfileAndHostScreen(
                                activeProfile = uiState.activeProfile,
                                allProfiles = uiState.allProfiles,
                                pendingApprovalsCount = pendingApprovalsCount,
                                joinedCount = uiState.userRegistrations.count {
                                    it.paymentStatus != PaymentStatus.REJECTED.code
                                },
                                onSaveOrLogin = { name, ign, uid, phone ->
                                    viewModel.saveOrLoginProfile(name, ign, uid, phone)
                                },
                                onLogout = viewModel::logoutPlayer,
                                onOpenHostPanel = { showHostPanel = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
