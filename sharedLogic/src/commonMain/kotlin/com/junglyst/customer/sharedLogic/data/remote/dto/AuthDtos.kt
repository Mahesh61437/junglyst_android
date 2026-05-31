package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val username: String,
    val password: String,
)

@Serializable
data class RefreshRequestDto(
    val refresh: String,
)

@Serializable
data class ForgotPasswordRequestDto(
    val email: String,
)

@Serializable
data class ResetPasswordRequestDto(
    val email: String,
    val otp: String,
    @SerialName("new_password") val newPassword: String,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String,
    val username: String,
    @SerialName("full_name") val fullName: String? = null,
    val role: String? = null,
)

@Serializable
data class LoginResponseDto(
    val access: String,
    val refresh: String,
    val user: AuthUserDto,
)

@Serializable
data class RefreshResponseDto(
    val access: String,
    val refresh: String? = null,
)

@Serializable
data class MessageResponseDto(
    val message: String? = null,
)
