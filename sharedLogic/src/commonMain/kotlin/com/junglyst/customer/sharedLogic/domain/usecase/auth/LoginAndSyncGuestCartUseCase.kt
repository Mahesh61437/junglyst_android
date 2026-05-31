package com.junglyst.customer.sharedLogic.domain.usecase.auth

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.data.GuestSessionManager
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.repository.CartRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class LoginAndSyncGuestCartUseCase(
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
    private val guestSessionManager: GuestSessionManager,
) : UseCase<LoginAndSyncGuestCartUseCase.Params, SessionState.Authenticated> {

    data class Params(
        val email: String,
        val password: String,
    )

    override suspend fun invoke(params: Params): AppResult<SessionState.Authenticated> {
        return when (val loginResult = authRepository.login(params.email, params.password)) {
            is AppResult.Success -> {
                guestSessionManager.getSessionIdOrNull()?.let { guestSessionId ->
                    when (cartRepository.syncGuestCart(guestSessionId)) {
                        is AppResult.Success -> guestSessionManager.clear()
                        is AppResult.Failure -> Unit
                    }
                }
                loginResult
            }
            is AppResult.Failure -> loginResult
        }
    }
}
