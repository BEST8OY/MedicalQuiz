package com.medqb.app.shared.data.dao

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.medqb.app.shared.data.local.dao.RoomLogDao
import com.medqb.app.shared.data.local.dao.RoomMarkedQuestionDao
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class QuestionDao(
    private val getConnection: () -> SQLiteConnection,
    private val mutex: Mutex,
    private val isStringColumn: (column: String) -> Boolean,
    private val getLogDao: suspend () -> RoomLogDao,
    private val getMarkedQuestionDao: (suspend () -> RoomMarkedQuestionDao)? = null,
    private val ioDispatcher: CoroutineDispatcher,
) {
    @Volatile
    private var difficultyIndex: DifficultyIndex = DifficultyIndex.EMPTY

    private var cachedSubjectNames: Map<Long, String>? = null
    private var cachedSystemNames: Map<Long, String>? = null

    suspend fun initDifficultyIndex() = withContext(ioDispatcher) {
        mutex.withLock {
            initDifficultyIndexUnderLock()
        }
    }

    fun isDifficultyAvailable(): Boolean = difficultyIndex.isAvailable

    fun getDifficultyCounts(): Map<DifficultyTier, Int> = difficultyIndex.tierCounts

    suspend fun getDifficultyCounts(
        dbName: String,
        subjectIds: List<Long>? = null,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>? = null,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter = StatusFilter.ALL,
    ): Map<DifficultyTier, Int> {
        if (!difficultyIndex.isAvailable) return emptyMap()

        val hasSubjectFilter = !subjectIds.isNullOrEmpty()
        val hasExcludedSubjectFilter = !excludedSubjectIds.isNullOrEmpty()
        val hasSystemFilter = !systemIds.isNullOrEmpty()
        val hasExcludedSystemFilter = !excludedSystemIds.isNullOrEmpty()
        val hasStatusFilter = !statusFilter.isAll

        if (!hasSubjectFilter && !hasExcludedSubjectFilter && !hasSystemFilter && !hasExcludedSystemFilter && !hasStatusFilter) {
            return difficultyIndex.tierCounts
        }

        val qids = getQuestionIds(
            dbName = dbName,
            subjectIds = subjectIds,
            excludedSubjectIds = excludedSubjectIds,
            systemIds = systemIds,
            excludedSystemIds = excludedSystemIds,
            statusFilter = statusFilter,
            difficultyFilters = emptySet(),
        )

        val counts = mutableMapOf<DifficultyTier, Int>()
        for (tier in difficultyIndex.tierCounts.keys) {
            counts[tier] = 0
        }
        for (qid in qids) {
            val tier = difficultyIndex.getTier(qid)
            if (tier != null) {
                counts[tier] = (counts[tier] ?: 0) + 1
            }
        }
        return counts
    }

    fun getDifficultyTier(qid: Long): DifficultyTier? = difficultyIndex.getTier(qid)

    internal fun initDifficultyIndexUnderLock() {
        val stats = mutableListOf<Pair<Long, Double>>()
        try {
            val sql = "SELECT id, pplTaken, corrTaken FROM Questions WHERE pplTaken IS NOT NULL AND pplTaken > 0 AND corrTaken IS NOT NULL ORDER BY id"
            getConnection().prepare(sql).use { stmt ->
                while (stmt.step()) {
                    val id = stmt.getLong(0)
                    val ppl = stmt.getDouble(1)
                    val corr = stmt.getDouble(2)
                    if (ppl > 0.0) {
                        stats.add(id to (corr / ppl))
                    }
                }
            }
        } catch (_: Exception) {
            // Questions table may not exist or columns missing in some test databases
        }
        difficultyIndex = DifficultyIndex.build(stats)
    }

    suspend fun getQuestionIds(
        dbName: String,
        subjectIds: List<Long>? = null,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>? = null,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter = StatusFilter.ALL,
        difficultyFilters: Set<DifficultyTier> = emptySet(),
    ): List<Long> = withContext(ioDispatcher) {
        val statusMatcher = resolveStatusMatcher(dbName, statusFilter)
        mutex.withLock {
            val args = mutableListOf<Any>()
            val whereClauses = mutableListOf<String>()

            subjectIds?.takeIf { it.isNotEmpty() }?.let {
                whereClauses.add(buildMultiValueCondition("q.subId", it, args))
            }

            excludedSubjectIds?.takeIf { it.isNotEmpty() }?.let {
                whereClauses.add(buildMultiValueExcludeCondition("q.subId", it, args))
            }

            systemIds?.takeIf { it.isNotEmpty() }?.let {
                whereClauses.add(buildMultiValueCondition("q.sysId", it, args))
            }

            excludedSystemIds?.takeIf { it.isNotEmpty() }?.let {
                whereClauses.add(buildMultiValueExcludeCondition("q.sysId", it, args))
            }

            val sql = buildString {
                append("SELECT q.id FROM Questions q")

                if (whereClauses.isNotEmpty()) {
                    append(" WHERE ")
                    append(whereClauses.joinToString(" AND "))
                }
                append(" ORDER BY q.id")
            }

            val result = mutableListOf<Long>()
            getConnection().prepare(sql).use { stmt ->
                bindArgs(stmt, args)
                while (stmt.step()) {
                    val qid = stmt.getLong(0)
                    if ((statusMatcher == null || statusMatcher(qid)) &&
                        difficultyIndex.matches(qid, difficultyFilters)
                    ) {
                        result.add(qid)
                    }
                }
            }
            result
        }
    }

    suspend fun getQuestionById(id: Long): Question? = withContext(ioDispatcher) {
        mutex.withLock { getQuestionByIdInternal(id) }
    }

    suspend fun getAnswersForQuestion(questionId: Long): List<Answer> = withContext(ioDispatcher) {
        mutex.withLock { getAnswersForQuestionInternal(questionId) }
    }

    /**
     * Question + answers fetched under a single lock acquisition.
     */
    suspend fun getQuestionWithDetails(
        questionId: Long,
    ): Pair<Question?, List<Answer>> = withContext(ioDispatcher) {
        mutex.withLock {
            val question = getQuestionByIdInternal(questionId)
            val answers = if (question != null) getAnswersForQuestionInternal(questionId) else emptyList()
            question to answers
        }
    }

    private fun getQuestionByIdInternal(id: Long): Question? {
        val sql = """
            SELECT id, question, explanation, corrAns, title, mediaName, otherMedias, 
                   pplTaken, corrTaken, subId, sysId 
            FROM Questions WHERE id = ?
        """

        var question: Question? = null
        getConnection().prepare(sql).use { stmt ->
            stmt.bindLong(1, id)
            if (stmt.step()) {
                val subIdStr = if (stmt.isNull(9)) null else stmt.getText(9)
                val sysIdStr = if (stmt.isNull(10)) null else stmt.getText(10)

                val subNames = subIdStr?.let { lookupNamesUnderLock(it, "Subjects") }.orEmpty()
                val sysNames = sysIdStr?.let { lookupNamesUnderLock(it, "Systems") }.orEmpty()

                question = Question(
                    id = stmt.getLong(0),
                    question = if (stmt.isNull(1)) "" else stmt.getText(1),
                    explanation = if (stmt.isNull(2)) "" else stmt.getText(2),
                    corrAns = if (stmt.isNull(3)) -1 else stmt.getLong(3).toInt(),
                    title = if (stmt.isNull(4)) null else stmt.getText(4),
                    mediaName = if (stmt.isNull(5)) null else stmt.getText(5),
                    otherMedias = if (stmt.isNull(6)) null else stmt.getText(6),
                    pplTaken = if (stmt.isNull(7)) null else stmt.getDouble(7),
                    corrTaken = if (stmt.isNull(8)) null else stmt.getDouble(8),
                    subId = subIdStr,
                    sysId = sysIdStr,
                    subNames = subNames,
                    sysNames = sysNames,
                    difficultyTier = difficultyIndex.getTier(stmt.getLong(0))
                )
            }
        }
        return question
    }

    private fun getAnswersForQuestionInternal(questionId: Long): List<Answer> {
        // ORDER BY id gives a deterministic position for Question.corrAns (1-based index).
        val sql = "SELECT id, answerId, answerText, correctPercentage, qId FROM Answers WHERE qId = ? ORDER BY id"
        val answers = mutableListOf<Answer>()
        getConnection().prepare(sql).use { stmt ->
            stmt.bindLong(1, questionId)
            while (stmt.step()) {
                answers.add(Answer(
                    answerId = if (stmt.isNull(1)) stmt.getLong(0) else stmt.getLong(1),
                    answerText = if (stmt.isNull(2)) "" else stmt.getText(2),
                    correctPercentage = if (stmt.isNull(3)) null else stmt.getLong(3).toInt(),
                    qId = if (stmt.isNull(4)) -1L else stmt.getLong(4)
                ))
            }
        }
        return answers
    }

    /**
     * Preview count for the given filters. Deliberately derived from [getQuestionIds]
     * rather than a second query: the count feeds the exact selection the quiz will
     * load, so both must share one query path and can never drift apart.
     */
    suspend fun countQuestionIds(
        dbName: String,
        subjectIds: List<Long>?,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>?,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter,
        difficultyFilters: Set<DifficultyTier> = emptySet(),
    ): Int = getQuestionIds(
        dbName = dbName,
        subjectIds = subjectIds,
        excludedSubjectIds = excludedSubjectIds,
        systemIds = systemIds,
        excludedSystemIds = excludedSystemIds,
        statusFilter = statusFilter,
        difficultyFilters = difficultyFilters,
    ).size

    /**
     * Returns a predicate selecting question ids that satisfy [statusFilter] according
     * to the user's logs, or `null` when every question matches.
     */
    private suspend fun resolveStatusMatcher(
        dbName: String,
        statusFilter: StatusFilter
    ): ((Long) -> Boolean)? {
        if (statusFilter.isAll) return null

        val includeUnanswered = QuestionStatus.NOT_YET_ANSWERED in statusFilter.statuses
        val includeCorrect = QuestionStatus.ANSWERED_CORRECTLY in statusFilter.statuses
        val includeIncorrect = QuestionStatus.ANSWERED_INCORRECTLY in statusFilter.statuses
        val includeMarked = QuestionStatus.MARKED in statusFilter.statuses

        val needsLogDao = includeUnanswered || includeCorrect || includeIncorrect
        var allLoggedQids: Set<Long>? = null
        val attemptedQids = mutableSetOf<Long>()

        if (needsLogDao) {
            val logDao = getLogDao()
            allLoggedQids = if (includeUnanswered) logDao.getAllLoggedQids(dbName).toSet() else null

            if (includeCorrect && includeIncorrect) {
                attemptedQids.addAll(allLoggedQids ?: logDao.getAllLoggedQids(dbName))
            } else {
                when (statusFilter.scope) {
                    StatusScope.LATEST_ATTEMPT -> {
                        if (includeCorrect) attemptedQids.addAll(logDao.getLastCorrectQids(dbName))
                        if (includeIncorrect) attemptedQids.addAll(logDao.getLastIncorrectQids(dbName))
                    }
                    StatusScope.ALL_ATTEMPTS -> {
                        if (includeCorrect) attemptedQids.addAll(logDao.getEverCorrectQids(dbName))
                        if (includeIncorrect) attemptedQids.addAll(logDao.getEverIncorrectQids(dbName))
                    }
                }
            }
        }

        val markedQids: Set<Long>? = if (includeMarked) {
            getMarkedQuestionDao?.invoke()?.getMarkedQuestionIds(dbName)?.toSet() ?: emptySet()
        } else {
            null
        }

        return { qid ->
            (allLoggedQids != null && qid !in allLoggedQids) ||
                (qid in attemptedQids) ||
                (markedQids != null && qid in markedQids)
        }
    }

    private fun getNamesMapUnderLock(table: String): Map<Long, String> {
        val cached = if (table == "Subjects") cachedSubjectNames else cachedSystemNames
        if (cached != null) return cached

        val map = mutableMapOf<Long, String>()
        val sql = "SELECT id, name FROM $table"
        try {
            getConnection().prepare(sql).use { stmt ->
                while (stmt.step()) {
                    map[stmt.getLong(0)] = if (stmt.isNull(1)) "" else stmt.getText(1)
                }
            }
            if (table == "Subjects") cachedSubjectNames = map else cachedSystemNames = map
        } catch (_: Exception) {
            // Keep uncached on error
        }
        return map
    }

    /**
     * Look up display names for a comma-separated id string against [table]
     * ("Subjects" or "Systems"). Uses cached lookup tables to avoid repeated SQL queries.
     */
    private fun lookupNamesUnderLock(idsStr: String, table: String): List<String> {
        val ids = idsStr.split(",").mapNotNull { it.trim().toLongOrNull() }
        if (ids.isEmpty()) return emptyList()
        val namesMap = getNamesMapUnderLock(table)
        return ids.mapNotNull { namesMap[it]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    }

    private fun buildMultiValueCondition(
        columnAlias: String,
        ids: List<Long>,
        args: MutableList<Any>
    ): String {
        val normalizedIds = ids.distinct()
        if (normalizedIds.isEmpty()) return "1=1"

        if (!isStringColumn(columnAlias)) {
            val placeholders = normalizedIds.joinToString(",") { "?" }
            args.addAll(normalizedIds)
            return "$columnAlias IN ($placeholders)"
        } else {
            return when (normalizedIds.size) {
                1 -> {
                    args.add(normalizedIds[0].toString())
                    "instr(',' || REPLACE($columnAlias, ' ', '') || ',', ',' || ? || ',') > 0"
                }
                else -> {
                    val conditions = normalizedIds.map { id ->
                        args.add(id.toString())
                        "instr(',' || REPLACE($columnAlias, ' ', '') || ',', ',' || ? || ',') > 0"
                    }
                    "(${conditions.joinToString(" OR ")})"
                }
            }
        }
    }

    private fun buildMultiValueExcludeCondition(
        columnAlias: String,
        ids: List<Long>,
        args: MutableList<Any>
    ): String {
        val normalizedIds = ids.distinct()
        if (normalizedIds.isEmpty()) return "1=1"

        if (!isStringColumn(columnAlias)) {
            val placeholders = normalizedIds.joinToString(",") { "?" }
            args.addAll(normalizedIds)
            return "($columnAlias IS NULL OR $columnAlias NOT IN ($placeholders))"
        } else {
            return when (normalizedIds.size) {
                1 -> {
                    args.add(normalizedIds[0].toString())
                    "($columnAlias IS NULL OR instr(',' || REPLACE($columnAlias, ' ', '') || ',', ',' || ? || ',') = 0)"
                }
                else -> {
                    val conditions = normalizedIds.map { id ->
                        args.add(id.toString())
                        "instr(',' || REPLACE($columnAlias, ' ', '') || ',', ',' || ? || ',') = 0"
                    }
                    "($columnAlias IS NULL OR (${conditions.joinToString(" AND ")}))"
                }
            }
        }
    }

    private fun bindArgs(stmt: SQLiteStatement, args: List<Any>) {
        args.forEachIndexed { index, arg ->
            val bindIndex = index + 1
            when (arg) {
                is String -> stmt.bindText(bindIndex, arg)
                is Long -> stmt.bindLong(bindIndex, arg)
                is Int -> stmt.bindLong(bindIndex, arg.toLong())
                is Double -> stmt.bindDouble(bindIndex, arg)
                is Float -> stmt.bindDouble(bindIndex, arg.toDouble())
                is Boolean -> stmt.bindLong(bindIndex, if (arg) 1L else 0L)
                else -> stmt.bindText(bindIndex, arg.toString())
            }
        }
    }
}
