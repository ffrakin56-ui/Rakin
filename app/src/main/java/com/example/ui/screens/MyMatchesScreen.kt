package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PaymentMethod
import com.example.data.PaymentStatus
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.RoomCredentialsCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.TrophyGold

@Composable
fun MyMatchesScreen(
    registrations: List<RegistrationEntity>,
    tournaments: List<TournamentEntity>,
    onOpenTournament: (Long) -> Unit,
    onExploreTournaments: () -> Unit,
    onCopied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tournamentMap = tournaments.associateBy { it.id }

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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "আমার ম্যাচসমূহ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আপনার রেজিস্টার করা ম্যাচ, পেমেন্ট স্ট্যাটাস এবং রুম আইডি",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (registrations.isEmpty()) {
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
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = BlazeOrange,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "আপনি এখনও কোনো ম্যাচে জয়েন করেননি",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "টুর্নামেন্ট ট্যাব থেকে বিকাশ, নগদ বা ওয়ালেট দিয়ে পছন্দের ম্যাচে এন্ট্রি নিন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onExploreTournaments,
                                colors = ButtonDefaults.buttonColors(containerColor = BlazeOrange),
                                modifier = Modifier.testTag("explore_tournaments_button")
                            ) {
                                Text("টুর্নামেন্ট দেখুন")
                            }
                        }
                    }
                }
            } else {
                items(registrations, key = { it.id }) { reg ->
                    val tournament = tournamentMap[reg.tournamentId]
                    val payStatus = PaymentStatus.fromCode(reg.paymentStatus)
                    val method = PaymentMethod.fromCode(reg.paymentMethod)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                        border = BorderStroke(1.dp, ArenaOutline),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reg.tournamentTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "IGN: ${reg.ffIgn} • স্লট #${reg.slotNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PaymentMethodBadge(method = method)
                                    Text(
                                        text = "৳${reg.amountPaid} • ${reg.transactionId}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (reg.prizeWon > 0) {
                                    StatusPill(
                                        text = "জয়ী: ৳${reg.prizeWon}",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = TrophyGold
                                    )
                                }
                            }

                            if (tournament != null) {
                                RoomCredentialsCard(
                                    tournament = tournament,
                                    registration = reg,
                                    onCopied = onCopied
                                )
                                OutlinedButton(
                                    onClick = { onOpenTournament(tournament.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, ArenaOutline)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = TrophyGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ম্যাচ ও প্লেয়ার তালিকা দেখুন", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
