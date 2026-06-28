package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.CategoryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerListResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerStorefrontDto
import com.junglyst.customer.sharedLogic.data.remote.dto.HomeAggregatorV2Dto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ReviewListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class CatalogApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
    suspend fun getHomeAggregate(): HomeAggregatorV2Dto =
        httpClient.get("$baseUrl/core/home/").body()

    suspend fun listCategories(): List<CategoryDto> =
        httpClient.get("$baseUrl/core/categories/").body()

    suspend fun listGrowers(
        featuredOnly: Boolean,
        page: Int,
        pageSize: Int,
    ): GrowerListResponseDto = httpClient.get("$baseUrl/sellers/") {
        if (featuredOnly) parameter("featured", true)
        parameter("page", page)
        parameter("page_size", pageSize)
    }.body()

    suspend fun getGrowerStorefront(slug: String): GrowerStorefrontDto =
        httpClient.get("$baseUrl/sellers/store/$slug/").body()

    suspend fun listProducts(
        query: String,
        page: Int,
        pageSize: Int,
        filters: Map<String, String>,
        sort: String?,
    ): ProductListResponseDto = httpClient.get("$baseUrl/core/products/") {
        parameter("search", query)
        parameter("page", page)
        parameter("page_size", pageSize)
        sort?.let { parameter("sort", it) }
        filters.forEach { (key, value) -> parameter(key, value) }
    }.body()

    suspend fun getProductBySlug(slug: String): ProductListItemDto =
        httpClient.get("$baseUrl/core/products/$slug/").body()

    suspend fun listReviews(
        productId: String,
        page: Int,
        pageSize: Int,
    ): ReviewListResponseDto = httpClient.get("$baseUrl/core/reviews/") {
        parameter("product", productId)
        parameter("page", page)
        parameter("page_size", pageSize)
    }.body()
}
