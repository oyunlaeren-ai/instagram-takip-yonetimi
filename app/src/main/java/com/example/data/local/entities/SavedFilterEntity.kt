package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_filters",
    indices = [Index(value = ["accountId", "title"])]
)
data class SavedFilterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val title: String,
    val targetTab: String = "NOT_FOLLOWING_BACK",
    val timeFilter: String = "ALL",
    val sortOption: String = "NEWEST_FOLLOWED",
    val tagId: Long? = null,
    val listId: Long? = null,
    val minDaysFollowed: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
