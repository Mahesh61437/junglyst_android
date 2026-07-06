package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Cart

interface CartRepository {
    suspend fun getCart(sessionId: String? = null): AppResult<Cart>
    suspend fun addItem(variantId: String, quantity: Int, sessionId: String? = null): AppResult<Cart>
    suspend fun updateItem(itemId: Int, quantity: Int): AppResult<Cart>
    suspend fun removeItem(productId: String, sessionId: String? = null): AppResult<Cart>
    suspend fun clear(): AppResult<Unit>
    suspend fun syncGuestCart(sessionId: String): AppResult<Unit>
}
