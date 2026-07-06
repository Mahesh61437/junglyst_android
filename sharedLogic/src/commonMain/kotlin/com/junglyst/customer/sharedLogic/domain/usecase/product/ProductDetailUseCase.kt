package com.junglyst.customer.sharedLogic.domain.usecase.product

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.ProductDetail
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository
import com.junglyst.customer.sharedLogic.domain.usecase.UseCase

class ProductDetailUseCase(
    private val catalogRepository: CatalogRepository
) : UseCase<ProductDetailUseCase.Params, ProductDetail> {

    data class Params(
        val productId: String
    )
    override suspend fun invoke(params: Params): AppResult<ProductDetail> {
        return catalogRepository.getProductBySlug(params.productId)
    }
}