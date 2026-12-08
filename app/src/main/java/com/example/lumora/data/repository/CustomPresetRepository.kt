package com.example.lumora.data.repository

import com.example.lumora.data.local.db.CustomPresetDao
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.model.AdjustmentParameters
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface CustomPresetRepository {
    fun getAllPresets(): Flow<List<CustomPresetEntity>>
    suspend fun getPresetById(id: String): CustomPresetEntity?
    suspend fun savePreset(
        name: String,
        category: String,
        description: String,
        adjustments: AdjustmentParameters
    ): CustomPresetEntity
    suspend fun deletePreset(id: String)
}

@Singleton
class CustomPresetRepositoryImpl @Inject constructor(
    private val customPresetDao: CustomPresetDao,
    private val json: Json
) : CustomPresetRepository {

    override fun getAllPresets(): Flow<List<CustomPresetEntity>> {
        return customPresetDao.getAllPresets()
    }

    override suspend fun getPresetById(id: String): CustomPresetEntity? {
        return customPresetDao.getPresetById(id)
    }

    override suspend fun savePreset(
        name: String,
        category: String,
        description: String,
        adjustments: AdjustmentParameters
    ): CustomPresetEntity {
        val preset = CustomPresetEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            category = category,
            description = description,
            adjustmentsJson = json.encodeToString(adjustments),
            createdTimestamp = System.currentTimeMillis()
        )
        customPresetDao.insertPreset(preset)
        return preset
    }

    override suspend fun deletePreset(id: String) {
        customPresetDao.deletePresetById(id)
    }
}
