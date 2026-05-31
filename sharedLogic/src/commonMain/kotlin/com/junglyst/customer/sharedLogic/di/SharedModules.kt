package com.junglyst.customer.sharedLogic.di

import com.junglyst.customer.sharedLogic.core.AnalyticsTracker
import com.junglyst.customer.sharedLogic.core.AppLogger
import com.junglyst.customer.sharedLogic.core.CrashReporter
import com.junglyst.customer.sharedLogic.core.DefaultDispatchersProvider
import com.junglyst.customer.sharedLogic.core.DispatchersProvider
import com.junglyst.customer.sharedLogic.core.SecureStorage
import com.junglyst.customer.sharedLogic.data.SessionManager
import com.junglyst.customer.sharedLogic.network.HttpClientFactory
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module

fun sharedModules(
    appLogger: AppLogger,
    analyticsTracker: AnalyticsTracker,
    crashReporter: CrashReporter,
    secureStorage: SecureStorage,
): List<Module> = listOf(
    module {
        single<AppLogger> { appLogger }
        single<AnalyticsTracker> { analyticsTracker }
        single<CrashReporter> { crashReporter }
        single<SecureStorage> { secureStorage }
        single<DispatchersProvider> { DefaultDispatchersProvider() }
        single { SessionManager(get()) }
        single { HttpClientFactory(get()) }
        single<HttpClient> { get<HttpClientFactory>().create() }
    }
)
