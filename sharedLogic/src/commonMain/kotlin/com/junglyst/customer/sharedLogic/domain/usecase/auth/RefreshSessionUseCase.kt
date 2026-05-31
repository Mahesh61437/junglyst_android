package com.junglyst.customer.sharedLogic.domain.usecase.auth

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class RefreshSessionUseCase(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : UseCase<Unit, SessionState.Authenticated> {
    override suspend fun invoke(params: Unit): AppResult<SessionState.Authenticated> {
        val current = sessionManager.readSession() as? SessionState.Authenticated
            ?: return AppResult.Failure(com.junglyst.customer.sharedLogic.core.AppError.Unauthorized("Missing refresh token"))

        return authRepository.refresh(current.refreshToken)
    }
}
