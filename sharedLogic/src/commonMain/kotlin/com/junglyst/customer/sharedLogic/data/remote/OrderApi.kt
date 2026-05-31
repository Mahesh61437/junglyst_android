package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.OrderListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter

class OrderApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
    suspend fun listOrders(page: Int, pageSize: Int, accessToken: String?): OrderListResponseDto =
        httpClient.get("$baseUrl/orders/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            parameter("page", page)
            parameter("page_size", pageSize)
        }.body()
}
