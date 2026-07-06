package com.junglyst.customer.sharedLogic.data.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.core.safeApiCall
import com.junglyst.customer.sharedLogic.data.remote.CatalogApi
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregator
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductDetail
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.model.Review
import com.junglyst.customer.sharedLogic.domain.repository.CatalogRepository
import com.junglyst.customer.sharedLogic.mapper.toDomain

class CatalogRepositoryImpl(
    private val api: CatalogApi,
) : CatalogRepository {
    override suspend fun getHomeAggregate(): AppResult<HomeAggregator> = safeApiCall {
        api.getHomeAggregate().toDomain()
    }

    override suspend fun listCategories(): AppResult<List<Category>> = safeApiCall {
        api.listCategories().map { it.toDomain() }
    }

    override suspend fun listGrowers(featuredOnly: Boolean, page: Int, pageSize: Int): AppResult<PagedResult<GrowerSummary>> = safeApiCall {
        val response = api.listGrowers(
            featuredOnly = featuredOnly,
            page = page,
            pageSize = pageSize,
        )
        PagedResult(
            items = response.results.map { it.toDomain() },
            page = page,
            pageSize = pageSize,
            totalCount = response.count,
            hasNextPage = response.next != null,
        )
    }

    override suspend fun getGrowerStorefront(slug: String): AppResult<GrowerStorefront> = safeApiCall {
        api.getGrowerStorefront(slug).toDomain()
    }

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

    override suspend fun getProductBySlug(slug: String): AppResult<ProductDetail> = safeApiCall {
        api.getProductBySlug(slug).toDomain()
    }

    override suspend fun listReviews(productId: String, page: Int, pageSize: Int): AppResult<PagedResult<Review>> = safeApiCall {
        val response = api.listReviews(
            productId = productId,
            page = page,
            pageSize = pageSize,
        )
        PagedResult(
            items = response.results.map { it.toDomain() },
            page = page,
            pageSize = pageSize,
            totalCount = response.count,
            hasNextPage = response.next != null,
        )
    }
}
