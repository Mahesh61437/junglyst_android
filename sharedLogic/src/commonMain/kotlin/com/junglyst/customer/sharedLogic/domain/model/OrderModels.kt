package com.junglyst.customer.sharedLogic.domain.model

data class OrderSummary(
    val id: String,
    val orderNumber: String,
    val status: String,
    val total: String,
)
