package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class QuizStudySectionUiTest {

    @Test
    fun displaysAllStudyButtonsAndHandlesClicks() = runComposeUiTest {
        var keyInfoToggled = false
        var attendingTipToggled = false
        var labsOpened = false

        setContent {
            QuizStudySection(
                isKeyInfoActive = false,
                onToggleKeyInfo = { keyInfoToggled = true },
                hasAttendingTip = true,
                isAttendingTipActive = false,
                onToggleAttendingTip = { attendingTipToggled = true },
                onOpenLabs = { labsOpened = true }
            )
        }

        onNodeWithText("Key info").assertIsDisplayed().performClick()
        assertTrue(keyInfoToggled, "Clicking Key info should invoke toggle")

        onNodeWithText("Attending tip").assertIsDisplayed().performClick()
        assertTrue(attendingTipToggled, "Clicking Attending tip should invoke toggle")

        onNodeWithText("Labs").assertIsDisplayed().performClick()
        assertTrue(labsOpened, "Clicking Labs should invoke open labs")
    }

    @Test
    fun attendingTipNotDisplayedWhenQuestionHasNoHint() = runComposeUiTest {
        setContent {
            QuizStudySection(
                hasKeyInfo = true,
                isKeyInfoActive = false,
                onToggleKeyInfo = {},
                hasAttendingTip = false,
                isAttendingTipActive = false,
                onToggleAttendingTip = {},
                onOpenLabs = {}
            )
        }

        onNodeWithText("Attending tip").assertDoesNotExist()
        onNodeWithText("Key info").assertIsDisplayed()
        onNodeWithText("Labs").assertIsDisplayed()
    }

    @Test
    fun keyInfoNotDisplayedWhenQuestionHasNoKeyInfo() = runComposeUiTest {
        setContent {
            QuizStudySection(
                hasKeyInfo = false,
                isKeyInfoActive = false,
                onToggleKeyInfo = {},
                hasAttendingTip = true,
                isAttendingTipActive = false,
                onToggleAttendingTip = {},
                onOpenLabs = {}
            )
        }

        onNodeWithText("Key info").assertDoesNotExist()
        onNodeWithText("Attending tip").assertIsDisplayed()
        onNodeWithText("Labs").assertIsDisplayed()
    }

    @Test
    fun labsButtonFillsRowWhenItIsTheOnlyAction() = runComposeUiTest {
        setContent {
            Box(modifier = Modifier.width(360.dp)) {
                QuizStudySection(
                    hasKeyInfo = false,
                    isKeyInfoActive = false,
                    onToggleKeyInfo = {},
                    hasAttendingTip = false,
                    isAttendingTipActive = false,
                    onToggleAttendingTip = {},
                    hasLabs = true,
                    onOpenLabs = {},
                )
            }
        }

        val bounds = onNodeWithTag("quiz_action_labs").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(360.dp, bounds.right - bounds.left)
    }

    @Test
    fun attendingTipCardRendersAvatarAndContent() = runComposeUiTest {
        setContent {
            QuizStudySection(
                questionId = 123L,
                hasKeyInfo = true,
                isKeyInfoActive = false,
                onToggleKeyInfo = {},
                hasAttendingTip = true,
                isAttendingTipActive = true,
                onToggleAttendingTip = {},
                onOpenLabs = {},
                hintHtml = "<p>Look closely at serum sodium and glucose.</p>",
                linkHandler = {},
                mediaClick = { _, _ -> },
            )
        }

        onNodeWithTag("attending_tip_card").assertIsDisplayed()
        onNodeWithTag("attending_doctor_avatar").assertIsDisplayed()
        onNodeWithText("Look closely at serum sodium and glucose.").assertIsDisplayed()
        onNodeWithText("Attending's Tip").assertDoesNotExist()
        onNodeWithTag("attending_tip_close").assertDoesNotExist()
    }

    @Test
    fun allDoctorAvatarsRenderWithoutError() = runComposeUiTest {
        val representativeIds = (0 until DoctorAvatars.size).map { targetBucket ->
            generateSequence(1L) { it + 1L }
                .first { doctorAvatarIndex(it) == targetBucket }
        }
        var currentQuestionId by mutableStateOf(representativeIds.first())

        setContent {
            QuizStudySection(
                questionId = currentQuestionId,
                hasKeyInfo = true,
                isKeyInfoActive = false,
                onToggleKeyInfo = {},
                hasAttendingTip = true,
                isAttendingTipActive = true,
                onToggleAttendingTip = {},
                onOpenLabs = {},
                hintHtml = "<p>Check vitals.</p>",
                linkHandler = {},
                mediaClick = { _, _ -> },
            )
        }

        for (id in representativeIds) {
            currentQuestionId = id
            waitForIdle()
            onNodeWithTag("attending_doctor_avatar").assertIsDisplayed()
        }
    }

    @Test
    fun doctorAvatarIndexIsDeterministicAndWellDistributed() {
        assertEquals(0, doctorAvatarIndex(0L))

        // Deterministic across repeated calls, negative IDs, and high-bit differences
        val sampleIds = listOf(-42L, 1L, 15L, 1L shl 40, (1L shl 40) + (1L shl 32))
        for (id in sampleIds) {
            val idx = doctorAvatarIndex(id)
            assertTrue(idx in DoctorAvatars.indices, "Index $idx out of bounds for $id")
            assertEquals(idx, doctorAvatarIndex(id))
        }

        // Upper-bit differences should not collapse to the same bucket
        val highBitIndices = (0L until 45L).map { doctorAvatarIndex(it shl 32) }.toSet()
        assertTrue(highBitIndices.size > 15, "Expected upper-bit mixing, got ${highBitIndices.size} unique buckets")

        // Strided IDs (multiples of 15) should still spread across many avatars
        val stridedIndices = (1L..90L).map { doctorAvatarIndex(it * 15L) }.toSet()
        assertTrue(stridedIndices.size > 20, "Expected strided IDs to spread, got ${stridedIndices.size} unique buckets")

        // Different session seeds shuffle avatar assignments across sessions while staying stable within a session
        val sessionA = (1L..30L).map { doctorAvatarIndex(it, doctorAvatarSeed = 0x1111_2222_3333_4444L) }
        val sessionB = (1L..30L).map { doctorAvatarIndex(it, doctorAvatarSeed = 0x5555_6666_7777_8888L) }
        assertEquals(sessionA, (1L..30L).map { doctorAvatarIndex(it, doctorAvatarSeed = 0x1111_2222_3333_4444L) })
        assertNotEquals(sessionA, sessionB)
    }
}
