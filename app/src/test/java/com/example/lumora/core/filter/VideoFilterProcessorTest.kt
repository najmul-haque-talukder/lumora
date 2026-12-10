package com.example.lumora.core.filter

import android.content.Context
import android.content.ContextWrapper
import com.example.lumora.data.model.FilterCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class VideoFilterProcessorTest {

    private lateinit var fakeContext: Context
    private lateinit var filterEngine: FilterEngine
    private lateinit var processor: VideoFilterProcessor

    private class TestContext : ContextWrapper(null) {
        override fun getCacheDir(): File {
            val dir = File(System.getProperty("java.io.tmpdir"), "lumora_test_video_cache")
            if (!dir.exists()) dir.mkdirs()
            return dir
        }
    }

    @Before
    fun setUp() {
        fakeContext = TestContext()
        filterEngine = FilterEngine()
        processor = VideoFilterProcessor(fakeContext, filterEngine)
    }

    @Test
    fun processVideo_nonExistentFile_returnsFalse() = runTest {
        val nonExistentInput = File(fakeContext.cacheDir, "non_existent_input.mp4")
        val outputFile = File(fakeContext.cacheDir, "output.mp4")
        val preset = FilterCatalog.filters.first()

        val result = processor.processVideo(
            inputFile = nonExistentInput,
            outputFile = outputFile,
            preset = preset
        )

        assertFalse(result)
    }

    @Test
    fun processVideo_emptyZeroLengthFile_returnsFalse() = runTest {
        val emptyInput = File(fakeContext.cacheDir, "empty_input_${System.currentTimeMillis()}.mp4")
        emptyInput.createNewFile()
        val outputFile = File(fakeContext.cacheDir, "output.mp4")
        val preset = FilterCatalog.filters.first()

        try {
            val result = processor.processVideo(
                inputFile = emptyInput,
                outputFile = outputFile,
                preset = preset
            )

            assertFalse(result)
        } finally {
            if (emptyInput.exists()) emptyInput.delete()
            if (outputFile.exists()) outputFile.delete()
        }
    }
}
