package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.DatabaseOpenFailure
import kotlinx.coroutines.flow.StateFlow

interface ActiveDatabaseState {
    val activeDatabaseInfo: StateFlow<ActiveDatabaseInfo?>
    val openFailure: StateFlow<DatabaseOpenFailure?>
}
