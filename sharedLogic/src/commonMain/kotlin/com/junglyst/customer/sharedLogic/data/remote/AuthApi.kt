package com.junglyst.customer.sharedLogic.data.remote

import com.junglyst.customer.sharedLogic.data.remote.dto.ForgotPasswordRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.LoginRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.LoginResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.MessageResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RefreshRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RefreshResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.RegisterRequestDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ResetPasswordRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) {
    suspend fun login(request: LoginRequestDto): LoginResponseDto =
        httpClient.post("$baseUrl/core/login/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun register(request: RegisterRequestDto): MessageResponseDto =
        httpClient.post("$baseUrl/core/register/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun refresh(request: RefreshRequestDto): RefreshResponseDto =
        httpClient.post("$baseUrl/core/refresh/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun forgotPassword(request: ForgotPasswordRequestDto): MessageResponseDto =
        httpClient.post("$baseUrl/core/forgot-password/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun resetPassword(request: ResetPasswordRequestDto): MessageResponseDto =
        httpClient.post("$baseUrl/core/reset-password/") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
}
