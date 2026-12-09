package com.myexam.app

import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.myexam.app.data.local.SecureSessionStore
import com.myexam.app.data.remote.NetworkModule
import com.myexam.app.data.repository.ExamRepository
import com.myexam.app.security.AlarmSecurityController
import com.myexam.app.security.AntiFloatGuard
import com.myexam.app.security.KeyboardGuard
import com.myexam.app.security.KioskPinManager
import com.myexam.app.security.ScreenCaptureGuard
import com.myexam.app.ui.ExamNavScreen
import com.myexam.app.ui.MyExamViewModel
import com.myexam.app.ui.screens.AccessKeyScreen
import com.myexam.app.ui.screens.DeveloperScreen
import com.myexam.app.ui.screens.ExamResultScreen
import com.myexam.app.ui.screens.ExamRoomScreen
import com.myexam.app.ui.screens.HomeShellScreen
import com.myexam.app.ui.screens.SecurityBlockingOverlay
import com.myexam.app.ui.screens.StudentLoginScreen
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.MyExamTheme
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.WarmOffWhite

class MainActivity : ComponentActivity() {

    private val sessionStore by lazy { SecureSessionStore(applicationContext) }
    private val networkModule by lazy { NetworkModule(sessionStore) }
    private val repository by lazy { ExamRepository(sessionStore, networkModule) }

    private val viewModel: MyExamViewModel by viewModels {
        MyExamViewModel.Factory(sessionStore, repository)
    }

    private val keyboardGuard = KeyboardGuard()
    private val kioskPinManager = KioskPinManager()
    private val antiFloatGuard = AntiFloatGuard()
    private val screenCaptureGuard = ScreenCaptureGuard()
    private lateinit var alarmController: AlarmSecurityController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        alarmController = AlarmSecurityController(applicationContext)
        enableEdgeToEdge()

        setContent {
            MyExamTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val isPinned by kioskPinManager.isPinned.collectAsStateWithLifecycle()
                val antiFloatState by antiFloatGuard.state.collectAsStateWithLifecycle()
                val isAlarmActive by alarmController.isAlarmActive.collectAsStateWithLifecycle()
                val alarmReason by alarmController.lastViolationReason.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Orkestrasi keamanan berdasarkan layar aktif
                LaunchedEffect(uiState.currentScreen) {
                    when (uiState.currentScreen) {
                        ExamNavScreen.ACCESS_KEY,
                        ExamNavScreen.STUDENT_LOGIN -> {
                            keyboardGuard.allowKeyboard(this@MainActivity)
                            screenCaptureGuard.disable(this@MainActivity)
                            antiFloatGuard.setActive(false)
                            kioskPinManager.stopPinning(this@MainActivity)
                            alarmController.acknowledgeAndStopAlarm()
                        }

                        ExamNavScreen.HOME_JOIN_ROOM -> {
                            keyboardGuard.allowKeyboard(this@MainActivity)
                            screenCaptureGuard.disable(this@MainActivity)
                            antiFloatGuard.setActive(true)
                            alarmController.acknowledgeAndStopAlarm()
                            kioskPinManager.enablePinning(this@MainActivity)
                            antiFloatGuard.checkMultiWindowOrPip(this@MainActivity)
                        }

                        ExamNavScreen.EXAM_ROOM -> {
                            keyboardGuard.enforceExamKeyboardLock(this@MainActivity)
                            antiFloatGuard.setActive(true)
                            screenCaptureGuard.enable(this@MainActivity) {
                                triggerExamViolation(
                                    eventCode = "SCREEN_CAPTURE_ATTEMPT",
                                    reasonMessage = "Percobaan tangkap layar atau rekam layar terdeteksi."
                                )
                            }
                            kioskPinManager.resetExamPinTracking(this@MainActivity)
                            kioskPinManager.enablePinning(this@MainActivity)
                            antiFloatGuard.checkMultiWindowOrPip(this@MainActivity) {
                                triggerExamViolation(
                                    eventCode = "SPLIT_SCREEN_ATTEMPT",
                                    reasonMessage = "Mode layar terbagi (Split-Screen) atau Picture-in-Picture dilarang saat ujian."
                                )
                            }
                        }

                        ExamNavScreen.EXAM_RESULT -> {
                            // Kembalikan keyboard normal & hapus FLAG_SECURE segera setelah ujian selesai
                            keyboardGuard.allowKeyboard(this@MainActivity)
                            screenCaptureGuard.disable(this@MainActivity)
                            antiFloatGuard.setActive(true)
                            alarmController.acknowledgeAndStopAlarm()
                        }
                    }
                }

                // Pantau Lifecycle ON_PAUSE / ON_STOP saat berada di Ruang Ujian
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                            if (viewModel.isExamSessionProtected() &&
                                !isChangingConfigurations &&
                                !kioskPinManager.isPinPromptInGracePeriod()
                            ) {
                                triggerExamViolation(
                                    eventCode = "APP_FOCUS_LOST",
                                    reasonMessage = "Anda mencoba meninggalkan layar Ruang Ujian atau membuka aplikasi lain."
                                )
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.showDeveloperFromGate &&
                        (uiState.currentScreen == ExamNavScreen.ACCESS_KEY ||
                            uiState.currentScreen == ExamNavScreen.STUDENT_LOGIN)
                    ) {
                        BackHandler { viewModel.closeDeveloperFromGate() }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WarmOffWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PureSurface)
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = viewModel::closeDeveloperFromGate,
                                    modifier = Modifier.testTag("developer_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = CharcoalInk
                                    )
                                }
                                Text(
                                    text = "Kembali",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                            DeveloperScreen(modifier = Modifier.weight(1f))
                        }
                    } else {
                    when (uiState.currentScreen) {
                        ExamNavScreen.ACCESS_KEY -> {
                            AccessKeyScreen(
                                accessKey = uiState.accessKeyInput,
                                isLoading = uiState.isVerifyingAccessKey,
                                errorMessage = uiState.accessKeyError,
                                onAccessKeyChange = viewModel::onAccessKeyChange,
                                onSubmit = viewModel::verifyAccessKey,
                                onOpenDeveloper = viewModel::openDeveloperFromGate
                            )
                        }

                        ExamNavScreen.STUDENT_LOGIN -> {
                            StudentLoginScreen(
                                schoolName = uiState.schoolName,
                                username = uiState.usernameInput,
                                password = uiState.passwordInput,
                                isLoading = uiState.isLoggingIn,
                                errorMessage = uiState.loginError,
                                onUsernameChange = viewModel::onUsernameChange,
                                onPasswordChange = viewModel::onPasswordChange,
                                onLoginSubmit = viewModel::loginStudent,
                                onChangeSchool = viewModel::changeSchoolServer
                            )
                        }

                        ExamNavScreen.HOME_JOIN_ROOM -> {
                            HomeShellScreen(
                                selectedTab = uiState.selectedHomeTab,
                                onSelectTab = viewModel::selectHomeTab,
                                schoolName = uiState.schoolName,
                                student = uiState.studentProfile,
                                healthStatus = uiState.healthStatus,
                                isPinned = isPinned,
                                examRooms = uiState.examRooms,
                                simulations = uiState.simulations,
                                isLoadingRooms = uiState.isLoadingRooms,
                                roomToken = uiState.roomTokenInput,
                                isJoining = uiState.isJoiningRoom,
                                errorMessage = uiState.joinRoomError,
                                jadwalPayload = uiState.jadwalPayload,
                                isLoadingJadwal = uiState.isLoadingJadwal,
                                jadwalError = uiState.jadwalError,
                                onRoomTokenChange = viewModel::onRoomTokenChange,
                                onRefreshHealth = viewModel::refreshServerHealth,
                                onRefreshRooms = viewModel::refreshRoomsAndSimulations,
                                onRefreshJadwal = viewModel::refreshJadwal,
                                onRequestPinning = {
                                    kioskPinManager.enablePinning(this@MainActivity)
                                },
                                onReleasePinning = {
                                    kioskPinManager.stopPinning(this@MainActivity)
                                },
                                onJoinRoom = viewModel::joinExamRoom,
                                onJoinSimulation = viewModel::joinSimulationRoom,
                                onClearJoinError = viewModel::clearJoinError,
                                onConfirmLogout = {
                                    kioskPinManager.stopPinning(this@MainActivity)
                                    viewModel.logoutStudent()
                                },
                                onResetSchoolConfig = {
                                    kioskPinManager.stopPinning(this@MainActivity)
                                    viewModel.resetSchoolConfig()
                                }
                            )
                        }

                        ExamNavScreen.EXAM_ROOM -> {
                            val room = uiState.examRoom
                            if (room != null) {
                                ExamRoomScreen(
                                    examRoom = room,
                                    questions = uiState.questions,
                                    currentQuestionIndex = uiState.currentQuestionIndex,
                                    answers = uiState.answers,
                                    remainingSeconds = uiState.remainingSeconds,
                                    violationCount = uiState.violationCount,
                                    isSubmitting = uiState.isSubmittingExam,
                                    errorMessage = uiState.examError,
                                    onSelectQuestion = viewModel::selectQuestion,
                                    onSelectSingleOption = viewModel::selectSingleOption,
                                    onToggleMultiOption = viewModel::toggleMultiOption,
                                    onSubmitExam = viewModel::submitExamManually,
                                    onConfirmExitExam = {
                                        keyboardGuard.allowKeyboard(this@MainActivity)
                                        screenCaptureGuard.disable(this@MainActivity)
                                        viewModel.exitExamRoomAfterWarning {
                                            alarmController.acknowledgeAndStopAlarm()
                                        }
                                    },
                                    onDialogVisibilityChanged = {
                                        keyboardGuard.hideIme(this@MainActivity)
                                    }
                                )
                            }
                        }

                        ExamNavScreen.EXAM_RESULT -> {
                            val result = uiState.submitResult
                            if (result != null) {
                                ExamResultScreen(
                                    examTitle = uiState.examRoom?.title.orEmpty().ifBlank { "Ujian Online" },
                                    subjectName = uiState.examRoom?.subjectName.orEmpty(),
                                    submitResult = result,
                                    isForceSubmitted = uiState.isForceSubmitted,
                                    onBackToHome = viewModel::returnToHomeFromResult
                                )
                            }
                        }
                    }
                    }

                    // Overlay blokir Anti-Floating / Multi-Window / Pelanggaran Keamanan
                    if (antiFloatState.isMultiWindowBlocked) {
                        SecurityBlockingOverlay(
                            title = stringResource(R.string.security_violation_title),
                            message = stringResource(R.string.security_multiwindow_message),
                            violationCount = if (uiState.currentScreen == ExamNavScreen.EXAM_ROOM) uiState.violationCount else null,
                            maxViolations = if (uiState.currentScreen == ExamNavScreen.EXAM_ROOM) uiState.maxViolations else null,
                            isAlarmActive = isAlarmActive,
                            showAcknowledgeButton = false,
                            onAcknowledge = {}
                        )
                    } else if (antiFloatState.isObscuredBlocked ||
                        (isAlarmActive && uiState.currentScreen == ExamNavScreen.EXAM_ROOM)
                    ) {
                        val overlayMessage = when {
                            antiFloatState.isObscuredBlocked -> stringResource(R.string.security_floating_message)
                            !alarmReason.isNullOrBlank() -> alarmReason!!
                            else -> "Pelanggaran keamanan terdeteksi selama sesi ujian."
                        }
                        SecurityBlockingOverlay(
                            title = stringResource(R.string.security_violation_title),
                            message = overlayMessage,
                            violationCount = if (uiState.currentScreen == ExamNavScreen.EXAM_ROOM) uiState.violationCount else null,
                            maxViolations = if (uiState.currentScreen == ExamNavScreen.EXAM_ROOM) uiState.maxViolations else null,
                            isAlarmActive = isAlarmActive,
                            showAcknowledgeButton = true,
                            onAcknowledge = {
                                alarmController.acknowledgeAndStopAlarm()
                                antiFloatGuard.clearObscuredBlock()
                                if (uiState.currentScreen == ExamNavScreen.EXAM_ROOM) {
                                    kioskPinManager.enablePinning(this@MainActivity)
                                    keyboardGuard.enforceExamKeyboardLock(this@MainActivity)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val state = viewModel.uiState.value
        if (state.currentScreen == ExamNavScreen.HOME_JOIN_ROOM ||
            state.currentScreen == ExamNavScreen.EXAM_ROOM
        ) {
            kioskPinManager.isCurrentlyPinned(this)
            antiFloatGuard.checkMultiWindowOrPip(this) {
                if (viewModel.isExamSessionProtected()) {
                    triggerExamViolation(
                        eventCode = "SPLIT_SCREEN_ATTEMPT",
                        reasonMessage = "Mode layar terbagi (Split-Screen) atau Picture-in-Picture terdeteksi."
                    )
                }
            }
        }

        if (viewModel.isExamSessionProtected()) {
            keyboardGuard.enforceExamKeyboardLock(this)
            kioskPinManager.verifyPinStateForExam(this) {
                triggerExamViolation(
                    eventCode = "UNPINNED_APP",
                    reasonMessage = "Screen Pinning / App Pinning dilepas saat berada di Ruang Ujian."
                )
            }
        }
    }

    override fun onMultiWindowModeChanged(isInMultiWindowMode: Boolean, newConfig: Configuration) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig)
        antiFloatGuard.checkMultiWindowOrPip(this) {
            if (viewModel.isExamSessionProtected()) {
                triggerExamViolation(
                    eventCode = "SPLIT_SCREEN_ATTEMPT",
                    reasonMessage = "Mode layar terbagi (Split-Screen) terdeteksi selama ujian."
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (viewModel.isExamSessionProtected()) {
            if (hasFocus) {
                keyboardGuard.hideIme(this)
            } else if (!kioskPinManager.isPinPromptInGracePeriod()) {
                triggerExamViolation(
                    eventCode = "APP_FOCUS_LOST",
                    reasonMessage = "Fokus jendela ujian hilang. Dilarang membuka panel atau aplikasi lain."
                )
            }
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        val obscured = antiFloatGuard.inspectTouchEvent(ev) {
            if (viewModel.isExamSessionProtected()) {
                triggerExamViolation(
                    eventCode = "FLOATING_APP_DETECTED",
                    reasonMessage = "Aplikasi mengambang atau overlay terdeteksi di atas layar ujian."
                )
            }
        }
        if (obscured) {
            return true
        }
        if (keyboardGuard.isExamKeyboardLocked) {
            keyboardGuard.hideIme(this)
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (keyboardGuard.shouldBlockKeyEvent(event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onDestroy() {
        alarmController.release()
        screenCaptureGuard.disable(this)
        super.onDestroy()
    }

    private fun triggerExamViolation(eventCode: String, reasonMessage: String) {
        if (!viewModel.isExamSessionProtected()) return
        alarmController.triggerAlarm(reasonMessage)
        viewModel.reportViolationEvent(
            eventCode = eventCode,
            onForceSubmitted = {
                alarmController.acknowledgeAndStopAlarm()
            }
        )
    }
}
