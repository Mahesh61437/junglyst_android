package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult

interface CartRepository {
    suspend fun syncGuestCart(sessionId: String): AppResult<Unit>
}
