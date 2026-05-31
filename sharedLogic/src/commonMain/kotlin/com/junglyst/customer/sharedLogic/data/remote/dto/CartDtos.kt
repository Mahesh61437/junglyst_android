package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CartItemDto(
    val id: Int,
    @SerialName("product_id") val productId: String,
    val name: String,
    val quantity: Int,
    @SerialName("unit_price") val unitPrice: String,
    @SerialName("total_price") val totalPrice: String,
)

@Serializable
data class CartResponseDto(
    val items: List<CartItemDto> = emptyList(),
    val subtotal: String,
    val shipping: String,
    val total: String,
)

@Serializable
data class AddItemRequestDto(
    @SerialName("product_id") val productId: String,
    val quantity: Int,
)

@Serializable
data class UpdateItemRequestDto(
    val quantity: Int,
)

@Serializable
data class RemoveItemRequestDto(
    @SerialName("product_id") val productId: String,
)
