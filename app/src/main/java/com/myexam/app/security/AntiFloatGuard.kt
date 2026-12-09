package com.myexam.app.security

import android.app.Activity
import android.os.Build
import android.view.MotionEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AntiFloatState(
    val isMultiWindowBlocked: Boolean = false,
    val isObscuredBlocked: Boolean = false
) {
    val isBlocked: Boolean get() = isMultiWindowBlocked || isObscuredBlocked
}

class AntiFloatGuard {

    private val _state = MutableStateFlow(AntiFloatState())
    val state: StateFlow<AntiFloatState> = _state.asStateFlow()

    @Volatile
    var isGuardActive: Boolean = false
        private set

    fun setActive(active: Boolean) {
        isGuardActive = active
        if (!active) {
            _state.value = AntiFloatState()
        }
    }

    fun checkMultiWindowOrPip(
        activity: Activity,
        onSplitScreenDetected: (() -> Unit)? = null
    ): Boolean {
        if (!isGuardActive) {
            _state.value = _state.value.copy(isMultiWindowBlocked = false)
            return false
        }
        val inMultiWindow = activity.isInMultiWindowMode
        val inPip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            activity.isInPictureInPictureMode
        } else {
            false
        }
        val detected = inMultiWindow || inPip
        _state.value = _state.value.copy(isMultiWindowBlocked = detected)
        if (detected) {
            onSplitScreenDetected?.invoke()
        }
        return detected
    }

    fun inspectTouchEvent(
        ev: MotionEvent,
        onFloatingAppDetected: (() -> Unit)? = null
    ): Boolean {
        if (!isGuardActive) return false

        val isFullyObscured = (ev.flags and MotionEvent.FLAG_WINDOW_IS_OBSCURED) != 0
        val isPartiallyObscured = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (ev.flags and MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED) != 0
        } else {
            false
        }

        if (isFullyObscured || isPartiallyObscured) {
            _state.value = _state.value.copy(isObscuredBlocked = true)
            onFloatingAppDetected?.invoke()
            return true
        }
        return false
    }

    fun clearObscuredBlock() {
        _state.value = _state.value.copy(isObscuredBlocked = false)
    }
}
