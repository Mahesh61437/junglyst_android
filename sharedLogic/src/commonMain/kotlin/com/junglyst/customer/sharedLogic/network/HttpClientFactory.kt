package com.junglyst.customer.sharedLogic.network

import com.junglyst.customer.sharedLogic.core.AppJson
import com.junglyst.customer.sharedLogic.core.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json

class HttpClientFactory(
    private val logger: AppLogger,
) {
    fun create(): HttpClient = HttpClient(platformHttpClientEngineFactory()) {
        install(ContentNegotiation) {
            json(AppJson)
        }
        install(Logging) {
            level = LogLevel.BODY
            logger = object : Logger {
                override fun log(message: String) {
                    this@HttpClientFactory.logger.debug("Ktor: $message")
                }
            }
        }
    }
}
