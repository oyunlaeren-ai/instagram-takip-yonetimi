package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        UserAccountEntity::class,
        FollowUserEntity::class,
        RelationshipSnapshotEntity::class,
        RelationshipEventEntity::class,
        TagEntity::class,
        UserTagEntity::class,
        CustomListEntity::class,
        ListMemberEntity::class,
        UserNoteEntity::class,
        NotificationEntity::class,
        ActionLogEntity::class,
        SavedFilterEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun instagramDao(): InstagramDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "instagram_manager_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
