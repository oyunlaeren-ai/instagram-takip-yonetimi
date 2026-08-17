package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.GroupRemove
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.RelationshipEventEntity
import com.example.data.local.entities.UserAccountEntity
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.RelationshipTab
import com.example.domain.model.SyncState
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoDarkCard2
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoGreenText
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoNeutralText
import com.example.ui.theme.BentoOrange
import com.example.ui.theme.BentoOrangeText
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.BentoRose
import com.example.ui.theme.BentoRoseText
import com.example.ui.theme.IgBlue
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgOrange
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgPurple
import com.example.ui.theme.IgRed
import com.example.ui.viewmodel.MainScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    account: UserAccountEntity?,
    allAccounts: List<UserAccountEntity>,
    metrics: DashboardMetrics,
    events: List<RelationshipEventEntity>,
    syncState: SyncState,
    onTabSelected: (RelationshipTab) -> Unit,
    onNavigateScreen: (MainScreen) -> Unit,
    onSyncClick: () -> Unit,
    onImportClick: () -> Unit,
    onSwitchAccount: (Long) -> Unit,
    onEventUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()
    var showAccountMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Top Profile & Sync Hero Cell
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoBlue
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { if (allAccounts.size > 1) showAccountMenu = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Avatar Monogram
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isDark) IgPurple.copy(alpha = 0.3f) else IgPink.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (account?.username?.take(1) ?: "I").uppercase(Locale.getDefault()),
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = if (isDark) IgPink else BentoPrimaryBlue
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (account != null) "@${account.username}" else "Instagram Bağlı",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoBlueText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Doğrulanmış Bağlantı",
                                    tint = IgEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            val syncTimeText = if (metrics.lastSyncTimestamp > 0) {
                                val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("tr"))
                                "Son senkronizasyon: ${sdf.format(Date(metrics.lastSyncTimestamp))}"
                            } else {
                                "Son senkronizasyon: Henüz yapılmadı"
                            }

                            Text(
                                text = syncTimeText,
                                fontSize = 11.sp,
                                color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else BentoBlueText.copy(alpha = 0.7f)
                            )
                        }

                        if (allAccounts.size > 1) {
                            DropdownMenu(
                                expanded = showAccountMenu,
                                onDismissRequest = { showAccountMenu = false }
                            ) {
                                allAccounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = { Text("@${acc.username}${if (acc.id == account?.id) " (Aktif)" else ""}") },
                                        onClick = {
                                            showAccountMenu = false
                                            onSwitchAccount(acc.id)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onSyncClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) IgPink else BentoPrimaryBlue
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("btn_sync_now")
                    ) {
                        if (syncState is SyncState.Syncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yenileniyor", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Senkronize Et", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // If sync message active
                if (syncState is SyncState.Syncing) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = syncState.message,
                        fontSize = 11.sp,
                        color = if (isDark) IgPink else BentoPrimaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Quick Action Shortcuts Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onImportClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_quick_import")
            ) {
                Icon(imageVector = Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Veri Aktar", fontSize = 12.sp, maxLines = 1)
            }

            OutlinedButton(
                onClick = { onNavigateScreen(MainScreen.TAGS_LISTS) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Label, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Listeler & Tag", fontSize = 12.sp, maxLines = 1)
            }
        }

        // Section Title: Temel Metrikler
        Text(
            text = "GERÇEK HESAP METRİKLERİ",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 6 Main Metric Cards Bento Grid (2x3 Layout)

        // Row 1: Takipçiler & Takip Edilenler
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Takipçiler",
                value = metrics.followerCount.toString(),
                subtitle = "Seni takip eden toplam hesap",
                icon = Icons.Default.Groups,
                accentColor = IgPurple,
                containerColor = BentoPurple,
                contentColor = BentoPurpleText,
                badgeText = if (metrics.weeklyNetChange != 0) "${if (metrics.weeklyNetChange > 0) "+" else ""}${metrics.weeklyNetChange}" else null,
                badgePositive = metrics.weeklyNetChange >= 0,
                onClick = { onTabSelected(RelationshipTab.FANS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_followers")
            )

            MetricCard(
                title = "Takip Edilenler",
                value = metrics.followingCount.toString(),
                subtitle = "Senin takip ettiğin toplam hesap",
                icon = Icons.Default.Person,
                accentColor = IgBlue,
                containerColor = BentoBlue,
                contentColor = BentoBlueText,
                badgeText = null,
                badgePositive = true,
                onClick = { onTabSelected(RelationshipTab.FOLLOWING) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_following")
            )
        }

        // Row 2: Geri Takip Etmeyenler & Karşılıklı Takip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Geri Takip Etmeyen",
                value = metrics.notFollowingBackCount.toString(),
                subtitle = "Sen takip ediyorsun, dönmüyorlar",
                icon = Icons.Default.PersonRemove,
                accentColor = IgRed,
                containerColor = BentoRose,
                contentColor = BentoRoseText,
                badgeText = if (metrics.notFollowingBackCount > 0) "${metrics.notFollowingBackCount} Hesap" else null,
                badgePositive = false,
                onClick = { onTabSelected(RelationshipTab.NOT_FOLLOWING_BACK) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_not_following_back")
            )

            MetricCard(
                title = "Karşılıklı Takip",
                value = metrics.mutualCount.toString(),
                subtitle = "Oran: %${metrics.mutualRatioPercent}",
                icon = Icons.Default.Repeat,
                accentColor = IgEmerald,
                containerColor = BentoGreen,
                contentColor = BentoGreenText,
                badgeText = "%${metrics.mutualRatioPercent}",
                badgePositive = true,
                onClick = { onTabSelected(RelationshipTab.MUTUAL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_mutual")
            )
        }

        // Row 3: Yeni Takipçiler & Takipten Çıkanlar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Yeni Takipçiler",
                value = metrics.newFollowersCount.toString(),
                subtitle = "Son dönemde gelen hesaplar",
                icon = Icons.Default.GroupAdd,
                accentColor = IgPink,
                containerColor = BentoPurple,
                contentColor = BentoPurpleText,
                badgeText = if (metrics.newFollowersCount > 0) "+${metrics.newFollowersCount}" else null,
                badgePositive = true,
                onClick = { onTabSelected(RelationshipTab.NEW_FOLLOWERS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_new_followers")
            )

            MetricCard(
                title = "Takipten Çıkanlar",
                value = metrics.unfollowersCount.toString(),
                subtitle = "Son snapshot ile ayrılanlar",
                icon = Icons.Default.GroupRemove,
                accentColor = IgOrange,
                containerColor = BentoOrange,
                contentColor = BentoOrangeText,
                badgeText = if (metrics.unfollowersCount > 0) "-${metrics.unfollowersCount}" else null,
                badgePositive = false,
                onClick = { onTabSelected(RelationshipTab.UNFOLLOWERS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_unfollowers")
            )
        }

        // 7 Günlük & 30 Günlük Büyüme Analiz Bento Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "7 GÜNLÜK & 30 GÜNLÜK BÜYÜME",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                    )
                    IconButton(
                        onClick = { onNavigateScreen(MainScreen.ANALYTICS) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Detay", tint = if (isDark) IgPink else BentoPrimaryBlue)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!metrics.hasSnapshotHistory) {
                    Text(
                        text = "Yeterli geçmiş snapshot verisi bulunmuyor. Düzenli senkronizasyon yaparak veya veri içe aktararak büyüme trendlerinizi izleyebilirsiniz.",
                        fontSize = 12.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else BentoNeutralText.copy(alpha = 0.8f)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        SummaryColumn(
                            period = "Son 7 Gün",
                            gained = "+${metrics.weeklyGained}",
                            lost = "-${metrics.weeklyLost}",
                            net = "${if (metrics.weeklyNetChange >= 0) "+" else ""}${metrics.weeklyNetChange}",
                            netColor = if (metrics.weeklyNetChange >= 0) IgEmerald else IgRed
                        )

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(50.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        )

                        SummaryColumn(
                            period = "Son 30 Gün",
                            gained = "+${metrics.monthlyGained}",
                            lost = "-${metrics.monthlyLost}",
                            net = "${if (metrics.monthlyNetChange >= 0) "+" else ""}${metrics.monthlyNetChange}",
                            netColor = if (metrics.monthlyNetChange >= 0) IgEmerald else IgRed
                        )
                    }
                }
            }
        }

        // Son Hareketler (Recent Timeline) Bento Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard2 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = if (isDark) IgPink else BentoPrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SON HAREKETLER",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (events.isNotEmpty()) {
                        IconButton(
                            onClick = { onNavigateScreen(MainScreen.HISTORY) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Tümü", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (events.isEmpty()) {
                    Text(
                        text = "Henüz kaydedilmiş hareket bulunmuyor.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        events.take(5).forEach { event ->
                            TimelineEventRow(
                                event = event,
                                onClick = { onEventUserClick(event.username) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryColumn(
    period: String,
    gained: String,
    lost: String,
    net: String,
    netColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = period, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = gained, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = IgEmerald)
            Text(text = lost, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = IgRed)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = "Net $net", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = netColor)
    }
}

@Composable
private fun TimelineEventRow(
    event: RelationshipEventEntity,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("tr"))
    val (typeTitle, typeColor) = when (event.eventType) {
        "NEW_FOLLOWER" -> "Yeni Takipçi" to IgEmerald
        "LOST_FOLLOWER", "UNFOLLOWED_DETECTED" -> "Takipten Çıktı" to IgRed
        "NEW_FOLLOWING" -> "Takip Başlatıldı" to IgBlue
        "FOLLOWING_REMOVED" -> "Takipten Çıkıldı" to IgOrange
        "MUTUAL_STARTED" -> "Karşılıklı Başladı" to IgPurple
        "MUTUAL_ENDED" -> "Karşılıklı Bitti" to IgRed
        else -> event.eventType to IgBlue
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = typeColor.copy(alpha = if (isDark) 0.25f else 0.15f),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = typeTitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = typeColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }

            Text(
                text = "@${event.username}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = sdf.format(Date(event.eventTimestamp)),
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    contentColor: Color,
    badgeText: String?,
    badgePositive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) BentoDarkCard1 else containerColor
        ),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isDark) 0.22f else 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = (if (badgePositive) IgEmerald else IgRed).copy(alpha = if (isDark) 0.25f else 0.15f)
                    ) {
                        Text(
                            text = badgeText,
                            color = if (badgePositive) IgEmerald else IgRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = value,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurface else contentColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurface else contentColor.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else contentColor.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
