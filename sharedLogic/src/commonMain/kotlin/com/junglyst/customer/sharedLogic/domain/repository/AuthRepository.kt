package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.SessionState

interface AuthRepository {
    suspend fun login(email: String, password: String): AppResult<SessionState.Authenticated>
    suspend fun register(email: String, username: String, password: String): AppResult<Unit>
    suspend fun refresh(refreshToken: String): AppResult<SessionState.Authenticated>
    suspend fun forgotPassword(email: String): AppResult<Unit>
    suspend fun resetPassword(email: String, otp: String, newPassword: String): AppResult<Unit>
    suspend fun logout(): AppResult<Unit>
}
