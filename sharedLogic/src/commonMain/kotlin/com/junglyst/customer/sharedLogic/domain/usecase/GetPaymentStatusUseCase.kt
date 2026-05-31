package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class GetPaymentStatusUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<String, PaymentStatus> {
    override suspend fun invoke(params: String): AppResult<PaymentStatus> =
        checkoutRepository.getPaymentStatus(orderNumber = params)
}
