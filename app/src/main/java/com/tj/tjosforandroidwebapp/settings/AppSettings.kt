package com.tj.tjosforandroidwebapp.settings

import android.content.Context
import com.tj.tjosforandroidwebapp.security.PreferenceStorage

class AppSettings(context: Context) {

    private val preferenceStorage = PreferenceStorage(context)

    var serverUrl: String
        get() = preferenceStorage.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        set(value) = preferenceStorage.putString(KEY_SERVER_URL, value)

    var isBiometricEnabled: Boolean
        get() = preferenceStorage.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = preferenceStorage.putBoolean(KEY_BIOMETRIC_ENABLED, value)

    companion object {
        private const val KEY_SERVER_URL = "key_server_url"
        private const val KEY_BIOMETRIC_ENABLED = "key_biometric_enabled"
        const val DEFAULT_SERVER_URL = "https://tj-linux.ts.net/"
    }
}
