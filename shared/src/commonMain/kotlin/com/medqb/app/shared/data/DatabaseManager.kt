package com.medqb.app.shared.data

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.medqb.app.shared.data.dao.LogDao
import com.medqb.app.shared.data.dao.QuestionDao
import com.medqb.app.shared.data.dao.SubjectDao
import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal interface ManagedDatabaseProvider : DatabaseProvider {
    suspend fun init()
}

internal class DatabaseManager(
    private val dbPath: String,
    dbName: String,
    private val userDataStore: UserDataStore,
    private val ioDispatcher: CoroutineDispatcher,
) : ManagedDatabaseProvider {
    val dbName: String = canonicalizeDbName(dbName)
    private val driver = BundledSQLiteDriver()
    private var connection: SQLiteConnection? = null
    private val mutex = Mutex()
    private var isStringSubId: Boolean = true
    private var isStringSysId: Boolean = true

    val questionDao: QuestionDao
    val subjectDao: SubjectDao
    val logDao: LogDao

    init {
        val connProvider = { getConnection() }
        subjectDao = SubjectDao(connProvider, mutex, ioDispatcher)
        questionDao = QuestionDao(
            getConnection = connProvider,
            mutex = mutex,
            isStringColumn = { col ->
                if (col.contains("subId", ignoreCase = true)) isStringSubId else isStringSysId
            },
            getLogDao = { userDataStore.logDao() },
            getMarkedQuestionDao = { userDataStore.markedQuestionDao() },
            ioDispatcher = ioDispatcher,
        )
        logDao = LogDao(userDataStore)
    }

    override suspend fun init() = withContext(ioDispatcher) {
        mutex.withLock {
            try {
                connection?.close()
                connection = null
                connection = driver.open(dbPath)
                getConnection().prepare("PRAGMA foreign_keys = ON").use { stmt ->
                    stmt.step()
                }
                checkSchema()
                questionDao.initDifficultyIndexUnderLock()
            } catch (e: Throwable) {
                try {
                    connection?.close()
                } catch (closeEx: Exception) {
                    Logger.e("DatabaseManager", "Error closing connection after failed init", closeEx)
                }
                connection = null
                if (e !is CancellationException) {
                    Logger.e("DatabaseManager", "Error initializing database", e)
                }
                throw e
            }
        }
    }

    private fun checkSchema() {
        val conn = connection ?: throw IllegalStateException("Database not initialized")
        try {
            var foundSub = false
            var subString = false
            var foundSys = false
            var sysString = false
            conn.prepare("SELECT name, type FROM pragma_table_info('Questions') WHERE name IN ('subId', 'sysId')").use { stmt ->
                while (stmt.step()) {
                    val colName = stmt.getText(0)
                    val colType = stmt.getText(1)
                    val isString = colType.contains("char", ignoreCase = true) ||
                                  colType.contains("text", ignoreCase = true)
                    if (colName.equals("subId", ignoreCase = true)) {
                        foundSub = true
                        subString = isString
                    }
                    if (colName.equals("sysId", ignoreCase = true)) {
                        foundSys = true
                        sysString = isString
                    }
                }
            }
            isStringSubId = if (foundSub) subString else true
            isStringSysId = if (foundSys) sysString else true
        } catch (e: Exception) {
            Logger.e("DatabaseManager", "Schema check failed, defaulting to string IDs", e)
            isStringSubId = true
            isStringSysId = true
        }
    }

    private fun getConnection(): SQLiteConnection {
        return connection ?: throw IllegalStateException("Database not initialized")
    }

    override suspend fun closeDatabase() = withContext(ioDispatcher) {
        mutex.withLock {
            connection?.close()
            connection = null
        }
    }

    override suspend fun getQuestionIds(
        subjectIds: List<Long>?,
        excludedSubjectIds: List<Long>?,
        systemIds: List<Long>?,
        excludedSystemIds: List<Long>?,
        statusFilter: StatusFilter,
        difficultyFilters: Set<DifficultyTier>,
    ): List<Long> = questionDao.getQuestionIds(
        dbName = dbName,
        subjectIds = subjectIds,
        excludedSubjectIds = excludedSubjectIds,
        systemIds = systemIds,
        excludedSystemIds = excludedSystemIds,
        statusFilter = statusFilter,
        difficultyFilters = difficultyFilters,
    )

    override suspend fun getQuestionById(id: Long): Question? = questionDao.getQuestionById(id)

    override suspend fun getAnswersForQuestion(questionId: Long): List<Answer> = questionDao.getAnswersForQuestion(questionId)

    override suspend fun getQuestionWithDetails(
        questionId: Long,
        loadPerformance: Boolean,
    ): QuestionDetails {
        val (question, answers) = questionDao.getQuestionWithDetails(questionId)
        val performance = if (loadPerformance && question != null) {
            getQuestionPerformance(questionId)
        } else null
        return QuestionDetails.from(question, answers, performance)
    }

    override suspend fun countQuestionIds(
        subjectIds: List<Long>?,
        excludedSubjectIds: List<Long>?,
        systemIds: List<Long>?,
        excludedSystemIds: List<Long>?,
        statusFilter: StatusFilter,
        difficultyFilters: Set<DifficultyTier>,
    ): Int = questionDao.countQuestionIds(
        dbName = dbName,
        subjectIds = subjectIds,
        excludedSubjectIds = excludedSubjectIds,
        systemIds = systemIds,
        excludedSystemIds = excludedSystemIds,
        statusFilter = statusFilter,
        difficultyFilters = difficultyFilters,
    )

    override fun isDifficultyAvailable(): Boolean = questionDao.isDifficultyAvailable()

    override suspend fun getDifficultyCounts(
        subjectIds: List<Long>?,
        excludedSubjectIds: List<Long>?,
        systemIds: List<Long>?,
        excludedSystemIds: List<Long>?,
        statusFilter: StatusFilter,
    ): Map<DifficultyTier, Int> = questionDao.getDifficultyCounts(
        dbName = dbName,
        subjectIds = subjectIds,
        excludedSubjectIds = excludedSubjectIds,
        systemIds = systemIds,
        excludedSystemIds = excludedSystemIds,
        statusFilter = statusFilter,
    )

    override suspend fun getSubjects(): List<Subject> = subjectDao.getSubjects()

    override suspend fun getSystems(subjectIds: List<Long>?): List<System> = subjectDao.getSystems(subjectIds)

    override suspend fun logAnswer(
        qid: Long,
        selectedAnswer: Int,
        corrAnswer: Int,
        time: Long,
        sessionId: String
    ) = logDao.logAnswer(dbName, qid, selectedAnswer, corrAnswer, time, sessionId)

    override suspend fun clearLogForQuestion(qid: Long) = logDao.clearLogForQuestion(dbName, qid)

    override suspend fun getQuestionPerformance(qid: Long): QuestionPerformance? = withContext(ioDispatcher) {
        val result = userDataStore.logDao().getQuestionPerformance(dbName, qid) ?: return@withContext null
        QuestionPerformance(
            qid = qid,
            lastCorrect = result.lastCorrect == 1L,
            everCorrect = result.everCorrect == 1L,
            everIncorrect = result.everIncorrect == 1L,
            attempts = result.attempts.toInt(),
            correctCount = result.correctCount.toInt(),
            incorrectCount = result.incorrectCount.toInt(),
        )
    }
}
