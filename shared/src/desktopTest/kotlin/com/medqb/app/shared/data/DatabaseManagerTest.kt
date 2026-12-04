package com.medqb.app.shared.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.medqb.app.shared.data.local.UserDatabase
import com.medqb.app.shared.data.local.UserDatabaseConstructor
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.viewmodel.FakeUserDataManager
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DatabaseManagerTest {

    private lateinit var tempRoot: File

    @BeforeTest
    fun setup() {
        tempRoot = Files.createTempDirectory("medqb-dbmgr-test").toFile()
    }

    @AfterTest
    fun teardown() {
        tempRoot.deleteRecursively()
    }

    private fun buildUserDb(): UserDatabase =
        Room.inMemoryDatabaseBuilder<UserDatabase> { UserDatabaseConstructor.initialize() }
            .setDriver(BundledSQLiteDriver())
            .build()

    private fun createTextIdQBankFile(file: File) {
        val conn = BundledSQLiteDriver().open(file.absolutePath)
        try {
            conn.execSQL("CREATE TABLE Subjects (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
            conn.execSQL("CREATE TABLE Systems (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
            conn.execSQL("CREATE TABLE SubjectsSystems (subId INTEGER, sysId INTEGER)")
            conn.execSQL(
                """
                CREATE TABLE Questions (
                    id INTEGER PRIMARY KEY,
                    question TEXT,
                    explanation TEXT,
                    corrAns INTEGER,
                    title TEXT,
                    mediaName TEXT,
                    otherMedias TEXT,
                    pplTaken REAL,
                    corrTaken REAL,
                    subId TEXT,
                    sysId TEXT
                )
                """.trimIndent(),
            )
            conn.execSQL(
                """
                CREATE TABLE Answers (
                    id INTEGER PRIMARY KEY,
                    answerId INTEGER,
                    answerText TEXT,
                    correctPercentage INTEGER,
                    qId INTEGER
                )
                """.trimIndent(),
            )

            conn.execSQL("INSERT INTO Subjects (id, name, count) VALUES (1, 'Medicine', 2), (2, 'Pediatrics', 1)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (10, 'Cardio', 2), (20, 'Renal', 1)")
            conn.execSQL("INSERT INTO SubjectsSystems (subId, sysId) VALUES (1, 10), (2, 10), (2, 20)")

            // 5+ varied stats required by DifficultyIndex.build(stats.size >= 5)
            conn.execSQL(
                """
                INSERT INTO Questions (id, question, explanation, corrAns, title, mediaName, otherMedias, pplTaken, corrTaken, subId, sysId)
                VALUES
                    (1, 'Q1 stem', 'Q1 exp', 1, 'Cardio 1', 'ecg.png', NULL, 100.0, 90.0, '1, 2', '10'),
                    (2, 'Q2 stem', 'Q2 exp', 2, 'Renal 2', NULL, 'chart.png', 100.0, 30.0, '2', '20'),
                    (3, 'Q3 stem', 'Q3 exp', 1, 'Mid 3', NULL, NULL, 100.0, 60.0, '1', '10'),
                    (4, 'Q4 stem', 'Q4 exp', 1, 'Cardio 4', NULL, NULL, 100.0, 10.0, '1', '10'),
                    (5, 'Q5 stem', 'Q5 exp', 1, 'Renal 5', NULL, NULL, 100.0, 95.0, '2', '20')
                """.trimIndent(),
            )

            conn.execSQL(
                """
                INSERT INTO Answers (id, answerId, answerText, correctPercentage, qId)
                VALUES
                    (1, 101, 'Option A', 90, 1),
                    (2, 102, 'Option B', 10, 1),
                    (3, 201, 'Option C', 70, 2),
                    (4, 202, 'Option D', 30, 2)
                """.trimIndent(),
            )
        } finally {
            conn.close()
        }
    }

    private fun createIntegerIdQBankFile(file: File) {
        val conn = BundledSQLiteDriver().open(file.absolutePath)
        try {
            conn.execSQL("CREATE TABLE Subjects (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
            conn.execSQL("CREATE TABLE Systems (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
            conn.execSQL("CREATE TABLE SubjectsSystems (subId INTEGER, sysId INTEGER)")
            conn.execSQL(
                """
                CREATE TABLE Questions (
                    id INTEGER PRIMARY KEY,
                    question TEXT,
                    explanation TEXT,
                    corrAns INTEGER,
                    title TEXT,
                    mediaName TEXT,
                    otherMedias TEXT,
                    pplTaken REAL,
                    corrTaken REAL,
                    subId INTEGER,
                    sysId INTEGER
                )
                """.trimIndent(),
            )
            conn.execSQL(
                """
                CREATE TABLE Answers (
                    id INTEGER PRIMARY KEY,
                    answerId INTEGER,
                    answerText TEXT,
                    correctPercentage INTEGER,
                    qId INTEGER
                )
                """.trimIndent(),
            )

            conn.execSQL("INSERT INTO Subjects (id, name, count) VALUES (1, 'Surgery', 2), (2, 'OBGYN', 1)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (10, 'GI', 2), (20, 'Heme', 1)")
            conn.execSQL("INSERT INTO SubjectsSystems (subId, sysId) VALUES (1, 10), (2, 20)")
            conn.execSQL(
                """
                INSERT INTO Questions (id, question, explanation, corrAns, title, mediaName, otherMedias, pplTaken, corrTaken, subId, sysId)
                VALUES
                    (10, 'Int Q1', 'Exp 1', 1, 'T1', NULL, NULL, 100.0, 80.0, 1, 10),
                    (11, 'Int Q2', 'Exp 2', 1, 'T2', NULL, NULL, 100.0, 50.0, 2, 20),
                    (12, 'Int Q3', 'Exp 3', 1, 'T3', NULL, NULL, 100.0, 20.0, NULL, NULL)
                """.trimIndent(),
            )
        } finally {
            conn.close()
        }
    }

    @Test
    fun textSchemaQBankExercisesFullLifecycleQueriesLoggingAndClose() = runTest {
        val dbFile = File(tempRoot, "text_bank.db")
        createTextIdQBankFile(dbFile)
        val userDb = buildUserDb()
        val fakeUserDataManager = FakeUserDataManager(userDb)
        val manager = DatabaseManager(
            dbPath = dbFile.absolutePath,
            dbName = "text_bank.db",
            userDataStore = fakeUserDataManager,
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        try {
            manager.init()

            assertEquals("text_bank", manager.dbName)
            assertTrue(manager.isDifficultyAvailable())
            val allDifficultyCounts = manager.getDifficultyCounts()
            assertEquals(5, allDifficultyCounts.values.sum())

            assertEquals(listOf("Medicine", "Pediatrics"), manager.getSubjects().map { it.name })
            assertEquals(listOf("Cardio", "Renal"), manager.getSystems(null).map { it.name })
            assertEquals(listOf("Cardio"), manager.getSystems(listOf(1L)).map { it.name })

            assertEquals(listOf(1L, 2L, 3L, 4L, 5L), manager.getQuestionIds())
            assertEquals(listOf(1L, 3L, 4L), manager.getQuestionIds(subjectIds = listOf(1L)))
            assertEquals(listOf(3L, 4L), manager.getQuestionIds(excludedSubjectIds = listOf(2L)))
            assertEquals(
                2,
                manager.countQuestionIds(
                    subjectIds = null,
                    excludedSubjectIds = listOf(2L),
                    systemIds = null,
                    statusFilter = StatusFilter.ALL,
                ),
            )

            val filteredDiffCounts = manager.getDifficultyCounts(subjectIds = listOf(2L))
            assertEquals(3, filteredDiffCounts.values.sum())

            val q1 = manager.getQuestionById(1L)
            assertNotNull(q1)
            assertEquals(listOf("Medicine", "Pediatrics"), q1.subNames)
            assertEquals(listOf("Cardio"), q1.sysNames)

            val answers = manager.getAnswersForQuestion(1L)
            assertEquals(listOf(101L, 102L), answers.map { it.answerId })

            val detailsNoPerf = manager.getQuestionWithDetails(1L, loadPerformance = false)
            assertNotNull(detailsNoPerf.question)
            assertEquals(2, detailsNoPerf.answers.size)
            assertNull(detailsNoPerf.performance)

            assertNull(manager.getQuestionPerformance(1L))
            manager.logAnswer(qid = 1L, selectedAnswer = 1, corrAnswer = 1, time = 250L, sessionId = "sess-1")
            val perf = manager.getQuestionPerformance(1L)
            assertNotNull(perf)
            assertEquals(1, perf.attempts)
            assertEquals(1, perf.correctCount)
            assertTrue(perf.lastCorrect)

            val detailsWithPerf = manager.getQuestionWithDetails(1L, loadPerformance = true)
            val perfFromDetails = assertNotNull(detailsWithPerf.performance)
            assertEquals(1, perfFromDetails.attempts)

            val easyIds = manager.getQuestionIds(
                difficultyFilters = setOf(q1.difficultyTier ?: DifficultyTier.EASY),
            )
            assertTrue(1L in easyIds)

            manager.clearLogForQuestion(1L)
            assertNull(manager.getQuestionPerformance(1L))

            manager.closeDatabase()
            assertFailsWith<IllegalStateException> {
                manager.getSubjects()
            }
        } finally {
            try {
                manager.closeDatabase()
            } catch (_: Exception) {
            }
            userDb.close()
        }
    }

    @Test
    fun integerSchemaQBankDetectsIntegerColumnsAndFiltersAccurately() = runTest {
        val dbFile = File(tempRoot, "int_bank.db")
        createIntegerIdQBankFile(dbFile)
        val userDb = buildUserDb()
        val manager = DatabaseManager(
            dbPath = dbFile.absolutePath,
            dbName = "int_bank.db",
            userDataStore = FakeUserDataManager(userDb),
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        try {
            manager.init()

            assertEquals(listOf(10L), manager.getQuestionIds(subjectIds = listOf(1L)))
            assertEquals(listOf(10L, 12L), manager.getQuestionIds(excludedSubjectIds = listOf(2L)))
            assertEquals(listOf(11L), manager.getQuestionIds(systemIds = listOf(20L)))

            val q10 = manager.getQuestionById(10L)
            assertNotNull(q10)
            assertEquals(listOf("Surgery"), q10.subNames)
            assertEquals(listOf("GI"), q10.sysNames)
        } finally {
            try {
                manager.closeDatabase()
            } catch (_: Exception) {
            }
            userDb.close()
        }
    }

    @Test
    fun failedInitCleansUpConnectionAndRethrows() = runTest {
        val directoryInsteadOfFile = File(tempRoot, "dir_as_db").apply { mkdirs() }
        val userDb = buildUserDb()
        val manager = DatabaseManager(
            dbPath = directoryInsteadOfFile.absolutePath,
            dbName = "broken.db",
            userDataStore = FakeUserDataManager(userDb),
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        try {
            assertFailsWith<Throwable> {
                manager.init()
            }
            assertFalse(manager.isDifficultyAvailable())
            assertFailsWith<IllegalStateException> {
                manager.getSubjects()
            }
        } finally {
            try {
                manager.closeDatabase()
            } catch (_: Exception) {
            }
            userDb.close()
        }
    }
}
