package com.tj.tjosforandroidwebapp.settings

import android.content.Context
import com.tj.tjosforandroidwebapp.network.ConnectionMode
import com.tj.tjosforandroidwebapp.security.PreferenceStorage

class AppSettings(context: Context) {

    private val preferenceStorage = PreferenceStorage(context)

    var serverUrl: String
        get() = preferenceStorage.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        set(value) = preferenceStorage.putString(KEY_SERVER_URL, value)

    var connectionMode: ConnectionMode
        get() {
            val raw = preferenceStorage.getString(KEY_CONNECTION_MODE, ConnectionMode.AUTO.name)
            return try {
                ConnectionMode.valueOf(raw ?: ConnectionMode.AUTO.name)
            } catch (_: Exception) {
                ConnectionMode.AUTO
            }
        }
        set(value) = preferenceStorage.putString(KEY_CONNECTION_MODE, value.name)

    companion object {
        private const val KEY_SERVER_URL = "key_server_url"
        private const val KEY_CONNECTION_MODE = "key_connection_mode"
        const val DEFAULT_SERVER_URL = "http://192.168.31.210:8080/"
    }
}
