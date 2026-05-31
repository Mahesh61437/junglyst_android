package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.data.remote.CartApi
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.repository.CartRepository
import com.junglyst.customer.sharedLogic.mapper.toDomain

class CartRepositoryImpl(
    private val api: CartApi,
    private val sessionManager: SessionManager,
) : CartRepository {
    private fun accessTokenOrNull(): String? = (sessionManager.readSession() as? SessionState.Authenticated)?.accessToken

    override suspend fun getCart(sessionId: String?): AppResult<Cart> = safeApiCall {
        api.getCart(sessionId = sessionId, accessToken = accessTokenOrNull()).toDomain()
    }

    override suspend fun addItem(productId: String, quantity: Int, sessionId: String?): AppResult<Cart> = safeApiCall {
        api.addItem(productId = productId, quantity = quantity, sessionId = sessionId, accessToken = accessTokenOrNull()).toDomain()
    }

    override suspend fun updateItem(itemId: Int, quantity: Int): AppResult<Cart> = safeApiCall {
        api.updateItem(itemId = itemId, quantity = quantity, accessToken = accessTokenOrNull()).toDomain()
    }

    override suspend fun removeItem(productId: String, sessionId: String?): AppResult<Cart> = safeApiCall {
        api.removeItem(productId = productId, sessionId = sessionId, accessToken = accessTokenOrNull()).toDomain()
    }

    override suspend fun clear(): AppResult<Unit> = safeApiCall {
        api.clear(accessToken = accessTokenOrNull())
        Unit
    }

    override suspend fun syncGuestCart(sessionId: String): AppResult<Unit> = safeApiCall {
        api.syncGuestCart(sessionId = sessionId, accessToken = accessTokenOrNull())
        Unit
    }
}
