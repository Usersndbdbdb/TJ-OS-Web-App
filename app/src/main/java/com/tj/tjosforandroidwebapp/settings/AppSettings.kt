package com.tj.tjosforandroidwebapp.settings

import android.content.Context
import com.tj.tjosforandroidwebapp.security.SecureStorage

class AppSettings(context: Context) {

    private val secureStorage = SecureStorage(context)

    var serverUrl: String
        get() = secureStorage.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        set(value) = secureStorage.putString(KEY_SERVER_URL, value)

    var isBiometricEnabled: Boolean
        get() = secureStorage.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = secureStorage.putBoolean(KEY_BIOMETRIC_ENABLED, value)

    companion object {
        private const val KEY_SERVER_URL = "key_server_url"
        private const val KEY_BIOMETRIC_ENABLED = "key_biometric_enabled"
        const val DEFAULT_SERVER_URL = "https://192.168.31.210:8080/"
    }
}
