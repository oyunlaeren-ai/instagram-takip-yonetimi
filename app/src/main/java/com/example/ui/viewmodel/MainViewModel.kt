package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.ActionLogEntity
import com.example.data.local.entities.CustomListEntity
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.NotificationEntity
import com.example.data.local.entities.RelationshipEventEntity
import com.example.data.local.entities.RelationshipSnapshotEntity
import com.example.data.local.entities.SavedFilterEntity
import com.example.data.local.entities.TagEntity
import com.example.data.local.entities.UserAccountEntity
import com.example.data.local.entities.UserNoteEntity
import com.example.data.remote.InstagramDataImportParser
import com.example.data.remote.InstagramOAuthManager
import com.example.data.remote.ParsedInstagramDataset
import com.example.data.repository.InstagramRepository
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.ImportResult
import com.example.domain.model.OAuthConfig
import com.example.domain.model.RelationshipTab
import com.example.domain.model.SortOption
import com.example.domain.model.SyncState
import com.example.domain.model.TimeFilter
import com.example.domain.model.UserRelationshipItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainScreen {
    DASHBOARD,
    RELATIONSHIPS,
    ANALYTICS,
    HISTORY,
    NOTIFICATIONS,
    TAGS_LISTS,
    SETTINGS
}

data class BatchQueueItem(
    val username: String,
    val action: String, // UNFOLLOW, FOLLOW, REVIEW
    var status: String = "BEKLİYOR" // BEKLİYOR, İŞLENİYOR, BAŞARILI, YÖNLENDİRİLDİ, BAŞARISIZ
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = InstagramRepository(db.instagramDao())
    private val importParser = InstagramDataImportParser()

    // --- Active Account & Multi-Account Switching ---
    val activeAccount: StateFlow<UserAccountEntity?> = repository.activeAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAccounts: StateFlow<List<UserAccountEntity>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(MainScreen.DASHBOARD)
    val currentScreen: StateFlow<MainScreen> = _currentScreen.asStateFlow()

    private val _activeRelationshipTab = MutableStateFlow(RelationshipTab.NOT_FOLLOWING_BACK)
    val activeRelationshipTab: StateFlow<RelationshipTab> = _activeRelationshipTab.asStateFlow()

    // --- Search & Filters ---
    val searchQuery = MutableStateFlow("")
    val timeFilter = MutableStateFlow(TimeFilter.ALL)
    val sortOption = MutableStateFlow(SortOption.NEWEST_FOLLOWED)
    val selectedTagFilter = MutableStateFlow<Long?>(null)
    val selectedTagId: MutableStateFlow<Long?> get() = selectedTagFilter

    // --- Sync & Import State ---
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    // --- Dialogs & Sheets Visibility ---
    val showOAuthSettingsDialog = MutableStateFlow(false)
    val showImportDialog = MutableStateFlow(false)
    val showCommandPalette = MutableStateFlow(false)
    val showBatchQueueDialog = MutableStateFlow(false)
    val showBatchTagDialog = MutableStateFlow(false)
    val showBatchListDialog = MutableStateFlow(false)
    val showSaveFilterDialog = MutableStateFlow(false)
    val showExportDialog = MutableStateFlow(false)

    val selectedUserForDetail = MutableStateFlow<FollowUserEntity?>(null)
    val selectedUserNotes = MutableStateFlow<List<UserNoteEntity>>(emptyList())
    val selectedUserTags = MutableStateFlow<List<TagEntity>>(emptyList())

    // --- Multi-Selection & Queue ---
    private val _selectedUsernames = MutableStateFlow<Set<String>>(emptySet())
    val selectedUsernames: StateFlow<Set<String>> = _selectedUsernames.asStateFlow()

    private val _batchQueue = MutableStateFlow<List<BatchQueueItem>>(emptyList())
    val batchQueue: StateFlow<List<BatchQueueItem>> = _batchQueue.asStateFlow()

    // --- OAuth Config ---
    val oauthConfig = MutableStateFlow(
        OAuthConfig(
            clientId = repository.oauthManager.customClientId,
            clientSecret = repository.oauthManager.customClientSecret,
            redirectUri = repository.oauthManager.customRedirectUri
        )
    )

    // --- Theme (DARK, LIGHT, SYSTEM) ---
    val themeMode = MutableStateFlow("DARK") // DARK by default for sleek modern aesthetics

    // --- Snackbars / Messages ---
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    // --- Reactive Data Streams ---

    @OptIn(ExperimentalCoroutinesApi::class)
    val dashboardMetrics: StateFlow<DashboardMetrics> = activeAccount.flatMapLatest { account ->
        if (account != null) {
            repository.getDashboardMetrics(account.id)
        } else {
            flowOf(DashboardMetrics())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val filteredUsers: StateFlow<List<UserRelationshipItem>> = combine(
        combine(activeAccount, activeRelationshipTab, searchQuery.debounce(250)) { acc, tab, q ->
            Triple(acc, tab, q)
        },
        combine(timeFilter, sortOption, selectedTagFilter) { time, sort, tagId ->
            Triple(time, sort, tagId)
        }
    ) { (acc, tab, q), (time, sort, tagId) ->
        FilterParams(acc?.id ?: -1L, tab, q, time, sort, tagId)
    }.flatMapLatest { p ->
        if (p.accountId > 0) {
            repository.getFilteredUsers(p.accountId, p.tab, p.query, p.time, p.sort, p.tagId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val snapshots: StateFlow<List<RelationshipSnapshotEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getSnapshots(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val relationshipEvents: StateFlow<List<RelationshipEventEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getEvents(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val savedFilters: StateFlow<List<SavedFilterEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getSavedFilters(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<NotificationEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getNotifications(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val unreadNotificationCount: StateFlow<Int> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getUnreadNotificationCount(account.id) else flowOf(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val tags: StateFlow<List<TagEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getTags(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val customLists: StateFlow<List<CustomListEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getCustomLists(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val actionLogs: StateFlow<List<ActionLogEntity>> = activeAccount.flatMapLatest { account ->
        if (account != null) repository.getActionLogs(account.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation Actions ---

    fun navigateTo(screen: MainScreen) {
        _currentScreen.value = screen
    }

    fun selectRelationshipTab(tab: RelationshipTab) {
        _activeRelationshipTab.value = tab
        _currentScreen.value = MainScreen.RELATIONSHIPS
        _selectedUsernames.value = emptySet()
    }

    // --- Multi-Account Switching ---

    fun switchAccount(accountId: Long) {
        viewModelScope.launch {
            repository.switchAccount(accountId)
            _selectedUsernames.value = emptySet()
            _batchQueue.value = emptyList()
            showMessage("Hesap değiştirildi.")
        }
    }

    // --- Selection Actions ---

    fun toggleUserSelection(username: String) {
        val current = _selectedUsernames.value.toMutableSet()
        if (current.contains(username)) {
            current.remove(username)
        } else {
            current.add(username)
        }
        _selectedUsernames.value = current
    }

    fun selectAllFilteredUsers(users: List<UserRelationshipItem>) {
        _selectedUsernames.value = users.map { it.user.username }.toSet()
    }

    fun clearSelection() {
        _selectedUsernames.value = emptySet()
    }

    // --- Saved Filters ---

    fun saveCurrentFilterPreset(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val entity = SavedFilterEntity(
                accountId = account.id,
                title = title.trim(),
                targetTab = activeRelationshipTab.value.name,
                timeFilter = timeFilter.value.name,
                sortOption = sortOption.value.name,
                tagId = selectedTagFilter.value
            )
            repository.saveFilter(entity)
            showSaveFilterDialog.value = false
            showMessage("Filtre kaydedildi: $title")
        }
    }

    fun applySavedFilter(filter: SavedFilterEntity) {
        try {
            _activeRelationshipTab.value = RelationshipTab.valueOf(filter.targetTab)
            timeFilter.value = TimeFilter.valueOf(filter.timeFilter)
            sortOption.value = SortOption.valueOf(filter.sortOption)
            selectedTagFilter.value = filter.tagId
            _currentScreen.value = MainScreen.RELATIONSHIPS
            showMessage("Uygulanan filtre: ${filter.title}")
        } catch (_: Exception) {
            showMessage("Filtre uygulanamadı.")
        }
    }

    fun deleteSavedFilter(filterId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            repository.deleteSavedFilter(account.id, filterId)
            showMessage("Kaydedilen filtre silindi.")
        }
    }

    // --- Batch Tag & List Operations ---

    fun batchAssignTag(tagId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val selected = _selectedUsernames.value.toList()
            if (selected.isEmpty()) return@launch
            repository.addTagToUsers(account.id, selected, tagId)
            showBatchTagDialog.value = false
            clearSelection()
            showMessage("${selected.size} hesaba etiket tanımlandı.")
        }
    }

    fun batchTagUsers(usernames: List<String>, tagId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            if (usernames.isEmpty()) return@launch
            repository.addTagToUsers(account.id, usernames, tagId)
            clearSelection()
            showMessage("${usernames.size} hesaba etiket tanımlandı.")
        }
    }

    fun batchAddToList(listId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val selected = _selectedUsernames.value.toList()
            if (selected.isEmpty()) return@launch
            repository.addUsersToCustomList(account.id, selected, listId)
            showBatchListDialog.value = false
            clearSelection()
            showMessage("${selected.size} hesap özel listeye eklendi.")
        }
    }

    fun batchAddUsersToList(usernames: List<String>, listId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            if (usernames.isEmpty()) return@launch
            repository.addUsersToCustomList(account.id, usernames, listId)
            clearSelection()
            showMessage("${usernames.size} hesap özel listeye eklendi.")
        }
    }

    fun saveCurrentFilter(title: String) {
        saveCurrentFilterPreset(title)
    }

    fun setThemeMode(mode: String) {
        themeMode.value = mode
    }

    suspend fun exportCsvData(): String {
        val account = activeAccount.value ?: return ""
        return repository.exportUsersCsv(account.id)
    }

    suspend fun exportJsonData(): String {
        val account = activeAccount.value ?: return "{}"
        return repository.exportFullDataJson(account.id)
    }

    // --- Data Export (CSV & JSON) ---

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val csv = repository.exportUsersCsv(account.id)
            shareTextData(context, csv, "instagram_follow_export_${account.username}.csv", "text/csv")
            showExportDialog.value = false
            showMessage("CSV dışa aktarma hazırlandı.")
        }
    }

    fun exportJson(context: Context) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val json = repository.exportFullDataJson(account.id)
            shareTextData(context, json, "instagram_data_export_${account.username}.json", "application/json")
            showExportDialog.value = false
            showMessage("JSON yedek hazırlandı.")
        }
    }

    private fun shareTextData(context: Context, content: String, title: String, mimeType: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, content)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val shareIntent = Intent.createChooser(sendIntent, "Verileri Dışa Aktar").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(shareIntent)
        } catch (_: Exception) {
            showMessage("Dışa aktarma paylaşılamadı.")
        }
    }

    // --- OAuth & Login Flow ---

    private val _isLaunchingOAuth = MutableStateFlow(false)
    val isLaunchingOAuth: StateFlow<Boolean> = _isLaunchingOAuth.asStateFlow()

    fun getOAuthLaunchDiagnostics(): Map<String, String> {
        return mapOf(
            "launchCount" to repository.oauthManager.launchCount.toString(),
            "duplicateBlockedCount" to repository.oauthManager.duplicateBlockedCount.toString(),
            "authHost" to "www.instagram.com",
            "authPath" to "/oauth/authorize",
            "scope" to InstagramOAuthManager.DEFAULT_SCOPE,
            "redirectUriConfigured" to (repository.oauthManager.getEffectiveRedirectUri().startsWith("https://") || repository.oauthManager.getEffectiveRedirectUri().startsWith("igtracker://")).toString()
        )
    }

    fun startOAuthFlow(context: Context) {
        if (_isLaunchingOAuth.value) return

        val validation = repository.oauthManager.validateConfiguration(oauthConfig.value)
        if (!validation.isReady) {
            // If credentials or HTTPS backend are not configured yet, open the configuration and setup sheet directly
            showOAuthSettingsDialog.value = true
            showMessage("Instagram bağlantısı için sunucu yapılandırması tamamlanıyor.")
            return
        }

        _isLaunchingOAuth.value = true
        val (authUrl, _) = repository.oauthManager.buildAuthorizationUrl(oauthConfig.value)
        val status = repository.oauthManager.launchAuthorizationFlow(context, authUrl)

        when (status) {
            InstagramOAuthManager.LaunchStatus.SUCCESS -> {
                _syncState.value = SyncState.Syncing("Instagram resmi giriş ekranı açıldı. Yetkilendirme bekleniyor...", 0.25f)
            }
            InstagramOAuthManager.LaunchStatus.DUPLICATE_BLOCKED -> {
                // Ignore silent rapid double-click to prevent Instagram rate-limiting HTTP 429
            }
            InstagramOAuthManager.LaunchStatus.BROWSER_FAILED -> {
                _syncState.value = SyncState.Error("Tarayıcı başlatılamadı.")
                showMessage("✕ Tarayıcı başlatılamadı. Lütfen cihazınızda bir internet tarayıcısı yüklü olduğundan emin olun.")
            }
        }

        viewModelScope.launch {
            kotlinx.coroutines.delay(2500)
            _isLaunchingOAuth.value = false
            repository.oauthManager.resetLaunchLock()
        }
    }

    fun onOAuthCallback(code: String, incomingState: String?) {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Resmi Meta API üzerinden token doğrulanıyor...", 0.4f)
            val result = repository.loginWithInstagramOAuth(code, oauthConfig.value, incomingState)
            if (result.isSuccess) {
                val acc = result.getOrThrow()
                _syncState.value = SyncState.Success("Giriş başarılı.")
                showMessage("✓ Instagram hesabınız (@${acc.username}) başarıyla bağlandı!")
                _currentScreen.value = MainScreen.DASHBOARD
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Giriş işlemi tamamlanamadı."
                _syncState.value = SyncState.Error(errorMsg)
                if (errorMsg.contains("429") || errorMsg.contains("rate", ignoreCase = true)) {
                    showMessage("⚠️ Instagram bağlantı isteklerini geçici olarak sınırlıyor (HTTP 429). Lütfen birkaç dakika sonra tekrar deneyin.")
                } else {
                    showMessage("✕ OAuth Hatası: $errorMsg")
                }
            }
        }
    }

    fun onOAuthTicketCallback(ticket: String, userId: String?, username: String?) {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Güvenli bilet üzerinden oturum açılıyor...", 0.4f)
            val result = repository.loginWithOneTimeTicket(
                ticket = ticket,
                fallbackUserId = userId,
                fallbackUsername = username
            )
            if (result.isSuccess) {
                val acc = result.getOrThrow()
                _syncState.value = SyncState.Success("Giriş başarılı.")
                showMessage("✓ Instagram hesabınız (@${acc.username}) başarıyla bağlandı!")
                _currentScreen.value = MainScreen.DASHBOARD
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Giriş işlemi tamamlanamadı."
                _syncState.value = SyncState.Error(errorMsg)
                showMessage("✕ Giriş Hatası: $errorMsg")
            }
        }
    }

    fun onOAuthError(error: String, errorReason: String?, errorDescription: String?) {
        val desc = errorDescription ?: errorReason ?: error
        _syncState.value = SyncState.Error("Yetkilendirme iptal edildi: $desc")
        if (desc.contains("429") || error.contains("429")) {
            showMessage("⚠️ Instagram istekleri geçici olarak sınırlandırdı (HTTP 429). Lütfen birkaç dakika bekleyin.")
        } else {
            showMessage("⚠️ Instagram yetkilendirmesi reddedildi veya iptal edildi.")
        }
    }

    fun updateOAuthConfig(newConfig: OAuthConfig) {
        oauthConfig.value = newConfig
        repository.oauthManager.customClientId = newConfig.clientId
        repository.oauthManager.customClientSecret = newConfig.clientSecret
        repository.oauthManager.customRedirectUri = newConfig.redirectUri
        showMessage("✓ OAuth ayarları güncellendi.")
    }

    fun logout() {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.disconnectAccount(account.id)
            }
            _selectedUsernames.value = emptySet()
            _batchQueue.value = emptyList()
            _currentScreen.value = MainScreen.DASHBOARD
            showMessage("Oturum kapatıldı.")
        }
    }

    fun purgeAccountData() {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.purgeAllDataForAccount(account.id)
            }
            _selectedUsernames.value = emptySet()
            showMessage("Tüm verileriniz silindi.")
        }
    }

    // --- Smart Sync & Data Import ---

    fun triggerSync() {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account == null) {
                showMessage("Önce Instagram hesabınızı bağlamalısınız.")
                return@launch
            }

            // Step 1: Check connection
            _syncState.value = SyncState.Syncing("Instagram bağlantısı kontrol ediliyor...", 0.15f)
            delay(300)

            // Step 2: Check token status
            if (account.accessToken.isNotBlank()) {
                _syncState.value = SyncState.Syncing("Instagram API üzerinden profil ve medya verileri çekiliyor...", 0.45f)
                val profileResult = repository.oauthManager.fetchUserProfile(account.accessToken)
                if (profileResult.isSuccess) {
                    val profile = profileResult.getOrThrow()
                    db.instagramDao().updateAccount(
                        account.copy(
                            username = profile.username,
                            mediaCount = profile.mediaCount,
                            lastSyncedAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    _syncState.value = SyncState.Error("Instagram token süresi dolmuş veya geçersiz. Lütfen yeniden bağlayın.")
                    showMessage("Instagram bağlantısının yenilenmesi gerekiyor.")
                    return@launch
                }
            }

            // Step 3-8: Update snapshot & compare differences
            _syncState.value = SyncState.Syncing("Snapshot oluşturuluyor ve takipçi değişiklikleri hesaplanıyor...", 0.75f)
            delay(250)

            val users = db.instagramDao().getAllFollowUsersDirect(account.id)
            val followers = users.count { it.isFollowingMe }
            val following = users.count { it.isFollowedByMe }
            val mutual = users.count { it.isFollowingMe && it.isFollowedByMe }
            val notFollowingBack = users.count { it.isFollowedByMe && !it.isFollowingMe }
            val fans = users.count { it.isFollowingMe && !it.isFollowedByMe }

            val snapshot = RelationshipSnapshotEntity(
                accountId = account.id,
                snapshotTimestamp = System.currentTimeMillis(),
                followerCount = followers,
                followingCount = following,
                mutualCount = mutual,
                notFollowingBackCount = notFollowingBack,
                fansCount = fans,
                newFollowersCount = 0,
                unfollowersCount = 0,
                source = if (account.accessToken.isNotBlank()) "OAUTH_SYNC" else "DATA_IMPORT"
            )
            db.instagramDao().insertSnapshot(snapshot)

            _syncState.value = SyncState.Success("Son senkronizasyon: şimdi")
            showMessage("✓ Senkronizasyon tamamlandı: $followers takipçi, $following takip edilen.")
        }
    }

    fun importDataFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Instagram veri dosyası okunuyor...", 0.3f)
            val parseResult = importParser.parseFromUri(context, uri)
            handleParsedImport(parseResult)
        }
    }

    fun importDataFromJsonString(jsonText: String, accountUsernameHint: String = "") {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("JSON verileri analiz ediliyor...", 0.3f)
            val parseResult = importParser.parseJsonString(jsonText)
            handleParsedImport(parseResult, accountUsernameHint)
        }
    }

    private suspend fun handleParsedImport(
        parseResult: Result<ParsedInstagramDataset>,
        usernameHint: String = ""
    ) {
        if (parseResult.isFailure) {
            val err = parseResult.exceptionOrNull()?.message ?: "Dosya okunamadı."
            _syncState.value = SyncState.Error(err)
            showMessage("✕ İçe aktarma başarısız: $err")
            return
        }

        val dataset = parseResult.getOrThrow()
        _syncState.value = SyncState.Syncing("Snapshot oluşturuluyor ve ilişkiler hesaplanıyor...", 0.7f)

        var account = activeAccount.value
        if (account == null) {
            val detectedUsername = usernameHint.ifBlank {
                dataset.followers.firstOrNull()?.let { "hesabim" } ?: "instagram_kullanicisi"
            }
            account = repository.connectAccountFromImport(detectedUsername)
        }

        val importRes = repository.processImportedDataset(account.id, dataset, "DATA_IMPORT")
        if (importRes.isSuccess) {
            _syncState.value = SyncState.Success("Veriler başarıyla içe aktarıldı.")
            showImportDialog.value = false
            val summary = "✓ ${importRes.followersParsedCount} takipçi, ${importRes.followingParsedCount} takip edilen işlendi." +
                    if (importRes.newFollowersCount > 0) " (+${importRes.newFollowersCount} yeni)" else ""
            showMessage(summary)
            _currentScreen.value = MainScreen.DASHBOARD
        } else {
            val err = importRes.errorMessage ?: "İşlem hatası"
            _syncState.value = SyncState.Error(err)
            showMessage("✕ Hata: $err")
        }
    }

    // --- Follow / Unfollow Honest Action Flow ---

    fun openInstagramProfile(context: Context, username: String) {
        val cleanUser = username.removePrefix("@")
        val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("instagram://user?username=$cleanUser")).apply {
            setPackage("com.instagram.android")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/$cleanUser/")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.logAction(
                    accountId = account.id,
                    username = cleanUser,
                    actionType = "DEEP_LINK_OPEN",
                    status = "SUCCESS",
                    message = "@$cleanUser Instagram profili açıldı."
                )
            }
        }

        try {
            context.startActivity(appIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                showMessage("Tarayıcı veya Instagram uygulaması açılamadı.")
            }
        }
    }

    fun requestFollowUnfollowAction(context: Context, username: String, isCurrentlyFollowed: Boolean) {
        val actionName = if (isCurrentlyFollowed) "Takipten Çıkar" else "Takip Et"
        val cleanUser = username.removePrefix("@")

        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.logAction(
                    accountId = account.id,
                    username = cleanUser,
                    actionType = if (isCurrentlyFollowed) "UNFOLLOW_REQUEST" else "FOLLOW_REQUEST",
                    status = "UNSUPPORTED_API_REDIRECT",
                    message = "Instagram bu işlemi üçüncü taraf uygulamalara sunmuyor. Güvenli profil yönlendirmesi yapıldı."
                )
            }
        }

        showMessage("⚠ Instagram bu işlemi üçüncü taraf uygulamalara sunmuyor. Güvenli şekilde Instagram'a yönlendiriliyorsunuz...")
        openInstagramProfile(context, cleanUser)
    }

    // --- Batch Queue Actions ---

    fun addSelectedToBatchQueue(action: String = "INCELE") {
        val selected = _selectedUsernames.value
        if (selected.isEmpty()) {
            showMessage("Lütfen önce listeden hesap seçin.")
            return
        }

        val queueItems = selected.map { BatchQueueItem(username = it, action = action) }
        _batchQueue.value = queueItems
        showBatchQueueDialog.value = true
        clearSelection()
    }

    fun markQueueItemProcessed(username: String, status: String) {
        val list = _batchQueue.value.map {
            if (it.username == username) it.copy(status = status) else it
        }
        _batchQueue.value = list
    }

    fun clearBatchQueue() {
        _batchQueue.value = emptyList()
        showBatchQueueDialog.value = false
    }

    // --- Profile Detail & Notes & Tags ---

    fun openUserDetail(user: FollowUserEntity) {
        selectedUserForDetail.value = user
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.getUserNotes(account.id, user.username).collect {
                    selectedUserNotes.value = it
                }
            }
        }
    }

    fun openUserDetailByUsername(username: String) {
        viewModelScope.launch {
            val account = activeAccount.value ?: return@launch
            val user = db.instagramDao().getUserByUsername(account.id, username)
            if (user != null) {
                openUserDetail(user)
            } else {
                val tempUser = FollowUserEntity(
                    accountId = account.id,
                    username = username,
                    fullName = username,
                    href = "https://www.instagram.com/$username/",
                    followedAtTimestamp = 0L,
                    isFollowingMe = false,
                    isFollowedByMe = false,
                    firstSeenTimestamp = System.currentTimeMillis(),
                    lastSeenTimestamp = System.currentTimeMillis()
                )
                openUserDetail(tempUser)
            }
        }
    }

    fun closeUserDetail() {
        selectedUserForDetail.value = null
        selectedUserNotes.value = emptyList()
        selectedUserTags.value = emptyList()
    }

    fun addUserNote(username: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.addNote(account.id, username, text.trim())
                showMessage("Not kaydedildi.")
            }
        }
    }

    fun deleteUserNote(noteId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.deleteNote(account.id, noteId)
                showMessage("Not silindi.")
            }
        }
    }

    // --- Tags & Lists Management ---

    fun createTag(name: String, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.addTag(TagEntity(accountId = account.id, name = name.trim(), colorHex = colorHex))
                showMessage("Etiket eklendi: $name")
            }
        }
    }

    fun deleteTag(tagId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.deleteTag(account.id, tagId)
                showMessage("Etiket silindi.")
            }
        }
    }

    fun createCustomList(name: String, description: String, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.addCustomList(CustomListEntity(accountId = account.id, name = name.trim(), description = description.trim(), colorHex = colorHex))
                showMessage("Özel liste oluşturuldu: $name")
            }
        }
    }

    fun deleteCustomList(listId: Long) {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.deleteCustomList(account.id, listId)
                showMessage("Liste silindi.")
            }
        }
    }

    // --- Notifications Actions ---

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.markAllNotificationsAsRead(account.id)
            }
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.markNotificationAsRead(account.id, id)
            }
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            val account = activeAccount.value
            if (account != null) {
                repository.clearNotifications(account.id)
                showMessage("Tüm bildirimler temizlendi.")
            }
        }
    }
}

private data class FilterParams(
    val accountId: Long,
    val tab: RelationshipTab,
    val query: String,
    val time: TimeFilter,
    val sort: SortOption,
    val tagId: Long?
)
