package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.UserAccountEntity
import com.example.domain.model.SyncState
import com.example.ui.theme.BentoBgLight
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoNeutralText
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgOrange
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgPurple
import com.example.ui.theme.IgViolet
import com.example.ui.theme.IgYellow
import com.example.ui.viewmodel.MainScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopNavigationHeader(
    account: UserAccountEntity?,
    syncState: SyncState,
    unreadNotificationCount: Int,
    onSyncClick: () -> Unit,
    onImportClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    Surface(
        color = if (isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile information with Bento Circle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(IgViolet, IgPink, IgOrange))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (account?.username?.take(2) ?: "IG").uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (account != null) "@${account.username}" else "Instagram Takip",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(IgEmerald)
                            )
                            Text(
                                text = "Instagram Bağlı",
                                color = IgEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            if (account?.lastSyncedAt != null && account.lastSyncedAt > 0) {
                                val syncDate = SimpleDateFormat("HH:mm", Locale("tr")).format(Date(account.lastSyncedAt))
                                Text(
                                    text = "• $syncDate",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Action buttons in Bento Circle containers
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onImportClick,
                        modifier = Modifier.testTag("btn_import_top")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Veri İçe Aktar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("btn_command_palette")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Hızlı Arama",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.testTag("btn_notifications")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationCount > 0) {
                                    Badge(
                                        containerColor = if (isDark) IgPink else BentoPrimaryBlue,
                                        contentColor = Color.White
                                    ) {
                                        Text(text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Bildirimler",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier.testTag("btn_sync_top")
                    ) {
                        if (syncState is SyncState.Syncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = if (isDark) IgPink else BentoPrimaryBlue
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Şimdi Senkronize Et",
                                tint = if (isDark) IgPink else BentoPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Sync progress text if syncing
            if (syncState is SyncState.Syncing) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) BentoDarkCard1 else BentoBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 2.dp,
                            color = if (isDark) IgPink else BentoPrimaryBlue
                        )
                        Text(
                            text = syncState.message,
                            fontSize = 11.sp,
                            color = if (isDark) IgPink else BentoPrimaryBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentScreen: MainScreen,
    onScreenSelected: (MainScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    NavigationBar(
        containerColor = if (isDark) MaterialTheme.colorScheme.surface else BentoBgLight,
        tonalElevation = 6.dp,
        modifier = modifier.testTag("bottom_nav_bar")
    ) {
        val navItems = listOf(
            NavItem(MainScreen.DASHBOARD, "Ana Sayfa", Icons.Default.Dashboard),
            NavItem(MainScreen.RELATIONSHIPS, "Takip", Icons.Default.People),
            NavItem(MainScreen.TAGS_LISTS, "Etiketler", Icons.Default.Bookmark),
            NavItem(MainScreen.ANALYTICS, "Analiz", Icons.Default.Analytics),
            NavItem(MainScreen.HISTORY, "Geçmiş", Icons.Default.History),
            NavItem(MainScreen.SETTINGS, "Ayarlar", Icons.Default.Settings)
        )

        navItems.forEach { item ->
            val isSelected = currentScreen == item.screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onScreenSelected(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (isDark) Color.White else BentoPrimaryBlue,
                    indicatorColor = if (isDark) IgPink.copy(alpha = 0.25f) else BentoBlue,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = if (isDark) IgPink else BentoPrimaryBlue,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_${item.screen.name.lowercase()}")
            )
        }
    }
}

private data class NavItem(
    val screen: MainScreen,
    val label: String,
    val icon: ImageVector
)
