package com.junglyst.customer.sharedLogic.core

interface CrashReporter {
    fun breadcrumb(event: String, metadata: Map<String, String> = emptyMap())
    fun record(throwable: Throwable, metadata: Map<String, String> = emptyMap())
}
