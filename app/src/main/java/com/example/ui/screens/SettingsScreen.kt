package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.UserAccountEntity
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoNeutralText
import com.example.ui.theme.BentoOrange
import com.example.ui.theme.BentoOrangeText
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.BentoRose
import com.example.ui.theme.BentoRoseText
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgOrange
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgPurple
import com.example.ui.theme.IgRed
import com.example.ui.theme.IgViolet
import com.example.ui.theme.IgYellow

@Composable
fun SettingsScreen(
    account: UserAccountEntity?,
    themeMode: String,
    onSetThemeMode: (String) -> Unit,
    onOpenOAuthSettings: () -> Unit,
    onImportData: () -> Unit,
    onExportData: () -> Unit,
    onSyncNow: () -> Unit,
    onLogout: () -> Unit,
    onPurgeData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()
    var showPurgeConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isDark) BentoDarkCard1 else BentoNeutral),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = if (isDark) IgPink else BentoPrimaryBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Ayarlar & Gizlilik",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Hesap bağlantıları, veri yönetimi ve güvenlik tercihleri",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Account Profile Bento Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoBlue
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(IgViolet, IgPink, IgOrange)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (account?.username?.take(2) ?: "IG").uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (account != null) "@${account.username}" else "Bağlı Hesap Yok",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoBlueText
                    )
                    Text(
                        text = if (account != null) "Hesap Türü: ${account.accountType}" else "Lütfen giriş yapın",
                        fontSize = 12.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else BentoBlueText.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Theme Mode Preference
        Text(
            text = "GÖRÜNÜM TERCİHİ",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = IgPink, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tema Seçimi", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DARK" to "Koyu", "LIGHT" to "Açık", "SYSTEM" to "Sistem").forEach { (code, label) ->
                        FilterChip(
                            selected = themeMode == code,
                            onClick = { onSetThemeMode(code) },
                            label = { Text(label, fontSize = 11.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isDark) IgPink.copy(alpha = 0.25f) else BentoPrimaryBlue.copy(alpha = 0.2f),
                                selectedLabelColor = if (isDark) IgPink else BentoPrimaryBlue
                            )
                        )
                    }
                }
            }
        }

        // Data & Sync Bento Settings
        Text(
            text = "VERİ & SENKRONİZASYON",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsActionRow(
                    title = "Instagram Verilerini İçe Aktar",
                    subtitle = "ZIP veya JSON veri indirme dosyasını yükleyin",
                    icon = Icons.Default.Download,
                    accentColor = if (isDark) IgPink else BentoPrimaryBlue,
                    onClick = onImportData,
                    testTag = "btn_settings_import"
                )

                SettingsActionRow(
                    title = "Verileri Dışa Aktar (CSV / JSON)",
                    subtitle = "Tüm takipçi, snapshot ve etiket listesini indirin",
                    icon = Icons.Default.FileDownload,
                    accentColor = IgEmerald,
                    onClick = onExportData,
                    testTag = "btn_settings_export"
                )

                SettingsActionRow(
                    title = "Şimdi Senkronize Et",
                    subtitle = "Instagram verilerini ve profil bilgilerini güncelle",
                    icon = Icons.Default.Refresh,
                    accentColor = BentoPrimaryBlue,
                    onClick = onSyncNow,
                    testTag = "btn_settings_sync"
                )

                SettingsActionRow(
                    title = "Meta OAuth API Yapılandırması",
                    subtitle = "Client ID, Secret ve Redirect URI ayarları",
                    icon = Icons.Default.Key,
                    accentColor = IgViolet,
                    onClick = onOpenOAuthSettings,
                    testTag = "btn_settings_oauth"
                )
            }
        }

        // Security & Privacy Policy Info Bento Card
        Text(
            text = "GÜVENLİK & GİZLİLİK",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoPurple
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = IgViolet, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Instagram API Standartları",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoPurpleText
                    )
                }

                Text(
                    text = "Bu uygulama Instagram Hizmet Koşulları ve Meta API politikalarına tam uyumludur. Şifreleriniz asla toplanmaz, üçüncü taraf sunucularla paylaşılmaz ve tüm analizler tamamen yerel Room veritabanında gerçekleştirilir.",
                    fontSize = 12.sp,
                    color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else BentoPurpleText.copy(alpha = 0.8f),
                    lineHeight = 17.sp
                )
            }
        }

        // Danger Zone Bento Card
        Text(
            text = "HESAP İŞLEMLERİ",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BentoDarkCard1 else BentoRose
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsActionRow(
                    title = "Oturumu Kapat",
                    subtitle = "Mevcut hesabın bağlantısını kes",
                    icon = Icons.Default.ExitToApp,
                    accentColor = IgOrange,
                    onClick = onLogout,
                    testTag = "btn_settings_logout"
                )

                SettingsActionRow(
                    title = "Tüm Verileri Temizle",
                    subtitle = "Bu cihaza kaydedilen tüm takipçi ve snapshot verilerini sil",
                    icon = Icons.Default.DeleteForever,
                    accentColor = IgRed,
                    onClick = { showPurgeConfirmDialog = true },
                    testTag = "btn_settings_purge"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showPurgeConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showPurgeConfirmDialog = false },
            title = {
                Text("Tüm Veriler Silinsin mi?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Bu işlem cihazınızdaki tüm takipçi, takip edilen, snapshot geçmişi ve not verilerini kalıcı olarak silecektir. Devam etmek istiyor musunuz?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPurgeConfirmDialog = false
                        onPurgeData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgRed)
                ) {
                    Text("Evet, Hepsini Sil")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPurgeConfirmDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val isDark = isSystemInDarkTheme()

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
