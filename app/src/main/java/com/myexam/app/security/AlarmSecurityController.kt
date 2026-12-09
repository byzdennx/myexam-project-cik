package com.myexam.app.security

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AlarmSecurityController(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive.asStateFlow()

    private val _lastViolationReason = MutableStateFlow<String?>(null)
    val lastViolationReason: StateFlow<String?> = _lastViolationReason.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var volumeLockJob: Job? = null
    private var fallbackToneJob: Job? = null

    fun triggerAlarm(reasonMessage: String) {
        _lastViolationReason.value = reasonMessage
        if (_isAlarmActive.value) {
            forceMaxVolume()
            return
        }

        _isAlarmActive.value = true
        forceMaxVolume()
        startVolumeLockLoop()
        startNativeAlarmAudio()
    }

    fun acknowledgeAndStopAlarm() {
        _isAlarmActive.value = false
        volumeLockJob?.cancel()
        volumeLockJob = null
        stopAlarmAudio()
    }

    fun release() {
        acknowledgeAndStopAlarm()
        _lastViolationReason.value = null
    }

    private fun forceMaxVolume() {
        runCatching {
            val maxAlarmVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxAlarmVol, 0)
            val maxMusicVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxMusicVol, 0)
        }
    }

    private fun startVolumeLockLoop() {
        volumeLockJob?.cancel()
        volumeLockJob = scope.launch {
            while (isActive && _isAlarmActive.value) {
                forceMaxVolume()
                delay(500L)
            }
        }
    }

    private fun startNativeAlarmAudio() {
        stopAlarmAudio()

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        if (alarmUri != null) {
            val started = runCatching {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(appContext, alarmUri)
                    isLooping = true
                    prepare()
                    start()
                }
                mediaPlayer = player
                true
            }.getOrDefault(false)

            if (started) return
        }

        // Fallback ke ToneGenerator apabila RingtoneManager mengembalikan null di emulator/perangkat tertentu
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGenerator = generator
            fallbackToneJob = scope.launch {
                while (isActive && _isAlarmActive.value) {
                    runCatching {
                        generator.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 700)
                    }
                    delay(850L)
                }
            }
        }
    }

    private fun stopAlarmAudio() {
        fallbackToneJob?.cancel()
        fallbackToneJob = null

        runCatching {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        }
        mediaPlayer = null

        runCatching {
            toneGenerator?.stopTone()
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}
