package com.myexam.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.myexam.app.data.local.SecureSessionStore
import com.myexam.app.data.remote.ExamQuestion
import com.myexam.app.data.remote.ExamRoomInfo
import com.myexam.app.data.remote.ExamRoomListItem
import com.myexam.app.data.remote.JadwalPayload
import com.myexam.app.data.remote.JoinExamResponse
import com.myexam.app.data.remote.SimulationRoom
import com.myexam.app.data.remote.StudentProfile
import com.myexam.app.data.remote.SubmitExamResponse
import com.myexam.app.data.repository.ExamRepository
import com.myexam.app.ui.screens.HomeTab
import com.myexam.app.ui.screens.ServerHealthStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ExamNavScreen {
    ACCESS_KEY,
    STUDENT_LOGIN,
    HOME_JOIN_ROOM,
    EXAM_ROOM,
    EXAM_RESULT
}

data class MyExamUiState(
    val currentScreen: ExamNavScreen = ExamNavScreen.ACCESS_KEY,
    val selectedHomeTab: HomeTab = HomeTab.HOME,
    val showDeveloperFromGate: Boolean = false,
    // Layar 1: Access Key
    val accessKeyInput: String = "",
    val isVerifyingAccessKey: Boolean = false,
    val accessKeyError: String? = null,
    // Sekolah terverifikasi
    val schoolName: String = "",
    val serverUrl: String = "",
    val deviceInfo: String = "",
    // Layar 2: Login Siswa
    val usernameInput: String = "",
    val passwordInput: String = "",
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    // Layar 3: Home & Join Room
    val studentProfile: StudentProfile = StudentProfile(),
    val healthStatus: ServerHealthStatus = ServerHealthStatus.CHECKING,
    val roomTokenInput: String = "",
    val isJoiningRoom: Boolean = false,
    val joinRoomError: String? = null,
    val examRooms: List<ExamRoomListItem> = emptyList(),
    val simulations: List<SimulationRoom> = emptyList(),
    val isLoadingRooms: Boolean = false,
    val jadwalPayload: JadwalPayload = JadwalPayload.Empty,
    val isLoadingJadwal: Boolean = false,
    val jadwalError: String? = null,
    // Layar 4: Exam Room
    val examRoom: ExamRoomInfo? = null,
    val questions: List<ExamQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val answers: Map<String, List<String>> = emptyMap(),
    val remainingSeconds: Int = 0,
    val violationCount: Int = 0,
    val maxViolations: Int = 3,
    val isSubmittingExam: Boolean = false,
    val examError: String? = null,
    // Layar 5: Exam Result
    val submitResult: SubmitExamResponse? = null,
    val isForceSubmitted: Boolean = false
)

class MyExamViewModel(
    private val sessionStore: SecureSessionStore,
    private val repository: ExamRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MyExamUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var heartbeatJob: Job? = null
    private var lastViolationEvent: String? = null
    private var lastViolationSentAtMs: Long = 0L

    @Volatile
    private var isAutoSubmittingOrLeaving: Boolean = false

    init {
        if (_uiState.value.currentScreen == ExamNavScreen.HOME_JOIN_ROOM) {
            refreshHomeData()
        }
    }

    private fun createInitialState(): MyExamUiState {
        val hasSchool = sessionStore.hasSchoolConfig()
        val hasAuth = sessionStore.hasActiveAuthSession()
        val schoolName = sessionStore.getSchoolName().orEmpty()
        val serverUrl = sessionStore.getServerUrl().orEmpty()
        val student = sessionStore.getStudentProfile() ?: StudentProfile()
        val savedAccessKey = sessionStore.getAccessKey().orEmpty()

        val initialScreen = when {
            hasSchool && hasAuth -> ExamNavScreen.HOME_JOIN_ROOM
            hasSchool -> ExamNavScreen.STUDENT_LOGIN
            else -> ExamNavScreen.ACCESS_KEY
        }

        return MyExamUiState(
            currentScreen = initialScreen,
            accessKeyInput = savedAccessKey,
            schoolName = schoolName,
            serverUrl = serverUrl,
            deviceInfo = repository.getDeviceInfo(),
            studentProfile = student
        )
    }

    fun isExamSessionProtected(): Boolean {
        return _uiState.value.currentScreen == ExamNavScreen.EXAM_ROOM &&
            !_uiState.value.isSubmittingExam &&
            !isAutoSubmittingOrLeaving
    }

    // --- Layar 1: Access Key ---
    fun onAccessKeyChange(value: String) {
        _uiState.update { it.copy(accessKeyInput = value, accessKeyError = null) }
    }

    fun verifyAccessKey() {
        val currentKey = _uiState.value.accessKeyInput.trim()
        if (currentKey.isEmpty()) {
            _uiState.update { it.copy(accessKeyError = "Kode akses sekolah wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingAccessKey = true, accessKeyError = null) }
            val result = repository.verifyAccessKey(currentKey)
            result.fold(
                onSuccess = { verified ->
                    _uiState.update {
                        it.copy(
                            isVerifyingAccessKey = false,
                            schoolName = verified.schoolName,
                            serverUrl = verified.serverUrl,
                            accessKeyError = null,
                            loginError = null,
                            passwordInput = "",
                            currentScreen = ExamNavScreen.STUDENT_LOGIN
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isVerifyingAccessKey = false,
                            accessKeyError = error.message ?: "Kode akses sekolah tidak valid."
                        )
                    }
                }
            )
        }
    }

    // --- Layar 2: Login Siswa ---
    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(usernameInput = value, loginError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(passwordInput = value, loginError = null) }
    }

    fun changeSchoolServer() {
        sessionStore.clearAll()
        _uiState.update {
            it.copy(
                currentScreen = ExamNavScreen.ACCESS_KEY,
                selectedHomeTab = HomeTab.HOME,
                schoolName = "",
                serverUrl = "",
                usernameInput = "",
                passwordInput = "",
                loginError = null,
                accessKeyError = null
            )
        }
    }

    fun loginStudent() {
        val state = _uiState.value
        if (state.usernameInput.isBlank() || state.passwordInput.isBlank()) {
            _uiState.update {
                it.copy(loginError = "Username / NISN dan kata sandi wajib diisi.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            val result = repository.loginStudent(state.usernameInput, state.passwordInput)
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            passwordInput = "",
                            loginError = null,
                            studentProfile = response.student,
                            roomTokenInput = "",
                            joinRoomError = null,
                            selectedHomeTab = HomeTab.HOME,
                            currentScreen = ExamNavScreen.HOME_JOIN_ROOM
                        )
                    }
                    refreshHomeData()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginError = error.message ?: "Login gagal."
                        )
                    }
                }
            )
        }
    }

    // --- Layar 3: Home & Join Room ---
    fun refreshHomeData() {
        refreshServerHealth()
        refreshRoomsAndSimulations()
        refreshJadwal()
    }

    fun refreshServerHealth() {
        viewModelScope.launch {
            _uiState.update { it.copy(healthStatus = ServerHealthStatus.CHECKING) }
            val result = repository.checkServerHealth()
            _uiState.update {
                it.copy(
                    healthStatus = if (result.isSuccess) {
                        ServerHealthStatus.CONNECTED
                    } else {
                        ServerHealthStatus.DISCONNECTED
                    }
                )
            }
        }
    }

    fun refreshRoomsAndSimulations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRooms = true) }
            coroutineScope {
                val roomsDeferred = async { repository.fetchExamRooms() }
                val simsDeferred = async { repository.fetchSimulations() }

                val rooms = roomsDeferred.await().getOrDefault(emptyList())
                val sims = simsDeferred.await().getOrDefault(emptyList())

                _uiState.update {
                    it.copy(
                        isLoadingRooms = false,
                        examRooms = rooms,
                        simulations = sims
                    )
                }
            }
        }
    }

    fun refreshJadwal() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingJadwal = true, jadwalError = null) }
            val result = repository.fetchJadwalUjian()
            result.fold(
                onSuccess = { payload ->
                    val resolvedPayload = if (payload is JadwalPayload.Empty) {
                        repository.fetchJadwalExcel().getOrDefault(JadwalPayload.Empty)
                    } else {
                        payload
                    }
                    _uiState.update {
                        it.copy(
                            isLoadingJadwal = false,
                            jadwalPayload = resolvedPayload,
                            jadwalError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingJadwal = false,
                            jadwalError = error.message ?: "Gagal memuat jadwal ujian."
                        )
                    }
                }
            )
        }
    }

    fun onRoomTokenChange(value: String) {
        _uiState.update { it.copy(roomTokenInput = value, joinRoomError = null) }
    }

    fun clearJoinError() {
        _uiState.update { it.copy(joinRoomError = null) }
    }

    fun joinExamRoom() {
        val token = _uiState.value.roomTokenInput.trim().uppercase()
        if (token.length < 6) {
            _uiState.update { it.copy(joinRoomError = "Token ruang ujian harus 6 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isJoiningRoom = true, joinRoomError = null) }
            val result = repository.joinExamRoom(token)
            handleJoinResponse(result)
        }
    }

    fun joinSimulationRoom(simulationId: Int, resetSimulation: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isJoiningRoom = true, joinRoomError = null) }
            val result = repository.joinSimulationRoom(simulationId, resetSimulation)
            handleJoinResponse(result)
        }
    }

    private fun handleJoinResponse(result: Result<JoinExamResponse>) {
        result.fold(
            onSuccess = { joinData ->
                val orderedQuestions = joinData.questions.sortedBy { it.orderIndex }
                val initialSeconds = joinData.session.remainingSeconds
                    .takeIf { it > 0 }
                    ?: (joinData.examRoom.durationMinutes * 60)

                isAutoSubmittingOrLeaving = false
                _uiState.update {
                    it.copy(
                        isJoiningRoom = false,
                        joinRoomError = null,
                        examRoom = joinData.examRoom,
                        questions = orderedQuestions,
                        currentQuestionIndex = 0,
                        answers = joinData.session.savedAnswers.orEmpty(),
                        remainingSeconds = initialSeconds,
                        violationCount = joinData.session.violationCount,
                        maxViolations = joinData.examRoom.maxViolations,
                        isSubmittingExam = false,
                        examError = null,
                        submitResult = null,
                        isForceSubmitted = false,
                        currentScreen = ExamNavScreen.EXAM_ROOM
                    )
                }
                startExamLoops()
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isJoiningRoom = false,
                        joinRoomError = error.message ?: "Gagal bergabung ke ruang ujian."
                    )
                }
            }
        )
    }

    fun selectHomeTab(tab: HomeTab) {
        _uiState.update { it.copy(selectedHomeTab = tab) }
    }

    fun openDeveloperFromGate() {
        _uiState.update { it.copy(showDeveloperFromGate = true) }
    }

    fun closeDeveloperFromGate() {
        _uiState.update { it.copy(showDeveloperFromGate = false) }
    }

    fun logoutStudent() {
        stopExamLoops()
        sessionStore.clearAuthSession()
        _uiState.update {
            it.copy(
                currentScreen = ExamNavScreen.STUDENT_LOGIN,
                selectedHomeTab = HomeTab.HOME,
                studentProfile = StudentProfile(),
                passwordInput = "",
                roomTokenInput = "",
                joinRoomError = null,
                loginError = null
            )
        }
    }

    fun resetSchoolConfig() {
        stopExamLoops()
        sessionStore.clearAll()
        _uiState.update {
            it.copy(
                currentScreen = ExamNavScreen.ACCESS_KEY,
                selectedHomeTab = HomeTab.HOME,
                accessKeyInput = "",
                schoolName = "",
                serverUrl = "",
                studentProfile = StudentProfile(),
                usernameInput = "",
                passwordInput = "",
                roomTokenInput = "",
                joinRoomError = null,
                loginError = null,
                accessKeyError = null
            )
        }
    }

    // --- Layar 4: Exam Room ---
    fun selectQuestion(index: Int) {
        val size = _uiState.value.questions.size
        if (index in 0 until size) {
            _uiState.update { it.copy(currentQuestionIndex = index) }
        }
    }

    fun selectSingleOption(questionId: Int, optionId: String) {
        val state = _uiState.value
        if (state.isSubmittingExam || state.remainingSeconds <= 0) return
        val updated = state.answers.toMutableMap()
        updated[questionId.toString()] = listOf(optionId)
        _uiState.update { it.copy(answers = updated, examError = null) }
    }

    fun toggleMultiOption(questionId: Int, optionId: String) {
        val state = _uiState.value
        if (state.isSubmittingExam || state.remainingSeconds <= 0) return
        val key = questionId.toString()
        val currentList = state.answers[key].orEmpty().toMutableList()
        if (optionId in currentList) {
            currentList.remove(optionId)
        } else {
            currentList.add(optionId)
        }
        val updated = state.answers.toMutableMap()
        if (currentList.isEmpty()) {
            updated.remove(key)
        } else {
            updated[key] = currentList.sorted()
        }
        _uiState.update { it.copy(answers = updated, examError = null) }
    }

    fun submitExamManually() {
        submitExamInternal(autoSubmitted = false, overrideRemainingSeconds = null)
    }

    fun exitExamRoomAfterWarning(onStopAlarm: () -> Unit) {
        isAutoSubmittingOrLeaving = true
        val roomId = _uiState.value.examRoom?.id
        val remSec = _uiState.value.remainingSeconds
        val ans = _uiState.value.answers
        stopExamLoops()
        onStopAlarm()

        if (roomId != null) {
            viewModelScope.launch {
                repository.sendHeartbeat(
                    examRoomId = roomId,
                    remainingSeconds = remSec,
                    answers = ans,
                    violationEvent = "STUDENT_EXITED_EXAM"
                )
            }
        }

        _uiState.update {
            it.copy(
                currentScreen = ExamNavScreen.HOME_JOIN_ROOM,
                examRoom = null,
                questions = emptyList(),
                answers = emptyMap(),
                examError = null
            )
        }
        refreshHomeData()
    }

    fun reportViolationEvent(
        eventCode: String,
        onForceSubmitted: () -> Unit
    ) {
        val state = _uiState.value
        if (state.currentScreen != ExamNavScreen.EXAM_ROOM) return
        val roomId = state.examRoom?.id ?: return

        val now = System.currentTimeMillis()
        if (lastViolationEvent == eventCode && (now - lastViolationSentAtMs) < 2000L) {
            return
        }
        lastViolationEvent = eventCode
        lastViolationSentAtMs = now

        viewModelScope.launch {
            val result = repository.sendHeartbeat(
                examRoomId = roomId,
                remainingSeconds = _uiState.value.remainingSeconds,
                answers = _uiState.value.answers,
                violationEvent = eventCode
            )
            result.onSuccess { hb ->
                handleHeartbeatResponse(hb, onForceSubmitted)
            }
        }
    }

    fun returnToHomeFromResult() {
        stopExamLoops()
        _uiState.update {
            it.copy(
                currentScreen = ExamNavScreen.HOME_JOIN_ROOM,
                examRoom = null,
                questions = emptyList(),
                answers = emptyMap(),
                submitResult = null,
                isForceSubmitted = false,
                roomTokenInput = "",
                joinRoomError = null
            )
        }
        refreshHomeData()
    }

    private fun startExamLoops() {
        stopExamLoops()

        timerJob = viewModelScope.launch {
            while (isActive && _uiState.value.currentScreen == ExamNavScreen.EXAM_ROOM) {
                delay(1000L)
                val current = _uiState.value
                if (current.currentScreen != ExamNavScreen.EXAM_ROOM || current.isSubmittingExam) {
                    continue
                }
                val nextSeconds = (current.remainingSeconds - 1).coerceAtLeast(0)
                _uiState.update { it.copy(remainingSeconds = nextSeconds) }
                if (nextSeconds == 0) {
                    submitExamInternal(autoSubmitted = true, overrideRemainingSeconds = 0)
                    break
                }
            }
        }

        heartbeatJob = viewModelScope.launch {
            while (isActive && _uiState.value.currentScreen == ExamNavScreen.EXAM_ROOM) {
                delay(15_000L)
                val current = _uiState.value
                val roomId = current.examRoom?.id ?: break
                if (current.currentScreen != ExamNavScreen.EXAM_ROOM || current.isSubmittingExam) {
                    continue
                }
                val result = repository.sendHeartbeat(
                    examRoomId = roomId,
                    remainingSeconds = current.remainingSeconds,
                    answers = current.answers,
                    violationEvent = null
                )
                result.onSuccess { hb ->
                    handleHeartbeatResponse(hb) {}
                }
            }
        }
    }

    private fun handleHeartbeatResponse(
        hb: com.myexam.app.data.remote.HeartbeatResponse,
        onForceSubmitted: () -> Unit
    ) {
        if (hb.forceSubmitted) {
            isAutoSubmittingOrLeaving = true
            stopExamLoops()
            onForceSubmitted()
            _uiState.update {
                it.copy(
                    isSubmittingExam = false,
                    violationCount = hb.violationCount,
                    maxViolations = hb.maxViolations,
                    isForceSubmitted = true,
                    submitResult = SubmitExamResponse(
                        submitted = true,
                        autoSubmitted = true,
                        showResult = false,
                        scoreHidden = true,
                        message = "Sesi ujian telah dihentikan dan dikumpulkan oleh pengawas."
                    ),
                    currentScreen = ExamNavScreen.EXAM_RESULT
                )
            }
            return
        }

        _uiState.update { state ->
            val syncedRemaining = if (kotlin.math.abs(state.remainingSeconds - hb.remainingSeconds) > 5 &&
                hb.remainingSeconds >= 0
            ) {
                hb.remainingSeconds
            } else {
                state.remainingSeconds
            }
            state.copy(
                violationCount = hb.violationCount,
                maxViolations = hb.maxViolations,
                remainingSeconds = syncedRemaining
            )
        }
    }

    private fun submitExamInternal(
        autoSubmitted: Boolean,
        overrideRemainingSeconds: Int?
    ) {
        val state = _uiState.value
        val room = state.examRoom ?: return
        if (state.isSubmittingExam) return

        isAutoSubmittingOrLeaving = true
        stopExamLoops()

        val finalRemaining = overrideRemainingSeconds ?: state.remainingSeconds
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingExam = true, examError = null) }
            val result = repository.submitExam(
                examRoomId = room.id,
                remainingSeconds = finalRemaining,
                autoSubmitted = autoSubmitted,
                answers = state.answers
            )
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isSubmittingExam = false,
                            examError = null,
                            submitResult = response,
                            isForceSubmitted = false,
                            currentScreen = ExamNavScreen.EXAM_RESULT
                        )
                    }
                },
                onFailure = { error ->
                    isAutoSubmittingOrLeaving = false
                    _uiState.update {
                        it.copy(
                            isSubmittingExam = false,
                            examError = error.message ?: "Gagal mengumpulkan jawaban. Silakan coba lagi."
                        )
                    }
                    if (!autoSubmitted && _uiState.value.remainingSeconds > 0) {
                        startExamLoops()
                    }
                }
            )
        }
    }

    private fun stopExamLoops() {
        timerJob?.cancel()
        timerJob = null
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopExamLoops()
    }

    class Factory(
        private val sessionStore: SecureSessionStore,
        private val repository: ExamRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MyExamViewModel(sessionStore, repository) as T
        }
    }
}
