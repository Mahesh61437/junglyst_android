package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.AddItemRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.MessageResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RemoveItemRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.UpdateItemRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class CartApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
    suspend fun getCart(sessionId: String?, accessToken: String?): CartResponseDto = httpClient.get("$baseUrl/cart/") {
        accessToken?.let { header("Authorization", "Bearer $it") }
        sessionId?.let { parameter("session_id", it) }
    }.body()

    suspend fun addItem(variantId: String, quantity: Int, sessionId: String?, accessToken: String?): CartResponseDto =
        httpClient.post("$baseUrl/cart/add_item/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
           // sessionId?.let { parameter("session_id", it) }
            contentType(ContentType.Application.Json)
            setBody(AddItemRequestDto(variantId, quantity))
        }.body()

    suspend fun updateItem(itemId: Int, quantity: Int, accessToken: String?): CartResponseDto =
        httpClient.patch("$baseUrl/cart/$itemId/update_item/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            contentType(ContentType.Application.Json)
            setBody(UpdateItemRequestDto(quantity))
        }.body()

    suspend fun removeItem(productId: String, sessionId: String?, accessToken: String?): CartResponseDto =
        httpClient.post("$baseUrl/cart/remove_item/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            sessionId?.let { parameter("session_id", it) }
            contentType(ContentType.Application.Json)
            setBody(RemoveItemRequestDto(productId))
        }.body()

    suspend fun clear(accessToken: String?): MessageResponseDto = httpClient.post("$baseUrl/cart/clear/") {
        accessToken?.let { header("Authorization", "Bearer $it") }
        contentType(ContentType.Application.Json)
    }.body()

    suspend fun syncGuestCart(sessionId: String, accessToken: String?): MessageResponseDto =
        httpClient.post("$baseUrl/core/sync-cart/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            parameter("session_id", sessionId)
            contentType(ContentType.Application.Json)
        }.body()
}
