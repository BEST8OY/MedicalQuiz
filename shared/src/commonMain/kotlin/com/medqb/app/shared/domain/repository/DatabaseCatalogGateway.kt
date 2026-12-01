package com.medqb.app.shared.domain.repository

interface DatabaseCatalogGateway {
    suspend fun initializeApp(): List<String>
    suspend fun refreshDatabases(): List<String>
}
