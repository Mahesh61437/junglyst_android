package com.junglyst.customer.sharedLogic.core

sealed interface AppError {
    data class Network(val code: Int? = null, val message: String? = null) : AppError
    data class Unauthorized(val message: String = "Unauthorized") : AppError
    data class Validation(val fieldErrors: Map<String, List<String>>) : AppError
    data class Unknown(val cause: String? = null) : AppError
}
