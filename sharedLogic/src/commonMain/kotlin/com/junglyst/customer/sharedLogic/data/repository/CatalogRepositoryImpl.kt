package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.remote.CatalogApi
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository
import com.junglyst.customer.sharedLogic.mapper.toDomain

class CatalogRepositoryImpl(
    private val api: CatalogApi,
) : CatalogRepository {
    override suspend fun listProducts(query: ProductQuery): AppResult<PagedResult<Product>> = safeApiCall {
        val response = api.listProducts(
            query = query.query,
            page = query.page,
            pageSize = query.pageSize,
            filters = query.filters,
            sort = query.sort,
        )
        PagedResult(
            items = response.results.map { it.toDomain() },
            page = query.page,
            pageSize = query.pageSize,
            totalCount = response.count,
            hasNextPage = response.next != null,
        )
    }

    override suspend fun getProductBySlug(slug: String): AppResult<Product> = safeApiCall {
        api.getProductBySlug(slug).toDomain()
    }
}
