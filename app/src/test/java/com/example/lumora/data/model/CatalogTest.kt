package com.example.lumora.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {

    @Test
    fun filterCatalog_hasExactly65UniqueFilters() {
        val filters = FilterCatalog.filters
        assertEquals("Filter catalog must contain exactly 65 signature filters", 65, filters.size)

        val ids = filters.map { it.id }
        assertEquals("Filter IDs must be unique", 65, ids.toSet().size)
        assertTrue("Filter IDs must range from 1 to 65", ids.all { it in 1..65 })

        val names = filters.map { it.name }
        assertEquals("Filter names must be unique", 65, names.toSet().size)
        assertTrue("Filter names must not be empty", names.all { it.isNotBlank() })
    }

    @Test
    fun filterCatalog_coversAllFilterCategories() {
        val filters = FilterCatalog.filters
        val categoriesInCatalog = filters.map { it.category }.toSet()

        FilterCategory.entries.forEach { category ->
            assertTrue(
                "Category ${category.name} must have filters in the catalog",
                categoriesInCatalog.contains(category)
            )
        }
    }

    @Test
    fun filterCatalog_getFilterByIdAndCategory() {
        for (i in 1..65) {
            val filter = FilterCatalog.getFilterById(i)
            assertNotNull("Filter with ID $i should exist", filter)
            assertEquals(i, filter?.id)
        }

        assertNull("Filter with ID 0 should not exist", FilterCatalog.getFilterById(0))
        assertNull("Filter with ID 66 should not exist", FilterCatalog.getFilterById(66))

        val retroFilters = FilterCatalog.getFiltersByCategory(FilterCategory.RETRO_NOSTALGIA)
        assertTrue("RETRO_NOSTALGIA should have filters", retroFilters.isNotEmpty())
        assertTrue(retroFilters.all { it.category == FilterCategory.RETRO_NOSTALGIA })
    }

    @Test
    fun filterCatalog_containsNewCustomSignatureFilters() {
        val newFilterNames = listOf(
            "Record Store Warmth",
            "Golden Canopy",
            "Teal & Warm Amber Story",
            "Misty Meadow",
            "Emerald Forest Mist",
            "Sunflower Amber Motion",
            "Golden Diner Window",
            "Filmic Retro Poster",
            "Sunbeam Ray",
            "Dune Spice",
            "Blade Runner 2049",
            "Matrix Code",
            "Oppenheimer 70mm",
            "Interstellar Gold",
            "La La Land Vintage"
        )

        newFilterNames.forEach { name ->
            val filter = FilterCatalog.filters.find { it.name == name }
            assertNotNull("Signature filter '$name' must exist in catalog", filter)
        }

        val recordStore = FilterCatalog.getFilterById(51)
        assertNotNull(recordStore)
        assertEquals("Record Store Warmth", recordStore?.name)
        assertEquals(0.35f, recordStore?.parameters?.bloom ?: 0f, 0.001f)
        assertEquals(0.0f, recordStore?.parameters?.grain ?: 0f, 0.001f)

        val goldenCanopy = FilterCatalog.getFilterById(52)
        assertNotNull(goldenCanopy)
        assertEquals("Golden Canopy", goldenCanopy?.name)
        assertEquals(0.25f, goldenCanopy?.parameters?.contrast ?: 0f, 0.001f)
        assertEquals(0.10f, goldenCanopy?.parameters?.shadows ?: 0f, 0.001f)

        val mistyMeadow = FilterCatalog.getFilterById(54)
        assertNotNull(mistyMeadow)
        assertEquals("Misty Meadow", mistyMeadow?.name)
        assertEquals(0.40f, mistyMeadow?.parameters?.bloom ?: 0f, 0.001f)
        assertEquals(-0.18f, mistyMeadow?.parameters?.tint ?: 0f, 0.001f)

        val filmicRetro = FilterCatalog.getFilterById(58)
        assertNotNull(filmicRetro)
        assertEquals("Filmic Retro Poster", filmicRetro?.name)
        assertEquals(0.40f, filmicRetro?.parameters?.grain ?: 0f, 0.001f)
    }

    @Test
    fun filterCatalog_tealFiltersAtTop_IDs1to10() {
        val expectedTealFilterNames = listOf(
            "Teal & Orange",
            "Teal & Warm Amber Story",
            "Cyberpunk Teal",
            "Teal & Sunset Gold",
            "Hollywood Teal",
            "Moody Green",
            "Midnight Blue",
            "Film Noir",
            "Blue Hour",
            "Blockbuster 35mm"
        )

        for (index in 0 until 10) {
            val filter = FilterCatalog.filters[index]
            assertEquals(index + 1, filter.id)
            assertEquals("Filter at ID ${index + 1} must be ${expectedTealFilterNames[index]}", expectedTealFilterNames[index], filter.name)
            assertEquals(FilterCategory.CINEMATIC, filter.category)
        }
    }

    @Test
    fun filterCatalog_containsAllClassicSignatureFilters() {
        val classicPresets = listOf(
            "Super 8 Retro",
            "Kodachrome 64",
            "Polaroid 600",
            "1998 Flashback",
            "Disposable 90s",
            "Vintage Summer",
            "Portra 400",
            "Classic Chrome",
            "Gold 200",
            "Dusty Memories",
            "Sepia Story",
            "Warm Sepia",
            "VCR Glitch Film",
            "Tri-X 400 B&W"
        )

        classicPresets.forEach { name ->
            val filter = FilterCatalog.filters.find { it.name == name }
            assertNotNull("Classic signature preset '$name' must exist in FilterCatalog", filter)
        }
    }

    @Test
    fun filmBorderCatalog_hasExactly15UniqueBorders() {
        val borders = FilmBorderCatalog.borders
        assertEquals("Film border catalog must contain exactly 15 borders", 15, borders.size)

        val ids = borders.map { it.id }
        assertEquals("Border IDs must be unique", 15, ids.toSet().size)
        assertTrue("Border IDs must range from 1 to 15", ids.all { it in 1..15 })

        val names = borders.map { it.name }
        assertEquals("Border names must be unique", 15, names.toSet().size)
        assertTrue("Border names must not be empty", names.all { it.isNotBlank() })
    }

    @Test
    fun filmBorderCatalog_coversAllBorderTypes() {
        val borders = FilmBorderCatalog.borders
        val typesInCatalog = borders.map { it.borderType }.toSet()

        BorderType.entries.forEach { borderType ->
            assertTrue(
                "BorderType ${borderType.name} must be represented in the border catalog",
                typesInCatalog.contains(borderType)
            )
        }
    }

    @Test
    fun filmBorderCatalog_getBorderById() {
        for (i in 1..15) {
            val border = FilmBorderCatalog.getBorderById(i)
            assertNotNull("Border with ID $i should exist", border)
            assertEquals(i, border?.id)
        }

        assertNull("Border with ID 0 should not exist", FilmBorderCatalog.getBorderById(0))
        assertNull("Border with ID 16 should not exist", FilmBorderCatalog.getBorderById(16))
    }
}
