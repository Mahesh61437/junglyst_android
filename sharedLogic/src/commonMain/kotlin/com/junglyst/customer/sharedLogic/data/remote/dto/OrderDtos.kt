package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderSummaryDto(
    val id: String,
    @SerialName("order_number") val orderNumber: String,
    val status: String,
    val total: String,
)

@Serializable
data class OrderListResponseDto(
    val results: List<OrderSummaryDto> = emptyList(),
)
