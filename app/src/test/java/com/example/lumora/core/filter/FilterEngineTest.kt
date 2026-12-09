package com.example.lumora.core.filter

import com.example.lumora.data.model.AdjustmentParameters
import com.example.lumora.data.model.DateStampConfig
import com.example.lumora.data.model.DateStampFormat
import com.example.lumora.data.model.FilterCatalog
import com.example.lumora.data.model.FilterCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FilterEngineTest {

    private lateinit var filterEngine: FilterEngine
    private lateinit var dateStampRenderer: DateStampRenderer

    @Before
    fun setUp() {
        filterEngine = FilterEngine()
        dateStampRenderer = DateStampRenderer()
    }

    @Test
    fun calculateBlendedParameters_fullIntensity_returnsOriginalParameters() {
        val originalParams = AdjustmentParameters(
            exposure = 0.2f,
            brightness = -0.1f,
            contrast = 0.3f,
            saturation = 0.4f,
            vibrance = 0.15f,
            temperature = 0.25f,
            tint = -0.05f,
            grain = 0.5f,
            fade = 0.3f,
            vignette = 0.4f,
            glow = 0.2f,
            bloom = 0.65f,
            halation = 0.50f,
            lightLeak = 0.35f,
            chromaticAberration = 0.1f,
            softFocus = 0.40f,
            anamorphicFlare = 0.50f
        )

        val blended = filterEngine.calculateBlendedParameters(originalParams, 1.0f)

        assertEquals(0.2f, blended.exposure, 0.001f)
        assertEquals(-0.1f, blended.brightness, 0.001f)
        assertEquals(0.3f, blended.contrast, 0.001f)
        assertEquals(0.4f, blended.saturation, 0.001f)
        assertEquals(0.15f, blended.vibrance, 0.001f)
        assertEquals(0.25f, blended.temperature, 0.001f)
        assertEquals(-0.05f, blended.tint, 0.001f)
        assertEquals(0.5f, blended.grain, 0.001f)
        assertEquals(0.3f, blended.fade, 0.001f)
        assertEquals(0.4f, blended.vignette, 0.001f)
        assertEquals(0.2f, blended.glow, 0.001f)
        assertEquals(0.65f, blended.bloom, 0.001f)
        assertEquals(0.50f, blended.halation, 0.001f)
        assertEquals(0.35f, blended.lightLeak, 0.001f)
        assertEquals(0.1f, blended.chromaticAberration, 0.001f)
        assertEquals(0.40f, blended.softFocus, 0.001f)
        assertEquals(0.50f, blended.anamorphicFlare, 0.001f)
    }

    @Test
    fun calculateBlendedParameters_zeroIntensity_returnsZeroParameters() {
        val originalParams = AdjustmentParameters(
            exposure = 0.5f,
            contrast = 0.5f,
            saturation = 0.8f,
            grain = 0.4f,
            vignette = 0.3f,
            bloom = 0.60f,
            softFocus = 0.35f
        )

        val blended = filterEngine.calculateBlendedParameters(originalParams, 0.0f)

        assertEquals(0.0f, blended.exposure, 0.001f)
        assertEquals(0.0f, blended.contrast, 0.001f)
        assertEquals(0.0f, blended.saturation, 0.001f)
        assertEquals(0.0f, blended.grain, 0.001f)
        assertEquals(0.0f, blended.vignette, 0.001f)
        assertEquals(0.0f, blended.bloom, 0.001f)
        assertEquals(0.0f, blended.softFocus, 0.001f)
    }

    @Test
    fun calculateBlendedParameters_halfIntensity_scalesParametersHalf() {
        val originalParams = AdjustmentParameters(
            exposure = 0.4f,
            contrast = -0.2f,
            saturation = 0.6f,
            grain = 0.8f,
            vignette = 0.5f,
            bloom = 0.60f,
            halation = 0.40f,
            softFocus = 0.50f
        )

        val blended = filterEngine.calculateBlendedParameters(originalParams, 0.5f)

        assertEquals(0.2f, blended.exposure, 0.001f)
        assertEquals(-0.1f, blended.contrast, 0.001f)
        assertEquals(0.3f, blended.saturation, 0.001f)
        assertEquals(0.4f, blended.grain, 0.001f)
        assertEquals(0.25f, blended.vignette, 0.001f)
        assertEquals(0.30f, blended.bloom, 0.001f)
        assertEquals(0.20f, blended.halation, 0.001f)
        assertEquals(0.25f, blended.softFocus, 0.001f)
    }

    @Test
    fun calculateBlendedParameters_clampedIntensity_handlesOutOfBoundsValues() {
        val originalParams = AdjustmentParameters(exposure = 0.5f, grain = 0.4f, softFocus = 0.3f)

        val negativeBlended = filterEngine.calculateBlendedParameters(originalParams, -0.5f)
        assertEquals(0.0f, negativeBlended.exposure, 0.001f)
        assertEquals(0.0f, negativeBlended.grain, 0.001f)
        assertEquals(0.0f, negativeBlended.softFocus, 0.001f)

        val overflowBlended = filterEngine.calculateBlendedParameters(originalParams, 1.5f)
        assertEquals(0.5f, overflowBlended.exposure, 0.001f)
        assertEquals(0.4f, overflowBlended.grain, 0.001f)
        assertEquals(0.3f, overflowBlended.softFocus, 0.001f)
    }

    @Test
    fun filterCatalogPresets_allBlendedParametersCalculatedSuccessfully() {
        FilterCatalog.filters.forEach { filter ->
            val blended100 = filterEngine.calculateBlendedParameters(filter.parameters, 1.0f)
            val blended50 = filterEngine.calculateBlendedParameters(filter.parameters, 0.5f)
            val blended0 = filterEngine.calculateBlendedParameters(filter.parameters, 0.0f)

            assertNotNull(blended100)
            assertNotNull(blended50)
            assertNotNull(blended0)

            assertEquals(0.0f, blended0.exposure, 0.001f)
            assertEquals(0.0f, blended0.grain, 0.001f)
        }
    }

    @Test
    fun glowDreamyFilters_haveStrongBloomAndHalation() {
        val glowFilters = FilterCatalog.getFiltersByCategory(FilterCategory.GLOW_DREAMY)
        assertTrue("GLOW_DREAMY category must contain filters", glowFilters.isNotEmpty())

        val angelGlow = glowFilters.find { it.name == "Angel Glow" }
        assertNotNull(angelGlow)
        assertEquals(0.65f, angelGlow?.parameters?.bloom ?: 0f, 0.001f)
        assertEquals(0.50f, angelGlow?.parameters?.halation ?: 0f, 0.001f)
        assertEquals(0.08f, angelGlow?.parameters?.blacks ?: 0f, 0.001f)

        val goldenHourGlow = glowFilters.find { it.name == "Golden Hour Glow" }
        assertNotNull(goldenHourGlow)
        assertEquals(0.60f, goldenHourGlow?.parameters?.bloom ?: 0f, 0.001f)
        assertEquals(0.45f, goldenHourGlow?.parameters?.lightLeak ?: 0f, 0.001f)
    }

    @Test
    fun agslShaderCode_containsRequiredUniformsAndFunctions() {
        val shaderCode = FilterEngine.AGSL_SHADER_CODE
        assertTrue(shaderCode.contains("uniform shader image;"))
        assertTrue(shaderCode.contains("uniform float2 resolution;"))
        assertTrue(shaderCode.contains("uniform float exposure;"))
        assertTrue(shaderCode.contains("uniform float bloom;"))
        assertTrue(shaderCode.contains("uniform float halation;"))
        assertTrue(shaderCode.contains("uniform float softFocus;"))
        assertTrue(shaderCode.contains("uniform float anamorphicFlare;"))
        assertTrue(shaderCode.contains("uniform float intensity;"))
        assertTrue(shaderCode.contains("half4 main(float2 fragCoord)"))
    }

    @Test
    fun createColorMatrix_alphaChannelGuaranteedOne_index18IsAlwaysOne() {
        val params = AdjustmentParameters(
            exposure = 0.5f,
            contrast = 0.4f,
            saturation = 0.3f,
            temperature = 0.2f
        )

        val array = filterEngine.createColorMatrixArray(params)

        // Indices 15..19 represent the 4th row (Alpha channel transformation)
        assertEquals(0.0f, array[15], 0.001f)
        assertEquals(0.0f, array[16], 0.001f)
        assertEquals(0.0f, array[17], 0.001f)
        assertEquals(1.0f, array[18], 0.001f) // Alpha multiplier must be 1.0f!
        assertEquals(0.0f, array[19], 0.001f)
    }

    @Test
    fun createColorMatrix_nanAndInfinityParameters_handledSafelyWithoutCorruptingMatrix() {
        val nanParams = AdjustmentParameters(
            exposure = Float.NaN,
            brightness = Float.POSITIVE_INFINITY,
            contrast = Float.NEGATIVE_INFINITY,
            saturation = Float.NaN,
            temperature = Float.NaN
        )

        val array = filterEngine.createColorMatrixArray(nanParams)

        for (i in array.indices) {
            assertTrue("Matrix element $i should not be NaN", !array[i].isNaN())
            assertTrue("Matrix element $i should not be Infinite", !array[i].isInfinite())
        }

        assertEquals(1.0f, array[18], 0.001f)
    }

    @Test
    fun dateStampRenderer_formatsDateTextCorrectly() {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(1998, Calendar.MAY, 24, 12, 0, 0)
        }
        val date = calendar.time

        val configYyMmDd = DateStampConfig(format = DateStampFormat.YY_MM_DD)
        val resultYyMmDd = dateStampRenderer.formatDateText(configYyMmDd, date)
        assertEquals("'98 05 24", resultYyMmDd)

        val configYyyyMmDd = DateStampConfig(format = DateStampFormat.YYYY_MM_DD)
        val resultYyyyMmDd = dateStampRenderer.formatDateText(configYyyyMmDd, date)
        assertEquals("1998/05/24", resultYyyyMmDd)

        val configCustom = DateStampConfig(format = DateStampFormat.CUSTOM, customText = "LUMORA VINTAGE")
        val resultCustom = dateStampRenderer.formatDateText(configCustom, date)
        assertEquals("LUMORA VINTAGE", resultCustom)
    }
}
