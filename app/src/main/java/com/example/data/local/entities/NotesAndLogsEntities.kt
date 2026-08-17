package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_notes",
    indices = [Index(value = ["accountId", "username"])]
)
data class UserNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val username: String,
    val noteText: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["accountId", "timestamp"])]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val title: String,
    val message: String,
    val type: String, // SYNC_SUCCESS, SYNC_ERROR, NEW_FOLLOWER, UNFOLLOWER_DETECTED, IMPORT_SUCCESS
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(
    tableName = "action_logs",
    indices = [Index(value = ["accountId", "timestamp"])]
)
data class ActionLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val username: String = "",
    val actionType: String, // DEEP_LINK_OPEN, UNFOLLOW_REQUEST, FOLLOW_REQUEST, TAG_ADDED, LIST_ADDED, SYNC_TRIGGERED, DATA_IMPORTED
    val status: String, // SUCCESS, UNSUPPORTED_API_REDIRECT, PENDING, FAILED
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
