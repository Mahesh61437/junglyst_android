package com.junglyst.customer.sharedLogic.data

import com.junglyst.customer.sharedLogic.core.SecureStorage
import kotlin.random.Random

private const val KEY_GUEST_SESSION_ID = "guest.session_id"

class GuestSessionManager(
    private val secureStorage: SecureStorage,
) {
    fun getOrCreateSessionId(): String {
        val existing = secureStorage.getString(KEY_GUEST_SESSION_ID)
        if (!existing.isNullOrBlank()) return existing

        val generated = buildString {
            append("guest-")
            append(Random.nextLong(100000, 999999))
            append('-')
            append(Random.nextLong(100000, 999999))
        }
        secureStorage.putString(KEY_GUEST_SESSION_ID, generated)
        return generated
    }

    fun getSessionIdOrNull(): String? = secureStorage.getString(KEY_GUEST_SESSION_ID)

    fun clear() {
        secureStorage.remove(KEY_GUEST_SESSION_ID)
    }
}
