package com.example.lumora.di

import android.content.Context
import androidx.room.Room
import com.example.lumora.data.local.db.CustomPresetDao
import com.example.lumora.data.local.db.EditProjectDao
import com.example.lumora.data.local.db.LumoraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LumoraDatabase {
        return Room.databaseBuilder(
            context,
            LumoraDatabase::class.java,
            LumoraDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    @Singleton
    fun provideEditProjectDao(database: LumoraDatabase): EditProjectDao {
        return database.editProjectDao()
    }

    @Provides
    @Singleton
    fun provideCustomPresetDao(database: LumoraDatabase): CustomPresetDao {
        return database.customPresetDao()
    }
}
