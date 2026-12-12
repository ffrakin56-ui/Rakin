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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProfileEntity
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TrophyGold

@Composable
fun ProfileAndHostScreen(
    activeProfile: PlayerProfileEntity?,
    allProfiles: List<PlayerProfileEntity>,
    pendingApprovalsCount: Int,
    joinedCount: Int,
    onSaveOrLogin: (name: String, ign: String, uid: String, phone: String) -> Unit,
    onLogout: () -> Unit,
    onOpenHostPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by remember { mutableStateOf("") }
    var ffIgn by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    LaunchedEffect(activeProfile) {
        if (activeProfile != null) {
            playerName = activeProfile.playerName
            ffIgn = activeProfile.ffIgn
            ffUid = activeProfile.ffUid
            phoneNumber = activeProfile.phoneNumber
        } else {
            playerName = ""
            ffIgn = ""
            ffUid = ""
            phoneNumber = ""
        }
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
            // Current Logged-In Player Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                    border = BorderStroke(1.dp, if (activeProfile != null) EmeraldNeon.copy(alpha = 0.5f) else ArenaOutline),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp),
                                border = BorderStroke(2.dp, BlazeOrange)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "প্লেয়ার প্রোফাইল",
                                        tint = BlazeOrange,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                if (activeProfile != null) {
                                    Text(
                                        text = activeProfile.playerName,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "${activeProfile.ffIgn} • UID: ${activeProfile.ffUid}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TrophyGold
                                    )
                                    Text(
                                        text = "Mobile: ${activeProfile.phoneNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.padding(top = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        MiniProfileStat(
                                            icon = Icons.Filled.SportsEsports,
                                            label = "ম্যাচ: $joinedCount",
                                            color = EmeraldNeon
                                        )
                                        MiniProfileStat(
                                            icon = Icons.Filled.EmojiEvents,
                                            label = "জয়: ৳${activeProfile.totalWinnings}",
                                            color = TrophyGold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "কেউ লগইন করেনি",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CrimsonAlert
                                    )
                                    Text(
                                        text = "নিচের ফর্মে তোমার নাম ও Free Fire UID দিয়ে লগইন করো।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (activeProfile != null) {
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("logout_player_button"),
                                border = BorderStroke(1.dp, CrimsonAlert),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Logout করুন", color = CrimsonAlert)
                            }
                        }
                    }
                }
            }

            // Player Save / Login Form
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
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = null,
                                tint = EmeraldNeon
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Player Profile (Save / Login)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "নিজের Free Fire UID দিয়ে প্রোফাইল তৈরি বা প্রবেশ করো। একই UID ব্যবহার করলে আগের ওয়ালেট ও ম্যাচের তথ্য ফিরে পাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = playerName,
                            onValueChange = { playerName = it },
                            label = { Text("Player Name (তোমার নাম)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ffIgn,
                            onValueChange = { ffIgn = it },
                            label = { Text("Free Fire In-Game Name (IGN)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ffUid,
                            onValueChange = { ffUid = it.filter { c -> c.isDigit() } },
                            label = { Text("Free Fire UID") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it.filter { c -> c.isDigit() }.take(11) },
                            label = { Text("Mobile Number (01XXXXXXXXX)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { onSaveOrLogin(playerName, ffIgn, ffUid, phoneNumber) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldContainer,
                                contentColor = EmeraldNeon
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(imageVector = Icons.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save / Login", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (allProfiles.isNotEmpty()) {
                item {
                    Text(
                        text = "সেভ করা প্লেয়ার অ্যাকাউন্ট (${allProfiles.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(allProfiles, key = { it.ffUid }) { saved ->
                    Surface(
                        color = ArenaSurfaceElevated,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            1.dp,
                            if (saved.ffUid == activeProfile?.ffUid) EmeraldNeon else ArenaOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "${saved.playerName} (${saved.ffIgn})", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "UID: ${saved.ffUid} • ব্যালেন্স ৳${saved.walletBalance}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TrophyGold
                                )
                            }
                            if (saved.ffUid != activeProfile?.ffUid) {
                                TextButton(
                                    onClick = {
                                        onSaveOrLogin(saved.playerName, saved.ffIgn, saved.ffUid, saved.phoneNumber)
                                    }
                                ) {
                                    Text("Switch", color = EmeraldNeon)
                                }
                            } else {
                                Text("সক্রিয়", style = MaterialTheme.typography.labelMedium, color = EmeraldNeon)
                            }
                        }
                    }
                }
            }

            // Admin Panel Entry Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, BlazeOrange),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = BlazeOrange
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Admin Panel (হোস্ট প্যানেল)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (pendingApprovalsCount > 0) {
                                Surface(
                                    color = BkashPink,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "$pendingApprovalsCount টি পেন্ডিং",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "ম্যাচ তৈরি, bKash/Nagad নম্বর সেটআপ, পেমেন্ট অনুমোদন, Room ID/Password এবং Winner প্রকাশ করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenHostPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_host_panel_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BlazeOrange,
                                contentColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text("Admin Panel খুলুন", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniProfileStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = RajdhaniFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}
