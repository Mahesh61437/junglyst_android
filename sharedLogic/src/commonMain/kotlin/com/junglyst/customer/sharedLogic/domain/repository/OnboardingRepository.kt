package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences

interface OnboardingRepository {
    suspend fun savePreferences(preferences: OnboardingPreferences): AppResult<Unit>
    suspend fun getPreferences(): AppResult<OnboardingPreferences>
}
