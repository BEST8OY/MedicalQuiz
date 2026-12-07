package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.ui.LocalIoDispatcher
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.Continuation
import kotlin.coroutines.ContinuationInterceptor
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class QuizRootUiTest {

    @BeforeTest
    fun setUp() {
        PreparedQuestionContentCache.clear()
    }

    @AfterTest
    fun tearDown() {
        PreparedQuestionContentCache.clear()
    }

    private fun sampleQuestion(id: Long = 101L) = Question(
        id = id,
        question = "<p>Patient presents with chest pain.</p>",
        explanation = "<p>Explanation details.</p>",
        corrAns = 1,
        title = "Chest Pain",
        mediaName = null,
        otherMedias = null,
        pplTaken = 100.0,
        corrTaken = 75.0,
        subId = "1",
        sysId = "1",
    )

    private fun sampleAnswers(questionId: Long = 101L) = listOf(
        Answer(answerId = 1L, answerText = "<p>Option Alpha</p>", correctPercentage = 75, qId = questionId),
        Answer(answerId = 2L, answerText = "<p>Option Beta</p>", correctPercentage = 25, qId = questionId),
    )

    private fun sampleState(
        sessionMode: SessionMode = SessionMode.MANUAL,
        selectedAnswerId: Int? = null,
        answerSubmitted: Boolean = false,
        currentQuestionIndex: Int = 1,
        totalQuestionCount: Int = 3,
    ): QuizUiState {
        val ids = (1..totalQuestionCount).map { 100L + it }
        val activeId = ids[currentQuestionIndex]
        return QuizUiState(
            databaseName = "USMLE Step 1",
            entryName = "Cardiology Block",
            questionIds = ids,
            currentQuestionIndex = currentQuestionIndex,
            currentQuestion = sampleQuestion(activeId),
            currentAnswers = sampleAnswers(activeId),
            correctAnswerId = 1,
            selectedAnswerId = selectedAnswerId,
            answerSubmitted = answerSubmitted,
            sessionMode = sessionMode,
        )
    }

    private fun testMediaHandler() = MediaHandler(
        onOpenMedia = { _, _ -> },
        onOpenHtml = {},
    )

    @Test
    fun clickingAnswerInInstantModeSelectsThenAutoSubmitsInOrder() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(sessionMode = SessionMode.INSTANT),
                    mediaHandler = testMediaHandler(),
                    onAnswerSelected = { events += "select:$it" },
                    onSubmitAnswer = { events += "submit" },
                )
            }
        }

        onNodeWithText("Option Alpha").assertIsDisplayed().performClick()

        assertEquals(listOf("select:1", "submit"), events)
    }

    @Test
    fun manualModeSelectsWithoutSubmittingUntilToolbarSubmitClicked() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(
                        sessionMode = SessionMode.MANUAL,
                        selectedAnswerId = 1,
                    ),
                    mediaHandler = testMediaHandler(),
                    onAnswerSelected = { events += "select:$it" },
                    onSubmitAnswer = { events += "submit" },
                )
            }
        }

        onNodeWithText("Option Beta").performClick()
        assertEquals(listOf("select:2"), events)

        onNodeWithText("Submit").assertIsDisplayed().performClick()
        assertEquals(listOf("select:2", "submit"), events)
    }

    @Test
    fun studyModeRevealsAnswerAndExplanationImmediatelyAndIgnoresClicks() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(sessionMode = SessionMode.STUDY),
                    mediaHandler = testMediaHandler(),
                    onAnswerSelected = { events += "select:$it" },
                    onSubmitAnswer = { events += "submit" },
                )
            }
        }

        onNodeWithText("75%").assertIsDisplayed()
        onNodeWithText("25%").assertIsDisplayed()
        onNodeWithText("Explanation details.").assertIsDisplayed()
        onNodeWithText("Submit").assertDoesNotExist()
        onNodeWithText("Option Alpha").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Correct answer"),
        )
        onNodeWithText("Option Beta").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Not selected"),
        )

        onNodeWithText("Option Beta").performClick()
        assertTrue(events.isEmpty())
    }

    @Test
    fun topBarMarkResetAndNavigationActionsInvokeCallbacks() = runComposeUiTest {
        var markClicks = 0
        var resetClicks = 0
        var backClicks = 0
        var settingsClicks = 0

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(),
                    mediaHandler = testMediaHandler(),
                    onToggleMark = { markClicks++ },
                    onResetLogClick = { resetClicks++ },
                    onNavigateBack = { backClicks++ },
                    onOpenSettingsScreen = { settingsClicks++ },
                )
            }
        }

        onNodeWithTag("quiz_mark_button").performClick()
        assertEquals(1, markClicks)

        onNodeWithContentDescription("Reset current question log").performClick()
        onNodeWithText("Reset").assertIsDisplayed().performClick()
        assertEquals(1, resetClicks)

        onNodeWithContentDescription("Navigate back").performClick()
        assertEquals(1, backClicks)

        onNodeWithContentDescription("Settings").performClick()
        assertEquals(1, settingsClicks)
    }

    @Test
    fun floatingToolbarPrevNextAndJumpDialogInvokeCallbacks() = runComposeUiTest {
        var prevClicks = 0
        var nextClicks = 0
        var jumpedIndex: Int? = null

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(currentQuestionIndex = 1, totalQuestionCount = 3),
                    mediaHandler = testMediaHandler(),
                    onPrevious = { prevClicks++ },
                    onNext = { nextClicks++ },
                    onJumpToQuestion = { jumpedIndex = it },
                )
            }
        }

        onNodeWithText("Prev").performClick()
        onNodeWithText("Next").performClick()
        assertEquals(1, prevClicks)
        assertEquals(1, nextClicks)

        onNodeWithText("2 / 3").performClick()
        onNodeWithText("Jump to question").assertIsDisplayed()
        onNodeWithTag("jump_number_input").performTextReplacement("3")
        onNodeWithText("Jump").performClick()

        assertEquals(2, jumpedIndex)
    }

    @Test
    fun quizRootDispatchesHtmlPreparationOnLocalIoDispatcher() = runComposeUiTest {
        val interceptor = object :
            AbstractCoroutineContextElement(ContinuationInterceptor),
            ContinuationInterceptor {
            var interceptCount = 0
                private set

            override fun <T> interceptContinuation(continuation: Continuation<T>): Continuation<T> {
                interceptCount++
                return continuation
            }
        }

        setContent {
            CompositionLocalProvider(LocalIoDispatcher provides interceptor) {
                ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                    QuizRoot(
                        state = sampleState(),
                        mediaHandler = testMediaHandler(),
                    )
                }
            }
        }

        onNodeWithText("Patient presents with chest pain.").assertIsDisplayed()
        assertTrue(
            interceptor.interceptCount > 0,
            "Expected QuizScreen preparation to dispatch via LocalIoDispatcher",
        )
    }

    @Test
    fun narrowViewportFloatingToolbarDisplaysSubmitJumpAndFlagWithoutClipping() = runComposeUiTest {
        var markClicks = 0

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(360.dp, 800.dp)) {
                QuizRoot(
                    state = sampleState(
                        sessionMode = SessionMode.MANUAL,
                        selectedAnswerId = 1,
                    ),
                    mediaHandler = testMediaHandler(),
                    onToggleMark = { markClicks++ },
                )
            }
        }

        onNodeWithContentDescription("Previous question").assertIsDisplayed()
        onNodeWithText("Submit").assertIsDisplayed()
        onNodeWithText("2 / 3").assertIsDisplayed()
        onNodeWithTag("quiz_mark_button").assertIsDisplayed().performClick()
        assertEquals(1, markClicks)
        onNodeWithContentDescription("Next question").assertIsDisplayed()
    }

    @Test
    fun switchingBetweenQuestionsNeverShowsLoadingIndicatorAndKeepsPreviousQuestionUntilReady() = runComposeUiTest {
        val pending = mutableListOf<() -> Unit>()
        var holdPreparation = false
        val controllableInterceptor = object :
            AbstractCoroutineContextElement(ContinuationInterceptor),
            ContinuationInterceptor {
            override fun <T> interceptContinuation(continuation: Continuation<T>): Continuation<T> =
                object : Continuation<T> {
                    override val context: kotlin.coroutines.CoroutineContext = continuation.context
                    override fun resumeWith(result: Result<T>) {
                        if (holdPreparation) {
                            pending += { continuation.resumeWith(result) }
                        } else {
                            continuation.resumeWith(result)
                        }
                    }
                }
        }

        val q1 = sampleQuestion(id = 201L)
        val q2 = sampleQuestion(id = 202L).copy(question = "<p>Second question stem.</p>")
        var currentState by mutableStateOf(
            QuizUiState(
                databaseName = "USMLE Step 1",
                questionIds = listOf(201L, 202L),
                currentQuestionIndex = 0,
                currentQuestion = q1,
                currentAnswers = sampleAnswers(201L),
                correctAnswerId = 1,
            ),
        )

        setContent {
            CompositionLocalProvider(LocalIoDispatcher provides controllableInterceptor) {
                ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                    QuizRoot(
                        state = currentState,
                        mediaHandler = testMediaHandler(),
                    )
                }
            }
        }

        onNodeWithText("Patient presents with chest pain.").assertIsDisplayed()
        onNodeWithTag("quiz_loading_indicator").assertDoesNotExist()

        // Simulate controller entering loading state while Q1 is still current
        runOnUiThread {
            currentState = currentState.copy(isLoading = true)
        }
        waitForIdle()
        onNodeWithText("Patient presents with chest pain.").assertIsDisplayed()
        onNodeWithTag("quiz_loading_indicator").assertDoesNotExist()

        // Switch to Q2 while holding HTML preparation on LocalIoDispatcher
        runOnUiThread {
            holdPreparation = true
            currentState = currentState.copy(
                currentQuestionIndex = 1,
                currentQuestion = q2,
                currentAnswers = sampleAnswers(202L),
                isLoading = false,
            )
        }
        waitForIdle()

        onNodeWithText("Patient presents with chest pain.").assertIsDisplayed()
        onNodeWithTag("quiz_loading_indicator").assertDoesNotExist()
        onNodeWithText("No question selected").assertDoesNotExist()

        // Release Q2 preparation and verify atomic swap to Q2
        runOnUiThread {
            holdPreparation = false
            val queued = pending.toList()
            pending.clear()
            queued.forEach { it() }
        }
        waitForIdle()

        onNodeWithText("Second question stem.").assertIsDisplayed()
        onNodeWithTag("quiz_loading_indicator").assertDoesNotExist()
    }
}
