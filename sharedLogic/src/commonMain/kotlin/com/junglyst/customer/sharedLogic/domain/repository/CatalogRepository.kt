package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.PagedResult

interface CatalogRepository {
    suspend fun searchProducts(
        query: String,
        page: Int,
        pageSize: Int,
        filters: Map<String, String> = emptyMap(),
    ): AppResult<PagedResult<ProductSummary>>
}

data class ProductSummary(
    val id: String,
    val name: String,
    val price: String,
    val thumbnailUrl: String?,
)
