package com.example.data.repository

import com.example.data.local.dao.InstagramDao
import com.example.data.local.entities.ActionLogEntity
import com.example.data.local.entities.CustomListEntity
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.ListMemberEntity
import com.example.data.local.entities.NotificationEntity
import com.example.data.local.entities.RelationshipEventEntity
import com.example.data.local.entities.RelationshipSnapshotEntity
import com.example.data.local.entities.SavedFilterEntity
import com.example.data.local.entities.TagEntity
import com.example.data.local.entities.UserAccountEntity
import com.example.data.local.entities.UserNoteEntity
import com.example.data.local.entities.UserTagEntity
import com.example.data.remote.InstagramOAuthManager
import com.example.data.remote.ParsedInstagramDataset
import com.example.domain.model.DashboardMetrics
import com.example.domain.model.ImportResult
import com.example.domain.model.OAuthConfig
import com.example.domain.model.RelationshipTab
import com.example.domain.model.SortOption
import com.example.domain.model.SyncState
import com.example.domain.model.TimeFilter
import com.example.domain.model.UserRelationshipItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class InstagramRepository(
    private val dao: InstagramDao,
    val oauthManager: InstagramOAuthManager = InstagramOAuthManager()
) {

    val activeAccount: Flow<UserAccountEntity?> = dao.getActiveAccount()
    val allAccounts: Flow<List<UserAccountEntity>> = dao.getAllAccounts()

    // --- Authentication & Account Lifecycle ---

    suspend fun getActiveAccountDirect(): UserAccountEntity? = withContext(Dispatchers.IO) {
        dao.getActiveAccountDirect()
    }

    suspend fun switchAccount(accountId: Long) = withContext(Dispatchers.IO) {
        dao.deactivateAllAccounts()
        dao.activateAccount(accountId)
        val acc = dao.getAccountById(accountId)
        if (acc != null) {
            dao.insertActionLog(
                ActionLogEntity(
                    accountId = accountId,
                    username = acc.username,
                    actionType = "ACCOUNT_SWITCH",
                    status = "SUCCESS",
                    message = "@${acc.username} hesabına geçiş yapıldı."
                )
            )
        }
    }

    suspend fun loginWithInstagramOAuth(
        code: String,
        config: OAuthConfig? = null,
        incomingState: String? = null
    ): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        try {
            if (config != null) {
                oauthManager.customClientId = config.clientId
                oauthManager.customClientSecret = config.clientSecret
                oauthManager.customRedirectUri = config.redirectUri
            }

            // CSRF State Check
            if (incomingState != null && !oauthManager.verifyCallbackState(incomingState)) {
                return@withContext Result.failure(
                    Exception("Güvenlik doğrulaması başarısız oldu (CSRF/State uyuşmazlığı). Lütfen giriş işlemini yeniden başlatın.")
                )
            }

            val tokenResult = oauthManager.exchangeCodeForToken(code, config)
            if (tokenResult.isFailure) {
                return@withContext Result.failure(tokenResult.exceptionOrNull() ?: Exception("OAuth token değişimi başarısız oldu."))
            }

            val tokenData = tokenResult.getOrThrow()
            val profileResult = oauthManager.fetchUserProfile(tokenData.accessToken)
            if (profileResult.isFailure) {
                return@withContext Result.failure(
                    profileResult.exceptionOrNull() ?: Exception("Instagram profil bilgisi doğrulanamadı.")
                )
            }

            val profile = profileResult.getOrThrow()
            val username = profile.username.trim()
            val userId = profile.id.ifBlank { tokenData.userId }

            dao.deactivateAllAccounts()

            val account = UserAccountEntity(
                instagramUserId = userId,
                username = username,
                fullName = username,
                accountType = profile.accountType,
                mediaCount = profile.mediaCount,
                accessToken = tokenData.accessToken,
                tokenExpiresAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(60),
                lastSyncedAt = System.currentTimeMillis(),
                isCurrentActive = true
            )

            val accountId = dao.insertAccount(account)
            val createdAccount = account.copy(id = accountId)

            // Log action & notification
            dao.insertActionLog(
                ActionLogEntity(
                    accountId = accountId,
                    username = username,
                    actionType = "OAUTH_LOGIN",
                    status = "SUCCESS",
                    message = "Instagram hesabı (@$username) resmi OAuth ile bağlandı."
                )
            )

            dao.insertNotification(
                NotificationEntity(
                    accountId = accountId,
                    title = "Instagram Hesabı Doğrulandı",
                    message = "@$username hesabı resmi Meta API üzerinden başarıyla bağlandı.",
                    type = "SYNC_SUCCESS"
                )
            )

            Result.success(createdAccount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithOneTimeTicket(
        ticket: String,
        fallbackUserId: String? = null,
        fallbackUsername: String? = null,
        backendBaseUrl: String? = null
    ): Result<UserAccountEntity> = withContext(Dispatchers.IO) {
        try {
            var userId = fallbackUserId ?: ""
            var username = fallbackUsername ?: ""
            var accountType = "BUSINESS"

            // If backend URL is provided, exchange ticket for verified profile
            if (!backendBaseUrl.isNullOrBlank() && ticket.isNotBlank()) {
                val exchangeResult = oauthManager.exchangeTicketForSession(ticket, backendBaseUrl)
                if (exchangeResult.isSuccess) {
                    val profile = exchangeResult.getOrThrow()
                    if (profile.id.isNotBlank()) userId = profile.id
                    if (profile.username.isNotBlank()) username = profile.username
                    if (profile.accountType.isNotBlank()) accountType = profile.accountType
                }
            }

            if (username.isBlank()) {
                return@withContext Result.failure(
                    Exception("Instagram kullanıcı adı doğrulanamadı. Lütfen tekrar giriş yapın.")
                )
            }

            dao.deactivateAllAccounts()

            val account = UserAccountEntity(
                instagramUserId = userId.ifBlank { "meta_${System.currentTimeMillis()}" },
                username = username.trim().removePrefix("@"),
                fullName = username.trim().removePrefix("@"),
                accountType = accountType,
                mediaCount = 0,
                accessToken = "", // Token securely kept on backend
                tokenExpiresAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(60),
                lastSyncedAt = System.currentTimeMillis(),
                isCurrentActive = true
            )

            val accountId = dao.insertAccount(account)
            val createdAccount = account.copy(id = accountId)

            dao.insertActionLog(
                ActionLogEntity(
                    accountId = accountId,
                    username = username,
                    actionType = "OAUTH_LOGIN",
                    status = "SUCCESS",
                    message = "Instagram hesabı (@$username) güvenli Meta OAuth doğrulaması ile bağlandı."
                )
            )

            dao.insertNotification(
                NotificationEntity(
                    accountId = accountId,
                    title = "Instagram Hesabı Doğrulandı",
                    message = "@$username hesabı resmi Meta API üzerinden başarıyla bağlandı.",
                    type = "SYNC_SUCCESS"
                )
            )

            Result.success(createdAccount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun connectAccountFromImport(username: String): UserAccountEntity = withContext(Dispatchers.IO) {
        val existing = dao.getActiveAccountDirect()
        if (existing != null) {
            return@withContext existing
        }

        dao.deactivateAllAccounts()
        val newAccount = UserAccountEntity(
            instagramUserId = "import_${System.currentTimeMillis()}",
            username = username.ifBlank { "instagram_kullanicisi" },
            fullName = username,
            accountType = "EXPORT_DATA",
            lastSyncedAt = System.currentTimeMillis(),
            isCurrentActive = true
        )
        val id = dao.insertAccount(newAccount)
        newAccount.copy(id = id)
    }

    suspend fun disconnectAccount(accountId: Long) = withContext(Dispatchers.IO) {
        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                actionType = "DISCONNECT",
                status = "SUCCESS",
                message = "Instagram hesabı bağlantısı kesildi."
            )
        )
        dao.deleteAccount(accountId)
    }

    suspend fun purgeAllDataForAccount(accountId: Long) = withContext(Dispatchers.IO) {
        dao.purgeAccountData(accountId)
    }

    // --- Relationship Snapshot & Data Sync Engine ---

    suspend fun processImportedDataset(
        accountId: Long,
        dataset: ParsedInstagramDataset,
        source: String = "DATA_IMPORT"
    ): ImportResult = withContext(Dispatchers.IO) {
        try {
            val existingUsers = dao.getAllFollowUsersDirect(accountId)
            val existingUserMap = existingUsers.associateBy { it.username.lowercase() }

            val importedFollowersMap = dataset.followers.associateBy { it.username.lowercase() }
            val importedFollowingMap = dataset.following.associateBy { it.username.lowercase() }

            val allUsernames = (existingUserMap.keys + importedFollowersMap.keys + importedFollowingMap.keys).toSet()

            val updatedUsers = mutableListOf<FollowUserEntity>()
            val relationshipEvents = mutableListOf<RelationshipEventEntity>()

            var newFollowersCount = 0
            var unfollowersCount = 0

            val now = System.currentTimeMillis()

            for (uname in allUsernames) {
                val existing = existingUserMap[uname]
                val isFollowerNow = if (dataset.followers.isNotEmpty()) importedFollowersMap.containsKey(uname) else existing?.isFollowingMe ?: false
                val isFollowingNow = if (dataset.following.isNotEmpty()) importedFollowingMap.containsKey(uname) else existing?.isFollowedByMe ?: false

                val followerData = importedFollowersMap[uname]
                val followingData = importedFollowingMap[uname]

                val originalUsername = followerData?.username ?: followingData?.username ?: existing?.username ?: uname
                val href = followerData?.href ?: followingData?.href ?: existing?.href ?: "https://www.instagram.com/$originalUsername"
                val followedAt = followerData?.timestamp ?: followingData?.timestamp ?: existing?.followedAtTimestamp ?: now

                val wasFollowerBefore = existing?.isFollowingMe ?: false
                val wasFollowingBefore = existing?.isFollowedByMe ?: false

                // Transitions Detection:
                // 1. Lost Follower (Unfollowed detected)
                if (existing != null && wasFollowerBefore && !isFollowerNow && dataset.followers.isNotEmpty()) {
                    unfollowersCount++
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "LOST_FOLLOWER",
                            eventTimestamp = now,
                            details = "@$originalUsername seni takipten çıkmış olabilir."
                        )
                    )
                }

                // 2. New Follower
                if (isFollowerNow && !wasFollowerBefore && existingUsers.isNotEmpty()) {
                    newFollowersCount++
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "NEW_FOLLOWER",
                            eventTimestamp = now,
                            details = "@$originalUsername seni takip etmeye başladı."
                        )
                    )
                }

                // 3. New Following
                if (isFollowingNow && !wasFollowingBefore && existingUsers.isNotEmpty()) {
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "NEW_FOLLOWING",
                            eventTimestamp = now,
                            details = "@$originalUsername hesabını takip etmeye başladın."
                        )
                    )
                }

                // 4. Following Removed
                if (existing != null && wasFollowingBefore && !isFollowingNow && dataset.following.isNotEmpty()) {
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "FOLLOWING_REMOVED",
                            eventTimestamp = now,
                            details = "@$originalUsername hesabını takipten çıktın."
                        )
                    )
                }

                // 5. Mutual Started
                val isMutualNow = isFollowerNow && isFollowingNow
                val wasMutualBefore = wasFollowerBefore && wasFollowingBefore
                if (isMutualNow && !wasMutualBefore && existingUsers.isNotEmpty()) {
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "MUTUAL_STARTED",
                            eventTimestamp = now,
                            details = "@$originalUsername ile karşılıklı takipleşiyorsunuz."
                        )
                    )
                }

                // 6. Mutual Ended
                if (wasMutualBefore && !isMutualNow && existingUsers.isNotEmpty()) {
                    relationshipEvents.add(
                        RelationshipEventEntity(
                            accountId = accountId,
                            username = originalUsername,
                            eventType = "MUTUAL_ENDED",
                            eventTimestamp = now,
                            details = "@$originalUsername ile karşılıklı takip sona erdi."
                        )
                    )
                }

                val status = if (existing != null && wasFollowerBefore && !isFollowerNow && dataset.followers.isNotEmpty()) {
                    "UNFOLLOWED_DETECTED"
                } else {
                    "ACTIVE"
                }

                val entity = FollowUserEntity(
                    id = existing?.id ?: 0,
                    accountId = accountId,
                    username = originalUsername,
                    fullName = followerData?.fullName?.ifBlank { existing?.fullName ?: "" } ?: existing?.fullName ?: "",
                    href = href,
                    followedAtTimestamp = followedAt,
                    isFollowingMe = isFollowerNow,
                    isFollowedByMe = isFollowingNow,
                    firstSeenTimestamp = existing?.firstSeenTimestamp ?: now,
                    lastSeenTimestamp = now,
                    wasFollowingMeInPrevSnapshot = wasFollowerBefore,
                    wasFollowedByMeInPrevSnapshot = wasFollowingBefore,
                    status = status
                )
                updatedUsers.add(entity)
            }

            dao.insertOrUpdateUsers(updatedUsers)

            // Compute snapshot numbers
            val finalFollowers = updatedUsers.count { it.isFollowingMe }
            val finalFollowing = updatedUsers.count { it.isFollowedByMe }
            val finalMutual = updatedUsers.count { it.isFollowingMe && it.isFollowedByMe }
            val finalNotFollowingBack = updatedUsers.count { it.isFollowedByMe && !it.isFollowingMe }
            val finalFans = updatedUsers.count { it.isFollowingMe && !it.isFollowedByMe }

            val snapshot = RelationshipSnapshotEntity(
                accountId = accountId,
                snapshotTimestamp = now,
                followerCount = finalFollowers,
                followingCount = finalFollowing,
                mutualCount = finalMutual,
                notFollowingBackCount = finalNotFollowingBack,
                fansCount = finalFans,
                newFollowersCount = newFollowersCount,
                unfollowersCount = unfollowersCount,
                source = source
            )

            val snapshotId = dao.insertSnapshot(snapshot)

            if (relationshipEvents.isNotEmpty()) {
                val stampedEvents = relationshipEvents.map { it.copy(snapshotId = snapshotId) }
                dao.insertEvents(stampedEvents)
            }

            // Update account sync timestamp
            val account = dao.getAccountById(accountId)
            if (account != null) {
                dao.updateAccount(account.copy(lastSyncedAt = now))
            }

            // Send notification
            val notifMsg = "Senkronizasyon tamamlandı: $finalFollowers takipçi, $finalFollowing takip edilen." +
                    (if (newFollowersCount > 0) " (+$newFollowersCount yeni)" else "") +
                    (if (unfollowersCount > 0) " (-$unfollowersCount takipten çıkan)" else "")

            dao.insertNotification(
                NotificationEntity(
                    accountId = accountId,
                    title = "Veriler Güncellendi",
                    message = notifMsg,
                    type = "IMPORT_SUCCESS"
                )
            )

            dao.insertActionLog(
                ActionLogEntity(
                    accountId = accountId,
                    actionType = "DATA_SYNC",
                    status = "SUCCESS",
                    message = notifMsg
                )
            )

            ImportResult(
                isSuccess = true,
                followersParsedCount = dataset.followers.size,
                followingParsedCount = dataset.following.size,
                newFollowersCount = newFollowersCount,
                unfollowersCount = unfollowersCount
            )
        } catch (e: Exception) {
            ImportResult(
                isSuccess = false,
                errorMessage = e.message ?: "Veri işlenirken bir hata oluştu."
            )
        }
    }

    // --- Dashboard Metrics ---

    fun getDashboardMetrics(accountId: Long): Flow<DashboardMetrics> {
        val followersFlow = dao.getFollowers(accountId)
        val followingFlow = dao.getFollowing(accountId)
        val snapshotsFlow = dao.getSnapshots(accountId)

        return combine(followersFlow, followingFlow, snapshotsFlow) { followers, following, snapshots ->
            val followerUsernames = followers.map { it.username.lowercase() }.toSet()
            val followingUsernames = following.map { it.username.lowercase() }.toSet()

            val mutualCount = followerUsernames.intersect(followingUsernames).size
            val notFollowingBackCount = (followingUsernames - followerUsernames).size
            val fansCount = (followerUsernames - followingUsernames).size

            val latestSnapshot = snapshots.firstOrNull()
            val previousSnapshot = if (snapshots.size > 1) snapshots[1] else null

            val dailyNetChange = if (previousSnapshot != null) {
                (latestSnapshot?.followerCount ?: 0) - previousSnapshot.followerCount
            } else 0

            val mutualRatio = if (following.isNotEmpty()) {
                ((mutualCount.toFloat() / following.size.toFloat()) * 100).toInt()
            } else 0

            // Calculate 7-day & 30-day summaries from snapshots
            val now = System.currentTimeMillis()
            val sevenDaysAgo = now - TimeUnit.DAYS.toMillis(7)
            val thirtyDaysAgo = now - TimeUnit.DAYS.toMillis(30)

            val weekSnapshots = snapshots.filter { it.snapshotTimestamp >= sevenDaysAgo }
            val weeklyGained = weekSnapshots.sumOf { it.newFollowersCount }
            val weeklyLost = weekSnapshots.sumOf { it.unfollowersCount }
            val oldestWeekSnapshot = weekSnapshots.lastOrNull()
            val weeklyNetChange = if (oldestWeekSnapshot != null && latestSnapshot != null) {
                latestSnapshot.followerCount - oldestWeekSnapshot.followerCount
            } else dailyNetChange

            val monthSnapshots = snapshots.filter { it.snapshotTimestamp >= thirtyDaysAgo }
            val monthlyGained = monthSnapshots.sumOf { it.newFollowersCount }
            val monthlyLost = monthSnapshots.sumOf { it.unfollowersCount }
            val oldestMonthSnapshot = monthSnapshots.lastOrNull()
            val monthlyNetChange = if (oldestMonthSnapshot != null && latestSnapshot != null) {
                latestSnapshot.followerCount - oldestMonthSnapshot.followerCount
            } else weeklyNetChange

            DashboardMetrics(
                followerCount = followers.size,
                followingCount = following.size,
                notFollowingBackCount = notFollowingBackCount,
                fansCount = fansCount,
                mutualCount = mutualCount,
                newFollowersCount = latestSnapshot?.newFollowersCount ?: 0,
                unfollowersCount = latestSnapshot?.unfollowersCount ?: 0,
                mutualRatioPercent = mutualRatio,
                lastSyncTimestamp = latestSnapshot?.snapshotTimestamp ?: 0L,
                hasSnapshotHistory = snapshots.isNotEmpty(),
                dailyNetChange = dailyNetChange,
                weeklyNetChange = weeklyNetChange,
                weeklyGained = weeklyGained,
                weeklyLost = weeklyLost,
                monthlyNetChange = monthlyNetChange,
                monthlyGained = monthlyGained,
                monthlyLost = monthlyLost
            )
        }.flowOn(Dispatchers.IO)
    }

    // --- Tab Specific Users Query with Search, Filters & Sorting ---

    fun getFilteredUsers(
        accountId: Long,
        tab: RelationshipTab,
        query: String = "",
        timeFilter: TimeFilter = TimeFilter.ALL,
        sortOption: SortOption = SortOption.NEWEST_FOLLOWED,
        tagIdFilter: Long? = null,
        listIdFilter: Long? = null
    ): Flow<List<UserRelationshipItem>> {
        val baseFlow = when (tab) {
            RelationshipTab.FOLLOWING -> dao.getFollowing(accountId)
            RelationshipTab.NOT_FOLLOWING_BACK -> dao.getNotFollowingBack(accountId)
            RelationshipTab.FANS -> dao.getFans(accountId)
            RelationshipTab.MUTUAL -> dao.getMutuals(accountId)
            RelationshipTab.NEW_FOLLOWERS -> dao.getFollowers(accountId)
            RelationshipTab.UNFOLLOWERS -> dao.getUnfollowersDetected(accountId)
        }

        val tagsFlow = dao.getTags(accountId)
        val customListsFlow = dao.getCustomLists(accountId)

        return combine(baseFlow, tagsFlow, customListsFlow) { users, tags, lists ->
            var list = users

            // 1. Search Query Filter (username, fullname, tag)
            if (query.isNotBlank()) {
                val q = query.trim().lowercase().removePrefix("@")
                list = list.filter {
                    it.username.lowercase().contains(q) || it.fullName.lowercase().contains(q)
                }
            }

            // 2. Time Filter
            if (timeFilter.days != null) {
                val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(timeFilter.days.toLong())
                list = list.filter { it.followedAtTimestamp >= cutoff || it.firstSeenTimestamp >= cutoff }
            }

            // 3. Tab Special Handling
            if (tab == RelationshipTab.NEW_FOLLOWERS) {
                val recentCutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
                list = list.filter { it.firstSeenTimestamp >= recentCutoff || it.followedAtTimestamp >= recentCutoff }
            }

            // 4. Sorting
            list = when (sortOption) {
                SortOption.NEWEST_FOLLOWED -> list.sortedByDescending { it.followedAtTimestamp }
                SortOption.OLDEST_FOLLOWED -> list.sortedBy { if (it.followedAtTimestamp > 0) it.followedAtTimestamp else Long.MAX_VALUE }
                SortOption.USERNAME_AZ -> list.sortedBy { it.username.lowercase() }
                SortOption.USERNAME_ZA -> list.sortedByDescending { it.username.lowercase() }
                SortOption.LAST_SEEN -> list.sortedByDescending { it.lastSeenTimestamp }
            }

            list.map { user ->
                UserRelationshipItem(
                    user = user,
                    tags = emptyList(),
                    customLists = emptyList(),
                    noteCount = 0
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    // --- Saved Filters ---

    fun getSavedFilters(accountId: Long): Flow<List<SavedFilterEntity>> = dao.getSavedFilters(accountId)

    suspend fun saveFilter(filter: SavedFilterEntity) = dao.insertSavedFilter(filter)

    suspend fun deleteSavedFilter(accountId: Long, filterId: Long) = dao.deleteSavedFilter(accountId, filterId)

    // --- Tags, Lists & Notes ---

    fun getTags(accountId: Long): Flow<List<TagEntity>> = dao.getTags(accountId)
    suspend fun addTag(tag: TagEntity) = dao.insertTag(tag)
    suspend fun deleteTag(accountId: Long, tagId: Long) = dao.deleteTag(accountId, tagId)

    suspend fun addTagToUsers(accountId: Long, usernames: List<String>, tagId: Long) = withContext(Dispatchers.IO) {
        for (u in usernames) {
            dao.addUserTag(UserTagEntity(accountId = accountId, username = u, tagId = tagId))
        }
        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                actionType = "BATCH_TAG",
                status = "SUCCESS",
                message = "${usernames.size} hesaba etiket eklendi."
            )
        )
    }

    fun getCustomLists(accountId: Long): Flow<List<CustomListEntity>> = dao.getCustomLists(accountId)
    suspend fun addCustomList(list: CustomListEntity) = dao.insertCustomList(list)
    suspend fun deleteCustomList(accountId: Long, listId: Long) = dao.deleteCustomList(accountId, listId)

    suspend fun addUsersToCustomList(accountId: Long, usernames: List<String>, listId: Long) = withContext(Dispatchers.IO) {
        for (u in usernames) {
            dao.addListMember(ListMemberEntity(accountId = accountId, listId = listId, username = u))
        }
        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                actionType = "BATCH_LIST",
                status = "SUCCESS",
                message = "${usernames.size} hesap özel listeye eklendi."
            )
        )
    }

    fun getUserNotes(accountId: Long, username: String): Flow<List<UserNoteEntity>> =
        dao.getNotesForUser(accountId, username)

    suspend fun addNote(accountId: Long, username: String, noteText: String) = dao.insertNote(
        UserNoteEntity(accountId = accountId, username = username, noteText = noteText)
    )

    suspend fun deleteNote(accountId: Long, noteId: Long) = dao.deleteNote(accountId, noteId)

    // --- Snapshots, History & Notifications ---

    fun getSnapshots(accountId: Long): Flow<List<RelationshipSnapshotEntity>> = dao.getSnapshots(accountId)
    fun getEvents(accountId: Long): Flow<List<RelationshipEventEntity>> = dao.getEvents(accountId)
    fun getNotifications(accountId: Long): Flow<List<NotificationEntity>> = dao.getNotifications(accountId)
    fun getUnreadNotificationCount(accountId: Long): Flow<Int> = dao.getUnreadNotificationCount(accountId)
    suspend fun markAllNotificationsAsRead(accountId: Long) = dao.markAllNotificationsAsRead(accountId)
    suspend fun markNotificationAsRead(accountId: Long, notifId: Long) = dao.markNotificationAsRead(accountId, notifId)
    suspend fun clearNotifications(accountId: Long) = dao.clearNotifications(accountId)
    fun getActionLogs(accountId: Long): Flow<List<ActionLogEntity>> = dao.getActionLogs(accountId)

    suspend fun logAction(accountId: Long, username: String, actionType: String, status: String, message: String) {
        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                username = username,
                actionType = actionType,
                status = status,
                message = message
            )
        )
    }

    // --- Data Export (CSV & JSON) ---

    suspend fun exportUsersCsv(accountId: Long): String = withContext(Dispatchers.IO) {
        val users = dao.getAllFollowUsersDirect(accountId)
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val sb = StringBuilder()
        sb.append("Username,Full Name,Is Follower,Is Following,Relationship Status,First Seen,Followed At,Instagram URL\n")

        for (u in users) {
            val status = when {
                u.isFollowingMe && u.isFollowedByMe -> "Mutual"
                u.isFollowedByMe && !u.isFollowingMe -> "Not Following Back"
                u.isFollowingMe && !u.isFollowedByMe -> "Fan / Follower"
                u.status == "UNFOLLOWED_DETECTED" -> "Unfollowed Detected"
                else -> "Other"
            }
            val firstSeenStr = sdf.format(Date(u.firstSeenTimestamp))
            val followedAtStr = if (u.followedAtTimestamp > 0) sdf.format(Date(u.followedAtTimestamp)) else "-"
            val cleanName = u.fullName.replace("\"", "\"\"")

            sb.append("\"${u.username}\",\"$cleanName\",${u.isFollowingMe},${u.isFollowedByMe},\"$status\",\"$firstSeenStr\",\"$followedAtStr\",\"${u.href}\"\n")
        }

        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                actionType = "DATA_EXPORT_CSV",
                status = "SUCCESS",
                message = "${users.size} kayıt CSV olarak dışa aktarıldı."
            )
        )

        sb.toString()
    }

    suspend fun exportFullDataJson(accountId: Long): String = withContext(Dispatchers.IO) {
        val account = dao.getAccountById(accountId)
        val users = dao.getAllFollowUsersDirect(accountId)
        val root = JSONObject()

        root.put("export_version", "2.0")
        root.put("exported_at", System.currentTimeMillis())

        val accJson = JSONObject()
        accJson.put("username", account?.username ?: "")
        accJson.put("account_type", account?.accountType ?: "")
        root.put("account", accJson)

        val usersArray = JSONArray()
        for (u in users) {
            val uObj = JSONObject()
            uObj.put("username", u.username)
            uObj.put("full_name", u.fullName)
            uObj.put("is_following_me", u.isFollowingMe)
            uObj.put("is_followed_by_me", u.isFollowedByMe)
            uObj.put("first_seen", u.firstSeenTimestamp)
            uObj.put("last_seen", u.lastSeenTimestamp)
            uObj.put("followed_at", u.followedAtTimestamp)
            uObj.put("status", u.status)
            usersArray.put(uObj)
        }
        root.put("users", usersArray)

        dao.insertActionLog(
            ActionLogEntity(
                accountId = accountId,
                actionType = "DATA_EXPORT_JSON",
                status = "SUCCESS",
                message = "Tüm hesap verileri JSON formatında dışa aktarıldı."
            )
        )

        root.toString(2)
    }
}
