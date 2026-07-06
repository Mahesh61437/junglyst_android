package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class CheckoutUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<CheckoutUseCase.Params, CheckoutQuote> {
    data class Params(
        val cartId: String,
        val addressId: Int,
        val pincode: String,
    )

    override suspend fun invoke(params: Params): AppResult<CheckoutQuote> =
        checkoutRepository.checkout(
            cartId = params.cartId,
            addressId = params.addressId,
            pincode = params.pincode,
        )
}
