package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.BatchActionQueueDialog
import com.example.ui.components.BatchListDialog
import com.example.ui.components.BatchTagDialog
import com.example.ui.components.CommandPaletteDialog
import com.example.ui.components.ExportDataDialog
import com.example.ui.components.ImportDataDialog
import com.example.ui.components.OAuthSettingsDialog
import com.example.ui.components.ProfileDetailBottomSheet
import com.example.ui.components.SaveFilterDialog
import com.example.ui.components.TopNavigationHeader
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.RelationshipListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TagsListsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainScreen
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var mainViewModel: MainViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            mainViewModel = vm
            InstagramTrackerApp(viewModel = vm)
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        val scheme = uri.scheme ?: ""
        val host = uri.host ?: ""

        // Check if matching our OAuth callback redirect uri
        if ((scheme == "igtracker" && host == "oauth-callback") ||
            (scheme == "https" && host == "igtracker.app" && uri.path?.startsWith("/oauth/callback") == true)
        ) {
            val ticket = uri.getQueryParameter("ticket")
            val userId = uri.getQueryParameter("userId")
            val username = uri.getQueryParameter("username")
            val code = uri.getQueryParameter("code")
            val state = uri.getQueryParameter("state")
            val error = uri.getQueryParameter("error")
            val errorReason = uri.getQueryParameter("error_reason")
            val errorDescription = uri.getQueryParameter("error_description")

            if (!ticket.isNullOrBlank()) {
                mainViewModel?.onOAuthTicketCallback(ticket, userId, username)
            } else if (code != null) {
                mainViewModel?.onOAuthCallback(code, state)
            } else if (error != null) {
                mainViewModel?.onOAuthError(error, errorReason, errorDescription)
            }
        }
    }
}

@Composable
fun InstagramTrackerApp(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDark = when (themeMode) {
        "LIGHT" -> false
        "SYSTEM" -> systemDark
        else -> true // default sleek dark
    }

    val activeAccount by viewModel.activeAccount.collectAsState()
    val allAccounts by viewModel.allAccounts.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsState()
    val filteredUsers by viewModel.filteredUsers.collectAsState()
    val activeTab by viewModel.activeRelationshipTab.collectAsState()
    val selectedUsernames by viewModel.selectedUsernames.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val timeFilter by viewModel.timeFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val snapshots by viewModel.snapshots.collectAsState()
    val events by viewModel.relationshipEvents.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotifCount by viewModel.unreadNotificationCount.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val selectedTagId by viewModel.selectedTagId.collectAsState()
    val customLists by viewModel.customLists.collectAsState()
    val savedFilters by viewModel.savedFilters.collectAsState()
    val actionLogs by viewModel.actionLogs.collectAsState()
    val batchQueue by viewModel.batchQueue.collectAsState()
    val oauthConfig by viewModel.oauthConfig.collectAsState()
    val isLaunchingOAuth by viewModel.isLaunchingOAuth.collectAsState()

    // Dialog state collectors
    val showOAuthSettings by viewModel.showOAuthSettingsDialog.collectAsState()
    val showImport by viewModel.showImportDialog.collectAsState()
    val showCommandPalette by viewModel.showCommandPalette.collectAsState()
    val showBatchQueue by viewModel.showBatchQueueDialog.collectAsState()
    val selectedUserForDetail by viewModel.selectedUserForDetail.collectAsState()
    val selectedUserNotes by viewModel.selectedUserNotes.collectAsState()

    // Local Dialog States
    var showBatchTagDialog by remember { mutableStateOf(false) }
    var showBatchListDialog by remember { mutableStateOf(false) }
    var showSaveFilterDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val userMessage by viewModel.userMessage.collectAsState()

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    fun shareExportedData(text: String, mimeType: String, title: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = mimeType
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    }

    MyApplicationTheme(darkTheme = isDark) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (activeAccount != null) {
                    TopNavigationHeader(
                        account = activeAccount,
                        syncState = syncState,
                        unreadNotificationCount = unreadNotifCount,
                        onSyncClick = { viewModel.triggerSync() },
                        onImportClick = { viewModel.showImportDialog.value = true },
                        onSearchClick = { viewModel.showCommandPalette.value = true },
                        onNotificationsClick = { viewModel.navigateTo(MainScreen.NOTIFICATIONS) }
                    )
                }
            },
            bottomBar = {
                if (activeAccount != null) {
                    AppBottomNavigationBar(
                        currentScreen = currentScreen,
                        onScreenSelected = { viewModel.navigateTo(it) }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (activeAccount == null) {
                    // Login / Onboarding Screen
                    LoginScreen(
                        onLoginClick = {
                            viewModel.startOAuthFlow(context)
                        },
                        onImportClick = {
                            viewModel.showImportDialog.value = true
                        },
                        onOAuthSettingsClick = {
                            viewModel.showOAuthSettingsDialog.value = true
                        },
                        isLaunchingOAuth = isLaunchingOAuth
                    )
                } else {
                    // Authenticated Application Screens
                    when (currentScreen) {
                        MainScreen.DASHBOARD -> {
                            DashboardScreen(
                                account = activeAccount,
                                allAccounts = allAccounts,
                                metrics = dashboardMetrics,
                                events = events,
                                syncState = syncState,
                                onTabSelected = { tab ->
                                    viewModel.selectRelationshipTab(tab)
                                },
                                onNavigateScreen = { screen ->
                                    viewModel.navigateTo(screen)
                                },
                                onSyncClick = { viewModel.triggerSync() },
                                onImportClick = { viewModel.showImportDialog.value = true },
                                onSwitchAccount = { viewModel.switchAccount(it) },
                                onEventUserClick = { viewModel.openUserDetailByUsername(it) }
                            )
                        }

                        MainScreen.RELATIONSHIPS -> {
                            RelationshipListScreen(
                                currentTab = activeTab,
                                users = filteredUsers,
                                selectedUsernames = selectedUsernames,
                                searchQuery = searchQuery,
                                timeFilter = timeFilter,
                                sortOption = sortOption,
                                tags = tags,
                                selectedTagId = selectedTagId,
                                savedFilters = savedFilters,
                                onTabSelected = { viewModel.selectRelationshipTab(it) },
                                onSearchChange = { viewModel.searchQuery.value = it },
                                onTimeFilterChange = { viewModel.timeFilter.value = it },
                                onSortChange = { viewModel.sortOption.value = it },
                                onTagFilterChange = { viewModel.selectedTagId.value = it },
                                onSaveFilterClick = { showSaveFilterDialog = true },
                                onApplySavedFilter = { viewModel.applySavedFilter(it) },
                                onToggleSelectUser = { viewModel.toggleUserSelection(it) },
                                onSelectAll = { viewModel.selectAllFilteredUsers(it) },
                                onClearSelection = { viewModel.clearSelection() },
                                onAddToBatchQueue = { viewModel.addSelectedToBatchQueue() },
                                onBatchTagClick = { showBatchTagDialog = true },
                                onBatchListClick = { showBatchListDialog = true },
                                onOpenUserDetail = { viewModel.openUserDetail(it) },
                                onOpenInstagram = { viewModel.openInstagramProfile(context, it) }
                            )
                        }

                        MainScreen.ANALYTICS -> {
                            AnalyticsScreen(
                                metrics = dashboardMetrics,
                                snapshots = snapshots
                            )
                        }

                        MainScreen.HISTORY -> {
                            HistoryScreen(
                                events = events,
                                actionLogs = actionLogs
                            )
                        }

                        MainScreen.NOTIFICATIONS -> {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                onMarkRead = { viewModel.markNotificationRead(it) },
                                onClearAll = { viewModel.clearAllNotifications() }
                            )
                        }

                        MainScreen.TAGS_LISTS -> {
                            TagsListsScreen(
                                tags = tags,
                                customLists = customLists,
                                onCreateTag = { name, color -> viewModel.createTag(name, color) },
                                onDeleteTag = { viewModel.deleteTag(it) },
                                onCreateList = { name, desc, color -> viewModel.createCustomList(name, desc, color) },
                                onDeleteList = { viewModel.deleteCustomList(it) }
                            )
                        }

                        MainScreen.SETTINGS -> {
                            SettingsScreen(
                                account = activeAccount,
                                themeMode = themeMode,
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onOpenOAuthSettings = { viewModel.showOAuthSettingsDialog.value = true },
                                onImportData = { viewModel.showImportDialog.value = true },
                                onExportData = { showExportDialog = true },
                                onSyncNow = { viewModel.triggerSync() },
                                onLogout = { viewModel.logout() },
                                onPurgeData = { viewModel.purgeAccountData() }
                            )
                        }
                    }
                }
            }
        }

        // --- Dialogs and Bottom Sheets ---

        if (showImport) {
            ImportDataDialog(
                onDismiss = { viewModel.showImportDialog.value = false },
                onFileSelected = { ctx, uri -> viewModel.importDataFromUri(ctx, uri) },
                onPasteJson = { json, hint -> viewModel.importDataFromJsonString(json, hint) }
            )
        }

        if (showOAuthSettings) {
            OAuthSettingsDialog(
                currentConfig = oauthConfig,
                onSave = { newConfig -> viewModel.updateOAuthConfig(newConfig) },
                onSaveAndLaunch = { newConfig ->
                    viewModel.updateOAuthConfig(newConfig)
                    viewModel.startOAuthFlow(context)
                },
                onDismiss = { viewModel.showOAuthSettingsDialog.value = false }
            )
        }

        if (showBatchQueue) {
            BatchActionQueueDialog(
                queue = batchQueue,
                onOpenUser = { username -> viewModel.openInstagramProfile(context, username) },
                onMarkDone = { username -> viewModel.markQueueItemProcessed(username, "TAMAMLANDI") },
                onClear = { viewModel.clearBatchQueue() },
                onDismiss = { viewModel.showBatchQueueDialog.value = false }
            )
        }

        if (showBatchTagDialog) {
            BatchTagDialog(
                tags = tags,
                selectedUserCount = selectedUsernames.size,
                onDismiss = { showBatchTagDialog = false },
                onConfirm = { tagId ->
                    viewModel.batchTagUsers(selectedUsernames.toList(), tagId)
                    showBatchTagDialog = false
                }
            )
        }

        if (showBatchListDialog) {
            BatchListDialog(
                lists = customLists,
                selectedUserCount = selectedUsernames.size,
                onDismiss = { showBatchListDialog = false },
                onConfirm = { listId ->
                    viewModel.batchAddUsersToList(selectedUsernames.toList(), listId)
                    showBatchListDialog = false
                }
            )
        }

        if (showSaveFilterDialog) {
            SaveFilterDialog(
                onDismiss = { showSaveFilterDialog = false },
                onSave = { title ->
                    viewModel.saveCurrentFilter(title)
                    showSaveFilterDialog = false
                }
            )
        }

        if (showExportDialog) {
            ExportDataDialog(
                onDismiss = { showExportDialog = false },
                onExportCsv = {
                    showExportDialog = false
                    coroutineScope.launch {
                        val csvData = viewModel.exportCsvData()
                        shareExportedData(csvData, "text/csv", "Instagram Verilerini Dışa Aktar (CSV)")
                    }
                },
                onExportJson = {
                    showExportDialog = false
                    coroutineScope.launch {
                        val jsonData = viewModel.exportJsonData()
                        shareExportedData(jsonData, "application/json", "Instagram Veri Yedeği (JSON)")
                    }
                }
            )
        }

        if (showCommandPalette) {
            CommandPaletteDialog(
                onDismiss = { viewModel.showCommandPalette.value = false },
                onNavigateTab = { tab -> viewModel.selectRelationshipTab(tab) },
                onNavigateScreen = { screen -> viewModel.navigateTo(screen) },
                onTriggerSync = { viewModel.triggerSync() },
                onTriggerImport = { viewModel.showImportDialog.value = true }
            )
        }

        selectedUserForDetail?.let { user ->
            ProfileDetailBottomSheet(
                user = user,
                notes = selectedUserNotes,
                onDismiss = { viewModel.closeUserDetail() },
                onOpenInstagram = { username -> viewModel.openInstagramProfile(context, username) },
                onAddNote = { username, text -> viewModel.addUserNote(username, text) },
                onDeleteNote = { noteId -> viewModel.deleteUserNote(noteId) }
            )
        }
    }
}
