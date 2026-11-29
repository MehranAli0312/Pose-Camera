package com.aipose.camera.posematch.domain.usecase

import com.aipose.camera.posematch.domain.models.RateUsOutcome
import com.aipose.camera.posematch.domain.repo.RateUsRepository

private val PROMPT_SAVED_SHOT_MILESTONES = listOf(1, 3)
private const val POSITIVE_RATING = 5f

class RateUsUseCase(private val rateUsRepository: RateUsRepository) {

    suspend fun shouldPrompt(savedShotCount: Int): Boolean {
        val milestoneIndex = PROMPT_SAVED_SHOT_MILESTONES.indexOf(savedShotCount)
        if (milestoneIndex < 0) return false
        if (rateUsRepository.isSubmitted()) return false
        return rateUsRepository.promptCount() <= milestoneIndex
    }

    suspend fun markPrompted() {
        rateUsRepository.incrementPromptCount()
    }

    suspend fun markSubmitted() {
        rateUsRepository.setSubmitted(true)
    }

    fun outcomeFor(rating: Float): RateUsOutcome = when {
        rating >= POSITIVE_RATING -> RateUsOutcome.OpenStore
        rating > 0f -> RateUsOutcome.SendFeedback
        else -> RateUsOutcome.NotRated
    }
}
