package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MatchCategory
import com.example.data.PaymentStatus
import com.example.data.TournamentEntity
import com.example.data.TournamentMode
import com.example.ui.ArenaUiState
import com.example.ui.components.PracticeCyan
import com.example.ui.components.TournamentCard
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold

@Composable
fun TournamentsScreen(
    state: ArenaUiState,
    onSelectCategory: (MatchCategory?) -> Unit,
    onSelectMode: (TournamentMode?) -> Unit,
    onTournamentClick: (TournamentEntity) -> Unit,
    onWalletQuickClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeRegsByTournament = state.userRegistrations
        .filter { it.paymentStatus != PaymentStatus.REJECTED.code }
        .associateBy { it.tournamentId }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 660.dp

        if (isWide) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(2) }) {
                    HeroArenaHeader(
                        state = state,
                        onSelectCategory = onSelectCategory,
                        onSelectMode = onSelectMode,
                        onWalletQuickClick = onWalletQuickClick
                    )
                }
                if (state.tournaments.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        EmptyTournamentsState()
                    }
                } else {
                    items(state.tournaments, key = { it.id }) { tournament ->
                        TournamentCard(
                            tournament = tournament,
                            userRegistration = activeRegsByTournament[tournament.id],
                            onClick = { onTournamentClick(tournament) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    HeroArenaHeader(
                        state = state,
                        onSelectCategory = onSelectCategory,
                        onSelectMode = onSelectMode,
                        onWalletQuickClick = onWalletQuickClick
                    )
                }
                if (state.tournaments.isEmpty()) {
                    item { EmptyTournamentsState() }
                } else {
                    items(state.tournaments, key = { it.id }) { tournament ->
                        TournamentCard(
                            tournament = tournament,
                            userRegistration = activeRegsByTournament[tournament.id],
                            onClick = { onTournamentClick(tournament) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroArenaHeader(
    state: ArenaUiState,
    onSelectCategory: (MatchCategory?) -> Unit,
    onSelectMode: (TournamentMode?) -> Unit,
    onWalletQuickClick: () -> Unit
) {
    var showGuide by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Top Brand Bar + Wallet Quick Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RAKIN ESPORTS",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BlazeOrange
                )
                Text(
                    text = state.activeProfile?.let { "${it.playerName} • UID: ${it.ffUid}" }
                        ?: "লগইন করতে Profile ট্যাবে যান",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onWalletQuickClick)
                    .testTag("header_wallet_pill"),
                color = EmeraldContainer,
                border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "ওয়ালেট ব্যালেন্স",
                        tint = EmeraldNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "৳${state.activeProfile?.walletBalance ?: 0}",
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldNeon
                    )
                }
            }
        }

        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(MaterialTheme.shapes.large)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_arena_1797092457138),
                contentDescription = "ফ্রি ফায়ার কমিউনিটি টুর্নামেন্ট ব্যানার",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ArenaObsidian.copy(alpha = 0.92f),
                                ArenaObsidian.copy(alpha = 0.55f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = BlazeOrange.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, BlazeOrange),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = TrophyGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Free Fire Community Tournament",
                            style = MaterialTheme.typography.labelMedium,
                            color = TrophyGold
                        )
                    }
                }
                Text(
                    text = "তোমার পছন্দের ম্যাচে অংশগ্রহণ করো",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = BkashPink, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "bKash",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(color = NagadOrange, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "Nagad",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Expandable How-to-Play & Categories Guide
        Surface(
            color = ArenaSurfaceElevated,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, ArenaOutline),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { showGuide = !showGuide }
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.HelpOutline,
                            contentDescription = null,
                            tint = PracticeCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ম্যাচের বিভাগ ও খেলার নিয়ম দেখুন",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = if (showGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AnimatedVisibility(visible = showGuide) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "• FREE STYLE — শুধু অনুশীলন ও বিনোদন। কোনো টাকা বা পুরস্কার নেই।",
                            style = MaterialTheme.typography.bodySmall,
                            color = PracticeCyan
                        )
                        Text(
                            text = "• FREE TOURNAMENT — বিনা এন্ট্রি ফিতে প্রতিযোগিতা।",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldNeon
                        )
                        Text(
                            text = "• PAID TOURNAMENT — নির্ধারিত এন্ট্রি ফি ও পুরস্কার (bKash/Nagad/Wallet)।",
                            style = MaterialTheme.typography.bodySmall,
                            color = TrophyGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "১. Profile থেকে UID দিয়ে লগইন করো → ২. ম্যাচ বেছে Join করো → ৩. অনুমোদিত হলে Room ID ও Password পাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Category Filters (FREE STYLE, FREE TOURNAMENT, PAID TOURNAMENT)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selectedCategoryFilter == null,
                onClick = { onSelectCategory(null) },
                label = { Text("সব বিভাগ") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BlazeOrange,
                    selectedLabelColor = Color.White
                )
            )
            MatchCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.selectedCategoryFilter == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.labelEn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = when (cat) {
                            MatchCategory.FREE_STYLE -> PracticeCyan
                            MatchCategory.FREE_TOURNAMENT -> EmeraldNeon
                            MatchCategory.PAID_TOURNAMENT -> TrophyGold
                        },
                        selectedLabelColor = Color(0xFF061321)
                    )
                )
            }
        }

        // Mode Filters (Solo, Duo, Squad, Clash Squad)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selectedModeFilter == null,
                onClick = { onSelectMode(null) },
                label = { Text("সব মোড") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BlazeOrange,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_all")
            )
            TournamentMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.selectedModeFilter == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.labelBn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BlazeOrange,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_${mode.code.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun EmptyTournamentsState() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ArenaSurfaceElevated,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ArenaOutline)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = null,
                tint = BlazeOrange,
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = "এই বিভাগে কোনো ম্যাচ নেই",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "অন্য বিভাগ বা মোড দেখুন অথবা Admin Panel থেকে নতুন ম্যাচ তৈরি করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
