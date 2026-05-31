package com.junglyst.customer.platform

import android.util.Log
import com.junglyst.customer.sharedLogic.core.AppLogger

class AndroidAppLogger : AppLogger {
    override fun debug(message: String) {
        Log.d("Junglyst", message)
    }

    override fun info(message: String) {
        Log.i("Junglyst", message)
    }

    override fun warn(message: String) {
        Log.w("Junglyst", message)
    }

    override fun error(message: String, throwable: Throwable?) {
        Log.e("Junglyst", message, throwable)
    }
}
