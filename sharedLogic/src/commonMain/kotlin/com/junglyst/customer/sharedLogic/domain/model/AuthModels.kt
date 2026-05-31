package com.junglyst.customer.sharedLogic.domain.model

data class UserProfile(
    val id: String,
    val email: String,
    val username: String,
    val fullName: String?,
    val role: String?,
)

data class LoginPayload(
    val email: String,
    val password: String,
)

data class RegisterPayload(
    val email: String,
    val username: String,
    val password: String,
)
