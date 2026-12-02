package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.platform.DefaultFileSystemClient
import com.medqb.app.shared.platform.StoragePaths
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class LocalContentRepositoryTest {

    private lateinit var tempRoot: File
    private lateinit var internalDir: File
    private lateinit var contentDir: File
    private lateinit var mediaDir: File
    private lateinit var databaseDir: File
    private lateinit var savedMediaDir: File
    private lateinit var imageCacheDir: File
    private lateinit var storagePaths: StoragePaths

    @BeforeTest
    fun setup() {
        tempRoot = Files.createTempDirectory("medqb-local-content-test").toFile()
        internalDir = File(tempRoot, "internal").apply { mkdirs() }
        contentDir = File(tempRoot, "content").apply { mkdirs() }
        mediaDir = File(contentDir, "media").apply { mkdirs() }
        databaseDir = File(contentDir, "databases").apply { mkdirs() }
        savedMediaDir = File(contentDir, "saved_media").apply { mkdirs() }
        imageCacheDir = File(contentDir, "image_cache").apply { mkdirs() }

        storagePaths = object : StoragePaths {
            override fun getInternalDataDirectory(): String = internalDir.absolutePath
            override fun getContentDirectory(): String = contentDir.absolutePath
            override fun getMediaDirectory(): String = mediaDir.absolutePath
            override fun getDatabaseDirectory(): String = databaseDir.absolutePath
            override fun getSavedMediaDirectory(): String = savedMediaDir.absolutePath
            override fun getImageCacheDirectory(): String = imageCacheDir.absolutePath
            override fun hasDatabaseFolder(): Boolean = databaseDir.exists()
            override fun ensureDirectoryExists(path: String) {
                File(path).mkdirs()
            }
        }
    }

    @AfterTest
    fun teardown() {
        tempRoot.deleteRecursively()
    }

    private fun TestScope.createRepository() = LocalContentRepositoryImpl(
        ioDispatcher = StandardTestDispatcher(testScheduler),
        storagePaths = storagePaths,
        fileSystemClient = DefaultFileSystemClient(storagePaths),
    )

    @Test
    fun listDatabasesReturnsSortedDbFilesInTempDirectory() = runTest {
        File(databaseDir, "zeta.db").writeText("z")
        File(databaseDir, "alpha.db").writeText("a")
        File(databaseDir, "readme.txt").writeText("ignore")

        val repository = createRepository()
        assertEquals(listOf("alpha.db", "zeta.db"), repository.listDatabases())
    }

    @Test
    fun safeMediaFilePathAndMediaFilePathRejectTraversalAndSiblingPrefixes() = runTest {
        val siblingMedia = File(contentDir, "media_secret").apply { mkdirs() }
        File(siblingMedia, "secret.png").writeText("nope")

        val repository = createRepository()
        assertNull(repository.safeMediaFilePath(""))
        assertNull(repository.safeMediaFilePath("   "))
        assertNull(repository.safeMediaFilePath("."))
        assertNull(repository.safeMediaFilePath(".."))
        assertNull(repository.safeMediaFilePath("../secret.txt"))
        assertNull(repository.safeMediaFilePath("../media_secret/secret.png"))
        assertNull(repository.safeMediaFilePath("folder/../../secret.txt"))

        val safe = repository.safeMediaFilePath("valid_image.png")
        assertNotNull(safe)
        assertTrue(safe.endsWith("valid_image.png"))

        assertEquals("", repository.mediaFilePath("../secret.txt"))
        assertEquals("", repository.mediaFilePath("../media_secret/secret.png"))
        assertEquals(safe, repository.mediaFilePath("valid_image.png"))
    }

    @Test
    fun loadHtmlDocumentHandlesMissingTraversalAndSanitizesRealHtml() = runTest {
        val htmlFile = File(mediaDir, "lesson.html")
        htmlFile.writeText("<html><body><h1>Heart</h1><script>alert(1)</script><p>Lub-dub</p></body></html>")

        val repository = createRepository()

        val missing = repository.loadHtmlDocument("missing.html")
        assertFalse(missing.fileExists)
        assertNull(missing.sanitizedHtml)

        val traversal = repository.loadHtmlDocument("../secret.html")
        assertFalse(traversal.fileExists)
        assertNull(traversal.sanitizedHtml)

        val loaded = repository.loadHtmlDocument("lesson.html")
        assertTrue(loaded.fileExists)
        val sanitized = loaded.sanitizedHtml
        assertNotNull(sanitized)
        assertTrue(sanitized.contains("Lub-dub"))
        assertFalse(sanitized.contains("alert(1)"))
    }

    @Test
    fun mediaFileExistsChecksExistenceAndSafety() = runTest {
        File(mediaDir, "present.png").writeText("ok")
        val siblingMedia = File(contentDir, "media_secret").apply { mkdirs() }
        File(siblingMedia, "secret.png").writeText("secret")

        val repository = createRepository()
        assertTrue(repository.mediaFileExists("present.png"))
        assertFalse(repository.mediaFileExists("absent.png"))
        assertFalse(repository.mediaFileExists("../media_secret/secret.png"))
    }

    @Test
    fun resolveOverlayPathsMapsMatchingSvgAndSkipsSelfOrMissingOrNonBig() = runTest {
        File(mediaDir, "big_overlay_match.png").writeText("png")
        val matchSvg = File(mediaDir, "big_overlay_match.svg").apply { writeText("<svg/>") }
        File(mediaDir, "big_no_overlay.png").writeText("png")
        File(mediaDir, "normal_photo.png").writeText("png")
        File(mediaDir, "normal_photo.svg").writeText("<svg/>")

        val repository = createRepository()
        val overlays = repository.resolveOverlayPaths(
            listOf(
                "big_overlay_match.svg",
                "big_overlay_match.png",
                "big_no_overlay.png",
                "normal_photo.png",
            ),
        )

        assertEquals(4, overlays.size)
        assertNull(overlays["big_overlay_match.svg"])
        assertEquals("${mediaDir.absolutePath}/big_overlay_match.svg", overlays["big_overlay_match.png"])
        assertEquals(matchSvg.length() > 0, true)
        assertNull(overlays["big_no_overlay.png"])
        assertNull(overlays["normal_photo.png"])
    }

    @Test
    fun saveMediaFileHandlesInvalidNamesSuccessAndMissingSource() = runTest {
        val sourceImg = File(mediaDir, "diagram.png").apply { writeText("binary-png-data") }
        val repository = createRepository()

        assertTrue(repository.saveMediaFile("../user_data.db") is LocalContentRepository.SaveMediaResult.InvalidFileName)
        assertTrue(repository.saveMediaFile("..") is LocalContentRepository.SaveMediaResult.InvalidFileName)
        assertTrue(repository.saveMediaFile("   ") is LocalContentRepository.SaveMediaResult.InvalidFileName)

        val missingResult = repository.saveMediaFile("does_not_exist.png")
        assertTrue(missingResult is LocalContentRepository.SaveMediaResult.CopyFailed)

        val okResult = repository.saveMediaFile("diagram.png")
        assertTrue(okResult is LocalContentRepository.SaveMediaResult.Success)
        val savedFile = File(okResult.destPath)
        assertTrue(savedFile.exists())
        assertEquals(sourceImg.readText(), savedFile.readText())
        assertTrue(savedFile.absolutePath.startsWith(savedMediaDir.absolutePath))
    }
}
