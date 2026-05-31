package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PaymentVerification
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository

class VerifyRazorpayPaymentUseCase(
    private val checkoutRepository: CheckoutRepository,
) : UseCase<VerifyRazorpayPaymentUseCase.Params, PaymentVerification> {
    data class Params(
        val orderId: String,
        val razorpayOrderId: String,
        val razorpayPaymentId: String,
        val razorpaySignature: String,
    )

    override suspend fun invoke(params: Params): AppResult<PaymentVerification> =
        checkoutRepository.verifyRazorpayPayment(
            orderId = params.orderId,
            razorpayOrderId = params.razorpayOrderId,
            razorpayPaymentId = params.razorpayPaymentId,
            razorpaySignature = params.razorpaySignature,
        )
}
