package com.junglyst.customer.sharedLogic.data

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.data.repository.OnboardingRepositoryImpl
import com.junglyst.customer.sharedLogic.domain.model.OnboardingPreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class OnboardingRepositoryImplTest {

    @Test
    fun saveAndGetPreferences_roundTripsValues() = runTest {
        val repository = OnboardingRepositoryImpl(InMemorySecureStorage())
        val input = OnboardingPreferences(
            stayInTheLoop = false,
            seeNearbyGrowers = true,
            personalRecommendations = false,
        )

        val saveResult = repository.savePreferences(input)
        assertIs<AppResult.Success<Unit>>(saveResult)

        val output = repository.getPreferences()
        val success = assertIs<AppResult.Success<OnboardingPreferences>>(output)
        assertEquals(input, success.value)
    }

    private class InMemorySecureStorage : SecureStorage {
        private val map = mutableMapOf<String, String>()

        override fun putString(key: String, value: String) {
            map[key] = value
        }

        override fun getString(key: String): String? = map[key]

        override fun remove(key: String) {
            map.remove(key)
        }

        override fun clear() {
            map.clear()
        }
    }
}
