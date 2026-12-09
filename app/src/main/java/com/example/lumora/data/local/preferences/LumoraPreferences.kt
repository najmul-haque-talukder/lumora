package com.example.lumora.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.data.model.TimerOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import androidx.datastore.preferences.core.stringSetPreferencesKey

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lumora_preferences")

data class UserPreferences(
    val flashMode: FlashMode = FlashMode.OFF,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_4_3,
    val timer: TimerOption = TimerOption.OFF,
    val gridOverlayType: GridOverlayType = GridOverlayType.NONE,
    val defaultFilterIntensity: Float = 1.0f,
    val saveOriginal: Boolean = true,
    val saveEdited: Boolean = true,
    val exportQuality: ExportQuality = ExportQuality.VERY_HIGH,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val favoriteFilterIds: Set<Int> = setOf(23, 17, 1)
)

class LumoraPreferences(private val dataStore: DataStore<Preferences>) {

    object Keys {
        val FLASH_MODE = stringPreferencesKey("flash_mode")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val TIMER = stringPreferencesKey("timer")
        val GRID_OVERLAY_TYPE = stringPreferencesKey("grid_overlay_type")
        val DEFAULT_FILTER_INTENSITY = floatPreferencesKey("default_filter_intensity")
        val SAVE_ORIGINAL = booleanPreferencesKey("save_original")
        val SAVE_EDITED = booleanPreferencesKey("save_edited")
        val EXPORT_QUALITY = stringPreferencesKey("export_quality")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val FAVORITE_FILTER_IDS = stringSetPreferencesKey("favorite_filter_ids")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data.map { preferences ->
        val rawFavs = preferences[Keys.FAVORITE_FILTER_IDS]
        val favSet = rawFavs?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(23, 17, 1)

        UserPreferences(
            flashMode = preferences[Keys.FLASH_MODE]?.let { runCatching { FlashMode.valueOf(it) }.getOrNull() }
                ?: FlashMode.OFF,
            aspectRatio = preferences[Keys.ASPECT_RATIO]?.let { runCatching { AspectRatioOption.valueOf(it) }.getOrNull() }
                ?: AspectRatioOption.RATIO_4_3,
            timer = preferences[Keys.TIMER]?.let { runCatching { TimerOption.valueOf(it) }.getOrNull() }
                ?: TimerOption.OFF,
            gridOverlayType = preferences[Keys.GRID_OVERLAY_TYPE]?.let { runCatching { GridOverlayType.valueOf(it) }.getOrNull() }
                ?: GridOverlayType.NONE,
            defaultFilterIntensity = preferences[Keys.DEFAULT_FILTER_INTENSITY] ?: 1.0f,
            saveOriginal = preferences[Keys.SAVE_ORIGINAL] ?: true,
            saveEdited = preferences[Keys.SAVE_EDITED] ?: true,
            exportQuality = preferences[Keys.EXPORT_QUALITY]?.let { runCatching { ExportQuality.valueOf(it) }.getOrNull() }
                ?: ExportQuality.VERY_HIGH,
            themePreference = preferences[Keys.THEME_PREFERENCE]?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
                ?: ThemePreference.SYSTEM,
            favoriteFilterIds = favSet
        )
    }

    suspend fun setFlashMode(flashMode: FlashMode) {
        dataStore.edit { preferences ->
            preferences[Keys.FLASH_MODE] = flashMode.name
        }
    }

    suspend fun setAspectRatio(aspectRatio: AspectRatioOption) {
        dataStore.edit { preferences ->
            preferences[Keys.ASPECT_RATIO] = aspectRatio.name
        }
    }

    suspend fun setTimer(timer: TimerOption) {
        dataStore.edit { preferences ->
            preferences[Keys.TIMER] = timer.name
        }
    }

    suspend fun setGridOverlayType(gridOverlayType: GridOverlayType) {
        dataStore.edit { preferences ->
            preferences[Keys.GRID_OVERLAY_TYPE] = gridOverlayType.name
        }
    }

    suspend fun setDefaultFilterIntensity(intensity: Float) {
        dataStore.edit { preferences ->
            preferences[Keys.DEFAULT_FILTER_INTENSITY] = intensity
        }
    }

    suspend fun setSaveOriginal(save: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SAVE_ORIGINAL] = save
        }
    }

    suspend fun setSaveEdited(save: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SAVE_EDITED] = save
        }
    }

    suspend fun setExportQuality(quality: ExportQuality) {
        dataStore.edit { preferences ->
            preferences[Keys.EXPORT_QUALITY] = quality.name
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME_PREFERENCE] = theme.name
        }
    }

    suspend fun toggleFavoriteFilter(filterId: Int) {
        dataStore.edit { preferences ->
            val current = preferences[Keys.FAVORITE_FILTER_IDS]?.toMutableSet() ?: mutableSetOf("23", "17", "1")
            val idStr = filterId.toString()
            if (current.contains(idStr)) {
                current.remove(idStr)
            } else {
                current.add(idStr)
            }
            preferences[Keys.FAVORITE_FILTER_IDS] = current
        }
    }
}
