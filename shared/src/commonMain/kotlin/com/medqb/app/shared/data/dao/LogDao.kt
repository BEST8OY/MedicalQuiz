package com.medqb.app.shared.data.dao

import com.medqb.app.shared.data.UserDataStore
import com.medqb.app.shared.data.local.entity.LogEntity
import com.medqb.app.shared.data.local.entity.QuizSessionEntity
import com.medqb.app.shared.data.local.entity.SessionLogLinkEntity
import com.medqb.app.shared.model.canonicalizeDbName
import kotlin.time.Clock

/**
 * Writes answer logs and their session links. Both live in the same user database,
 * so each multi-step write is fully atomic.
 */
internal class LogDao(
    private val userDataStore: UserDataStore,
) {
    suspend fun logAnswer(
        dbName: String,
        qid: Long,
        selectedAnswer: Int,
        corrAnswer: Int,
        time: Long,
        sessionId: String
    ) {
        val canonicalDbName = canonicalizeDbName(dbName)
        val dateString = Clock.System.now().toString()

        val logEntity = LogEntity(
            dbName = canonicalDbName,
            qid = qid,
            selectedAnswer = selectedAnswer,
            corrAnswer = corrAnswer,
            time = time,
            answerDate = dateString
        )

        val logDao = userDataStore.logDao()
        if (sessionId.isBlank()) {
            logDao.insert(logEntity)
        } else {
            val historyDao = userDataStore.sessionHistoryDao()
            userDataStore.withTransaction {
                val insertedId = logDao.insert(logEntity)
                historyDao.ensureSessionExists(QuizSessionEntity(sessionId, createdAt = dateString))
                historyDao.insertLogLink(SessionLogLinkEntity(sessionId, insertedId))
            }
        }
    }

    suspend fun clearLogForQuestion(dbName: String, qid: Long) {
        val canonicalDbName = canonicalizeDbName(dbName)
        userDataStore.withTransaction {
            userDataStore.logDao().clearForQuestion(canonicalDbName, qid)
            userDataStore.sessionHistoryDao().deleteOrphanedSessions()
        }
    }
}
