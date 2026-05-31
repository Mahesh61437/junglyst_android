package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery

interface CatalogRepository {
    suspend fun listProducts(query: ProductQuery): AppResult<PagedResult<Product>>
    suspend fun getProductBySlug(slug: String): AppResult<Product>
}
