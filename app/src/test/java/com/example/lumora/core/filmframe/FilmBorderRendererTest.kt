package com.example.lumora.core.filmframe

import com.example.lumora.data.model.BorderType
import com.example.lumora.data.model.FilmBorderCatalog
import com.example.lumora.data.model.FilmBorderConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FilmBorderRendererTest {

    private lateinit var renderer: FilmBorderRenderer

    @Before
    fun setUp() {
        renderer = FilmBorderRenderer()
    }

    @Test
    fun filmBorderCatalog_containsAll15SignatureDesigns() {
        val borders = FilmBorderCatalog.borders
        assertEquals(15, borders.size)

        val borderTypes = borders.map { it.borderType }.toSet()
        assertEquals(15, borderTypes.size)

        BorderType.entries.forEach { type ->
            assertTrue("Border catalog should contain type ${type.name}", borderTypes.contains(type))
        }
    }

    @Test
    fun filmBorderConfig_defaultParameters_areValid() {
        val defaultConfig = FilmBorderConfig()

        assertEquals(1, defaultConfig.borderId)
        assertEquals(0.05f, defaultConfig.thickness, 0.001f)
        assertEquals("#121212", defaultConfig.colorHex)
        assertEquals(1.0f, defaultConfig.opacity, 0.001f)
        assertEquals(0f, defaultConfig.cornerRadius, 0.001f)
        assertTrue(defaultConfig.showSprockets)
        assertTrue(defaultConfig.showEdgeText)
        assertTrue(defaultConfig.showFrameNumber)
    }

    @Test
    fun filmBorderCatalog_getBorderById_returnsCorrectBorders() {
        val polaroid = FilmBorderCatalog.getBorderById(6)
        assertNotNull(polaroid)
        assertEquals(BorderType.POLAROID, polaroid?.borderType)
        assertEquals("Classic Polaroid 600", polaroid?.name)

        val cinema = FilmBorderCatalog.getBorderById(8)
        assertNotNull(cinema)
        assertEquals(BorderType.CINEMA_WIDESCREEN, cinema?.borderType)

        val magazine = FilmBorderCatalog.getBorderById(15)
        assertNotNull(magazine)
        assertEquals(BorderType.EDITORIAL_MAGAZINE, magazine?.borderType)
    }
}
