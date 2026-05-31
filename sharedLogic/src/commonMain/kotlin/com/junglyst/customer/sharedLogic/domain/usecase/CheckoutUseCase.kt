package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class CheckoutUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<CheckoutUseCase.Params, CheckoutQuote> {
    data class Params(
        val addressId: Int,
        val paymentMethod: String,
    )

    override suspend fun invoke(params: Params): AppResult<CheckoutQuote> =
        checkoutRepository.checkout(addressId = params.addressId, paymentMethod = params.paymentMethod)
}
