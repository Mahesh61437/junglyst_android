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
    val orderId: String,
    val orderNumber: String,
    val totalAmount: String,
    val payableAmountPaise: Int,
    val razorpayOrderId: String?,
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
