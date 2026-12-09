package com.example.lumora.data.repository

import com.example.lumora.data.local.preferences.LumoraPreferences
import com.example.lumora.data.local.preferences.UserPreferences
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.model.TimerOption
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setFlashMode(flashMode: FlashMode)
    suspend fun setAspectRatio(aspectRatio: AspectRatioOption)
    suspend fun setTimer(timer: TimerOption)
    suspend fun setGridOverlayType(gridOverlayType: GridOverlayType)
    suspend fun setDefaultFilterIntensity(intensity: Float)
    suspend fun setSaveOriginal(save: Boolean)
    suspend fun setSaveEdited(save: Boolean)
    suspend fun setExportQuality(quality: ExportQuality)
    suspend fun setThemePreference(theme: ThemePreference)
    suspend fun toggleFavoriteFilter(filterId: Int)
}

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val preferences: LumoraPreferences
) : UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = preferences.userPreferencesFlow

    override suspend fun setFlashMode(flashMode: FlashMode) {
        preferences.setFlashMode(flashMode)
    }

    override suspend fun setAspectRatio(aspectRatio: AspectRatioOption) {
        preferences.setAspectRatio(aspectRatio)
    }

    override suspend fun setTimer(timer: TimerOption) {
        preferences.setTimer(timer)
    }

    override suspend fun setGridOverlayType(gridOverlayType: GridOverlayType) {
        preferences.setGridOverlayType(gridOverlayType)
    }

    override suspend fun setDefaultFilterIntensity(intensity: Float) {
        preferences.setDefaultFilterIntensity(intensity)
    }

    override suspend fun setSaveOriginal(save: Boolean) {
        preferences.setSaveOriginal(save)
    }

    override suspend fun setSaveEdited(save: Boolean) {
        preferences.setSaveEdited(save)
    }

    override suspend fun setExportQuality(quality: ExportQuality) {
        preferences.setExportQuality(quality)
    }

    override suspend fun setThemePreference(theme: ThemePreference) {
        preferences.setThemePreference(theme)
    }

    override suspend fun toggleFavoriteFilter(filterId: Int) {
        preferences.toggleFavoriteFilter(filterId)
    }
}
