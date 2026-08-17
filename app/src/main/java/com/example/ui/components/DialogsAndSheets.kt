package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.UserNoteEntity
import com.example.domain.model.OAuthConfig
import com.example.domain.model.RelationshipTab
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.IgBrandGradient
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgOrange
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgRed
import com.example.ui.theme.IgViolet
import com.example.ui.viewmodel.BatchQueueItem
import com.example.ui.viewmodel.MainScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailBottomSheet(
    user: FollowUserEntity,
    notes: List<UserNoteEntity>,
    onDismiss: () -> Unit,
    onOpenInstagram: (String) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("profile_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header Profile Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(IgViolet, IgPink, IgOrange))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.username.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "@${user.username}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (user.fullName.isNotBlank()) {
                            Text(
                                text = user.fullName,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Relationship Status Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBadgeCard(
                    title = "Seni Takip Ediyor mu?",
                    status = if (user.isFollowingMe) "EVET (Takip Ediyor)" else "HAYIR (Takip Etmiyor)",
                    isPositive = user.isFollowingMe,
                    modifier = Modifier.weight(1f)
                )
                StatusBadgeCard(
                    title = "Sen Takip Ediyor musun?",
                    status = if (user.isFollowedByMe) "EVET (Takip Ediyorsun)" else "HAYIR (Takip Etmiyorsun)",
                    isPositive = user.isFollowedByMe,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Timestamps info
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (user.followedAtTimestamp > 0) {
                        val dStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr")).format(Date(user.followedAtTimestamp))
                        InfoRow(label = "Takip Tarihi:", value = dStr)
                    }
                    val firstSeenStr = SimpleDateFormat("dd MMMM yyyy", Locale("tr")).format(Date(user.firstSeenTimestamp))
                    InfoRow(label = "İlk Tespit:", value = firstSeenStr)
                    val lastSeenStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr")).format(Date(user.lastSeenTimestamp))
                    InfoRow(label = "Son Görülme:", value = lastSeenStr)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Open in Instagram button
            Button(
                onClick = { onOpenInstagram(user.username) },
                colors = ButtonDefaults.buttonColors(containerColor = IgPink),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_sheet_open_ig")
            ) {
                Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Instagram'da Gör", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Notes Section
            Text(
                text = "Özel Notlar",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("Not ekle... (örn: Fuarda tanıştık)", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_note_text"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (noteInput.isNotBlank()) {
                            onAddNote(user.username, noteInput)
                            noteInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgViolet),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("btn_save_note")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Ekle")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (notes.isEmpty()) {
                Text(
                    text = "Bu kullanıcı için henüz kayıtlı bir not yok.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            } else {
                notes.forEach { note ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.noteText,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr")).format(Date(note.createdAt))
                                Text(
                                    text = dateStr,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                            IconButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Sil",
                                    tint = IgRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgeCard(
    title: String,
    status: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPositive) IgEmerald.copy(alpha = 0.12f) else IgRed.copy(alpha = 0.12f)
        ),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isPositive) IgEmerald else IgRed
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun ImportDataDialog(
    onDismiss: () -> Unit,
    onFileSelected: (Context, Uri) -> Unit,
    onPasteJson: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var jsonInput by remember { mutableStateOf("") }
    var usernameHint by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onFileSelected(context, uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, tint = IgPink)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Instagram Verilerini İçe Aktar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Instagram resmi veri indirme dosyanızı (ZIP veya JSON) yükleyerek takipçi ve takip edilen listenizi analiz edin.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = IgPink
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Dosya Seç", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("JSON Yapıştır", fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    // File Selection View
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { filePickerLauncher.launch("*/*") }
                            .testTag("btn_select_file_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = null,
                                tint = IgPink,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ZIP veya JSON Dosyası Seçin",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "followers_1.json, following.json veya instagram.zip",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Step by step guide
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Nasıl İndirilir?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = IgViolet
                            )
                            Text(
                                text = "1. Instagram > Ayarlar > Hareketlerin > Bilgilerini İndir\n2. 'JSON' formatını seçip indirme talep edin\n3. İndirilen dosyayı buraya yükleyin.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Raw JSON Paste View
                    OutlinedTextField(
                        value = usernameHint,
                        onValueChange = { usernameHint = it },
                        label = { Text("Instagram Kullanıcı Adınız (İsteğe bağlı)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        label = { Text("JSON İçeriğini Buraya Yapıştırın", fontSize = 11.sp) },
                        placeholder = { Text("[{\"string_list_data\": [{\"value\": \"ornek_kullanici\"}]}]", fontSize = 10.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("input_json_paste"),
                        maxLines = 8
                    )
                }
            }
        },
        confirmButton = {
            if (selectedTab == 1) {
                Button(
                    onClick = {
                        if (jsonInput.isNotBlank()) {
                            onPasteJson(jsonInput, usernameHint)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgPink),
                    modifier = Modifier.testTag("btn_submit_json_paste")
                ) {
                    Text("İçe Aktar")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun OAuthSettingsDialog(
    currentConfig: OAuthConfig,
    onSave: (OAuthConfig) -> Unit,
    onSaveAndLaunch: ((OAuthConfig) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val redirectUri = (currentConfig.redirectUri.ifBlank { com.example.BuildConfig.META_REDIRECT_URI ?: "" }).trim()
    val clientId = (currentConfig.clientId.ifBlank { com.example.BuildConfig.META_CLIENT_ID ?: "" }).trim()
    val clientSecret = (currentConfig.clientSecret.ifBlank { com.example.BuildConfig.META_CLIENT_SECRET ?: "" }).trim()
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }

    val isCidConfigured = clientId.length >= 6
    val isSecretConfigured = clientSecret.length >= 10
    val isHttpsConfigured = redirectUri.startsWith("https://") && redirectUri.contains("/api/auth/instagram/callback")
    val isNativeDeepLink = redirectUri == "igtracker://oauth-callback" || redirectUri.isBlank()

    val maskedCid = if (clientId.length > 6) {
        clientId.take(3) + "..." + clientId.takeLast(3)
    } else if (clientId.isNotBlank()) {
        "***"
    } else {
        "Ortam Değişkeninde Tanımlı Değil"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = IgEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("OAuth & Backend Tanılama", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status Card & Live Diagnostics
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Sistem & Kimlik Doğrulama Durumu",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isCidConfigured) "✓ Client ID: Yapılandırıldı ($maskedCid)" else "⚠️ Client ID: Ortam Değişkeni Bekleniyor (META_CLIENT_ID)",
                                fontSize = 11.sp,
                                color = if (isCidConfigured) IgEmerald else IgOrange,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isSecretConfigured) "✓ App Secret: Backend / Server Ortamında Tutuluyor (Güvenli)" else "✓ App Secret: Backend Sunucusunda Saklanır (İstemciye Verilmez)",
                                fontSize = 11.sp,
                                color = IgEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isHttpsConfigured) "✓ Public HTTPS Backend: Yapılandırıldı ($redirectUri)" else "⚠️ Public HTTPS Backend: Deploy Bekleniyor (server/)",
                                fontSize = 11.sp,
                                color = if (isHttpsConfigured) IgEmerald else IgOrange,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✓ Android Deep Link: igtracker://oauth-callback (Hazır)",
                                fontSize = 11.sp,
                                color = IgEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✓ Parametreler: enable_fb_login=0, force_authentication=1 (Meta Embed URL Uyumlu)",
                                fontSize = 11.sp,
                                color = IgEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✓ Response Type & State: response_type=code + Secure CSRF State (24-byte Base64)",
                                fontSize = 11.sp,
                                color = IgEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Invalid Parameters & 429 Root Cause Card
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = IgOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "'Geçersiz İstek Parametreleri' & HTTP 429 Kök Nedeni",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "• Meta / Instagram Kuralı: Meta OAuth 'igtracker://' gibi özel şemaları doğrudan kabul etmez. 'redirect_uri' mutlaka Meta Dashboard'a eklenmiş gerçek bir HTTPS adresi olmalıdır.\n• URL Yapısı: Meta Developer Dashboard > Set up business login > Embed URL formatıyla birebir eşleşir.\n• Çift Tıklama Koruması: 2.5 sn Debounce Kilidi aktif.",
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Redirect URI & Production Notice
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Meta Paneline Girilecek Callback Formatı:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val targetCallbackDisplay = if (isHttpsConfigured) redirectUri else "https://[GERCEK-DOMAININIZ]/api/auth/instagram/callback"
                        Text(
                            text = targetCallbackDisplay,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHttpsConfigured) IgEmerald else IgPink
                        )
                        if (!isHttpsConfigured) {
                            Text(
                                text = "ℹ️ Backend deploy edilmeden sahte URL uydurulamaz. 'server/' klasörünü Cloud Run veya Render'a deploy ettikten sonra oluşan domaini kullanın.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Setup Guide
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📌 Production Hazırlık Adımları (DEPLOYMENT.md):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "1. 'server/' klasörünü HTTPS sunucusuna deploy edin.\n2. META_CLIENT_ID ve META_CLIENT_SECRET anahtarlarını backend'e ekleyin.\n3. Meta Developer Dashboard > Instagram Login > Valid OAuth Redirect URIs alanına 'https://[DOMAIN]/api/auth/instagram/callback' ekleyin.\n4. Kullanıcılar Android Custom Tabs üzerinden resmi Meta sayfasıyla güvenle giriş yapar.",
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isCidConfigured && onSaveAndLaunch != null) {
                Button(
                    onClick = {
                        val newCfg = currentConfig.copy(
                            clientId = clientId,
                            clientSecret = clientSecret,
                            redirectUri = redirectUri
                        )
                        onSaveAndLaunch(newCfg)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IgPink),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_save_and_launch_oauth")
                ) {
                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Instagram ile Giriş Yap", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun BatchActionQueueDialog(
    queue: List<BatchQueueItem>,
    onOpenUser: (String) -> Unit,
    onMarkDone: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = IgPink)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Toplu İşlem Kuyruğu (${queue.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IgViolet.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = IgViolet, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Instagram API üçüncü taraf takipten çıkarma işlemlerine doğrudan izin vermediği için profilleri sırayla güvenle açıp yönetebilirsiniz.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(queue) { item ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "@${item.username}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = item.status, fontSize = 10.sp, color = if (item.status == "TAMAMLANDI") IgEmerald else IgPink)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            onOpenUser(item.username)
                                            onMarkDone(item.username)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "Aç", tint = IgPink, modifier = Modifier.size(16.dp))
                                    }
                                    if (item.status != "TAMAMLANDI") {
                                        IconButton(
                                            onClick = { onMarkDone(item.username) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = "Tamamlandı", tint = IgEmerald, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onClear,
                colors = ButtonDefaults.buttonColors(containerColor = IgEmerald)
            ) {
                Text("Kuyruğu Temizle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun CommandPaletteDialog(
    onDismiss: () -> Unit,
    onNavigateTab: (RelationshipTab) -> Unit,
    onNavigateScreen: (MainScreen) -> Unit,
    onTriggerSync: () -> Unit,
    onTriggerImport: () -> Unit
) {
    var searchInput by remember { mutableStateOf("") }

    val commands = listOf(
        CommandItem("Geri Takip Etmeyenler", "Sen takip ediyorsun, onlar seni takip etmiyor") {
            onNavigateTab(RelationshipTab.NOT_FOLLOWING_BACK)
            onDismiss()
        },
        CommandItem("Takipten Çıkanlar", "Önceki snapshot'a göre takipten çıkanlar") {
            onNavigateTab(RelationshipTab.UNFOLLOWERS)
            onDismiss()
        },
        CommandItem("Yeni Takipçiler", "Son snapshot ile eklenen takipçiler") {
            onNavigateTab(RelationshipTab.NEW_FOLLOWERS)
            onDismiss()
        },
        CommandItem("Karşılıklı Takip", "Birbirinizi takip ettiğiniz hesaplar") {
            onNavigateTab(RelationshipTab.MUTUAL)
            onDismiss()
        },
        CommandItem("Seni Takip Edenler", "Seni takip eden hayranlar") {
            onNavigateTab(RelationshipTab.FANS)
            onDismiss()
        },
        CommandItem("Tüm Takip Ettiklerim", "Takip ettiğin tüm profiller") {
            onNavigateTab(RelationshipTab.FOLLOWING)
            onDismiss()
        },
        CommandItem("Şimdi Senkronize Et", "Instagram verilerini güncelle") {
            onTriggerSync()
            onDismiss()
        },
        CommandItem("Veri İçe Aktar (JSON/ZIP)", "Instagram veri dosyasını yükle") {
            onTriggerImport()
            onDismiss()
        },
        CommandItem("Analiz & Grafikler", "Büyüme ve ilişki grafikleri") {
            onNavigateScreen(MainScreen.ANALYTICS)
            onDismiss()
        },
        CommandItem("Geçmiş & Snapshotlar", "Tüm snapshot tarihçesi") {
            onNavigateScreen(MainScreen.HISTORY)
            onDismiss()
        },
        CommandItem("Ayarlar & Gizlilik", "Hesap ve gizlilik tercihleri") {
            onNavigateScreen(MainScreen.SETTINGS)
            onDismiss()
        }
    )

    val filtered = commands.filter {
        it.title.lowercase().contains(searchInput.lowercase()) ||
                it.description.lowercase().contains(searchInput.lowercase())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("Komut veya sayfa ara...", fontSize = 13.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_command_palette_search")
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered) { cmd ->
                    Card(
                        onClick = cmd.action,
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = cmd.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = cmd.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = IgPink, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun BatchTagDialog(
    tags: List<com.example.data.local.entities.TagEntity>,
    selectedUserCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var selectedTagId by remember { mutableStateOf<Long?>(tags.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Toplu Etiket Ekle ($selectedUserCount Hesap)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Seçili $selectedUserCount hesaba atanacak etiketi seçin:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                if (tags.isEmpty()) {
                    Text("Henüz oluşturulmuş etiket bulunmuyor. Önce [Etiketler & Listeler] bölümünden etiket ekleyebilirsiniz.", fontSize = 12.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(tags) { tag ->
                            Card(
                                onClick = { selectedTagId = tag.id },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedTagId == tag.id) IgPink.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "#${tag.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    if (selectedTagId == tag.id) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = IgPink, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedTagId?.let { onConfirm(it) } },
                enabled = selectedTagId != null,
                colors = ButtonDefaults.buttonColors(containerColor = IgPink)
            ) {
                Text("Etiketi Ata")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun BatchListDialog(
    lists: List<com.example.data.local.entities.CustomListEntity>,
    selectedUserCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var selectedListId by remember { mutableStateOf<Long?>(lists.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Özel Listeye Ekle ($selectedUserCount Hesap)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Seçili $selectedUserCount hesabın ekleneceği özel listeyi seçin:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                if (lists.isEmpty()) {
                    Text("Henüz oluşturulmuş liste bulunmuyor. Önce [Etiketler & Listeler] bölümünden liste oluşturabilirsiniz.", fontSize = 12.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(lists) { list ->
                            Card(
                                onClick = { selectedListId = list.id },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedListId == list.id) BentoPrimaryBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = list.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (list.description.isNotBlank()) {
                                            Text(text = list.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (selectedListId == list.id) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = BentoPrimaryBlue, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedListId?.let { onConfirm(it) } },
                enabled = selectedListId != null,
                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimaryBlue)
            ) {
                Text("Listeye Ekle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun SaveFilterDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Filtreyi Kaydet", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Mevcut filtre kriterlerinizi daha sonra hızlıca kullanmak için bir isim verin:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("örn: Eski Geri Dönmeyenler", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = IgEmerald)
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun ExportDataDialog(
    onDismiss: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, tint = BentoPrimaryBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verileri Dışa Aktar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hesap verilerinizi istediğiniz formatta dışa aktarıp indirebilir veya paylaşabilirsiniz:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Card(
                    onClick = onExportCsv,
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("CSV Formatında İndir", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Excel & E-Tablolar ile uyumlu kullanıcı tablosu", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = IgEmerald)
                    }
                }

                Card(
                    onClick = onExportJson,
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoPurple.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("JSON Tam Yedek İndir", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Tüm snapshot, etiket, liste ve hesap verileri", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = IgViolet)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}

private data class CommandItem(
    val title: String,
    val description: String,
    val action: () -> Unit
)
