package com.example.lumora.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        EditProjectEntity::class,
        CustomPresetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LumoraDatabase : RoomDatabase() {
    abstract fun editProjectDao(): EditProjectDao
    abstract fun customPresetDao(): CustomPresetDao

    companion object {
        const val DATABASE_NAME = "lumora_database.db"
    }
}
