package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettingsEntity
import com.example.data.PaymentMethod
import com.example.data.PlayerProfileEntity
import com.example.data.TxStatus
import com.example.data.TxType
import com.example.data.WalletTransactionEntity
import com.example.ui.components.MethodChoiceChip
import com.example.ui.components.MfsSendMoneyGuideCard
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    profile: PlayerProfileEntity?,
    settings: AppSettingsEntity?,
    transactions: List<WalletTransactionEntity>,
    onGoToProfile: () -> Unit,
    onCopied: (String) -> Unit,
    onSubmitDeposit: (method: PaymentMethod, amount: Int, sender: String, trxId: String, onDone: () -> Unit) -> Unit,
    onSubmitWithdraw: (method: PaymentMethod, amount: Int, receiver: String, onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDepositSheet by remember { mutableStateOf(false) }
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var selectedTypeFilter by remember { mutableStateOf<TxType?>(null) }

    val filteredTx = remember(transactions, selectedTypeFilter) {
        if (selectedTypeFilter == null) transactions
        else transactions.filter { it.type == selectedTypeFilter?.code }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (profile == null) {
                item {
                    Surface(
                        color = ArenaSurfaceElevated,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, ArenaOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = BlazeOrange,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "ওয়ালেট দেখতে আগে লগইন করুন",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Profile ট্যাবে আপনার নাম, Free Fire UID ও মোবাইল নম্বর দিয়ে লগইন করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onGoToProfile,
                                colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange)
                            ) {
                                Text("Profile-এ যান")
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            EmeraldContainer.copy(alpha = 0.9f),
                                            ArenaSurfaceElevated
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${profile.playerName} • ওয়ালেট ব্যালেন্স",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "৳${profile.walletBalance}",
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = EmeraldNeon
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = "মোট পুরস্কার জয়",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TrophyGold
                                            )
                                            Text(
                                                text = "৳${profile.totalWinnings}",
                                                fontFamily = RajdhaniFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = TrophyGold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { showDepositSheet = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("wallet_deposit_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BkashPink,
                                            contentColor = Color.White
                                        ),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AddCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("টাকা যোগ করুন")
                                    }
                                    OutlinedButton(
                                        onClick = { showWithdrawSheet = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("wallet_withdraw_button"),
                                        border = BorderStroke(1.dp, NagadOrange),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowUpward,
                                            contentDescription = null,
                                            tint = NagadOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("উত্তোলন", color = NagadOrange)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = ArenaSurfaceElevated,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, ArenaOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = TrophyGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.local_ledger_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "লেনদেনের ইতিহাস",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedTypeFilter == null,
                                onClick = { selectedTypeFilter = null },
                                label = { Text("সব") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BlazeOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                            TxType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedTypeFilter == type,
                                    onClick = { selectedTypeFilter = type },
                                    label = { Text(type.labelBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlazeOrange,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                if (filteredTx.isEmpty()) {
                    item {
                        Surface(
                            color = ArenaSurfaceElevated,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ArenaOutline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "কোনো লেনদেন পাওয়া যায়নি",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                } else {
                    items(filteredTx, key = { it.id }) { tx ->
                        TransactionRowCard(tx = tx)
                    }
                }
            }
        }
    }

    if (showDepositSheet && profile != null) {
        DepositBottomSheet(
            profile = profile,
            settings = settings,
            onDismiss = { showDepositSheet = false },
            onCopied = onCopied,
            onSubmit = { method, amount, sender, trxId ->
                onSubmitDeposit(method, amount, sender, trxId) { showDepositSheet = false }
            }
        )
    }

    if (showWithdrawSheet && profile != null) {
        WithdrawBottomSheet(
            profile = profile,
            onDismiss = { showWithdrawSheet = false },
            onSubmit = { method, amount, receiver ->
                onSubmitWithdraw(method, amount, receiver) { showWithdrawSheet = false }
            }
        )
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransactionEntity) {
    val type = TxType.fromCode(tx.type)
    val method = PaymentMethod.fromCode(tx.method)
    val status = TxStatus.fromCode(tx.status)
    val isCredit = type == TxType.DEPOSIT || type == TxType.PRIZE
    val dateStr = remember(tx.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.createdAt))
    }

    Surface(
        color = ArenaSurfaceElevated,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ArenaOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isCredit) EmeraldContainer else CrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (type) {
                                TxType.DEPOSIT -> Icons.Filled.ArrowDownward
                                TxType.PRIZE -> Icons.Filled.EmojiEvents
                                TxType.WITHDRAW -> Icons.Filled.ArrowUpward
                                TxType.ENTRY_FEE -> Icons.Filled.AccountBalanceWallet
                            },
                            contentDescription = null,
                            tint = if (isCredit) EmeraldNeon else CrimsonAlert,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMethodBadge(method = method)
                        Text(
                            text = tx.transactionId,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$dateStr • ${tx.accountNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${if (isCredit) "+" else "-"}৳${tx.amount}",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isCredit) EmeraldNeon else BlazeOrange
                )
                StatusPill(
                    text = status.labelBn,
                    containerColor = when (status) {
                        TxStatus.APPROVED -> EmeraldContainer
                        TxStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
                        TxStatus.REJECTED -> CrimsonContainer
                    },
                    contentColor = when (status) {
                        TxStatus.APPROVED -> EmeraldNeon
                        TxStatus.PENDING -> TrophyGold
                        TxStatus.REJECTED -> CrimsonAlert
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositBottomSheet(
    profile: PlayerProfileEntity,
    settings: AppSettingsEntity?,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit,
    onSubmit: (PaymentMethod, Int, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var method by remember { mutableStateOf(PaymentMethod.BKASH) }
    var amountText by remember { mutableStateOf("100") }
    var senderNumber by remember { mutableStateOf(profile.phoneNumber) }
    var trxId by remember { mutableStateOf("") }
    val presets = listOf(50, 100, 200, 500, 1000)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArenaSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ওয়ালেটে টাকা যোগ করুন",
                style = MaterialTheme.typography.headlineSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MethodChoiceChip(
                    title = "বিকাশ (bKash)",
                    subtitle = "Send Money",
                    selected = method == PaymentMethod.BKASH,
                    accent = BkashPink,
                    onClick = { method = PaymentMethod.BKASH },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deposit_method_bkash")
                )
                MethodChoiceChip(
                    title = "নগদ (Nagad)",
                    subtitle = "Send Money",
                    selected = method == PaymentMethod.NAGAD,
                    accent = NagadOrange,
                    onClick = { method = PaymentMethod.NAGAD },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deposit_method_nagad")
                )
            }

            val parsedAmount = amountText.toIntOrNull() ?: 0
            val receiverNumber = if (method == PaymentMethod.BKASH) {
                settings?.bkashMerchantNumber ?: "01755842910"
            } else {
                settings?.nagadMerchantNumber ?: "01844739205"
            }
            MfsSendMoneyGuideCard(
                method = method,
                receiverNumber = receiverNumber,
                amount = parsedAmount.coerceAtLeast(20),
                onCopied = onCopied
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    val selected = amountText == preset.toString()
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { amountText = preset.toString() },
                        color = if (selected) BlazeOrange else ArenaSurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) BlazeOrange else ArenaOutline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "৳$preset",
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("টাকার পরিমাণ (সর্বনিম্ন ৳২০)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_amount_input")
            )
            OutlinedTextField(
                value = senderNumber,
                onValueChange = { senderNumber = it.filter { ch -> ch.isDigit() }.take(11) },
                label = { Text("আপনার ${method.labelBn} নম্বর") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_sender_input")
            )
            OutlinedTextField(
                value = trxId,
                onValueChange = { trxId = it.uppercase() },
                label = { Text("Transaction ID (TrxID)") },
                placeholder = { Text("যেমন: NGD7K92M1P") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_trxid_input")
            )

            Button(
                onClick = { onSubmit(method, parsedAmount, senderNumber, trxId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_deposit_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (method == PaymentMethod.BKASH) BkashPink else NagadOrange,
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text("ডিপোজিট সাবমিট করুন", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WithdrawBottomSheet(
    profile: PlayerProfileEntity,
    onDismiss: () -> Unit,
    onSubmit: (PaymentMethod, Int, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var method by remember { mutableStateOf(PaymentMethod.NAGAD) }
    var amountText by remember { mutableStateOf("100") }
    var receiverNumber by remember { mutableStateOf(profile.phoneNumber) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArenaSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "জয়ের টাকা উত্তোলন (Withdraw)",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "বর্তমান ব্যালেন্স: ৳${profile.walletBalance} (সর্বনিম্ন উত্তোলন ৳৫০)",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldNeon
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MethodChoiceChip(
                    title = "বিকাশ (bKash)",
                    subtitle = "Personal",
                    selected = method == PaymentMethod.BKASH,
                    accent = BkashPink,
                    onClick = { method = PaymentMethod.BKASH },
                    modifier = Modifier.weight(1f)
                )
                MethodChoiceChip(
                    title = "নগদ (Nagad)",
                    subtitle = "Personal",
                    selected = method == PaymentMethod.NAGAD,
                    accent = NagadOrange,
                    onClick = { method = PaymentMethod.NAGAD },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("উত্তোলনের পরিমাণ (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_amount_input")
            )
            OutlinedTextField(
                value = receiverNumber,
                onValueChange = { receiverNumber = it.filter { ch -> ch.isDigit() }.take(11) },
                label = { Text("প্রাপকের ${method.labelBn} নম্বর") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_number_input")
            )

            Button(
                onClick = { onSubmit(method, amountText.toIntOrNull() ?: 0, receiverNumber) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_withdraw_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (method == PaymentMethod.BKASH) BkashPink else NagadOrange,
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text("উত্তোলন অনুরোধ পাঠান", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
