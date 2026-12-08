package com.example.lumora.data.repository

import com.example.lumora.data.local.db.CustomPresetDao
import com.example.lumora.data.local.db.CustomPresetEntity
import com.example.lumora.data.model.AdjustmentParameters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomPresetRepositoryTest {

    private lateinit var fakeDao: FakeCustomPresetDao
    private lateinit var json: Json
    private lateinit var repository: CustomPresetRepositoryImpl

    private class FakeCustomPresetDao : CustomPresetDao {
        val insertedPresets = mutableListOf<CustomPresetEntity>()

        override suspend fun insertPreset(preset: CustomPresetEntity) {
            insertedPresets.add(preset)
        }

        override suspend fun updatePreset(preset: CustomPresetEntity) {}
        override suspend fun deletePreset(preset: CustomPresetEntity) {}

        override suspend fun deletePresetById(id: String) {
            insertedPresets.removeAll { it.id == id }
        }

        override fun getAllPresets(): Flow<List<CustomPresetEntity>> = flowOf(insertedPresets)

        override suspend fun getPresetById(id: String): CustomPresetEntity? {
            return insertedPresets.find { it.id == id }
        }
    }

    @Before
    fun setUp() {
        fakeDao = FakeCustomPresetDao()
        json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
        repository = CustomPresetRepositoryImpl(fakeDao, json)
    }

    @Test
    fun savePreset_insertsCorrectEntityIntoDao() = runTest {
        val name = "Vintage Kodachrome"
        val category = "Analog"
        val description = "Classic 60s warm slide film look"
        val adjustments = AdjustmentParameters(
            exposure = 0.2f,
            temperature = 0.3f,
            grain = 0.4f
        )

        val saved = repository.savePreset(name, category, description, adjustments)

        assertNotNull(saved.id)
        assertEquals(name, saved.name)
        assertEquals(category, saved.category)
        assertEquals(description, saved.description)

        assertEquals(1, fakeDao.insertedPresets.size)
        val inserted = fakeDao.insertedPresets[0]
        assertEquals(saved.id, inserted.id)
        assertEquals(name, inserted.name)
        val decodedAdjustments = json.decodeFromString<AdjustmentParameters>(inserted.adjustmentsJson)
        assertEquals(0.2f, decodedAdjustments.exposure, 0.001f)
        assertEquals(0.3f, decodedAdjustments.temperature, 0.001f)
        assertEquals(0.4f, decodedAdjustments.grain, 0.001f)
    }

    @Test
    fun getAllPresets_returnsFlowFromDao() = runTest {
        val dummyPreset = CustomPresetEntity(
            id = "preset-1",
            name = "Test Preset",
            category = "Test",
            description = "Test desc",
            adjustmentsJson = json.encodeToString(AdjustmentParameters())
        )
        fakeDao.insertedPresets.add(dummyPreset)

        val result = repository.getAllPresets().first()

        assertEquals(1, result.size)
        assertEquals("Test Preset", result[0].name)
    }

    @Test
    fun deletePreset_callsDaoDeleteById() = runTest {
        val presetId = "preset-123"
        val dummyPreset = CustomPresetEntity(
            id = presetId,
            name = "To Delete",
            category = "Test",
            description = "",
            adjustmentsJson = ""
        )
        fakeDao.insertedPresets.add(dummyPreset)

        repository.deletePreset(presetId)

        assertEquals(0, fakeDao.insertedPresets.size)
    }
}
