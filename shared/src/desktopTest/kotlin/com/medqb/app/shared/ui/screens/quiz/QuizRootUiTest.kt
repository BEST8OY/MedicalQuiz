package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
import com.medqb.app.shared.ui.theme.AppTheme
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.Continuation
import kotlin.coroutines.ContinuationInterceptor
import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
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

        onNodeWithTag("quiz_submit_fab").assertIsDisplayed()
        val nextBounds = onNodeWithText("Next").fetchSemanticsNode().boundsInRoot
        val submitBounds = onNodeWithTag("quiz_submit_fab").fetchSemanticsNode().boundsInRoot
        assertTrue(submitBounds.left >= nextBounds.right, "Expected detached Submit FAB to trail Next button")

        onNodeWithContentDescription("Submit").assertIsDisplayed().performClick()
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
        onNodeWithText("#102").performScrollTo().assertIsDisplayed()
        onNodeWithTag("quiz_submit_fab").assertDoesNotExist()
        onNodeWithContentDescription("Submit").assertDoesNotExist()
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
        onNodeWithText("2 / 3").assertIsDisplayed()
        onNodeWithTag("quiz_mark_button").assertIsDisplayed().performClick()
        assertEquals(1, markClicks)
        onNodeWithContentDescription("Next question").assertIsDisplayed()
        onNodeWithTag("quiz_submit_fab").assertIsDisplayed()
        onNodeWithContentDescription("Submit").assertIsDisplayed()

        val rootBounds = onRoot().fetchSemanticsNode().boundsInRoot
        val nextBounds = onNodeWithContentDescription("Next question").fetchSemanticsNode().boundsInRoot
        val submitBounds = onNodeWithTag("quiz_submit_fab").fetchSemanticsNode().boundsInRoot
        assertTrue(submitBounds.left >= nextBounds.right, "Expected Submit FAB to follow Next button")
        assertTrue(submitBounds.right <= rootBounds.right, "Expected Submit FAB to fit within 360dp viewport")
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

    @Test
    fun switchingQuestionsDoesNotAnimatePreviousAnswerColorsIntoNewQuestion() = runComposeUiTest {
        val q1 = sampleQuestion(id = 301L)
        val q2 = sampleQuestion(id = 302L).copy(question = "<p>Second question stem.</p>", corrAns = 2)
        val q1Answers = listOf(
            Answer(answerId = 1L, answerText = "<p>Q1 Option A</p>", correctPercentage = 75, qId = 301L),
            Answer(answerId = 2L, answerText = "<p>Q1 Option B</p>", correctPercentage = 25, qId = 301L),
        )
        val q2Answers = listOf(
            Answer(answerId = 1L, answerText = "<p>Q2 Option A</p>", correctPercentage = 30, qId = 302L),
            Answer(answerId = 2L, answerText = "<p>Q2 Option B</p>", correctPercentage = 70, qId = 302L),
        )
        PreparedQuestionContentCache.put(q2, q2Answers, prepareQuestionContent(q2, q2Answers))

        var correctColor = Color.Unspecified
        var neutralColor = Color.Unspecified
        var currentState by mutableStateOf(
            QuizUiState(
                databaseName = "USMLE Step 1",
                questionIds = listOf(301L, 302L),
                currentQuestionIndex = 0,
                currentQuestion = q1,
                currentAnswers = q1Answers,
                correctAnswerId = 1,
                selectedAnswerId = 1,
                answerSubmitted = true,
                sessionMode = SessionMode.INSTANT,
            ),
        )

        setContent {
            AppTheme(useDarkTheme = false) {
                correctColor = MaterialTheme.colorScheme.secondaryContainer
                neutralColor = MaterialTheme.colorScheme.surfaceContainerLow
                ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                    QuizRoot(
                        state = currentState,
                        mediaHandler = testMediaHandler(),
                    )
                }
            }
        }

        waitForIdle()
        assertNotEquals(correctColor, neutralColor)

        val q1OptionABounds = onNodeWithText("Q1 Option A").fetchSemanticsNode().boundsInRoot
        val sampleX = ((q1OptionABounds.left + q1OptionABounds.right) / 2f).toInt()
        val sampleY = (q1OptionABounds.top + 8f).toInt()
        assertColorClose(correctColor, onRoot().captureToImage().toPixelMap()[sampleX, sampleY])

        // Freeze the animation clock and switch to Q2: Q2 Option A must start neutral immediately
        // without animating out of Q1's green answered state.
        mainClock.autoAdvance = false
        runOnUiThread {
            currentState = currentState.copy(
                currentQuestionIndex = 1,
                currentQuestion = q2,
                currentAnswers = q2Answers,
                correctAnswerId = 2,
                selectedAnswerId = null,
                answerSubmitted = false,
            )
        }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        onNodeWithText("Q2 Option A").assertIsDisplayed()
        assertColorClose(neutralColor, onRoot().captureToImage().toPixelMap()[sampleX, sampleY])
    }

    @Test
    fun switchingQuestionsDoesNotAnimateClosingPreviousAttendingTip() = runComposeUiTest {
        val q1 = sampleQuestion(id = 401L)
        val q2 = sampleQuestion(id = 402L).copy(question = "<p>Second question stem.</p>")
        val q1Answers = sampleAnswers(401L)
        val q2Answers = sampleAnswers(402L)
        PreparedQuestionContentCache.put(
            q1,
            q1Answers,
            prepareQuestionContent(q1, q1Answers).copy(hintHtml = "<p>Q1 attending tip.</p>"),
        )
        PreparedQuestionContentCache.put(q2, q2Answers, prepareQuestionContent(q2, q2Answers))

        var currentState by mutableStateOf(
            QuizUiState(
                databaseName = "USMLE Step 1",
                questionIds = listOf(401L, 402L),
                currentQuestionIndex = 0,
                currentQuestion = q1,
                currentAnswers = q1Answers,
                correctAnswerId = 1,
            ),
        )

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = currentState,
                    mediaHandler = testMediaHandler(),
                )
            }
        }

        onNodeWithText("Attending tip").assertIsDisplayed().performClick()
        onNodeWithTag("attending_tip_card").assertIsDisplayed()

        // Freeze animation clock and switch to Q2: Q1's attending tip card must unmount immediately
        // instead of playing a shrink exit animation under Q2.
        mainClock.autoAdvance = false
        runOnUiThread {
            currentState = currentState.copy(
                currentQuestionIndex = 1,
                currentQuestion = q2,
                currentAnswers = q2Answers,
            )
        }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()

        onNodeWithText("Second question stem.").assertIsDisplayed()
        onNodeWithTag("attending_tip_card").assertDoesNotExist()
    }

    @Test
    fun keyInfoAutoTriggersOnRevealEvenAfterManualToggleOff() = runComposeUiTest {
        val q1 = sampleQuestion(101L).copy(
            question = "<p>Patient presents with <span class=\"selected\">chest pain</span>.</p>",
        )
        var currentState by mutableStateOf(
            QuizUiState(
                databaseName = "USMLE Step 1",
                entryName = "Cardiology Block",
                questionIds = listOf(101L),
                currentQuestionIndex = 0,
                currentQuestion = q1,
                currentAnswers = sampleAnswers(101L),
                correctAnswerId = 1,
                selectedAnswerId = null,
                answerSubmitted = false,
                sessionMode = SessionMode.MANUAL,
            ),
        )

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                QuizRoot(
                    state = currentState,
                    mediaHandler = testMediaHandler(),
                )
            }
        }

        val keyInfoButton = onNodeWithText("Key info").assertIsDisplayed()
        keyInfoButton.assertIsOff()

        // Toggle ON then OFF before answering
        keyInfoButton.performClick()
        waitForIdle()
        keyInfoButton.assertIsOn()

        keyInfoButton.performClick()
        waitForIdle()
        keyInfoButton.assertIsOff()

        // Reveal answer: Key info should auto-trigger back ON
        runOnUiThread {
            currentState = currentState.copy(selectedAnswerId = 1, answerSubmitted = true)
        }
        waitForIdle()
        keyInfoButton.assertIsOn()

        // Manual toggle OFF still works after reveal
        keyInfoButton.performClick()
        waitForIdle()
        keyInfoButton.assertIsOff()
    }

    private fun assertColorClose(expected: Color, actual: Color, tolerance: Float = 0.02f) {
        assertTrue(
            abs(expected.red - actual.red) <= tolerance &&
                abs(expected.green - actual.green) <= tolerance &&
                abs(expected.blue - actual.blue) <= tolerance &&
                abs(expected.alpha - actual.alpha) <= tolerance,
            "Expected color $expected within tolerance $tolerance, but was $actual",
        )
    }
}
