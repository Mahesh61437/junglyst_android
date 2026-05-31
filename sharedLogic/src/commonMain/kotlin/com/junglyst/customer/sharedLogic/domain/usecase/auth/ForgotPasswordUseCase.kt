package com.junglyst.customer.sharedLogic.domain.usecase.auth

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class ForgotPasswordUseCase(
    private val authRepository: AuthRepository,
) : UseCase<ForgotPasswordUseCase.Params, Unit> {
    data class Params(val email: String)

    override suspend fun invoke(params: Params): AppResult<Unit> = authRepository.forgotPassword(params.email)
}
