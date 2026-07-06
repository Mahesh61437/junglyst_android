package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class AddressListResponseDto(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<AddressDto> = emptyList(),
)
@Serializable
data class AddressDto(
    val id: Int,
    @SerialName("full_name") val fullName: String,
    val phone: String,
    @SerialName("address_line1") val line1: String,
    @SerialName("address_line2") val line2: String? = null,
    @SerialName("email") val email: String,
    val city: String,
    val state: String,
    val pincode: String,
    @SerialName("is_default") val isDefault: Boolean = false,
)

@Serializable
data class AddressRequestDto(
    @SerialName("full_name") val fullName: String,
    val phone: String,
    @SerialName("address_line1") val line1: String,
    @SerialName("address_line2") val line2: String? = null,
    val city: String,
    val state: String,
    val pincode: String,
    @SerialName("is_default") val isDefault: Boolean = false,
    @SerialName("email") val email: String = "admin@junglyst.com"
)

@Serializable
data class CheckoutRequestDto(
    @SerialName("cart_id") val cartId: String,
    @SerialName("address_id") val addressId: Int,
    val pincode: String,
    @SerialName("guest_info") val guestInfo: GuestInfoDto? = null,
)

@Serializable
data class CheckoutResponseDto(
    val gateway: String,
    val order: CheckoutOrderDto,
    @SerialName("razorpay_order_id") val razorpayOrderId: String? = null,
    @SerialName("razorpay_key_id") val razorpayKeyId: String? = null,
    val amount: Double,
    val currency: String,
)

@Serializable
data class GuestInfoDto(
    val email: String,
    val phone: String,
    val address: String,
)

@Serializable
data class CheckoutOrderDto(
    val id: String,
    @SerialName("order_number") val orderNumber: String,
    @SerialName("total_quantity") val totalQuantity: Int,
    @SerialName("total_amount") val totalAmount: String,
    @SerialName("is_paid") val isPaid: Boolean,
    @SerialName("shipping_address") val shippingAddress: CheckoutShippingAddressDto,
    val subtotal: String,
    @SerialName("shipping_fee") val shippingFee: String,
    val items: List<CheckoutOrderItemDto>,
)

@Serializable
data class CheckoutShippingAddressDto(
    @SerialName("full_name") val fullName: String,
    val phone: String,
    val email: String,
    @SerialName("address_line1") val addressLine1: String,
    @SerialName("address_line2") val addressLine2: String,
    val city: String,
    val state: String,
    val pincode: String,
    val country: String,
)

@Serializable
data class CheckoutOrderItemDto(
    val id: Int,
    @SerialName("product_name") val productName: String,
    @SerialName("variant_name") val variantName: String,
    @SerialName("unit_price") val unitPrice: String,
    val quantity: Int,
    @SerialName("product_image") val productImage: String? = null,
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
