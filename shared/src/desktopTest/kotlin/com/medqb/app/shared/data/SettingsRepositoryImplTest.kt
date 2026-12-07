package com.medqb.app.shared.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.platform.StoragePaths
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryImplTest {

    private lateinit var tempRoot: File
    private lateinit var storagePaths: StoragePaths

    @BeforeTest
    fun setup() {
        tempRoot = Files.createTempDirectory("medqb-settings-test").toFile()
        storagePaths = object : StoragePaths {
            override fun getInternalDataDirectory(): String = tempRoot.absolutePath
            override fun getContentDirectory(): String = tempRoot.absolutePath
            override fun getMediaDirectory(): String = File(tempRoot, "media").absolutePath
            override fun getDatabaseDirectory(): String = File(tempRoot, "databases").absolutePath
            override fun getSavedMediaDirectory(): String = File(tempRoot, "saved_media").absolutePath
            override fun getImageCacheDirectory(): String = File(tempRoot, "image_cache").absolutePath
            override fun hasDatabaseFolder(): Boolean = false
            override fun ensureDirectoryExists(path: String) {
                File(path).mkdirs()
            }
        }
    }

    @AfterTest
    fun teardown() {
        tempRoot.deleteRecursively()
    }

    @Test
    fun emitsDefaultsAndPersistsUpdatesAcrossRepositoryRestart() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope1 = CoroutineScope(SupervisorJob() + dispatcher)
        val repo1 = SettingsRepositoryImpl(
            applicationScope = scope1,
            ioDispatcher = dispatcher,
            storagePaths = storagePaths,
        )

        try {
            repo1.showMetadata.test {
                assertEquals(true, awaitItem())
                repo1.setShowMetadata(false)
                assertEquals(false, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            repo1.fontScalePreference.test {
                assertNull(awaitItem())
                repo1.setFontScalePreference(1.25f)
                assertEquals(1.25f, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            repo1.isLoggingEnabled.test {
                assertEquals(false, awaitItem())
                repo1.setLoggingEnabled(true)
                assertEquals(true, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            repo1.sessionMode.test {
                assertEquals(SessionMode.INSTANT, awaitItem())
                repo1.setSessionMode(SessionMode.MANUAL)
                assertEquals(SessionMode.MANUAL, awaitItem())
                repo1.setSessionMode(SessionMode.STUDY)
                assertEquals(SessionMode.STUDY, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            advanceUntilIdle()
        } finally {
            scope1.coroutineContext[Job]?.cancelAndJoin()
        }

        // Open a fresh repository against the same settings.preferences_pb file
        val scope2 = CoroutineScope(SupervisorJob() + dispatcher)
        val repo2 = SettingsRepositoryImpl(
            applicationScope = scope2,
            ioDispatcher = dispatcher,
            storagePaths = storagePaths,
        )
        try {
            advanceUntilIdle()
            assertEquals(false, repo2.showMetadata.value)
            assertEquals(1.25f, repo2.fontScalePreference.value)
            assertEquals(true, repo2.isLoggingEnabled.value)
            assertEquals(SessionMode.STUDY, repo2.sessionMode.value)

            repo2.fontScalePreference.test {
                assertEquals(1.25f, awaitItem())
                repo2.setFontScalePreference(null)
                assertNull(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            advanceUntilIdle()
        } finally {
            scope2.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun invalidSessionModeStringFallsBackToInstant() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val seedScope = CoroutineScope(SupervisorJob() + dispatcher)
        val rawStore = PreferenceDataStoreFactory.createWithPath(
            scope = seedScope,
            produceFile = { "${storagePaths.getInternalDataDirectory()}/settings.preferences_pb".toPath() },
        )
        try {
            rawStore.edit { prefs ->
                prefs[stringPreferencesKey("session_mode")] = "UNKNOWN_MODE"
            }
        } finally {
            seedScope.coroutineContext[Job]?.cancelAndJoin()
        }

        val repoScope = CoroutineScope(SupervisorJob() + dispatcher)
        val repo = SettingsRepositoryImpl(
            applicationScope = repoScope,
            ioDispatcher = dispatcher,
            storagePaths = storagePaths,
        )
        try {
            advanceUntilIdle()
            assertEquals(SessionMode.INSTANT, repo.sessionMode.value)
        } finally {
            repoScope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun corruptPreferencesFileRecoversToDefaults() = runTest {
        File(tempRoot, "settings.preferences_pb").writeBytes(
            byteArrayOf(0xFF.toByte(), 0x00, 0x13, 0x37, 0x42),
        )

        val dispatcher = StandardTestDispatcher(testScheduler)
        val repoScope = CoroutineScope(SupervisorJob() + dispatcher)
        val repo = SettingsRepositoryImpl(
            applicationScope = repoScope,
            ioDispatcher = dispatcher,
            storagePaths = storagePaths,
        )
        try {
            advanceUntilIdle()
            assertEquals(true, repo.showMetadata.value)
            assertNull(repo.fontScalePreference.value)
            assertEquals(false, repo.isLoggingEnabled.value)
            assertEquals(SessionMode.INSTANT, repo.sessionMode.value)
        } finally {
            repoScope.coroutineContext[Job]?.cancelAndJoin()
        }
    }
}
