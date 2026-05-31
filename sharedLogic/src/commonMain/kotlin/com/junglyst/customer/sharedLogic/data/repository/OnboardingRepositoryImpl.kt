package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.AppJson
import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences
import com.junglyst.customer.sharedLogic.domain.repository.OnboardingRepository

private const val KEY_ONBOARDING_PREFERENCES = "onboarding.preferences"

class OnboardingRepositoryImpl(
    private val secureStorage: SecureStorage,
) : OnboardingRepository {
    override suspend fun savePreferences(preferences: OnboardingPreferences): AppResult<Unit> {
        return runCatching {
            secureStorage.putString(KEY_ONBOARDING_PREFERENCES, AppJson.encodeToString(preferences))
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Failure(com.junglyst.customer.sharedLogic.core.AppError.Unknown(it.message)) }
    }

    override suspend fun getPreferences(): AppResult<OnboardingPreferences> {
        return runCatching {
            val raw = secureStorage.getString(KEY_ONBOARDING_PREFERENCES)
            if (raw.isNullOrBlank()) {
                AppResult.Success(OnboardingPreferences())
            } else {
                AppResult.Success(AppJson.decodeFromString<OnboardingPreferences>(raw))
            }
        }.getOrElse { AppResult.Failure(com.junglyst.customer.sharedLogic.core.AppError.Unknown(it.message)) }
    }
}
