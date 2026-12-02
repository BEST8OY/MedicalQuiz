package com.medqb.app.shared.data

import com.medqb.app.shared.data.local.dao.RoomLogDao
import com.medqb.app.shared.data.local.dao.RoomMarkedQuestionDao
import com.medqb.app.shared.data.local.dao.RoomSessionHistoryDao
import com.medqb.app.shared.data.local.dao.RoomTextHighlightDao
import com.medqb.app.shared.domain.repository.UserDataLifecycle
import kotlinx.coroutines.flow.StateFlow

internal interface UserDataStore : UserDataLifecycle {
    sealed interface DbState {
        data object Closed : DbState
        data class Open(val epoch: Long) : DbState
    }

    val dbState: StateFlow<DbState>
    suspend fun init()
    suspend fun logDao(): RoomLogDao
    suspend fun sessionHistoryDao(): RoomSessionHistoryDao
    suspend fun textHighlightDao(): RoomTextHighlightDao
    suspend fun markedQuestionDao(): RoomMarkedQuestionDao
    suspend fun <R> withTransaction(block: suspend () -> R): R
    suspend fun close()
}
