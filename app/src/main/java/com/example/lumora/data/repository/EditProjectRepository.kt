package com.example.lumora.data.repository

import com.example.lumora.data.local.db.EditProjectDao
import com.example.lumora.data.local.db.EditProjectEntity
import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.EditDocument
import com.example.lumora.data.model.FilmBorderConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

interface EditProjectRepository {
    fun getAllProjects(): Flow<List<EditDocument>>
    fun getProjectById(id: String): Flow<EditDocument?>
    suspend fun getProjectByIdSync(id: String): EditDocument?
    suspend fun saveProject(document: EditDocument, editedImagePath: String? = null, thumbnailPath: String? = null)
    suspend fun updateProject(document: EditDocument, editedImagePath: String? = null, thumbnailPath: String? = null)
    suspend fun deleteProject(id: String)
}

@Singleton
class EditProjectRepositoryImpl @Inject constructor(
    private val editProjectDao: EditProjectDao,
    private val json: Json
) : EditProjectRepository {

    override fun getAllProjects(): Flow<List<EditDocument>> {
        return editProjectDao.getAllProjects().map { entities ->
            entities.map { entityToDocument(it) }
        }
    }

    override fun getProjectById(id: String): Flow<EditDocument?> {
        return editProjectDao.getProjectById(id).map { entity ->
            entity?.let { entityToDocument(it) }
        }
    }

    override suspend fun getProjectByIdSync(id: String): EditDocument? {
        return editProjectDao.getProjectByIdSync(id)?.let { entityToDocument(it) }
    }

    override suspend fun saveProject(
        document: EditDocument,
        editedImagePath: String?,
        thumbnailPath: String?
    ) {
        val entity = documentToEntity(document, editedImagePath, thumbnailPath)
        editProjectDao.insertProject(entity)
    }

    override suspend fun updateProject(
        document: EditDocument,
        editedImagePath: String?,
        thumbnailPath: String?
    ) {
        val entity = documentToEntity(document, editedImagePath, thumbnailPath)
        editProjectDao.updateProject(entity)
    }

    override suspend fun deleteProject(id: String) {
        editProjectDao.deleteProjectById(id)
    }

    private fun documentToEntity(
        doc: EditDocument,
        editedImagePath: String?,
        thumbnailPath: String?
    ): EditProjectEntity {
        return EditProjectEntity(
            id = doc.id,
            originalImagePath = doc.originalImagePath,
            editedImagePath = editedImagePath,
            thumbnailPath = thumbnailPath,
            filterId = doc.filterId,
            filterIntensity = doc.filterIntensity,
            adjustmentsJson = json.encodeToString(doc.adjustments),
            borderId = doc.borderId,
            borderConfigJson = json.encodeToString(doc.borderConfig),
            dateStampConfigJson = json.encodeToString(doc.dateStampConfig),
            cropAspectRatio = doc.cropAspectRatio,
            rotateDegrees = doc.rotateDegrees,
            createdAt = doc.timestamp,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun entityToDocument(entity: EditProjectEntity): EditDocument {
        val adjustments = runCatching {
            json.decodeFromString<AdjustmentParameters>(entity.adjustmentsJson)
        }.getOrDefault(AdjustmentParameters())

        val borderConfig = runCatching {
            json.decodeFromString<FilmBorderConfig>(entity.borderConfigJson)
        }.getOrDefault(FilmBorderConfig())

        val dateStampConfig = runCatching {
            json.decodeFromString<DateStampConfig>(entity.dateStampConfigJson)
        }.getOrDefault(DateStampConfig())

        return EditDocument(
            id = entity.id,
            originalImagePath = entity.originalImagePath,
            filterId = entity.filterId,
            filterIntensity = entity.filterIntensity,
            adjustments = adjustments,
            borderId = entity.borderId,
            borderConfig = borderConfig,
            dateStampConfig = dateStampConfig,
            cropAspectRatio = entity.cropAspectRatio,
            rotateDegrees = entity.rotateDegrees,
            timestamp = entity.createdAt
        )
    }
}
