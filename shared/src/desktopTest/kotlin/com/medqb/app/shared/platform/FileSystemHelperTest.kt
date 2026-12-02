package com.medqb.app.shared.platform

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

class FileSystemHelperTest {

    private lateinit var tempRoot: File

    @BeforeTest
    fun setup() {
        tempRoot = Files.createTempDirectory("medqb-fs-test").toFile()
    }

    @AfterTest
    fun teardown() {
        tempRoot.deleteRecursively()
    }

    @Test
    fun isSafePathValidatesContainmentAndRejectsEscapes() {
        val parentDir = File(tempRoot, "media").apply { mkdirs() }
        val siblingDir = File(tempRoot, "media_secret").apply { mkdirs() }
        val insideFile = File(parentDir, "a.png").apply { writeText("ok") }
        val siblingFile = File(siblingDir, "a.png").apply { writeText("secret") }
        val outsideFile = File(tempRoot, "outside.png").apply { writeText("outside") }

        assertTrue(FileSystemHelper.isSafePath(parentDir.absolutePath, parentDir.absolutePath))
        assertTrue(FileSystemHelper.isSafePath(parentDir.absolutePath, insideFile.absolutePath))
        assertFalse(FileSystemHelper.isSafePath(parentDir.absolutePath, siblingFile.absolutePath))
        assertFalse(FileSystemHelper.isSafePath(parentDir.absolutePath, "${parentDir.absolutePath}/../outside.png"))
        assertFalse(FileSystemHelper.isSafePath("", insideFile.absolutePath))
        assertFalse(FileSystemHelper.isSafePath(parentDir.absolutePath, ""))

        val symlink = File(parentDir, "escape_link.png").toPath()
        Files.createSymbolicLink(symlink, outsideFile.toPath())
        assertFalse(FileSystemHelper.isSafePath(parentDir.absolutePath, symlink.toFile().absolutePath))
    }

    @Test
    fun resolveSafeFileAcceptsNestedFileAndRejectsInvalidInputs() {
        val mediaDir = File(tempRoot, "media").apply { mkdirs() }
        val subDir = File(mediaDir, "sub").apply { mkdirs() }
        val siblingDir = File(tempRoot, "media_secret").apply { mkdirs() }
        val nestedFile = File(subDir, "diagram.png").apply { writeText("png") }
        File(siblingDir, "a.png").apply { writeText("secret") }

        val resolved = FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "sub/diagram.png")
        assertNotNull(resolved)
        assertEquals(nestedFile.canonicalPath, File(resolved).canonicalPath)

        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, ""))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "   "))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "."))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "sub"))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "missing.png"))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "../media_secret/a.png"))
        assertNull(FileSystemHelper.resolveSafeFile(mediaDir.absolutePath, "../../outside.png"))
    }

    @Test
    fun listDatabasesInReturnsSortedDbFilesOnly() {
        val dbDir = File(tempRoot, "databases").apply { mkdirs() }
        File(dbDir, "zeta.db").writeText("z")
        File(dbDir, "alpha.DB").writeText("a")
        File(dbDir, "notes.txt").writeText("n")
        File(dbDir, "fake.db").mkdirs()

        assertEquals(listOf("alpha.DB", "zeta.db"), FileSystemHelper.listDatabasesIn(dbDir.absolutePath))
        assertEquals(emptyList(), FileSystemHelper.listDatabasesIn(File(tempRoot, "nonexistent").absolutePath))
    }

    @Test
    fun readWriteCopyExistsDeleteRoundTrip() {
        val src = File(tempRoot, "nested/source.txt")
        val dst = File(tempRoot, "copied/target.txt")

        assertFalse(FileSystemHelper.exists(src.absolutePath))
        FileSystemHelper.writeText(src.absolutePath, "hello medqb")
        assertTrue(FileSystemHelper.exists(src.absolutePath))
        assertEquals("hello medqb", FileSystemHelper.readText(src.absolutePath))

        assertTrue(FileSystemHelper.copyFile(src.absolutePath, dst.absolutePath))
        assertEquals("hello medqb", FileSystemHelper.readText(dst.absolutePath))

        assertTrue(FileSystemHelper.delete(src.absolutePath))
        assertFalse(FileSystemHelper.exists(src.absolutePath))
        assertNull(FileSystemHelper.readText(src.absolutePath))
    }

    @Test
    fun defaultFileSystemClientUsesInjectedStoragePaths() {
        val internalDir = File(tempRoot, "internal").apply { mkdirs() }
        val contentDir = File(tempRoot, "content").apply { mkdirs() }
        val mediaDir = File(contentDir, "media").apply { mkdirs() }
        val dbDir = File(contentDir, "databases").apply { mkdirs() }
        val savedMediaDir = File(contentDir, "saved_media").apply { mkdirs() }
        val cacheDir = File(contentDir, "image_cache").apply { mkdirs() }

        val img = File(mediaDir, "heart.png").apply { writeText("img") }
        File(dbDir, "usmle.db").writeText("db")
        val siblingMedia = File(contentDir, "media_secret").apply { mkdirs() }
        File(siblingMedia, "leak.png").writeText("leak")

        val fakePaths = object : StoragePaths {
            override fun getInternalDataDirectory(): String = internalDir.absolutePath
            override fun getContentDirectory(): String = contentDir.absolutePath
            override fun getMediaDirectory(): String = mediaDir.absolutePath
            override fun getDatabaseDirectory(): String = dbDir.absolutePath
            override fun getSavedMediaDirectory(): String = savedMediaDir.absolutePath
            override fun getImageCacheDirectory(): String = cacheDir.absolutePath
            override fun hasDatabaseFolder(): Boolean = dbDir.exists()
            override fun ensureDirectoryExists(path: String) {
                File(path).mkdirs()
            }
        }

        val client = DefaultFileSystemClient(fakePaths)
        assertEquals(img.canonicalPath, File(client.getMediaFile("heart.png")!!).canonicalPath)
        assertNull(client.getMediaFile("../media_secret/leak.png"))
        assertEquals("${dbDir.absolutePath}/usmle.db", client.getDatabasePath("usmle.db"))
        assertEquals(listOf("usmle.db"), client.listDatabases())

        val note = File(tempRoot, "client_note.txt")
        client.writeText(note.absolutePath, "content")
        assertTrue(client.exists(note.absolutePath))
        assertEquals("content", client.readText(note.absolutePath))
        assertTrue(client.isSafePath(contentDir.absolutePath, img.absolutePath))
        assertTrue(client.delete(note.absolutePath))
    }
}
