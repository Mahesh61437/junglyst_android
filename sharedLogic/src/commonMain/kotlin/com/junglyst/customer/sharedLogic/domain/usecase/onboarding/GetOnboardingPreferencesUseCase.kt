package com.junglyst.customer.sharedLogic.domain.usecase.onboarding

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences
import com.junglyst.customer.sharedLogic.domain.repository.OnboardingRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class GetOnboardingPreferencesUseCase(
    private val onboardingRepository: OnboardingRepository,
) : UseCase<Unit, OnboardingPreferences> {
    override suspend fun invoke(params: Unit): AppResult<OnboardingPreferences> =
        onboardingRepository.getPreferences()
}
