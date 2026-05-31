package com.junglyst.customer.sharedLogic.domain.model

data class Cart(
    val items: List<CartItem>,
    val subtotal: String,
    val shipping: String,
    val total: String,
)

data class CartItem(
    val id: Int,
    val productId: String,
    val name: String,
    val quantity: Int,
    val unitPrice: String,
    val totalPrice: String,
)
