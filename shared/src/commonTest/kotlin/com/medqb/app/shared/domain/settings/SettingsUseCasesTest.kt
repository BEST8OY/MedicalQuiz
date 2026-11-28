package com.medqb.app.shared.domain.settings

import com.medqb.app.shared.model.AppSettings
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.viewmodel.FakeSettingsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsUseCasesTest {

    @Test
    fun currentSnapshotReflectsAllCurrentRepositoryValues() {
        val repo = FakeSettingsRepository(
            showMetadata = false,
            fontScalePreference = 1.15f,
            isLoggingEnabled = true,
            submissionMode = SubmissionMode.MANUAL,
        )
        val observe = ObserveSettingsUseCase(repo)

        assertEquals(
            AppSettings(
                showMetadata = false,
                fontScalePreference = 1.15f,
                isLoggingEnabled = true,
                submissionMode = SubmissionMode.MANUAL,
            ),
            observe.currentSnapshot(),
        )
    }

    @Test
    fun observeAllEmitsUpdatesAcrossAllFourSettingsAndDeduplicatesRepeats() = runTest {
        val repo = FakeSettingsRepository(
            showMetadata = true,
            fontScalePreference = null,
            isLoggingEnabled = false,
            submissionMode = SubmissionMode.INSTANT,
        )
        val observe = ObserveSettingsUseCase(repo)
        val update = UpdateSettingUseCase(repo)

        assertEquals(observe.currentSnapshot(), observe.observeAll().first())

        val collected = mutableListOf<AppSettings>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            observe.observeAll().take(5).toList(collected)
        }

        // Duplicate values should be filtered out by distinctUntilChanged()
        update.setShowMetadata(true)
        update.setFontScalePreference(null)

        // Distinct updates across all 4 settings
        update.setShowMetadata(false)
        update.setFontScalePreference(1.35f)
        update.setLoggingEnabled(true)
        update.setSubmissionMode(SubmissionMode.MANUAL)
        job.join()

        assertEquals(5, collected.size)
        assertEquals(
            AppSettings(
                showMetadata = false,
                fontScalePreference = 1.35f,
                isLoggingEnabled = true,
                submissionMode = SubmissionMode.MANUAL,
            ),
            collected.last(),
        )
    }

    @Test
    fun updateSettingUseCaseUpdatesAllFourSettingsIncludingNullFontScale() {
        val repo = FakeSettingsRepository(
            showMetadata = true,
            fontScalePreference = 1.2f,
            isLoggingEnabled = false,
            submissionMode = SubmissionMode.INSTANT,
        )
        val observe = ObserveSettingsUseCase(repo)
        val update = UpdateSettingUseCase(repo)

        update.setShowMetadata(false)
        assertFalse(observe.showMetadata.value)

        update.setFontScalePreference(1.5f)
        assertEquals(1.5f, observe.fontScalePreference.value)
        update.setFontScalePreference(null)
        assertNull(observe.fontScalePreference.value)

        update.setLoggingEnabled(true)
        assertTrue(observe.isLoggingEnabled.value)

        update.setSubmissionMode(SubmissionMode.MANUAL)
        assertEquals(SubmissionMode.MANUAL, observe.submissionMode.value)
    }
}
