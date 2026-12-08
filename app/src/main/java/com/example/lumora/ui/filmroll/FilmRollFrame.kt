package com.example.lumora.ui.filmroll

data class FilmRollFrame(
    val id: String,
    val frameIndex: Int,
    val imageUri: String,
    val timestamp: Long = System.currentTimeMillis(),
    val filterName: String
)
