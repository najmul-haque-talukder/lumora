package com.example.lumora.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "custom_presets")
data class CustomPresetEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String,
    val description: String = "",
    val adjustmentsJson: String,
    val createdTimestamp: Long = System.currentTimeMillis()
)
