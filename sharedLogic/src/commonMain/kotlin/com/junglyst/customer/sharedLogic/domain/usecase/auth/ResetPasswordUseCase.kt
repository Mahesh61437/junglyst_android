package com.junglyst.customer.sharedLogic.domain.usecase.auth

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class ResetPasswordUseCase(
    private val authRepository: AuthRepository,
) : UseCase<ResetPasswordUseCase.Params, Unit> {
    data class Params(
        val email: String,
        val otp: String,
        val newPassword: String,
    )

    override suspend fun invoke(params: Params): AppResult<Unit> =
        authRepository.resetPassword(params.email, params.otp, params.newPassword)
}
