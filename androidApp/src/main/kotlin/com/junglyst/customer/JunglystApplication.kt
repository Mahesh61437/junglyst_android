package com.junglyst.customer

import android.app.Application
import com.junglyst.customer.platform.AndroidAnalyticsTracker
import com.junglyst.customer.platform.AndroidAppLogger
import com.junglyst.customer.platform.AndroidCrashReporter
import com.junglyst.customer.platform.AndroidSecureStorage
import com.junglyst.customer.sharedLogic.di.sharedModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JunglystApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@JunglystApplication)
            modules(
                sharedModules(
                    appLogger = AndroidAppLogger(),
                    analyticsTracker = AndroidAnalyticsTracker(),
                    crashReporter = AndroidCrashReporter(),
                    secureStorage = AndroidSecureStorage(this@JunglystApplication),
                )
            )
        }
    }
}
