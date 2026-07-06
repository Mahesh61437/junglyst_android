package com.junglyst.customer.sharedLogic.domain.repository

import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregator
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductDetail
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.model.Review

interface CatalogRepository {
    suspend fun getHomeAggregate(): AppResult<HomeAggregator>
    suspend fun listCategories(): AppResult<List<Category>>
    suspend fun listGrowers(featuredOnly: Boolean = false, page: Int = 1, pageSize: Int = 20): AppResult<PagedResult<GrowerSummary>>
    suspend fun getGrowerStorefront(slug: String): AppResult<GrowerStorefront>
    suspend fun listProducts(query: ProductQuery): AppResult<PagedResult<Product>>
    suspend fun getProductBySlug(slug: String): AppResult<ProductDetail>
    suspend fun listReviews(productId: String, page: Int, pageSize: Int): AppResult<PagedResult<Review>>
}
