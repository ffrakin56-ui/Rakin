package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.CategoryBadge
import com.example.ui.components.JoinTournamentSheet
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.RoomCredentialsCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(
    tournament: TournamentEntity,
    registrations: List<RegistrationEntity>,
    profile: PlayerProfileEntity?,
    settings: AppSettingsEntity?,
    onBack: () -> Unit,
    onGoToProfile: () -> Unit,
    onCopied: (String) -> Unit,
    onJoinFree: (ign: String, teamName: String, onDone: () -> Unit) -> Unit,
    onJoinWallet: (ign: String, teamName: String, onDone: () -> Unit) -> Unit,
    onJoinMfs: (ign: String, teamName: String, method: PaymentMethod, sender: String, trxId: String, onDone: () -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)

    var showJoinSheet by remember { mutableStateOf(false) }
    val activeRegistration = profile?.let { activeUser ->
        registrations.firstOrNull {
            it.ffUid == activeUser.ffUid && it.paymentStatus != PaymentStatus.REJECTED.code
        }
    }
    val category = MatchCategory.fromCode(tournament.category)
    val mode = TournamentMode.fromCode(tournament.mode)
    val status = TournamentStatus.fromCode(tournament.status)
    val mapDrawable = if (mode == TournamentMode.CLASH_SQUAD) {
        R.drawable.img_map_clash_squad_1797092454816
    } else {
        R.drawable.img_map_bermuda_1797092456520
    }

    Scaffold(
        containerColor = ArenaObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ম্যাচ বিস্তারিত",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "পেছনে যান"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ArenaObsidian,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (activeRegistration == null && status != TournamentStatus.COMPLETED && tournament.filledSlots < tournament.maxSlots) {
                Surface(
                    color = ArenaSurface,
                    border = BorderStroke(1.dp, ArenaOutline)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profile == null) {
                            Button(
                                onClick = onGoToProfile,
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(imageVector = Icons.Filled.Person, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("জয়েন করতে আগে Profile লগইন করুন", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Button(
                                onClick = { showJoinSheet = true },
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("open_join_sheet_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (tournament.entryFee == 0) EmeraldNeon else BlazeOrange,
                                    contentColor = if (tournament.entryFee == 0) Color(0xFF002116) else Color.White
                                ),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(imageVector = Icons.Filled.SportsEsports, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (tournament.entryFee == 0) {
                                        "ফ্রিতে জয়েন করুন"
                                    } else {
                                        "জয়েন ও পেমেন্ট করুন • ৳${tournament.entryFee}"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                        border = BorderStroke(1.dp, ArenaOutline)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                        ) {
                            Image(
                                painter = painterResource(id = mapDrawable),
                                contentDescription = tournament.mapName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ArenaSurfaceElevated)
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CategoryBadge(category = category)
                                    StatusPill(
                                        text = "${mode.labelBn} • ${tournament.mapName}",
                                        containerColor = Color.Black.copy(alpha = 0.7f),
                                        contentColor = Color.White
                                    )
                                }
                                StatusPill(
                                    text = status.labelBn,
                                    containerColor = if (status == TournamentStatus.LIVE) CrimsonContainer else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (status == TournamentStatus.LIVE) CrimsonAlert else BlazeOrange
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = tournament.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = TrophyGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${tournament.scheduleText} • স্লট ${tournament.filledSlots}/${tournament.maxSlots}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TrophyGold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    RoomCredentialsCard(
                        tournament = tournament,
                        registration = activeRegistration,
                        onCopied = onCopied
                    )
                }

                if (category != MatchCategory.FREE_STYLE) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                            border = BorderStroke(1.dp, ArenaOutline),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = TrophyGold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "পুরস্কার বণ্টন (মোট ৳${tournament.prizePool})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PrizeChip("১ম (Booyah)", "৳${tournament.firstPrize}", TrophyGold, Modifier.weight(1f))
                                    PrizeChip("২য় স্থান", "৳${tournament.secondPrize}", Color(0xFFD0D8E8), Modifier.weight(1f))
                                    if (tournament.thirdPrize > 0) {
                                        PrizeChip("৩য় স্থান", "৳${tournament.thirdPrize}", Color(0xFFE08C5A), Modifier.weight(1f))
                                    }
                                    PrizeChip(
                                        "প্রতি কিল",
                                        if (tournament.perKillReward > 0) "৳${tournament.perKillReward}" else "—",
                                        EmeraldNeon,
                                        Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                        border = BorderStroke(1.dp, ArenaOutline),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Gavel,
                                    contentDescription = null,
                                    tint = BlazeOrange
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ম্যাচের নিয়মাবলি",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = tournament.rulesText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = EmeraldNeon
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "নিবন্ধিত প্লেয়ার (${registrations.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (registrations.isEmpty()) {
                    item {
                        Surface(
                            color = ArenaSurfaceElevated,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ArenaOutline)
                        ) {
                            Text(
                                text = "এখনও কোনো প্লেয়ারের এন্ট্রি রেকর্ড নেই। প্রথম স্লট বুক করুন!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(registrations, key = { it.id }) { reg ->
                        val payStatus = PaymentStatus.fromCode(reg.paymentStatus)
                        Surface(
                            color = ArenaSurfaceElevated,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ArenaOutline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${reg.slotNumber} • ${reg.ffIgn}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "UID: ${reg.ffUid} • ${reg.transactionId}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PaymentMethodBadge(PaymentMethod.fromCode(reg.paymentMethod))
                                    StatusPill(
                                        text = payStatus.labelBn,
                                        containerColor = when (payStatus) {
                                            PaymentStatus.CONFIRMED -> EmeraldContainer
                                            PaymentStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
                                            PaymentStatus.REJECTED -> CrimsonContainer
                                        },
                                        contentColor = when (payStatus) {
                                            PaymentStatus.CONFIRMED -> EmeraldNeon
                                            PaymentStatus.PENDING -> TrophyGold
                                            PaymentStatus.REJECTED -> CrimsonAlert
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJoinSheet && profile != null) {
        JoinTournamentSheet(
            tournament = tournament,
            profile = profile,
            settings = settings,
            onDismiss = { showJoinSheet = false },
            onCopied = onCopied,
            onJoinFree = { ign, team ->
                onJoinFree(ign, team) { showJoinSheet = false }
            },
            onJoinWallet = { ign, team ->
                onJoinWallet(ign, team) { showJoinSheet = false }
            },
            onJoinMfs = { ign, team, method, sender, trx ->
                onJoinMfs(ign, team, method, sender, trx) { showJoinSheet = false }
            }
        )
    }
}

@Composable
private fun PrizeChip(
    label: String,
    amount: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ArenaSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = amount,
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                maxLines = 1
            )
        }
    }
}
