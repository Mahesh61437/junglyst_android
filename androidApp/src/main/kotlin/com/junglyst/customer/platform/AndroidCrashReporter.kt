package com.junglyst.customer.platform

import android.util.Log
import com.junglyst.customer.sharedLogic.core.CrashReporter

class AndroidCrashReporter : CrashReporter {
    override fun breadcrumb(event: String, metadata: Map<String, String>) {
        Log.i("CrashReporter", "breadcrumb=$event metadata=$metadata")
    }

    override fun record(throwable: Throwable, metadata: Map<String, String>) {
        Log.e("CrashReporter", "metadata=$metadata", throwable)
    }
}
