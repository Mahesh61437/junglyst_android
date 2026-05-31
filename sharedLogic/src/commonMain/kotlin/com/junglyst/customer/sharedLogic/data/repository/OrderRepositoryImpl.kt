package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.data.remote.OrderApi
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary
import com.junglyst.customer.sharedLogic.domain.model.SessionState
import com.junglyst.customer.sharedLogic.domain.repository.OrderRepository
import com.junglyst.customer.sharedLogic.mapper.toDomain

class OrderRepositoryImpl(
    private val api: OrderApi,
    private val sessionManager: SessionManager,
) : OrderRepository {
    private fun accessTokenOrNull(): String? = (sessionManager.readSession() as? SessionState.Authenticated)?.accessToken

    override suspend fun listOrders(page: Int, pageSize: Int): AppResult<List<OrderSummary>> = safeApiCall {
        api.listOrders(page = page, pageSize = pageSize, accessToken = accessTokenOrNull()).results.map { it.toDomain() }
    }
}
