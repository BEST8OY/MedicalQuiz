package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository

internal class DatabaseCatalogGatewayImpl(
    private val localContentRepository: LocalContentRepository,
    private val databaseLifecycleRepository: DatabaseLifecycleRepository,
) : DatabaseCatalogGateway {
    override suspend fun initializeApp(): List<String> {
        databaseLifecycleRepository.initializeUserData()
        return localContentRepository.listDatabases()
    }

    override suspend fun refreshDatabases(): List<String> {
        databaseLifecycleRepository.initializeUserData()
        return localContentRepository.listDatabases()
    }
}
