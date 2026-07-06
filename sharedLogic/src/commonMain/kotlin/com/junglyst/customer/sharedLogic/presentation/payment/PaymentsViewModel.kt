package com.junglyst.customer.sharedLogic.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.usecase.CheckoutUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.VerifyRazorpayPaymentUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PaymentUiState(
    val isLoading: Boolean = false,
    val checkout: CheckoutQuote? = null,
    val errorMessage: String? = null,
    val isPaymentVerified: Boolean = false,
)

data class PaymentLaunchRequest(
    val orderId: String,
    val orderNumber: String,
    val amountPaise: Int,
    val razorpayOrderId: String,
    val razorpayKeyId: String?,
    val email: String,
    val phone: String,
)

sealed interface PaymentGatewayResult {
    data class Success(val paymentId: String) : PaymentGatewayResult
    data class Failure(val message: String) : PaymentGatewayResult
}

class PaymentsViewModel(
    private val checkoutUseCase: CheckoutUseCase,
    private val verifyRazorpayPaymentUseCase: VerifyRazorpayPaymentUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    private val _launchRequest = MutableStateFlow<PaymentLaunchRequest?>(null)
    val launchRequest: StateFlow<PaymentLaunchRequest?> = _launchRequest.asStateFlow()

    fun startCheckout(cartId: String, addressId: Int, pincode: String) {
        if (_uiState.value.isLoading || _uiState.value.checkout != null) return
        viewModelScope.launch {
            _uiState.value = PaymentUiState(isLoading = true)
            when (
                val result = checkoutUseCase(
                    CheckoutUseCase.Params(
                        cartId = cartId,
                        addressId = addressId,
                        pincode = pincode,
                    )
                )
            ) {
                is AppResult.Success -> {
                    val checkout = result.value
                    _uiState.value = PaymentUiState(checkout = checkout)
                    buildLaunchRequest(checkout)
                }
                is AppResult.Failure -> {
                    _uiState.value = PaymentUiState(errorMessage = "Unable to start checkout")
                }
            }
        }
    }

    fun consumeLaunchRequest() {
        _launchRequest.value = null
    }

    fun onPaymentResult(result: PaymentGatewayResult) {
        val checkout = _uiState.value.checkout ?: return
        when (result) {
            is PaymentGatewayResult.Failure -> {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }
            is PaymentGatewayResult.Success -> {
                verifyPayment(
                    orderId = checkout.order.id,
                    razorpayOrderId = checkout.razorpayOrderId,
                    paymentId = result.paymentId,
                )
            }
        }
    }

    private fun buildLaunchRequest(checkout: CheckoutQuote) {
        if (checkout.gateway.lowercase() != "razorpay") {
            _uiState.value = _uiState.value.copy(errorMessage = "Unsupported payment gateway")
            return
        }
        val razorpayOrderId = checkout.razorpayOrderId
        if (razorpayOrderId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Missing Razorpay order id")
            return
        }
        val shipping = checkout.order.shippingAddress
        _launchRequest.value = PaymentLaunchRequest(
            orderId = checkout.order.id,
            orderNumber = checkout.order.orderNumber,
            amountPaise = (checkout.amount * 100).toInt(),
            razorpayOrderId = razorpayOrderId,
            razorpayKeyId = checkout.razorpayKeyId,
            email = shipping.email,
            phone = shipping.phone,
        )
    }

    private fun verifyPayment(orderId: String, razorpayOrderId: String?, paymentId: String) {
        if (razorpayOrderId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Missing Razorpay order id")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (
                val verify = verifyRazorpayPaymentUseCase(
                    VerifyRazorpayPaymentUseCase.Params(
                        orderId = orderId,
                        razorpayOrderId = razorpayOrderId,
                        razorpayPaymentId = paymentId,
                        razorpaySignature = "",
                    )
                )
            ) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isPaymentVerified = verify.value.verified,
                        errorMessage = if (verify.value.verified) null else verify.value.message,
                    )
                }
                is AppResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Payment verification failed",
                    )
                }
            }
        }
    }
}
