package com.junglyst.customer.sharedLogic.data

import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.domain.model.SessionState

private const val KEY_ACCESS_TOKEN = "auth.access_token"
private const val KEY_REFRESH_TOKEN = "auth.refresh_token"

class SessionManager(
    private val secureStorage: SecureStorage,
) {
    fun readSession(): SessionState {
        val access = secureStorage.getString(KEY_ACCESS_TOKEN)
        val refresh = secureStorage.getString(KEY_REFRESH_TOKEN)

        return if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
            SessionState.Guest
        } else {
            SessionState.Authenticated(accessToken = access, refreshToken = refresh)
        }
    }

    fun saveSession(state: SessionState.Authenticated) {
        secureStorage.putString(KEY_ACCESS_TOKEN, state.accessToken)
        secureStorage.putString(KEY_REFRESH_TOKEN, state.refreshToken)
    }

    fun clearSession() {
        secureStorage.remove(KEY_ACCESS_TOKEN)
        secureStorage.remove(KEY_REFRESH_TOKEN)
    }
}
