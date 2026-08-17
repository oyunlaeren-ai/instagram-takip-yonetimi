package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "relationship_snapshots",
    indices = [Index(value = ["accountId", "snapshotTimestamp"])]
)
data class RelationshipSnapshotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val snapshotTimestamp: Long = System.currentTimeMillis(),
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val mutualCount: Int = 0,
    val notFollowingBackCount: Int = 0, // Following - Followers (sen takip ediyorsun, onlar etmiyor)
    val fansCount: Int = 0,             // Followers - Following (seni takip ediyor, sen etmiyorsun)
    val newFollowersCount: Int = 0,     // Yeni takipçiler
    val unfollowersCount: Int = 0,      // Takipten çıkanlar
    val source: String = "DATA_IMPORT", // OAUTH_SYNC or DATA_IMPORT
    val note: String = ""
)
