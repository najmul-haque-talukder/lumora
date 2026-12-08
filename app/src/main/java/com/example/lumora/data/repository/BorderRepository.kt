package com.example.lumora.data.repository

import com.example.lumora.data.model.FilmBorder
import com.example.lumora.data.model.FilmBorderCatalog
import javax.inject.Inject
import javax.inject.Singleton

interface BorderRepository {
    fun getBorders(): List<FilmBorder>
    fun getBorderById(id: Int): FilmBorder?
}

@Singleton
class BorderRepositoryImpl @Inject constructor() : BorderRepository {
    override fun getBorders(): List<FilmBorder> = FilmBorderCatalog.borders

    override fun getBorderById(id: Int): FilmBorder? = FilmBorderCatalog.getBorderById(id)
}
