package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository,
) : UseCase<LoginUseCase.Params, SessionState.Authenticated> {

    data class Params(
        val email: String,
        val password: String,
    )

    override suspend fun invoke(params: Params): AppResult<SessionState.Authenticated> {
        return authRepository.login(email = params.email, password = params.password)
    }
}
