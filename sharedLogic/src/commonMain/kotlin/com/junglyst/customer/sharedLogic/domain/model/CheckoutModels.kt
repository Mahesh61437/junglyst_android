package com.junglyst.customer.sharedLogic.domain.model

data class Address(
    val id: Int,
    val name: String,
    val phone: String,
    val line1: String,
    val line2: String?,
    val city: String,
    val state: String,
    val pincode: String,
    val isDefault: Boolean,
)

data class CheckoutQuote(
    val gateway: String,
    val order: CheckoutOrder,
    val razorpayOrderId: String?,
    val razorpayKeyId: String?,
    val amount: Double,
    val currency: String,
)

data class CheckoutOrder(
    val id: String,
    val orderNumber: String,
    val totalQuantity: Int,
    val totalAmount: String,
    val isPaid: Boolean,
    val shippingAddress: CheckoutShippingAddress,
    val subtotal: String,
    val shippingFee: String,
    val items: List<CheckoutOrderItem>,
)

data class CheckoutShippingAddress(
    val fullName: String,
    val phone: String,
    val email: String,
    val addressLine1: String,
    val addressLine2: String,
    val city: String,
    val state: String,
    val pincode: String,
    val country: String,
)

data class CheckoutOrderItem(
    val id: Int,
    val productName: String,
    val variantName: String,
    val unitPrice: String,
    val quantity: Int,
    val productImage: String?,
)

data class PaymentVerification(
    val verified: Boolean,
    val message: String,
)

data class PaymentStatus(
    val orderNumber: String,
    val status: String,
    val paymentStatus: String,
)
