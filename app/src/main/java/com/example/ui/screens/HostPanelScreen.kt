package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.MatchCategory
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity
import com.example.data.TournamentMode
import com.example.data.TournamentStatus
import com.example.data.TxStatus
import com.example.data.TxType
import com.example.data.WalletTransactionEntity
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostPanelScreen(
    settings: AppSettingsEntity?,
    tournaments: List<TournamentEntity>,
    registrations: List<RegistrationEntity>,
    transactions: List<WalletTransactionEntity>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    onApproveRegistration: (Long) -> Unit,
    onRejectRegistration: (Long) -> Unit,
    onResolveTransaction: (Long, Boolean) -> Unit,
    onUpdatePaymentNumbers: (String, String) -> Unit,
    onPublishWinnerAndRoom: (
        tournamentId: Long,
        winnerUid: String,
        kills: Int,
        prizeAmount: Int,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ) -> Unit,
    onCreateTournament: (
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
        onDone: () -> Unit
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var isAdminUnlocked by rememberSaveable { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("পেমেন্ট যাচাই", "Winner ও রুম", "নতুন ম্যাচ ও নম্বর")

    Scaffold(
        containerColor = ArenaObsidian,
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("host_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পেছনে যান"
                        )
                    }
                },
                actions = {
                    if (isAdminUnlocked) {
                        IconButton(onClick = { isAdminUnlocked = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Admin Logout",
                                tint = CrimsonAlert
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ArenaObsidian,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        if (!isAdminUnlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.widthIn(max = 440.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                    border = BorderStroke(1.dp, ArenaOutline),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = BlazeOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Admin Login", style = MaterialTheme.typography.titleLarge)
                        }
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it },
                            label = { Text("Admin PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pin_input")
                        )
                        Button(
                            onClick = {
                                val expectedPin = settings?.adminPin ?: "1234"
                                if (pinInput.trim() == expectedPin) {
                                    isAdminUnlocked = true
                                    pinInput = ""
                                } else {
                                    onShowMessage("ভুল Admin PIN!")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Login", style = MaterialTheme.typography.labelLarge)
                        }
                        Text(
                            text = "ডেমো PIN: 1234। বাস্তব অনলাইন অ্যাপে সার্ভার-ভিত্তিক Admin Auth ব্যবহার করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ArenaSurface,
                    contentColor = BlazeOrange,
                    modifier = Modifier.widthIn(max = 680.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(text = title, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                ) {
                    when (selectedTab) {
                        0 -> VerifyPaymentsTab(
                            registrations = registrations,
                            transactions = transactions,
                            onApproveRegistration = onApproveRegistration,
                            onRejectRegistration = onRejectRegistration,
                            onResolveTransaction = onResolveTransaction
                        )
                        1 -> PublishWinnerAndRoomTab(
                            tournaments = tournaments,
                            onPublish = onPublishWinnerAndRoom
                        )
                        else -> CreateMatchAndPaymentTab(
                            settings = settings,
                            onUpdatePaymentNumbers = onUpdatePaymentNumbers,
                            onCreateTournament = { title, cat, mode, map, fee, pool, kill, slots, schedule, rules ->
                                onCreateTournament(title, cat, mode, map, fee, pool, kill, slots, schedule, rules) {
                                    selectedTab = 1
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifyPaymentsTab(
    registrations: List<RegistrationEntity>,
    transactions: List<WalletTransactionEntity>,
    onApproveRegistration: (Long) -> Unit,
    onRejectRegistration: (Long) -> Unit,
    onResolveTransaction: (Long, Boolean) -> Unit
) {
    val pendingRegs = registrations.filter { it.paymentStatus == PaymentStatus.PENDING.code }
    val pendingTxs = transactions.filter {
        it.status == TxStatus.PENDING.code &&
            (it.type == TxType.DEPOSIT.code || it.type == TxType.WITHDRAW.code)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Match Registrations (${pendingRegs.size} টি পেন্ডিং)",
                style = MaterialTheme.typography.titleMedium,
                color = TrophyGold
            )
        }
        if (pendingRegs.isEmpty()) {
            item { EmptyApprovalBox("কোনো পেন্ডিং পেইড রেজিস্ট্রেশন নেই।") }
        } else {
            items(pendingRegs, key = { "reg_${it.id}" }) { reg ->
                ApprovalCard(
                    title = "${reg.playerName} (${reg.ffIgn}) • ${reg.tournamentTitle}",
                    subtitle = "UID: ${reg.ffUid} • নম্বর: ${reg.senderNumber}\nTrxID: ${reg.transactionId}",
                    amount = "৳${reg.amountPaid}",
                    method = PaymentMethod.fromCode(reg.paymentMethod),
                    onApprove = { onApproveRegistration(reg.id) },
                    onReject = { onRejectRegistration(reg.id) },
                    approveLabel = "Approve",
                    rejectLabel = "Reject",
                    tagPrefix = "reg_${reg.id}"
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Deposits & Withdrawal Requests (${pendingTxs.size} টি পেন্ডিং)",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldNeon
            )
        }
        if (pendingTxs.isEmpty()) {
            item { EmptyApprovalBox("কোনো পেন্ডিং ডিপোজিট বা উত্তোলন অনুরোধ নেই।") }
        } else {
            items(pendingTxs, key = { "tx_${it.id}" }) { tx ->
                val isWithdraw = tx.type == TxType.WITHDRAW.code
                ApprovalCard(
                    title = "${tx.playerName} — ${tx.note}",
                    subtitle = "UID: ${tx.playerUid} • নম্বর: ${tx.accountNumber}\nRef: ${tx.transactionId}",
                    amount = "৳${tx.amount}",
                    method = PaymentMethod.fromCode(tx.method),
                    onApprove = { onResolveTransaction(tx.id, true) },
                    onReject = { onResolveTransaction(tx.id, false) },
                    approveLabel = if (isWithdraw) "Mark Paid" else "Approve",
                    rejectLabel = if (isWithdraw) "Reject / Refund" else "Reject",
                    tagPrefix = "tx_${tx.id}"
                )
            }
        }
    }
}

@Composable
private fun ApprovalCard(
    title: String,
    subtitle: String,
    amount: String,
    method: PaymentMethod,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    approveLabel: String,
    rejectLabel: String,
    tagPrefix: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
        border = BorderStroke(1.dp, ArenaOutline),
        shape = MaterialTheme.shapes.medium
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    PaymentMethodBadge(method = method)
                    Text(
                        text = amount,
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = TrophyGold
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_reject"),
                    border = BorderStroke(1.dp, CrimsonAlert),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(rejectLabel, color = CrimsonAlert)
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_approve"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldContainer,
                        contentColor = EmeraldNeon
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(approveLabel)
                }
            }
        }
    }
}

@Composable
private fun EmptyApprovalBox(text: String) {
    Surface(
        color = ArenaSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ArenaOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldNeon)
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PublishWinnerAndRoomTab(
    tournaments: List<TournamentEntity>,
    onPublish: (
        tournamentId: Long,
        winnerUid: String,
        kills: Int,
        prizeAmount: Int,
        roomId: String,
        roomPassword: String,
        status: TournamentStatus
    ) -> Unit
) {
    var selectedMatchId by remember(tournaments) {
        mutableStateOf(tournaments.firstOrNull()?.id ?: 0L)
    }
    val selectedMatch = tournaments.firstOrNull { it.id == selectedMatchId } ?: tournaments.firstOrNull()

    var roomId by remember(selectedMatch?.id) { mutableStateOf(selectedMatch?.roomId ?: "") }
    var roomPassword by remember(selectedMatch?.id) { mutableStateOf(selectedMatch?.roomPassword ?: "") }
    var status by remember(selectedMatch?.id) {
        mutableStateOf(selectedMatch?.let { TournamentStatus.fromCode(it.status) } ?: TournamentStatus.UPCOMING)
    }
    var winnerUid by remember { mutableStateOf("") }
    var killsText by remember { mutableStateOf("0") }
    var prizeText by remember { mutableStateOf("0") }

    val isFreeStyle = selectedMatch?.category == MatchCategory.FREE_STYLE.code

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("ম্যাচ নির্বাচন করুন", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tournaments.forEach { t ->
                    FilterChip(
                        selected = t.id == selectedMatch?.id,
                        onClick = { selectedMatchId = t.id },
                        label = { Text(t.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlazeOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (selectedMatch != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                    border = BorderStroke(1.dp, ArenaOutline),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Publish Winner & Room Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = TrophyGold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = roomId,
                                onValueChange = { roomId = it },
                                label = { Text("Room ID") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = roomPassword,
                                onValueChange = { roomPassword = it },
                                label = { Text("Room Password") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TournamentStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = status == st,
                                    onClick = { status = st },
                                    label = { Text(st.labelBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlazeOrange,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = winnerUid,
                            onValueChange = { winnerUid = it.filter { c -> c.isDigit() } },
                            label = { Text("Winner Free Fire UID (ঐচ্ছিক, শুধু রুম আপডেট করলে খালি রাখুন)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = killsText,
                                onValueChange = { killsText = it.filter { c -> c.isDigit() } },
                                label = { Text("Kills") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = if (isFreeStyle) "0" else prizeText,
                                onValueChange = { if (!isFreeStyle) prizeText = it.filter { c -> c.isDigit() } },
                                enabled = !isFreeStyle,
                                label = { Text("Prize Amount (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (isFreeStyle) {
                            Text(
                                text = "FREE STYLE ম্যাচে কোনো পুরস্কার দেওয়া যাবে না।",
                                style = MaterialTheme.typography.bodySmall,
                                color = TrophyGold
                            )
                        }
                        Button(
                            onClick = {
                                onPublish(
                                    selectedMatch.id,
                                    winnerUid,
                                    killsText.toIntOrNull() ?: 0,
                                    if (isFreeStyle) 0 else (prizeText.toIntOrNull() ?: 0),
                                    roomId,
                                    roomPassword,
                                    status
                                )
                                winnerUid = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Publish Winner / Room")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateMatchAndPaymentTab(
    settings: AppSettingsEntity?,
    onUpdatePaymentNumbers: (String, String) -> Unit,
    onCreateTournament: (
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
    ) -> Unit
) {
    var bkashInput by remember(settings?.bkashMerchantNumber) {
        mutableStateOf(settings?.bkashMerchantNumber ?: "01755842910")
    }
    var nagadInput by remember(settings?.nagadMerchantNumber) {
        mutableStateOf(settings?.nagadMerchantNumber ?: "01844739205")
    }

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MatchCategory.PAID_TOURNAMENT) }
    var mode by remember { mutableStateOf(TournamentMode.SQUAD) }
    var mapName by remember { mutableStateOf("Bermuda") }
    var entryFee by remember { mutableStateOf("50") }
    var prizePool by remember { mutableStateOf("1000") }
    var perKill by remember { mutableStateOf("15") }
    var maxSlots by remember { mutableStateOf("48") }
    var scheduleText by remember { mutableStateOf("আজ রাত ১০:০০ টা") }
    var rulesText by remember { mutableStateOf("মোবাইল অনলি। হ্যাক বা টিম-আপ নিষিদ্ধ।") }
    val maps = listOf("Bermuda", "Purgatory", "Kalahari", "Nexterra", "Bermuda CS")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Payment Information Section (from HTML Admin Panel)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                border = BorderStroke(1.dp, ArenaOutline),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Payments, contentDescription = null, tint = EmeraldNeon)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Payment Information (bKash / Nagad)", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = bkashInput,
                        onValueChange = { bkashInput = it.filter { c -> c.isDigit() }.take(11) },
                        label = { Text("bKash Merchant/Payment Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nagadInput,
                        onValueChange = { nagadInput = it.filter { c -> c.isDigit() }.take(11) },
                        label = { Text("Nagad Merchant/Payment Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdatePaymentNumbers(bkashInput, nagadInput) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldContainer,
                            contentColor = EmeraldNeon
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Payment Info")
                    }
                }
            }
        }

        // Create New Match Section
        item {
            Text("Create New Match", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
        }
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Match Name (যেমন: Solo Battle)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_tour_title")
            )
        }
        item {
            Text(text = "Match Category", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            category = cat
                            if (cat == MatchCategory.FREE_STYLE) {
                                entryFee = "0"
                                prizePool = "0"
                                perKill = "0"
                            } else if (cat == MatchCategory.FREE_TOURNAMENT) {
                                entryFee = "0"
                            }
                        },
                        label = { Text(cat.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlazeOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Text(
                text = "FREE STYLE-এ এন্ট্রি ফি ও পুরস্কার স্বয়ংক্রিয়ভাবে শূন্য থাকবে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Text(text = "গেম মোড", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TournamentMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.labelBn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlazeOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
        item {
            Text(text = "ম্যাপ", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                maps.forEach { map ->
                    FilterChip(
                        selected = mapName == map,
                        onClick = { mapName = map },
                        label = { Text(map) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldContainer,
                            selectedLabelColor = EmeraldNeon
                        )
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                    enabled = category == MatchCategory.PAID_TOURNAMENT,
                    label = { Text("Entry Fee (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it.filter { c -> c.isDigit() } },
                    enabled = category != MatchCategory.FREE_STYLE,
                    label = { Text("Prize Money (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = perKill,
                    onValueChange = { perKill = it.filter { c -> c.isDigit() } },
                    enabled = category != MatchCategory.FREE_STYLE,
                    label = { Text("প্রতি কিল (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxSlots,
                    onValueChange = { maxSlots = it.filter { c -> c.isDigit() } },
                    label = { Text("Max Players") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            OutlinedTextField(
                value = scheduleText,
                onValueChange = { scheduleText = it },
                label = { Text("Match Date & Time") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = rulesText,
                onValueChange = { rulesText = it },
                label = { Text("নিয়মাবলি") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(
                onClick = {
                    onCreateTournament(
                        title,
                        category,
                        mode,
                        mapName,
                        entryFee.toIntOrNull() ?: 0,
                        prizePool.toIntOrNull() ?: 0,
                        perKill.toIntOrNull() ?: 0,
                        maxSlots.toIntOrNull() ?: 48,
                        scheduleText,
                        rulesText
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("create_tournament_submit"),
                colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Filled.AddCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Match", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
