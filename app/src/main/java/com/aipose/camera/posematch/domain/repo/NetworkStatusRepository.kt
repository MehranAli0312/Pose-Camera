package com.aipose.camera.posematch.domain.repo

import kotlinx.coroutines.flow.Flow

interface NetworkStatusRepository {

    suspend fun isOnline(): Boolean

    fun observeOnline(): Flow<Boolean>
}
