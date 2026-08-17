package com.example.domain.model

import com.example.data.local.entities.CustomListEntity
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.TagEntity

enum class RelationshipTab(val title: String, val shortDesc: String) {
    FOLLOWING("Takip Ettiklerim", "Senin takip ettiğin tüm hesaplar"),
    NOT_FOLLOWING_BACK("Geri Takip Etmeyenler", "Sen takip ediyorsun, onlar seni takip etmiyor"),
    FANS("Seni Takip Edenler", "Seni takip ediyorlar, sen takip etmiyorsun"),
    MUTUAL("Karşılıklı Takip", "Birbirinizi karşılıklı takip ettiğiniz hesaplar"),
    NEW_FOLLOWERS("Yeni Takipçiler", "Son snapshot ile aramıza yeni katılanlar"),
    UNFOLLOWERS("Takipten Çıkanlar", "Önceki snapshot'a göre seni takipten çıkmış olabilecekler")
}

enum class SortOption(val title: String) {
    NEWEST_FOLLOWED("En Yeni Takip"),
    OLDEST_FOLLOWED("En Eski Takip"),
    USERNAME_AZ("Kullanıcı Adı (A-Z)"),
    USERNAME_ZA("Kullanıcı Adı (Z-A)"),
    LAST_SEEN("Son Görülme")
}

enum class TimeFilter(val title: String, val days: Int?) {
    ALL("Tümü", null),
    LAST_7_DAYS("Son 7 Gün", 7),
    LAST_30_DAYS("Son 30 Gün", 30),
    LAST_90_DAYS("Son 90 Gün", 90)
}

data class UserRelationshipItem(
    val user: FollowUserEntity,
    val tags: List<TagEntity> = emptyList(),
    val customLists: List<CustomListEntity> = emptyList(),
    val noteCount: Int = 0,
    val isSelected: Boolean = false
)

data class DashboardMetrics(
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val notFollowingBackCount: Int = 0,
    val fansCount: Int = 0,
    val mutualCount: Int = 0,
    val newFollowersCount: Int = 0,
    val unfollowersCount: Int = 0,
    val mutualRatioPercent: Int = 0,
    val lastSyncTimestamp: Long = 0L,
    val hasSnapshotHistory: Boolean = false,
    val dailyNetChange: Int = 0,
    val weeklyNetChange: Int = 0,
    val weeklyGained: Int = 0,
    val weeklyLost: Int = 0,
    val monthlyNetChange: Int = 0,
    val monthlyGained: Int = 0,
    val monthlyLost: Int = 0
)

sealed class SyncState {
    data object Idle : SyncState()
    data class Syncing(val message: String, val progressPercent: Float = 0f) : SyncState()
    data class Success(val message: String, val timestamp: Long = System.currentTimeMillis()) : SyncState()
    data class Error(val errorMessage: String) : SyncState()
}

data class ImportResult(
    val isSuccess: Boolean,
    val followersParsedCount: Int = 0,
    val followingParsedCount: Int = 0,
    val newFollowersCount: Int = 0,
    val unfollowersCount: Int = 0,
    val errorMessage: String? = null
)

data class OAuthConfig(
    val clientId: String = "",
    val clientSecret: String = "",
    val redirectUri: String = "igtracker://oauth-callback",
    val apiScope: String = "user_profile,user_media"
)

data class OAuthConfigValidation(
    val isClientIdValid: Boolean,
    val isClientSecretValid: Boolean,
    val isRedirectUriValid: Boolean,
    val isReady: Boolean,
    val clientIdMasked: String,
    val redirectUri: String,
    val scope: String,
    val adviceMessage: String
)

enum class OAuthErrorCode(val title: String, val userFacingMessage: String) {
    CONFIG_ERROR(
        "Yapılandırma Eksik",
        "Instagram OAuth bağlantısı henüz yapılandırılmamış. Lütfen Meta Developer kimlik bilgilerinizi tanımlayın."
    ),
    OAUTH_ERROR(
        "Yetkilendirme Hatası",
        "Instagram bağlantısı kurulamadı veya yetkilendirme işlemi iptal edildi."
    ),
    INVALID_STATE(
        "Güvenlik Doğrulaması Başarısız",
        "OAuth güvenlik doğrulaması başarısız oldu (CSRF/State uyuşmazlığı). Lütfen giriş işlemini yeniden başlatın."
    ),
    TOKEN_ERROR(
        "Erişim Jetonu Hatası",
        "Instagram hesap erişim jetonu Meta sunucuları tarafından onaylanmadı."
    ),
    API_ERROR(
        "Profil Verisi Alınamadı",
        "Instagram hesap profil verileri Meta Graph API üzerinden alınamadı."
    ),
    SESSION_ERROR(
        "Oturum Başlatılamadı",
        "Instagram oturum bilgileri yerel veritabanına kaydedilemedi."
    ),
    NETWORK_ERROR(
        "Bağlantı Hatası",
        "Meta / Instagram sunucularına bağlanırken ağ iletişim hatası oluştu."
    ),
    REDIRECT_ERROR(
        "Yönlendirme Hatası",
        "Yetkilendirme geri dönüş adresi (Redirect URI) doğrulanamadı."
    )
}

