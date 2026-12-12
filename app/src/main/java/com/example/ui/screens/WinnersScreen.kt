package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WinnerEntity
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WinnersScreen(
    winners: List<WinnerEntity>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "টুর্নামেন্ট বিজয়ীরা (Winners)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "RAKIN ESPORTS এর সাম্প্রতিক চ্যাম্পিয়ন ও পুরস্কার প্রাপ্ত প্লেয়ার",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (winners.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = TrophyGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "এখনো কোনো Winner প্রকাশ করা হয়নি",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "অ্যাডমিন প্যানেল থেকে ম্যাচের বিজয়ী প্রকাশ করলে এখানে দেখা যাবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(winners, key = { _, w -> w.id }) { index, winner ->
                    val dateStr = remember(winner.createdAt) {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(winner.createdAt))
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                        border = BorderStroke(
                            1.dp,
                            if (index == 0) TrophyGold.copy(alpha = 0.7f) else ArenaOutline
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = TrophyGoldContainer,
                                    shape = CircleShape,
                                    border = BorderStroke(1.5.dp, TrophyGold),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = "বিজয়ী ট্রফি",
                                            tint = TrophyGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = winner.tournamentTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TrophyGold
                                    )
                                    Text(
                                        text = winner.playerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "UID: ${winner.ffUid} • $dateStr",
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
                                    text = if (winner.prizeAmount > 0) "৳${winner.prizeAmount}" else "Booyah",
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EmeraldNeon
                                )
                                if (winner.kills > 0) {
                                    StatusPill(
                                        text = "${winner.kills} Kills",
                                        containerColor = EmeraldContainer,
                                        contentColor = EmeraldNeon
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
