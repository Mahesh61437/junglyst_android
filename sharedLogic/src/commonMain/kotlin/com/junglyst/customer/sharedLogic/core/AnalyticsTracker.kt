package com.junglyst.customer.sharedLogic.core

interface AnalyticsTracker {
    fun track(event: String, properties: Map<String, String> = emptyMap())
}
