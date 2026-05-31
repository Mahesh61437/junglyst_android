package com.junglyst.customer.sharedLogic.network

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.HttpClientEngineConfig

expect fun platformHttpClientEngineFactory(): HttpClientEngineFactory<HttpClientEngineConfig>
