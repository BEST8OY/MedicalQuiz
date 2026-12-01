package com.medqb.app.shared.ui.screens.quiz

import com.medqb.app.shared.model.Answer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnswerPercentagesTest {

    private fun answer(id: Long, count: Int?) = Answer(
        answerId = id,
        answerText = "Option $id",
        correctPercentage = count,
        qId = 1L,
    )

    @Test
    fun emptyListReturnsEmptyMap() {
        assertTrue(computeAnswerPercentages(emptyList()).isEmpty())
    }

    @Test
    fun allNullOrZeroCountsReturnNullPercentages() {
        val result = computeAnswerPercentages(
            listOf(answer(1L, null), answer(2L, 0), answer(3L, null)),
        )
        assertEquals(3, result.size)
        assertNull(result[1L])
        assertNull(result[2L])
        assertNull(result[3L])
    }

    @Test
    fun exactPercentagesSumToOneHundred() {
        val result = computeAnswerPercentages(
            listOf(answer(1L, 50), answer(2L, 30), answer(3L, 20)),
        )
        assertEquals(mapOf(1L to 50, 2L to 30, 3L to 20), result)
        assertEquals(100, result.values.filterNotNull().sum())
    }

    @Test
    fun largestRemainderDistributesDeficitToSumToOneHundred() {
        // Equal thirds: 33.33...% each -> floored 33, deficit 1 -> first option gets 34
        val thirds = computeAnswerPercentages(
            listOf(answer(1L, 1), answer(2L, 1), answer(3L, 1)),
        )
        assertEquals(mapOf(1L to 34, 2L to 33, 3L to 33), thirds)
        assertEquals(100, thirds.values.filterNotNull().sum())

        // Asymmetric remainders: 1/7 (~14.28%), 2/7 (~28.57%), 4/7 (~57.14%) -> sum floors = 99, deficit 1 goes to 2/7 (.57 remainder)
        val sevenths = computeAnswerPercentages(
            listOf(answer(10L, 1), answer(20L, 2), answer(30L, 4)),
        )
        assertEquals(mapOf(10L to 14, 20L to 29, 30L to 57), sevenths)
        assertEquals(100, sevenths.values.filterNotNull().sum())
    }
}
