package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary
import com.junglyst.customer.sharedLogic.domain.repository.OrderRepository

class ListOrdersUseCase(
    private val orderRepository: OrderRepository,
) : UseCase<ListOrdersUseCase.Params, List<OrderSummary>> {

    data class Params(
        val page: Int = 1,
        val pageSize: Int = 20,
    )

    override suspend fun invoke(params: Params): AppResult<List<OrderSummary>> {
        return orderRepository.listOrders(page = params.page, pageSize = params.pageSize)
    }
}
