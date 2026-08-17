package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "follow_users",
    indices = [
        Index(value = ["accountId", "username"], unique = true),
        Index(value = ["accountId", "isFollowingMe"]),
        Index(value = ["accountId", "isFollowedByMe"])
    ]
)
data class FollowUserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val username: String,
    val fullName: String = "",
    val profilePictureUrl: String = "",
    val href: String = "https://www.instagram.com/$username",
    val followedAtTimestamp: Long = 0L,
    val isFollowingMe: Boolean = false,
    val isFollowedByMe: Boolean = false,
    val firstSeenTimestamp: Long = System.currentTimeMillis(),
    val lastSeenTimestamp: Long = System.currentTimeMillis(),
    val wasFollowingMeInPrevSnapshot: Boolean = false,
    val wasFollowedByMeInPrevSnapshot: Boolean = false,
    val status: String = "ACTIVE" // ACTIVE, UNFOLLOWED_DETECTED, LOST
)
