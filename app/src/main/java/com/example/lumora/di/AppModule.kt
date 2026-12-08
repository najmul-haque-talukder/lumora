package com.example.lumora.di

import android.content.Context
import com.example.lumora.data.local.preferences.LumoraPreferences
import com.example.lumora.data.local.preferences.dataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = false
        }
    }

    @Provides
    @Singleton
    fun provideLumoraPreferences(@ApplicationContext context: Context): LumoraPreferences {
        return LumoraPreferences(context.dataStore)
    }
}
