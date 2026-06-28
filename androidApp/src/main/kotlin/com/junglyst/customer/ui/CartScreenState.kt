package com.junglyst.customer.ui

data class CartScreenState(
    val cartId: String = "",
    val items: List<CartUiItem> = emptyList(),
    val subtotal: Double = 0.0,
    val shippingFee: Double = 240.0,
    val gst: Double = 0.0,
    val totalAmount: Double = 0.0
)

data class CartUiItem(
    val id: Int,
    val productName: String,
    val variantName: String,
    val imageUrl: String,
    val price: Double,
    val quantity: Int,
    val sellerStoreName: String
)