package com.junglyst.customer.sharedLogic.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class OnboardingPreferences(
    val stayInTheLoop: Boolean = true,
    val seeNearbyGrowers: Boolean = true,
    val personalRecommendations: Boolean = true,
)
