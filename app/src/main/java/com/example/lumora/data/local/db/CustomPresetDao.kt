package com.example.lumora.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPresetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: CustomPresetEntity)

    @Update
    suspend fun updatePreset(preset: CustomPresetEntity)

    @Delete
    suspend fun deletePreset(preset: CustomPresetEntity)

    @Query("DELETE FROM custom_presets WHERE id = :id")
    suspend fun deletePresetById(id: String)

    @Query("SELECT * FROM custom_presets ORDER BY createdTimestamp DESC")
    fun getAllPresets(): Flow<List<CustomPresetEntity>>

    @Query("SELECT * FROM custom_presets WHERE id = :id")
    suspend fun getPresetById(id: String): CustomPresetEntity?
}
