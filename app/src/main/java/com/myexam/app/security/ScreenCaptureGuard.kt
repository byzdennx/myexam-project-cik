package com.myexam.app.security

import android.app.Activity
import android.os.Build
import android.view.WindowManager

class ScreenCaptureGuard {

    private var registeredCallback: Any? = null

    fun enable(activity: Activity, onScreenCaptureDetected: () -> Unit) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            unregisterCallbackInternal(activity)
            val callback = Activity.ScreenCaptureCallback {
                onScreenCaptureDetected()
            }
            runCatching {
                activity.registerScreenCaptureCallback(activity.mainExecutor, callback)
                registeredCallback = callback
            }
        }
    }

    fun disable(activity: Activity) {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        unregisterCallbackInternal(activity)
    }

    private fun unregisterCallbackInternal(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback = registeredCallback as? Activity.ScreenCaptureCallback
            if (callback != null) {
                runCatching {
                    activity.unregisterScreenCaptureCallback(callback)
                }
                registeredCallback = null
            }
        }
    }
}
