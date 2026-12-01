package com.medqb.app.shared.di

import com.medqb.app.shared.data.UserDataManager
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository

/**
 * Data-layer graph contract exposing public repository/storage contracts and [UserDataManager].
 */
interface DataGraph {
    val userDataManager: UserDataManager
    val activeDatabaseState: ActiveDatabaseState
    val filterStateRepository: FilterStateRepository
    val localContentRepository: LocalContentRepository
    val settingsRepository: SettingsRepository
    val sessionRepository: QuizSessionRepository
    val markedQuestionsRepository: MarkedQuestionsRepository
}
