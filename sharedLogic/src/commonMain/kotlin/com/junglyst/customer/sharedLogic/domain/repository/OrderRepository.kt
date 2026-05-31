package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary

interface OrderRepository {
    suspend fun listOrders(page: Int = 1, pageSize: Int = 20): AppResult<List<OrderSummary>>
}
