package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregate
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class GetHomeAggregateUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<Unit, HomeAggregate> {
    override suspend fun invoke(params: Unit): AppResult<HomeAggregate> =
        catalogRepository.getHomeAggregate()
}
