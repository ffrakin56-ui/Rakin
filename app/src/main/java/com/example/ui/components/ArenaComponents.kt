package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettingsEntity
import com.example.data.MatchCategory
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.PlayerProfileEntity
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity
import com.example.data.TournamentMode
import com.example.data.TournamentStatus
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkContainer
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeContainer
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

val PracticeCyan = Color(0xFF00E5FF)
val PracticeCyanContainer = Color(0xFF062C38)

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun CategoryBadge(category: MatchCategory, modifier: Modifier = Modifier) {
    val (bg, fg) = when (category) {
        MatchCategory.FREE_STYLE -> PracticeCyanContainer to PracticeCyan
        MatchCategory.FREE_TOURNAMENT -> EmeraldContainer to EmeraldNeon
        MatchCategory.PAID_TOURNAMENT -> TrophyGoldContainer to TrophyGold
    }
    StatusPill(
        text = category.labelEn,
        containerColor = bg,
        contentColor = fg,
        modifier = modifier
    )
}

@Composable
fun PaymentMethodBadge(method: PaymentMethod, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (method) {
        PaymentMethod.BKASH -> Triple(BkashPinkContainer, BkashPink, "bKash")
        PaymentMethod.NAGAD -> Triple(NagadOrangeContainer, NagadOrange, "Nagad")
        PaymentMethod.WALLET -> Triple(EmeraldContainer, EmeraldNeon, "Wallet")
        PaymentMethod.FREE -> Triple(PracticeCyanContainer, PracticeCyan, "Free")
    }
    Surface(
        modifier = modifier.border(1.dp, fg.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    userRegistration: RegistrationEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = MatchCategory.fromCode(tournament.category)
    val mode = TournamentMode.fromCode(tournament.mode)
    val status = TournamentStatus.fromCode(tournament.status)
    val mapDrawable = if (mode == TournamentMode.CLASH_SQUAD) {
        R.drawable.img_map_clash_squad_1797092454816
    } else {
        R.drawable.img_map_bermuda_1797092456520
    }
    val progress = (tournament.filledSlots.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
        border = BorderStroke(
            width = 1.dp,
            color = if (status == TournamentStatus.LIVE) BlazeOrange.copy(alpha = 0.7f) else ArenaOutline
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Image(
                    painter = painterResource(id = mapDrawable),
                    contentDescription = "${tournament.mapName} ম্যাপ",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    ArenaSurfaceElevated.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CategoryBadge(category = category)
                        StatusPill(
                            text = mode.labelBn,
                            containerColor = Color.Black.copy(alpha = 0.65f),
                            contentColor = Color.White
                        )
                    }
                    when {
                        userRegistration != null -> {
                            val regStatus = PaymentStatus.fromCode(userRegistration.paymentStatus)
                            val pillColors = when (regStatus) {
                                PaymentStatus.CONFIRMED -> EmeraldContainer to EmeraldNeon
                                PaymentStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer to TrophyGold
                                PaymentStatus.REJECTED -> CrimsonContainer to CrimsonAlert
                            }
                            StatusPill(
                                text = "জয়েনড (${regStatus.labelBn})",
                                containerColor = pillColors.first,
                                contentColor = pillColors.second
                            )
                        }
                        status == TournamentStatus.LIVE -> {
                            StatusPill(
                                text = "● লাইভ ম্যাচ",
                                containerColor = CrimsonContainer,
                                contentColor = CrimsonAlert
                            )
                        }
                        status == TournamentStatus.COMPLETED -> {
                            StatusPill(
                                text = "সম্পন্ন",
                                containerColor = ArenaSurfaceHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = TrophyGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${tournament.scheduleText} • ${tournament.mapName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TrophyGold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMiniBox(
                        label = "পুরস্কার",
                        value = if (category == MatchCategory.FREE_STYLE) "Practice" else "৳${tournament.prizePool}",
                        accent = if (category == MatchCategory.FREE_STYLE) PracticeCyan else TrophyGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "প্রতি কিল",
                        value = if (tournament.perKillReward > 0) "৳${tournament.perKillReward}" else "—",
                        accent = EmeraldNeon,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBox(
                        label = "এন্ট্রি ফি",
                        value = if (tournament.entryFee == 0) "ফ্রি" else "৳${tournament.entryFee}",
                        accent = if (tournament.entryFee == 0) EmeraldNeon else BlazeOrange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "স্লট: ${tournament.filledSlots}/${tournament.maxSlots}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val left = (tournament.maxSlots - tournament.filledSlots).coerceAtLeast(0)
                    Text(
                        text = if (left > 0) "$left টি খালি" else "স্লট পূর্ণ",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (left > 0) EmeraldNeon else CrimsonAlert
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (progress >= 1f) CrimsonAlert else BlazeOrange,
                    trackColor = ArenaSurfaceHighest
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("tournament_action_${tournament.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userRegistration != null) EmeraldContainer else BlazeOrange,
                        contentColor = if (userRegistration != null) EmeraldNeon else Color.White
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = if (userRegistration != null) Icons.Filled.Key else Icons.Filled.SportsEsports,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            userRegistration != null -> "ম্যাচ ও রুম আইডি দেখুন"
                            tournament.filledSlots >= tournament.maxSlots -> "বিস্তারিত দেখুন (পূর্ণ)"
                            tournament.entryFee == 0 -> "ফ্রিতে জয়েন করুন"
                            else -> "জয়েন করুন • ৳${tournament.entryFee}"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RoomCredentialsCard(
    tournament: TournamentEntity,
    registration: RegistrationEntity?,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val isConfirmed = registration?.paymentStatus == PaymentStatus.CONFIRMED.code
    val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isConfirmed && hasRoom) EmeraldContainer.copy(alpha = 0.7f) else ArenaSurfaceElevated
        ),
        border = BorderStroke(
            1.dp,
            if (isConfirmed && hasRoom) EmeraldNeon.copy(alpha = 0.7f) else ArenaOutline
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isConfirmed && hasRoom) Icons.Filled.Key else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (isConfirmed && hasRoom) EmeraldNeon else TrophyGold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "কাস্টম রুম আইডি ও পাসওয়ার্ড",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            when {
                registration == null -> {
                    Text(
                        text = "রুম আইডি ও পাসওয়ার্ড দেখতে এই ম্যাচে জয়েন করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                registration.paymentStatus == PaymentStatus.PENDING.code -> {
                    Text(
                        text = "আপনার ${PaymentMethod.fromCode(registration.paymentMethod).labelBn} পেমেন্ট (TrxID: ${registration.transactionId}) যাচাইয়ের অপেক্ষায় রয়েছে। অ্যাডমিন কনফার্ম করলেই রুম আইডি আনলক হবে।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TrophyGold
                    )
                }
                registration.paymentStatus == PaymentStatus.REJECTED.code -> {
                    Text(
                        text = "আপনার পেমেন্ট যাচাইয়ে বাতিল হয়েছে।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrimsonAlert
                    )
                }
                !hasRoom -> {
                    Text(
                        text = "আপনার স্লট #${registration.slotNumber} নিশ্চিত! ম্যাচ শুরুর আগে অ্যাডমিন এখানে রুম আইডি ও পাসওয়ার্ড প্রকাশ করবেন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldNeon
                    )
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CopyValueBox(
                            label = "Room ID",
                            value = tournament.roomId,
                            onCopy = {
                                clipboard.setText(AnnotatedString(tournament.roomId))
                                onCopied("রুম আইডি কপি হয়েছে: ${tournament.roomId}")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CopyValueBox(
                            label = "Password",
                            value = tournament.roomPassword,
                            onCopy = {
                                clipboard.setText(AnnotatedString(tournament.roomPassword))
                                onCopied("পাসওয়ার্ড কপি হয়েছে: ${tournament.roomPassword}")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CopyValueBox(
    label: String,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onCopy),
        color = ArenaSurface,
        border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldNeon,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "$label কপি করুন",
                tint = EmeraldNeon,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun MfsSendMoneyGuideCard(
    method: PaymentMethod,
    receiverNumber: String,
    amount: Int,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val isBkash = method == PaymentMethod.BKASH
    val brandColor = if (isBkash) BkashPink else NagadOrange
    val brandContainer = if (isBkash) BkashPinkContainer else NagadOrangeContainer

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = brandContainer.copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.7f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBkash) "বিকাশ (bKash) সেন্ড মানি নির্দেশনা" else "নগদ (Nagad) সেন্ড মানি নির্দেশনা",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = brandColor
                )
                PaymentMethodBadge(method = method)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "১. আপনার ${method.labelBn} অ্যাপ থেকে নিচের নম্বরে ৳$amount Send Money করুন।\n২. টাকা পাঠানোর পর নিচে আপনার নম্বর এবং TrxID লিখে সাবমিট করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = ArenaSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, brandColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${method.labelBn} মার্চেন্ট/পেমেন্ট নম্বর",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = receiverNumber.ifBlank { "অ্যাডমিন নম্বর সেট করেনি" },
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = brandColor
                        )
                    }
                    if (receiverNumber.isNotBlank()) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(receiverNumber))
                                onCopied("${method.labelBn} নম্বর কপি হয়েছে: $receiverNumber")
                            },
                            modifier = Modifier.testTag("copy_mfs_number_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "নম্বর কপি করুন",
                                tint = brandColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinTournamentSheet(
    tournament: TournamentEntity,
    profile: PlayerProfileEntity,
    settings: AppSettingsEntity?,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit,
    onJoinFree: (ign: String, teamName: String) -> Unit,
    onJoinWallet: (ign: String, teamName: String) -> Unit,
    onJoinMfs: (ign: String, teamName: String, method: PaymentMethod, sender: String, trxId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val category = MatchCategory.fromCode(tournament.category)
    val mode = TournamentMode.fromCode(tournament.mode)
    val isPaid = category == MatchCategory.PAID_TOURNAMENT && tournament.entryFee > 0

    var ffIgn by remember { mutableStateOf(profile.ffIgn) }
    var teamName by remember { mutableStateOf(if (mode == TournamentMode.SOLO) "" else "Team ${profile.playerName}") }
    var selectedMethod by remember {
        mutableStateOf(
            if (!isPaid) PaymentMethod.FREE
            else if (profile.walletBalance >= tournament.entryFee) PaymentMethod.WALLET
            else PaymentMethod.BKASH
        )
    }
    var senderNumber by remember { mutableStateOf(profile.phoneNumber) }
    var trxId by remember { mutableStateOf("") }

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
                text = "ম্যাচে জয়েন করুন",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${tournament.title} • ${if (isPaid) "এন্ট্রি ফি ৳${tournament.entryFee}" else "ফ্রি এন্ট্রি"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPaid) TrophyGold else EmeraldNeon
            )
            Text(
                text = "লগইন প্লেয়ার: ${profile.playerName} (UID: ${profile.ffUid})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = ffIgn,
                onValueChange = { ffIgn = it },
                label = { Text("Free Fire In-Game Name (IGN)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("join_ign_input")
            )
            if (mode != TournamentMode.SOLO) {
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text("টিম / স্কোয়াডের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isPaid) {
                HorizontalDivider(color = ArenaOutline)
                Text(
                    text = "পেমেন্ট মাধ্যম নির্বাচন করুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MethodChoiceChip(
                        title = "বিকাশ",
                        subtitle = "Send Money",
                        selected = selectedMethod == PaymentMethod.BKASH,
                        accent = BkashPink,
                        onClick = { selectedMethod = PaymentMethod.BKASH },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_method_bkash")
                    )
                    MethodChoiceChip(
                        title = "নগদ",
                        subtitle = "Send Money",
                        selected = selectedMethod == PaymentMethod.NAGAD,
                        accent = NagadOrange,
                        onClick = { selectedMethod = PaymentMethod.NAGAD },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_method_nagad")
                    )
                    MethodChoiceChip(
                        title = "ওয়ালেট",
                        subtitle = "৳${profile.walletBalance}",
                        selected = selectedMethod == PaymentMethod.WALLET,
                        accent = EmeraldNeon,
                        onClick = { selectedMethod = PaymentMethod.WALLET },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_method_wallet")
                    )
                }

                if (selectedMethod == PaymentMethod.WALLET) {
                    val hasEnough = profile.walletBalance >= tournament.entryFee
                    Surface(
                        color = if (hasEnough) EmeraldContainer.copy(alpha = 0.6f) else CrimsonContainer.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, if (hasEnough) EmeraldNeon else CrimsonAlert)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = if (hasEnough) EmeraldNeon else CrimsonAlert
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (hasEnough) {
                                    "আপনার ওয়ালেটে ৳${profile.walletBalance} আছে। জয়েন করলেই তাৎক্ষণিক স্লট কনফার্ম হবে!"
                                } else {
                                    "আপনার ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই (প্রয়োজন ৳${tournament.entryFee})। বিকাশ বা নগদ বেছে নিন।"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    val receiver = if (selectedMethod == PaymentMethod.BKASH) {
                        settings?.bkashMerchantNumber ?: "01755842910"
                    } else {
                        settings?.nagadMerchantNumber ?: "01844739205"
                    }
                    MfsSendMoneyGuideCard(
                        method = selectedMethod,
                        receiverNumber = receiver,
                        amount = tournament.entryFee,
                        onCopied = onCopied
                    )
                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it.filter { ch -> ch.isDigit() }.take(11) },
                        label = { Text("আপনার ${selectedMethod.labelBn} নম্বর (01XXXXXXXXX)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_sender_phone_input")
                    )
                    OutlinedTextField(
                        value = trxId,
                        onValueChange = { trxId = it.uppercase() },
                        label = { Text("Transaction ID (TrxID)") },
                        placeholder = { Text("যেমন: BKA8X29L4M") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_trxid_input")
                    )
                }
            }

            Button(
                onClick = {
                    if (!isPaid) {
                        onJoinFree(ffIgn, teamName)
                    } else if (selectedMethod == PaymentMethod.WALLET) {
                        onJoinWallet(ffIgn, teamName)
                    } else {
                        onJoinMfs(ffIgn, teamName, selectedMethod, senderNumber, trxId)
                    }
                },
                enabled = !isPaid || selectedMethod != PaymentMethod.WALLET || profile.walletBalance >= tournament.entryFee,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_join_pay_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        !isPaid -> EmeraldNeon
                        selectedMethod == PaymentMethod.BKASH -> BkashPink
                        selectedMethod == PaymentMethod.NAGAD -> NagadOrange
                        else -> BlazeOrange
                    },
                    contentColor = if (!isPaid) Color(0xFF002116) else Color.White
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(imageVector = Icons.Filled.Verified, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        !isPaid -> "ফ্রিতে জয়েন কনফার্ম করুন"
                        selectedMethod == PaymentMethod.WALLET -> "ওয়ালেট থেকে ৳${tournament.entryFee} পেমেন্ট করুন"
                        else -> "${selectedMethod.labelBn} পেমেন্ট সাবমিট করুন"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun MethodChoiceChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.2f) else ArenaSurfaceElevated,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else ArenaOutline),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
