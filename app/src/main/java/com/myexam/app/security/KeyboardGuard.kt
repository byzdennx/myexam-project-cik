package com.myexam.app.security

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.KeyEvent
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager

class KeyboardGuard {

    @Volatile
    var isExamKeyboardLocked: Boolean = false
        private set

    fun allowKeyboard(activity: Activity) {
        isExamKeyboardLocked = false
        @Suppress("DEPRECATION")
        activity.window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
    }

    fun enforceExamKeyboardLock(activity: Activity) {
        isExamKeyboardLocked = true
        activity.window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        )
        clearClipboard(activity)
        hideIme(activity)
    }

    fun hideIme(activity: Activity) {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return
        val focusView = activity.currentFocus ?: activity.window.decorView
        imm.hideSoftInputFromWindow(focusView.windowToken, 0)
    }

    fun clearClipboard(context: Context) {
        runCatching {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboard.clearPrimaryClip()
            } else {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }

    fun shouldBlockKeyEvent(event: KeyEvent): Boolean {
        if (!isExamKeyboardLocked) return false

        val code = event.keyCode
        // Selalu blokir tombol clipboard / shortcut Ctrl+C, Ctrl+V, Ctrl+X, Ctrl+A
        if (code == KeyEvent.KEYCODE_PASTE ||
            code == KeyEvent.KEYCODE_COPY ||
            code == KeyEvent.KEYCODE_CUT
        ) {
            return true
        }
        if (event.isCtrlPressed && (
                code == KeyEvent.KEYCODE_V ||
                    code == KeyEvent.KEYCODE_C ||
                    code == KeyEvent.KEYCODE_X ||
                    code == KeyEvent.KEYCODE_A
                )
        ) {
            return true
        }

        // Blokir input karakter keyboard fisik/eksternal selama ruang ujian aktif
        if (event.unicodeChar != 0 || event.isPrintingKey) {
            return true
        }

        return false
    }
}
