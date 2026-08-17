package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["instagramUserId"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val instagramUserId: String,
    val username: String,
    val fullName: String = "",
    val profilePictureUrl: String = "",
    val accountType: String = "PERSONAL",
    val mediaCount: Int = 0,
    val accessToken: String = "",
    val tokenExpiresAt: Long = 0L,
    val lastSyncedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val isCurrentActive: Boolean = true
)
