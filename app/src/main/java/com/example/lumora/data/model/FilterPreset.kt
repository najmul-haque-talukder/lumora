package com.example.lumora.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FilterPreset(
    val id: Int,
    val name: String,
    val category: FilterCategory,
    val description: String,
    val parameters: AdjustmentParameters
)
