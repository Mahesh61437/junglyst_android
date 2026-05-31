package com.junglyst.customer.sharedLogic.core

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (exception: ClientRequestException) {
    AppResult.Failure(exception.toAppError())
} catch (exception: ServerResponseException) {
    AppResult.Failure(AppError.Network(exception.response.status.value, exception.message))
} catch (exception: RedirectResponseException) {
    AppResult.Failure(AppError.Network(exception.response.status.value, exception.message))
} catch (exception: ResponseException) {
    AppResult.Failure(AppError.Network(exception.response.status.value, exception.message))
} catch (exception: Throwable) {
    AppResult.Failure(AppError.Unknown(exception.message))
}

private suspend fun ClientRequestException.toAppError(): AppError {
    if (response.status.value == 401) {
        return AppError.Unauthorized()
    }

    val rawBody = response.bodyAsText()
    val parsed = runCatching { AppJson.parseToJsonElement(rawBody) }.getOrNull()

    if (parsed is JsonObject) {
        val errors = parsed.entries.mapNotNull { (key, value) ->
            if (key == "detail") return@mapNotNull null
            val messages = when {
                value is JsonPrimitive && value.booleanOrNull != null -> listOf(value.toString())
                value is JsonPrimitive -> listOf(value.content)
                value is JsonObject -> value.values.map { it.toString() }
                else -> value.jsonArray.map { it.jsonPrimitive.content }
            }
            key to messages
        }.toMap()

        if (errors.isNotEmpty()) {
            return AppError.Validation(errors)
        }

        val detail = parsed["detail"]?.jsonPrimitive?.content
        if (detail != null) {
            return AppError.Network(response.status.value, detail)
        }
    }

    return AppError.Network(response.status.value, rawBody.ifBlank { message })
}
