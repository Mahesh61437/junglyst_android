package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.model.PaymentVerification

interface CheckoutRepository {
    suspend fun listAddresses(): AppResult<List<Address>>
    suspend fun createAddress(address: Address): AppResult<Address>
    suspend fun updateAddress(address: Address): AppResult<Address>
    suspend fun deleteAddress(addressId: Int): AppResult<Unit>

    suspend fun checkout(cartId: String, addressId: Int, pincode: String): AppResult<CheckoutQuote>
    suspend fun verifyRazorpayPayment(
        orderId: String,
        razorpayOrderId: String,
        razorpayPaymentId: String,
        razorpaySignature: String,
    ): AppResult<PaymentVerification>

    suspend fun getPaymentStatus(orderNumber: String): AppResult<PaymentStatus>
}
