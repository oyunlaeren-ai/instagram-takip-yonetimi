package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.RelationshipSnapshotEntity
import com.example.domain.model.DashboardMetrics
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoNeutralText
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgRed
import com.example.ui.theme.IgViolet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class AnalyticsTimeframe(val label: String, val days: Int) {
    SEVEN_DAYS("7 Gün", 7),
    THIRTY_DAYS("30 Gün", 30),
    NINETY_DAYS("90 Gün", 90),
    SIX_MONTHS("6 Ay", 180),
    ONE_YEAR("1 Yıl", 365)
}

@Composable
fun AnalyticsScreen(
    metrics: DashboardMetrics,
    snapshots: List<RelationshipSnapshotEntity>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()
    var selectedTimeframe by remember { mutableStateOf(AnalyticsTimeframe.THIRTY_DAYS) }

    val now = System.currentTimeMillis()
    val cutoff = now - TimeUnit.DAYS.toMillis(selectedTimeframe.days.toLong())
    val filteredSnapshots = snapshots.filter { it.snapshotTimestamp >= cutoff }

    val gainedInPeriod = filteredSnapshots.sumOf { it.newFollowersCount }
    val lostInPeriod = filteredSnapshots.sumOf { it.unfollowersCount }
    val oldestInPeriod = filteredSnapshots.lastOrNull()
    val latestSnapshot = snapshots.firstOrNull()
    val netChangeInPeriod = if (oldestInPeriod != null && latestSnapshot != null) {
        latestSnapshot.followerCount - oldestInPeriod.followerCount
    } else gainedInPeriod - lostInPeriod

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header in Bento Style
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isDark) BentoDarkCard1 else BentoPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null,
                    tint = if (isDark) IgPink else IgViolet,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Büyüme & İlişki Analitiği",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Snapshot karşılaştırmaları ile gerçek hesap dinamikleri",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Timeframe Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnalyticsTimeframe.entries.forEach { tf ->
                FilterChip(
                    selected = selectedTimeframe == tf,
                    onClick = { selectedTimeframe = tf },
                    label = { Text(tf.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (isDark) IgPink.copy(alpha = 0.2f) else BentoBlue,
                        selectedLabelColor = if (isDark) IgPink else BentoPrimaryBlue
                    )
                )
            }
        }

        // Timeframe Summary Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "${selectedTimeframe.label.uppercase(Locale.getDefault())} BÜYÜME ÖZETİ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Kazanılan", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "+$gainedInPeriod", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IgEmerald)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Kaybedilen", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "-$lostInPeriod", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IgRed)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Net Değişim", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${if (netChangeInPeriod >= 0) "+" else ""}$netChangeInPeriod",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (netChangeInPeriod >= 0) IgEmerald else IgRed
                        )
                    }
                }
            }
        }

        // Relationship Distribution Visualizer Bento Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "İLİŞKİ DAĞILIM ORANLARI",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                )

                Spacer(modifier = Modifier.height(14.dp))

                val total = (metrics.followerCount + metrics.followingCount).coerceAtLeast(1)
                val mutualPct = if (total > 0) (metrics.mutualCount.toFloat() / total) else 0f
                val notBackPct = if (total > 0) (metrics.notFollowingBackCount.toFloat() / total) else 0f
                val fansPct = if (total > 0) (metrics.fansCount.toFloat() / total) else 0f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDark) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.8f)),
                    horizontalArrangement = Arrangement.Start
                ) {
                    if (mutualPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(mutualPct.coerceAtLeast(0.01f))
                                .height(16.dp)
                                .background(IgEmerald)
                        )
                    }
                    if (notBackPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(notBackPct.coerceAtLeast(0.01f))
                                .height(16.dp)
                                .background(IgRed)
                        )
                    }
                    if (fansPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(fansPct.coerceAtLeast(0.01f))
                                .height(16.dp)
                                .background(BentoPrimaryBlue)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem(color = IgEmerald, label = "Karşılıklı (%${metrics.mutualRatioPercent})", count = metrics.mutualCount)
                    LegendItem(color = IgRed, label = "Geri Dönmeyen", count = metrics.notFollowingBackCount)
                    LegendItem(color = BentoPrimaryBlue, label = "Seni Takip Eden", count = metrics.fansCount)
                }
            }
        }

        // Snapshot Follower Trend Line Chart Bento Card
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
                    Text(
                        text = "TAKİPÇİ DEĞİŞİM GRAFİĞİ",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isDark) IgPink.copy(alpha = 0.2f) else BentoPrimaryBlue.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${filteredSnapshots.size} Snapshot",
                            fontSize = 11.sp,
                            color = if (isDark) IgPink else BentoPrimaryBlue,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (filteredSnapshots.size < 2) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Grafik çizimi için seçilen aralıkta en az 2 snapshot gereklidir.\nDüzenli senkronizasyon yapın veya yeni veri aktarın.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    val reversedSnapshots = filteredSnapshots.take(10).reversed()
                    val followerPoints = reversedSnapshots.map { it.followerCount.toFloat() }
                    val minVal = followerPoints.minOrNull() ?: 0f
                    val maxVal = followerPoints.maxOrNull() ?: 1f
                    val range = (maxVal - minVal).coerceAtLeast(1f)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("trend_line_chart")
                    ) {
                        val width = size.width
                        val height = size.height
                        val stepX = width / (followerPoints.size - 1).coerceAtLeast(1)

                        val path = Path()
                        followerPoints.forEachIndexed { index, value ->
                            val x = index * stepX
                            val normalizedY = 1f - ((value - minVal) / range)
                            val y = normalizedY * (height - 30f) + 15f

                            if (index == 0) {
                                path.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }

                            drawCircle(
                                color = if (isDark) IgPink else BentoPrimaryBlue,
                                radius = 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }

                        drawPath(
                            path = path,
                            color = if (isDark) IgPink else BentoPrimaryBlue,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }
        }

        // Snapshot List Table Bento Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "SNAPSHOT KARŞILAŞTIRMA GEÇMİŞİ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (snapshots.isEmpty()) {
                    Text(
                        text = "Henüz kaydedilmiş snapshot bulunmuyor.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    snapshots.forEachIndexed { index, snap ->
                        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr")).format(Date(snap.snapshotTimestamp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = dateStr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Kaynak: ${snap.source}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "${snap.followerCount} Takipçi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "${snap.followingCount} Takip Edilen", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                if (snap.newFollowersCount > 0) {
                                    Text(text = "+${snap.newFollowersCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IgEmerald)
                                }
                                if (snap.unfollowersCount > 0) {
                                    Text(text = "-${snap.unfollowersCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IgRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Column {
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = count.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
