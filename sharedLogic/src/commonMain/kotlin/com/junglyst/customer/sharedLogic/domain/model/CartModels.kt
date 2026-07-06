package com.junglyst.customer.sharedLogic.domain.model

data class Cart(
    val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val shipping: Double,
    val total: Double,
)

data class CartItem(
    val id: Int,
    val productId: String,
    val variantId: String,
    val name: String,
    val variantName: String?,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val imageUrl: String?,
)
