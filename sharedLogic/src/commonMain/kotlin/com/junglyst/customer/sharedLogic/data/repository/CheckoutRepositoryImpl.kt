package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.data.remote.CheckoutApi
import com.junglyst.customer.sharedLogic.data.remote.dto.AddressRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RazorpayVerifyRequestDto
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.model.PaymentVerification
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.CheckoutRepository
import com.junglyst.customer.sharedLogic.mapper.toDomain

class CheckoutRepositoryImpl(
    private val api: CheckoutApi,
    private val sessionManager: SessionManager,
) : CheckoutRepository {

    private fun accessTokenOrNull(): String? = (sessionManager.readSession() as? SessionState.Authenticated)?.accessToken

    override suspend fun listAddresses(): AppResult<List<Address>> = safeApiCall {
        api.listAddresses(accessToken = accessTokenOrNull()).let {
            it.results.map { address -> address.toDomain()}
        }
    }

    override suspend fun createAddress(address: Address): AppResult<Address> = safeApiCall {
        api.createAddress(
            request = AddressRequestDto(
                fullName = address.name,
                phone = address.phone,
                line1 = address.line1,
                line2 = address.line2,
                city = address.city,
                state = address.state,
                pincode = address.pincode,
                isDefault = address.isDefault,
            ),
            accessToken = accessTokenOrNull(),
        ).toDomain()
    }

    override suspend fun updateAddress(address: Address): AppResult<Address> = safeApiCall {
        api.updateAddress(
            addressId = address.id,
            request = AddressRequestDto(
                fullName = address.name,
                phone = address.phone,
                line1 = address.line1,
                line2 = address.line2,
                city = address.city,
                state = address.state,
                pincode = address.pincode,
                isDefault = address.isDefault,
            ),
            accessToken = accessTokenOrNull(),
        ).toDomain()
    }

    override suspend fun deleteAddress(addressId: Int): AppResult<Unit> = safeApiCall {
        api.deleteAddress(addressId = addressId, accessToken = accessTokenOrNull())
        Unit
    }

    override suspend fun checkout(cartId: String, addressId: Int, pincode: String): AppResult<CheckoutQuote> = safeApiCall {
        api.checkout(
            request = CheckoutRequestDto(
                cartId = cartId,
                addressId = addressId,
                pincode = pincode,
            ),
            accessToken = accessTokenOrNull(),
        ).toDomain()
    }

    override suspend fun verifyRazorpayPayment(
        orderId: String,
        razorpayOrderId: String,
        razorpayPaymentId: String,
        razorpaySignature: String,
    ): AppResult<PaymentVerification> = safeApiCall {
        api.verifyRazorpay(
            request = RazorpayVerifyRequestDto(
                orderId = orderId,
                razorpayOrderId = razorpayOrderId,
                razorpayPaymentId = razorpayPaymentId,
                razorpaySignature = razorpaySignature,
            ),
            accessToken = accessTokenOrNull(),
        ).toDomain()
    }

    override suspend fun getPaymentStatus(orderNumber: String): AppResult<PaymentStatus> = safeApiCall {
        api.paymentStatus(orderNumber = orderNumber, accessToken = accessTokenOrNull()).toDomain()
    }
}
