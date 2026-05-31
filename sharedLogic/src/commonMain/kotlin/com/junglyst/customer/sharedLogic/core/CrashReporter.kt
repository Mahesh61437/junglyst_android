package com.junglyst.customer.sharedLogic.core

interface CrashReporter {
    fun record(throwable: Throwable, metadata: Map<String, String> = emptyMap())
}
