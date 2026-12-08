package com.example.lumora.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "edit_projects")
data class EditProjectEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val originalImagePath: String,
    val editedImagePath: String? = null,
    val thumbnailPath: String? = null,
    val filterId: Int = 1,
    val filterIntensity: Float = 1.0f,
    val adjustmentsJson: String,
    val borderId: Int? = null,
    val borderConfigJson: String,
    val dateStampConfigJson: String,
    val cropAspectRatio: Float? = null,
    val rotateDegrees: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
