package com.junglyst.customer.platform

import android.content.Context
import com.junglyst.customer.sharedLogic.core.SecureStorage

private const val SECURE_STORAGE_NAME = "junglyst_secure_storage"

class AndroidSecureStorage(context: Context) : SecureStorage {
    private val sharedPreferences = context.getSharedPreferences(SECURE_STORAGE_NAME, Context.MODE_PRIVATE)

    override fun putString(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    override fun getString(key: String): String? = sharedPreferences.getString(key, null)

    override fun remove(key: String) {
        sharedPreferences.edit().remove(key).apply()
    }

    override fun clear() {
        sharedPreferences.edit().clear().apply()
    }
}
