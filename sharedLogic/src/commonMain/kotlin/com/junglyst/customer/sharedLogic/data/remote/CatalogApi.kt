package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class CatalogApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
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
}
