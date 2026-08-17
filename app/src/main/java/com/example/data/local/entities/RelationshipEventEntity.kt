package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "relationship_events",
    indices = [
        Index(value = ["accountId", "eventTimestamp"]),
        Index(value = ["accountId", "username"])
    ]
)
data class RelationshipEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val username: String,
    val eventType: String, // NEW_FOLLOWER, UNFOLLOWED_DETECTED, MUTUAL_GAINED, MUTUAL_LOST
    val eventTimestamp: Long = System.currentTimeMillis(),
    val snapshotId: Long = 0L,
    val details: String = ""
)
