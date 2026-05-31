package com.junglyst.customer.sharedLogic.domain.usecase

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository

class ListProductsUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase<ProductQuery, PagedResult<Product>> {
    override suspend fun invoke(params: ProductQuery): AppResult<PagedResult<Product>> {
        return catalogRepository.listProducts(params)
    }
}
