package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregator
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class GetHomeAggregateUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<Unit, HomeAggregator> {
    override suspend fun invoke(params: Unit): AppResult<HomeAggregator> =
        catalogRepository.getHomeAggregate()
}
