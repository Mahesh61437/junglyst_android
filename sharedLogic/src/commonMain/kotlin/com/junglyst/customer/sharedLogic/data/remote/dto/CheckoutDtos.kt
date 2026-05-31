package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddressDto(
    val id: Int,
    @SerialName("full_name") val fullName: String,
    val phone: String,
    @SerialName("line_1") val line1: String,
    @SerialName("line_2") val line2: String? = null,
    val city: String,
    val state: String,
    val pincode: String,
    @SerialName("is_default") val isDefault: Boolean = false,
)

@Serializable
data class AddressRequestDto(
    @SerialName("full_name") val fullName: String,
    val phone: String,
    @SerialName("line_1") val line1: String,
    @SerialName("line_2") val line2: String? = null,
    val city: String,
    val state: String,
    val pincode: String,
    @SerialName("is_default") val isDefault: Boolean = false,
)

@Serializable
data class CheckoutRequestDto(
    @SerialName("address_id") val addressId: Int,
    @SerialName("payment_method") val paymentMethod: String,
)

@Serializable
data class CheckoutResponseDto(
    @SerialName("order_id") val orderId: String,
    @SerialName("order_number") val orderNumber: String,
    @SerialName("total_amount") val totalAmount: String,
    @SerialName("amount_paise") val amountPaise: Int,
    @SerialName("gateway_order_id") val gatewayOrderId: String? = null,
)

@Serializable
data class RazorpayVerifyRequestDto(
    @SerialName("order_id") val orderId: String,
    @SerialName("razorpay_order_id") val razorpayOrderId: String,
    @SerialName("razorpay_payment_id") val razorpayPaymentId: String,
    @SerialName("razorpay_signature") val razorpaySignature: String,
)

@Serializable
data class PaymentVerifyResponseDto(
    val verified: Boolean,
    val message: String,
)

@Serializable
data class PaymentStatusResponseDto(
    @SerialName("order_number") val orderNumber: String,
    val status: String,
    @SerialName("payment_status") val paymentStatus: String,
)
