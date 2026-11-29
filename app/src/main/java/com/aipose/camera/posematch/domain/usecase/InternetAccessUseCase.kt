package com.aipose.camera.posematch.domain.usecase

import com.aipose.camera.posematch.domain.repo.NetworkStatusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest

class InternetAccessUseCase(private val networkStatusRepository: NetworkStatusRepository) {

    suspend fun isOnline(): Boolean = networkStatusRepository.isOnline()

    fun observeConfirmedOffline(): Flow<Boolean> = networkStatusRepository.observeOnline()
        .transformLatest { isOnline ->
            if (isOnline) {
                emit(false)
            } else {
                delay(OFFLINE_CONFIRM_MS)
                emit(true)
            }
        }
        .distinctUntilChanged()

    private companion object {
        const val OFFLINE_CONFIRM_MS = 1_500L
    }
}
