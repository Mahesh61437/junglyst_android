package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.repository.CartRepository

class GetCartUseCase(
    private val cartRepository: CartRepository,
) : UseCase<GetCartUseCase.Params, Cart> {

    data class Params(
        val sessionId: String? = null,
    )

    override suspend fun invoke(params: Params): AppResult<Cart> {
        return cartRepository.getCart(params.sessionId)
    }

    suspend fun addItemToCart(sessionId: String?, variantId: String, quantity: Int): AppResult<Cart> {
        return cartRepository.addItem(variantId, quantity, sessionId)
    }

}
