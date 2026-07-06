package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.AddressDto
import com.junglyst.customer.sharedLogic.data.remote.dto.AddressListResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.AddressRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.MessageResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentStatusResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentVerifyResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RazorpayVerifyRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class CheckoutApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
    suspend fun listAddresses(accessToken: String?): AddressListResponseDto = httpClient.get("$baseUrl/shipping/addresses/") {
        accessToken?.let { header("Authorization", "Bearer $it") }
    }.body()

    suspend fun createAddress(request: AddressRequestDto, accessToken: String?): AddressDto =
        httpClient.post("$baseUrl/shipping/addresses/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun updateAddress(addressId: Int, request: AddressRequestDto, accessToken: String?): AddressDto =
        httpClient.patch("$baseUrl/addresses/$addressId/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun deleteAddress(addressId: Int, accessToken: String?): MessageResponseDto =
        httpClient.delete("$baseUrl/addresses/$addressId/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
        }.body()

    suspend fun checkout(request: CheckoutRequestDto, accessToken: String?): CheckoutResponseDto =
        httpClient.post("$baseUrl/orders/checkout/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun verifyRazorpay(request: RazorpayVerifyRequestDto, accessToken: String?): PaymentVerifyResponseDto =
        httpClient.post("$baseUrl/orders/checkout/verify/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun paymentStatus(orderNumber: String, accessToken: String?): PaymentStatusResponseDto =
        httpClient.get("$baseUrl/orders/payment-status/") {
            accessToken?.let { header("Authorization", "Bearer $it") }
            parameter("order_number", orderNumber)
        }.body()
}
