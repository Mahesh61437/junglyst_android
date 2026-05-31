package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class ListGrowersUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<ListGrowersUseCase.Params, PagedResult<GrowerSummary>> {

    data class Params(
        val featuredOnly: Boolean = false,
        val page: Int = 1,
        val pageSize: Int = 20,
    )

    override suspend fun invoke(params: Params): AppResult<PagedResult<GrowerSummary>> =
        catalogRepository.listGrowers(
            featuredOnly = params.featuredOnly,
            page = params.page,
            pageSize = params.pageSize,
        )
}
