package com.tj.tjosforandroidwebapp.security

import android.app.Activity
import android.view.WindowManager

object SecurityPolicy {

    /**
     * Prevents screenshots and screen recordings of sensitive screens when enabled.
     */
    fun setScreenSecurityEnabled(activity: Activity, enable: Boolean) {
        if (enable) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
