package com.medqb.app.shared.data

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class QuestionBankRepositoryImplTest {

    @Test
    fun noActiveDatabaseReturnsSafeDefaultsAndRejectsWrites() = runTest {
        val holder = ActiveDatabaseHolder()
        val repo = QuestionBankRepositoryImpl(holder)

        assertFalse(repo.isDatabaseActive("bank"))
        assertFalse(repo.isDatabaseActive(""))
        assertNull(repo.isDifficultyAvailable())
        assertTrue(repo.getSubjects().isEmpty())
        assertTrue(repo.getSystems(null).isEmpty())
        assertEquals(0, repo.countQuestionIds(QuestionFilter.EMPTY))
        assertTrue(repo.getDifficultyCounts(QuestionFilter.EMPTY).isEmpty())
        assertTrue(repo.getQuestionIds("bank", QuestionFilter.EMPTY).isEmpty())
        assertNull(repo.getQuestionWithDetails("bank", 1L, loadPerformance = true))
        assertFalse(repo.logAnswer("bank", 1L, 101, 101, 5L, "s1"))
        assertFalse(repo.clearLogForQuestion("bank", 1L))
    }

    @Test
    fun activeDatabaseMismatchBlocksCrossBankReadsAndWritesWithoutMutatingActiveBank() = runTest {
        val holder = ActiveDatabaseHolder()
        val providerB = FakeDatabaseProvider("bankB")
        providerB.installInto(holder)
        val repo = QuestionBankRepositoryImpl(holder)

        assertFalse(repo.isDatabaseActive("bankA"))
        assertTrue(repo.isDatabaseActive("bankB"))
        assertNull(repo.getQuestionWithDetails("bankA", 1L, loadPerformance = true))
        assertTrue(repo.getQuestionIds("bankA", QuestionFilter.EMPTY).isEmpty())
        assertFalse(repo.logAnswer("bankA", 1L, 101, 101, 5L, "s1"))
        assertFalse(repo.clearLogForQuestion("bankA", 1L))
        assertTrue(providerB.loggedAnswers.isEmpty())
        assertTrue(providerB.clearedLogQids.isEmpty())
    }

    @Test
    fun canonicalizedDbNameMatchDelegatesReadsCountsAndWrites() = runTest {
        val holder = ActiveDatabaseHolder()
        var capturedCountSubjects: List<Long>? = listOf(-1L)
        var capturedQuerySubjects: List<Long>? = null
        val providerA = FakeDatabaseProvider("bankA").apply {
            difficultyAvailable = true
            seededSubjects = listOf(Subject(1L, "Pathology", 10))
            seededSystems = listOf(System(2L, "Cardio", 4))
            countQuestionIdsProvider = { subjects, _, _, _, _, _ ->
                capturedCountSubjects = subjects
                12
            }
            difficultyCountsProvider = { _, _, _, _, _ ->
                mapOf(DifficultyTier.EASY to 7)
            }
            questionIdsProvider = { subjects, _, _, _, _, _ ->
                capturedQuerySubjects = subjects
                listOf(1L, 2L)
            }
        }
        providerA.installInto(holder)
        val repo = QuestionBankRepositoryImpl(holder)

        assertTrue(repo.isDatabaseActive("bankA.db"))
        assertEquals(true, repo.isDifficultyAvailable())
        assertEquals(listOf(Subject(1L, "Pathology", 10)), repo.getSubjects())
        assertEquals(listOf(System(2L, "Cardio", 4)), repo.getSystems(listOf(1L)))

        // Empty subject set maps to null in countQuestionIds, emptyList in getQuestionIds
        assertEquals(12, repo.countQuestionIds(QuestionFilter.EMPTY))
        assertNull(capturedCountSubjects)
        assertEquals(mapOf(DifficultyTier.EASY to 7), repo.getDifficultyCounts(QuestionFilter.EMPTY))

        val filter = QuestionFilter.create(
            selectedSubjectIds = setOf(1L),
            statusFilter = StatusFilter(setOf(QuestionStatus.NOT_YET_ANSWERED), StatusScope.ALL_ATTEMPTS),
        )
        assertEquals(listOf(1L, 2L), repo.getQuestionIds("bankA.db", filter))
        assertEquals(listOf(1L), capturedQuerySubjects)

        val details = repo.getQuestionWithDetails("bankA.db", 1L, loadPerformance = false)
        assertNotNull(details)
        assertNotNull(details.question)

        assertTrue(repo.logAnswer("bankA.db", 1L, 101, 101, 9L, "sess-1"))
        assertEquals(1, providerA.loggedAnswers.size)

        assertTrue(repo.clearLogForQuestion("bankA.db", 1L))
        assertEquals(listOf(1L), providerA.clearedLogQids)
    }

    @Test
    fun exceptionsFromDatabaseProviderPropagateWithoutSwallowing() = runTest {
        val holder = ActiveDatabaseHolder()
        val failingProvider = FakeDatabaseProvider("bank").apply {
            failLogAnswer = true
            questionIdsProvider = { _, _, _, _, _, _ -> throw IllegalStateException("query error") }
            countQuestionIdsProvider = { _, _, _, _, _, _ -> throw IllegalStateException("count error") }
            difficultyCountsProvider = { _, _, _, _, _ -> throw IllegalStateException("diff error") }
        }
        failingProvider.installInto(holder)
        val repo = QuestionBankRepositoryImpl(holder)

        assertFailsWith<IllegalStateException> {
            repo.getQuestionIds("bank", QuestionFilter.EMPTY)
        }
        assertFailsWith<IllegalStateException> {
            repo.countQuestionIds(QuestionFilter.EMPTY)
        }
        assertFailsWith<IllegalStateException> {
            repo.getDifficultyCounts(QuestionFilter.EMPTY)
        }
        assertFailsWith<RuntimeException> {
            repo.logAnswer("bank", 1L, 101, 101, 5L, "s1")
        }
    }
}
