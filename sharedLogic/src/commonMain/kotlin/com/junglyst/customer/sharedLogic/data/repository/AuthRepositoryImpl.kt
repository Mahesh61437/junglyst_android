package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.data.remote.AuthApi
import com.junglyst.customer.sharedLogic.data.remote.dto.ForgotPasswordRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.LoginRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RefreshRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RegisterRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ResetPasswordRequestDto
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AppResult<SessionState.Authenticated> =
        safeApiCall {
            val response = authApi.login(LoginRequestDto(email = email, password = password))
            SessionState.Authenticated(
                accessToken = response.access,
                refreshToken = response.refresh,
            ).also(sessionManager::saveSession)
        }

    override suspend fun register(email: String, username: String, password: String): AppResult<Unit> =
        safeApiCall {
            authApi.register(RegisterRequestDto(email = email, username = username, password = password))
            Unit
        }

    override suspend fun refresh(refreshToken: String): AppResult<SessionState.Authenticated> = safeApiCall {
        val response = authApi.refresh(RefreshRequestDto(refresh = refreshToken))
        val current = sessionManager.readSession()
        val refreshedState = SessionState.Authenticated(
            accessToken = response.access,
            refreshToken = response.refresh ?: (current as? SessionState.Authenticated)?.refreshToken.orEmpty(),
        )
        sessionManager.saveSession(refreshedState)
        refreshedState
    }

    override suspend fun forgotPassword(email: String): AppResult<Unit> = safeApiCall {
        authApi.forgotPassword(ForgotPasswordRequestDto(email = email))
        Unit
    }

    override suspend fun resetPassword(email: String, otp: String, newPassword: String): AppResult<Unit> = safeApiCall {
        authApi.resetPassword(
            ResetPasswordRequestDto(
                email = email,
                otp = otp,
                newPassword = newPassword,
            )
        )
        Unit
    }

    override suspend fun logout(): AppResult<Unit> {
        sessionManager.clearSession()
        return AppResult.Success(Unit)
    }
}
