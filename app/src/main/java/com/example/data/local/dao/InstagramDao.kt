package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entities.ActionLogEntity
import com.example.data.local.entities.CustomListEntity
import com.example.data.local.entities.FollowUserEntity
import com.example.data.local.entities.ListMemberEntity
import com.example.data.local.entities.NotificationEntity
import com.example.data.local.entities.RelationshipEventEntity
import com.example.data.local.entities.RelationshipSnapshotEntity
import com.example.data.local.entities.TagEntity
import com.example.data.local.entities.UserAccountEntity
import com.example.data.local.entities.UserNoteEntity
import com.example.data.local.entities.UserTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstagramDao {

    // --- Accounts ---
    @Query("SELECT * FROM user_accounts WHERE isCurrentActive = 1 LIMIT 1")
    fun getActiveAccount(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE isCurrentActive = 1 LIMIT 1")
    suspend fun getActiveAccountDirect(): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :accountId LIMIT 1")
    suspend fun getAccountById(accountId: Long): UserAccountEntity?

    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    fun getAllAccounts(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: UserAccountEntity): Long

    @Update
    suspend fun updateAccount(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET isCurrentActive = 0")
    suspend fun deactivateAllAccounts()

    @Query("UPDATE user_accounts SET isCurrentActive = 1 WHERE id = :accountId")
    suspend fun activateAccount(accountId: Long)

    @Query("DELETE FROM user_accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: Long)

    // --- Follow Users ---
    @Query("SELECT * FROM follow_users WHERE accountId = :accountId ORDER BY followedAtTimestamp DESC, username ASC")
    fun getAllFollowUsers(accountId: Long): Flow<List<FollowUserEntity>>

    @Query("SELECT * FROM follow_users WHERE accountId = :accountId")
    suspend fun getAllFollowUsersDirect(accountId: Long): List<FollowUserEntity>

    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND isFollowedByMe = 1 ORDER BY followedAtTimestamp DESC, username ASC")
    fun getFollowing(accountId: Long): Flow<List<FollowUserEntity>>

    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND isFollowingMe = 1 ORDER BY followedAtTimestamp DESC, username ASC")
    fun getFollowers(accountId: Long): Flow<List<FollowUserEntity>>

    // Geri Takip Etmeyenler (Sen takip ediyorsun, onlar seni takip etmiyor)
    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND isFollowedByMe = 1 AND isFollowingMe = 0 ORDER BY followedAtTimestamp DESC, username ASC")
    fun getNotFollowingBack(accountId: Long): Flow<List<FollowUserEntity>>

    // Seni Takip Edenler (Seni takip ediyor, sen takip etmiyorsun)
    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND isFollowingMe = 1 AND isFollowedByMe = 0 ORDER BY followedAtTimestamp DESC, username ASC")
    fun getFans(accountId: Long): Flow<List<FollowUserEntity>>

    // Karşılıklı Takip
    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND isFollowedByMe = 1 AND isFollowingMe = 1 ORDER BY followedAtTimestamp DESC, username ASC")
    fun getMutuals(accountId: Long): Flow<List<FollowUserEntity>>

    // Takipten Çıkanlar (Önceki snapshot'ta vardı, artık seni takip etmiyor)
    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND (status = 'UNFOLLOWED_DETECTED' OR (wasFollowingMeInPrevSnapshot = 1 AND isFollowingMe = 0)) ORDER BY lastSeenTimestamp DESC")
    fun getUnfollowersDetected(accountId: Long): Flow<List<FollowUserEntity>>

    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND username = :username LIMIT 1")
    suspend fun getUserByUsername(accountId: Long, username: String): FollowUserEntity?

    @Query("SELECT * FROM follow_users WHERE accountId = :accountId AND (username LIKE '%' || :query || '%' OR fullName LIKE '%' || :query || '%')")
    fun searchUsers(accountId: Long, query: String): Flow<List<FollowUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUsers(users: List<FollowUserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: FollowUserEntity): Long

    @Query("DELETE FROM follow_users WHERE accountId = :accountId")
    suspend fun clearFollowUsersForAccount(accountId: Long)

    // --- Snapshots ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: RelationshipSnapshotEntity): Long

    @Query("SELECT * FROM relationship_snapshots WHERE accountId = :accountId ORDER BY snapshotTimestamp DESC")
    fun getSnapshots(accountId: Long): Flow<List<RelationshipSnapshotEntity>>

    @Query("SELECT * FROM relationship_snapshots WHERE accountId = :accountId ORDER BY snapshotTimestamp DESC LIMIT 2")
    suspend fun getLatestTwoSnapshots(accountId: Long): List<RelationshipSnapshotEntity>

    @Query("SELECT * FROM relationship_snapshots WHERE accountId = :accountId ORDER BY snapshotTimestamp DESC LIMIT 1")
    suspend fun getLatestSnapshot(accountId: Long): RelationshipSnapshotEntity?

    @Query("SELECT * FROM relationship_snapshots WHERE accountId = :accountId AND snapshotTimestamp >= :fromTimestamp ORDER BY snapshotTimestamp ASC")
    fun getSnapshotsSince(accountId: Long, fromTimestamp: Long): Flow<List<RelationshipSnapshotEntity>>

    @Query("SELECT COUNT(*) FROM relationship_snapshots WHERE accountId = :accountId")
    suspend fun getSnapshotCount(accountId: Long): Int

    // --- Events ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<RelationshipEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: RelationshipEventEntity): Long

    @Query("SELECT * FROM relationship_events WHERE accountId = :accountId ORDER BY eventTimestamp DESC LIMIT 100")
    fun getEvents(accountId: Long): Flow<List<RelationshipEventEntity>>

    // --- Tags ---
    @Query("SELECT * FROM tags WHERE accountId = :accountId ORDER BY name ASC")
    fun getTags(accountId: Long): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("DELETE FROM tags WHERE id = :tagId AND accountId = :accountId")
    suspend fun deleteTag(accountId: Long, tagId: Long)

    @Query("SELECT t.* FROM tags t INNER JOIN user_tags ut ON t.id = ut.tagId WHERE ut.accountId = :accountId AND ut.username = :username")
    fun getTagsForUser(accountId: Long, username: String): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addUserTag(userTag: UserTagEntity)

    @Query("DELETE FROM user_tags WHERE accountId = :accountId AND username = :username AND tagId = :tagId")
    suspend fun removeUserTag(accountId: Long, username: String, tagId: Long)

    // --- Custom Lists ---
    @Query("SELECT * FROM custom_lists WHERE accountId = :accountId ORDER BY name ASC")
    fun getCustomLists(accountId: Long): Flow<List<CustomListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomList(list: CustomListEntity): Long

    @Query("DELETE FROM custom_lists WHERE id = :listId AND accountId = :accountId")
    suspend fun deleteCustomList(accountId: Long, listId: Long)

    @Query("SELECT l.* FROM custom_lists l INNER JOIN list_members lm ON l.id = lm.listId WHERE lm.accountId = :accountId AND lm.username = :username")
    fun getListsForUser(accountId: Long, username: String): Flow<List<CustomListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addListMember(member: ListMemberEntity)

    @Query("DELETE FROM list_members WHERE accountId = :accountId AND listId = :listId AND username = :username")
    suspend fun removeListMember(accountId: Long, listId: Long, username: String)

    // --- Notes ---
    @Query("SELECT * FROM user_notes WHERE accountId = :accountId AND username = :username ORDER BY createdAt DESC")
    fun getNotesForUser(accountId: Long, username: String): Flow<List<UserNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: UserNoteEntity): Long

    @Query("DELETE FROM user_notes WHERE id = :noteId AND accountId = :accountId")
    suspend fun deleteNote(accountId: Long, noteId: Long)

    // --- Notifications ---
    @Query("SELECT * FROM notifications WHERE accountId = :accountId ORDER BY timestamp DESC")
    fun getNotifications(accountId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE accountId = :accountId AND isRead = 0")
    fun getUnreadNotificationCount(accountId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE accountId = :accountId")
    suspend fun markAllNotificationsAsRead(accountId: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId AND accountId = :accountId")
    suspend fun markNotificationAsRead(accountId: Long, notificationId: Long)

    @Query("DELETE FROM notifications WHERE accountId = :accountId")
    suspend fun clearNotifications(accountId: Long)

    // --- Saved Filters ---
    @Query("SELECT * FROM saved_filters WHERE accountId = :accountId ORDER BY createdAt DESC")
    fun getSavedFilters(accountId: Long): Flow<List<com.example.data.local.entities.SavedFilterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFilter(filter: com.example.data.local.entities.SavedFilterEntity): Long

    @Query("DELETE FROM saved_filters WHERE id = :filterId AND accountId = :accountId")
    suspend fun deleteSavedFilter(accountId: Long, filterId: Long)

    // --- Action Logs ---
    @Query("SELECT * FROM action_logs WHERE accountId = :accountId ORDER BY timestamp DESC LIMIT 200")
    fun getActionLogs(accountId: Long): Flow<List<ActionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActionLog(log: ActionLogEntity): Long

    // --- Full Account Wipe (Data isolation & Factory reset) ---
    @Transaction
    suspend fun purgeAccountData(accountId: Long) {
        clearFollowUsersForAccount(accountId)
        clearNotifications(accountId)
        deleteAccount(accountId)
    }
}
