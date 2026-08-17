package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tags",
    indices = [Index(value = ["accountId", "name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val name: String,
    val colorHex: String = "#8B5CF6",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_tags",
    primaryKeys = ["accountId", "username", "tagId"],
    indices = [Index(value = ["accountId", "username"]), Index(value = ["tagId"])]
)
data class UserTagEntity(
    val accountId: Long,
    val username: String,
    val tagId: Long
)

@Entity(
    tableName = "custom_lists",
    indices = [Index(value = ["accountId", "name"], unique = true)]
)
data class CustomListEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountId: Long,
    val name: String,
    val description: String = "",
    val colorHex: String = "#3B82F6",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "list_members",
    primaryKeys = ["accountId", "listId", "username"],
    indices = [Index(value = ["accountId", "listId"]), Index(value = ["accountId", "username"])]
)
data class ListMemberEntity(
    val accountId: Long,
    val listId: Long,
    val username: String,
    val addedAt: Long = System.currentTimeMillis()
)
