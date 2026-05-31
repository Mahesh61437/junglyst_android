package com.junglyst.customer.sharedLogic.domain

import com.junglyst.customer.sharedLogic.core.AppError
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.data.GuestSessionManager
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.AuthRepository
import com.junglyst.customer.sharedLogic.domain.repository.CartRepository
import com.junglyst.customer.sharedLogic.domain.usecase.auth.LoginAndSyncGuestCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.auth.RefreshSessionUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthUseCasesTest {

    @Test
    fun refreshSessionUseCase_usesStoredRefreshToken_andReturnsUpdatedSession() = runTest {
        val storage = InMemorySecureStorage()
        val sessionManager = SessionManager(storage)
        sessionManager.saveSession(SessionState.Authenticated("old_access", "old_refresh"))

        val authRepository = FakeAuthRepository(
            refreshResult = AppResult.Success(SessionState.Authenticated("new_access", "new_refresh"))
        )

        val useCase = RefreshSessionUseCase(authRepository, sessionManager)
        val result = useCase(Unit)

        val success = assertIs<AppResult.Success<SessionState.Authenticated>>(result)
        assertEquals("old_refresh", authRepository.lastRefreshToken)
        assertEquals("new_access", success.value.accessToken)
        assertEquals("new_refresh", success.value.refreshToken)
    }

    @Test
    fun loginAndSyncGuestCartUseCase_syncsGuestCartAndClearsGuestSession() = runTest {
        val storage = InMemorySecureStorage()
        val guestSessionManager = GuestSessionManager(storage)
        val guestSessionId = guestSessionManager.getOrCreateSessionId()

        val authRepository = FakeAuthRepository(
            loginResult = AppResult.Success(SessionState.Authenticated("access", "refresh"))
        )
        val cartRepository = FakeCartRepository(syncResult = AppResult.Success(Unit))

        val useCase = LoginAndSyncGuestCartUseCase(authRepository, cartRepository, guestSessionManager)
        val result = useCase(LoginAndSyncGuestCartUseCase.Params(email = "test@junglyst.com", password = "secret"))

        assertIs<AppResult.Success<SessionState.Authenticated>>(result)
        assertEquals(guestSessionId, cartRepository.lastSyncedSessionId)
        assertNull(guestSessionManager.getSessionIdOrNull())
    }

    @Test
    fun refreshSessionUseCase_returnsUnauthorizedWhenNoSession() = runTest {
        val useCase = RefreshSessionUseCase(
            authRepository = FakeAuthRepository(),
            sessionManager = SessionManager(InMemorySecureStorage()),
        )

        val result = useCase(Unit)
        val failure = assertIs<AppResult.Failure>(result)
        assertIs<AppError.Unauthorized>(failure.error)
    }

    private class InMemorySecureStorage : SecureStorage {
        private val store = mutableMapOf<String, String>()

        override fun putString(key: String, value: String) {
            store[key] = value
        }

        override fun getString(key: String): String? = store[key]

        override fun remove(key: String) {
            store.remove(key)
        }

        override fun clear() {
            store.clear()
        }
    }

    private class FakeAuthRepository(
        private val loginResult: AppResult<SessionState.Authenticated> =
            AppResult.Success(SessionState.Authenticated("access", "refresh")),
        private val refreshResult: AppResult<SessionState.Authenticated> =
            AppResult.Success(SessionState.Authenticated("access2", "refresh2")),
    ) : AuthRepository {
        var lastRefreshToken: String? = null

        override suspend fun login(email: String, password: String): AppResult<SessionState.Authenticated> = loginResult

        override suspend fun register(email: String, username: String, password: String): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun refresh(refreshToken: String): AppResult<SessionState.Authenticated> {
            lastRefreshToken = refreshToken
            return refreshResult
        }

        override suspend fun forgotPassword(email: String): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun resetPassword(email: String, otp: String, newPassword: String): AppResult<Unit> = AppResult.Success(Unit)

        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
    }

    private class FakeCartRepository(
        private val syncResult: AppResult<Unit>,
    ) : CartRepository {
        var lastSyncedSessionId: String? = null

        override suspend fun getCart(sessionId: String?) = error("Not needed")

        override suspend fun addItem(productId: String, quantity: Int, sessionId: String?) = error("Not needed")

        override suspend fun updateItem(itemId: Int, quantity: Int) = error("Not needed")

        override suspend fun removeItem(productId: String, sessionId: String?) = error("Not needed")

        override suspend fun clear() = error("Not needed")

        override suspend fun syncGuestCart(sessionId: String): AppResult<Unit> {
            lastSyncedSessionId = sessionId
            return syncResult
        }
    }
}
