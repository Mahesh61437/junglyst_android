package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Review
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class ListReviewsUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<ListReviewsUseCase.Params, PagedResult<Review>> {

    data class Params(
        val productId: String,
        val page: Int,
        val pageSize: Int = 20,
    )

    override suspend fun invoke(params: Params): AppResult<PagedResult<Review>> =
        catalogRepository.listReviews(
            productId = params.productId,
            page = params.page,
            pageSize = params.pageSize,
        )
}
