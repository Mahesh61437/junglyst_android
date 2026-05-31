package com.junglyst.customer.sharedLogic.domain.usecase.auth

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class RegisterUseCase(
    private val authRepository: AuthRepository,
) : UseCase<RegisterUseCase.Params, Unit> {
    data class Params(
        val email: String,
        val username: String,
        val password: String,
    )

    override suspend fun invoke(params: Params): AppResult<Unit> =
        authRepository.register(
            email = params.email,
            username = params.username,
            password = params.password,
        )
}
