package com.medqb.app.shared.di

import androidx.lifecycle.SavedStateHandle
import dev.zacsweers.metro.createGraph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class DesktopAppGraphTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun desktopAppGraphProvidesSingletonsAndViewModelFactories() {
        val graph: AppGraph = createGraph<DesktopAppGraph>()

        // Singleton identity checks across flat AppGraph contracts
        assertSame(graph.filterStateRepository, graph.filterStateRepository)
        assertSame(graph.activeDatabaseState, graph.activeDatabaseState)
        assertSame(graph.snackbarDispatcher, graph.snackbarDispatcher)
        assertSame(graph.databaseLifecycleRepository, graph.databaseLifecycleRepository)
        assertSame(graph.mediaViewerRouteResolver, graph.mediaViewerRouteResolver)
        assertSame(graph.mediaDescriptionRepository, graph.mediaDescriptionRepository)
        assertSame(graph.questionBankRepository, graph.questionBankRepository)
        assertSame(graph.textHighlightsRepository, graph.textHighlightsRepository)
        assertSame(graph.applicationScope, graph.applicationScope)
        assertSame(graph.ioDispatcher, graph.ioDispatcher)
        assertSame(graph.settingsRepository, graph.settingsRepository)
        assertSame(graph.userDataLifecycle, graph.userDataLifecycle)

        // Kept domain use cases
        assertNotNull(graph.normalizeSystemSelectionUseCase)
        assertNotNull(graph.loadQuestionUseCase)
        assertNotNull(graph.loadFilteredQuestionsUseCase)
        assertNotNull(graph.submitAnswerUseCase)
        assertNotNull(graph.toggleMarkUseCase)

        // Hermetic ViewModel construction (coroutines remain queued on StandardTestDispatcher)
        assertNotNull(graph.createDatabaseSelectionViewModel())
        assertNotNull(graph.createSettingsViewModel())
        assertNotNull(graph.createMediaViewerViewModel())
        assertNotNull(graph.createHtmlViewerViewModel("sample.html"))
        assertNotNull(graph.createFilterHubViewModel(SavedStateHandle()))
        assertNotNull(graph.createQuizViewModel(SavedStateHandle()))
    }
}
