package com.aipose.camera.posematch.data.repoImpl

import com.aipose.camera.posematch.data.local.NetworkConnectivityChecker
import com.aipose.camera.posematch.domain.repo.NetworkStatusRepository
import kotlinx.coroutines.flow.Flow

class NetworkStatusRepositoryImpl(
    private val networkConnectivityChecker: NetworkConnectivityChecker,
) : NetworkStatusRepository {

    override suspend fun isOnline(): Boolean = networkConnectivityChecker.hasActiveInternet()

    override fun observeOnline(): Flow<Boolean> = networkConnectivityChecker.observeActiveInternet()
}
