package com.junglyst.customer.platform

import android.util.Log
import com.junglyst.customer.sharedLogic.core.AnalyticsTracker

class AndroidAnalyticsTracker : AnalyticsTracker {
    override fun track(event: String, properties: Map<String, String>) {
        Log.d("Analytics", "event=$event properties=$properties")
    }
}
