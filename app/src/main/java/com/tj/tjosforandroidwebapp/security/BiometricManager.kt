package com.tj.tjosforandroidwebapp.security

import android.content.Context
import androidx.biometric.BiometricManager as AndroidXBiometricManager

class BiometricManager(private val context: Context) {

    fun isBiometricAvailable(): Boolean {
        val biometricManager = AndroidXBiometricManager.from(context)
        return biometricManager.canAuthenticate(
            AndroidXBiometricManager.Authenticators.BIOMETRIC_STRONG or
                    AndroidXBiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == AndroidXBiometricManager.BIOMETRIC_SUCCESS
    }
}
