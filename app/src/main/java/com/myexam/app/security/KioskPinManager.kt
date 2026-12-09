package com.myexam.app.security

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KioskPinManager {

    private val _isPinned = MutableStateFlow(false)
    val isPinned: StateFlow<Boolean> = _isPinned.asStateFlow()

    @Volatile
    private var pinRequestedAtMs: Long = 0L

    @Volatile
    private var wasPinnedInCurrentExam: Boolean = false

    fun isCurrentlyPinned(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return false
        val state = am.lockTaskModeState
        val pinned = state != ActivityManager.LOCK_TASK_MODE_NONE
        _isPinned.value = pinned
        return pinned
    }

    fun isPinPromptInGracePeriod(): Boolean {
        return (System.currentTimeMillis() - pinRequestedAtMs) < PIN_DIALOG_GRACE_MS
    }

    fun enablePinning(activity: Activity) {
        if (isCurrentlyPinned(activity)) {
            _isPinned.value = true
            return
        }
        pinRequestedAtMs = System.currentTimeMillis()
        runCatching {
            activity.startLockTask()
        }
        isCurrentlyPinned(activity)
    }

    fun stopPinning(activity: Activity) {
        wasPinnedInCurrentExam = false
        if (isCurrentlyPinned(activity)) {
            runCatching {
                activity.stopLockTask()
            }
        }
        _isPinned.value = false
    }

    fun resetExamPinTracking(activity: Activity) {
        wasPinnedInCurrentExam = isCurrentlyPinned(activity)
    }

    fun verifyPinStateForExam(
        activity: Activity,
        onUnpinnedViolation: () -> Unit
    ) {
        val pinnedNow = isCurrentlyPinned(activity)
        if (pinnedNow) {
            wasPinnedInCurrentExam = true
            return
        }

        // Jika masih dalam masa dialog konfirmasi bawaan Android Screen Pinning,
        // jangan langsung memicu pelanggaran sebelum pengguna sempat merespons.
        if (!wasPinnedInCurrentExam && isPinPromptInGracePeriod()) {
            return
        }

        // Pinning dilepas atau ditolak saat berada di Ruang Ujian:
        // picu pelanggaran UNPINNED_APP dan minta pinning ulang secara persisten.
        onUnpinnedViolation()
        enablePinning(activity)
    }

    companion object {
        private const val PIN_DIALOG_GRACE_MS = 3500L
    }
}
