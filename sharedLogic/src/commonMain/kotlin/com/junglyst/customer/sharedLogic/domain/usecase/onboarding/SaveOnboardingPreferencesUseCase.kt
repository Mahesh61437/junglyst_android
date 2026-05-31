package com.junglyst.customer.sharedLogic.domain.usecase.onboarding

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences
import com.junglyst.customer.sharedLogic.domain.repository.OnboardingRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class SaveOnboardingPreferencesUseCase(
    private val onboardingRepository: OnboardingRepository,
) : UseCase<OnboardingPreferences, Unit> {
    override suspend fun invoke(params: OnboardingPreferences): AppResult<Unit> =
        onboardingRepository.savePreferences(params)
}
