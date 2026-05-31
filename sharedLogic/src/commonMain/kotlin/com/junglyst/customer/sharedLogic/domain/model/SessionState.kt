package com.junglyst.customer.sharedLogic.domain.model

sealed interface SessionState {
    data object Guest : SessionState
    data class Authenticated(
        val accessToken: String,
        val refreshToken: String,
    ) : SessionState
}
