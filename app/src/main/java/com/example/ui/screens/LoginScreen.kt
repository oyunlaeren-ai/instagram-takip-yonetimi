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
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BentoBlue
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoDarkCard1
import com.example.ui.theme.BentoDarkCard2
import com.example.ui.theme.BentoDarkCard3
import com.example.ui.theme.BentoDarkCard4
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoGreenText
import com.example.ui.theme.BentoNeutral
import com.example.ui.theme.BentoNeutralText
import com.example.ui.theme.BentoOrange
import com.example.ui.theme.BentoOrangeText
import com.example.ui.theme.BentoPrimaryBlue
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleText
import com.example.ui.theme.IgEmerald
import com.example.ui.theme.IgOrange
import com.example.ui.theme.IgPink
import com.example.ui.theme.IgPurple
import com.example.ui.theme.IgViolet
import com.example.ui.theme.IgYellow

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
    onImportClick: () -> Unit,
    onOAuthSettingsClick: () -> Unit,
    isLaunchingOAuth: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Brand Emblem with rich Instagram-style Gradient in Bento Rounded Container
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(IgViolet, IgPink, IgOrange, IgYellow)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Application Title Tag
            Text(
                text = "INSTAGRAM TAKİP YÖNETİMİ",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp,
                color = if (isDark) IgPink else BentoPrimaryBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Heading
            Text(
                text = "Instagram hesabını güvenli şekilde bağla.",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 32.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle Description
            Text(
                text = "Takipçilerini, takip ettiklerini ve takip ilişkilerini tek panelden analiz et.",
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Bento 2x2 Feature Preview Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoFeatureCard(
                        title = "Takipçi Analizi",
                        description = "Karşılıklı ve tek taraflı takip listeleri",
                        emoji = "👥",
                        containerColor = if (isDark) BentoDarkCard1 else BentoBlue,
                        textColor = if (isDark) MaterialTheme.colorScheme.onSurface else BentoBlueText,
                        modifier = Modifier.weight(1f)
                    )

                    BentoFeatureCard(
                        title = "Snapshot Sistemi",
                        description = "Tarihsel takipçi değişim kıyaslaması",
                        emoji = "📸",
                        containerColor = if (isDark) BentoDarkCard2 else BentoPurple,
                        textColor = if (isDark) MaterialTheme.colorScheme.onSurface else BentoPurpleText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoFeatureCard(
                        title = "Unfollow Tespiti",
                        description = "Seni takipten çıkanları anında yakala",
                        emoji = "⚡",
                        containerColor = if (isDark) BentoDarkCard3 else BentoOrange,
                        textColor = if (isDark) MaterialTheme.colorScheme.onSurface else BentoOrangeText,
                        modifier = Modifier.weight(1f)
                    )

                    BentoFeatureCard(
                        title = "Resmi Güvenlik",
                        description = "Meta OAuth & ZIP/JSON veri yükleme",
                        emoji = "🔒",
                        containerColor = if (isDark) BentoDarkCard4 else BentoGreen,
                        textColor = if (isDark) MaterialTheme.colorScheme.onSurface else BentoGreenText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Big Login Button
            Button(
                onClick = onLoginClick,
                enabled = !isLaunchingOAuth,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        if (isLaunchingOAuth) {
                            Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.5f), Color.Gray.copy(alpha = 0.5f)))
                        } else {
                            Brush.horizontalGradient(listOf(IgViolet, IgPink, IgOrange))
                        },
                        shape = RoundedCornerShape(16.dp)
                    )
                    .testTag("btn_instagram_login")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLaunchingOAuth) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Giriş Sayfası Açılıyor...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Instagram ile Giriş Yap",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Import Official Data Alternative Button
            OutlinedButton(
                onClick = onImportClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_import_official_data")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = null,
                        tint = if (isDark) IgPink else BentoPrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Resmi Verileri İçe Aktar (JSON / ZIP)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // OAuth & 429 Tanılama Button
            OutlinedButton(
                onClick = onOAuthSettingsClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("btn_open_oauth_diagnostics")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = IgEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OAuth Tanılama & HTTP 429 Durumu",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Security & Privacy Bento Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) BentoDarkCard1 else BentoNeutral
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = IgEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Maksimum Güvenlik Garantisi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isDark) MaterialTheme.colorScheme.onSurface else BentoNeutralText
                        )
                    }

                    Text(
                        text = "Instagram şifreniz asla kaydedilmez. Kimlik doğrulama doğrudan Meta resmi OAuth sunucularında yapılır veya cihazınızdaki resmi Instagram veri indirme dosyasıyla çalışır.",
                        fontSize = 12.sp,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else BentoNeutralText.copy(alpha = 0.85f),
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // OAuth Settings link
            OutlinedButton(
                onClick = onOAuthSettingsClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("btn_oauth_settings_login")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Meta / OAuth API Ayarları",
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun BentoFeatureCard(
    title: String,
    description: String,
    emoji: String,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = textColor
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = description,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.75f),
                lineHeight = 14.sp
            )
        }
    }
}
