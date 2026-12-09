package com.myexam.app.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HealthResponse(
    @Json(name = "status") val status: String = "",
    @Json(name = "service") val service: String = "",
    @Json(name = "timestamp") val timestamp: String = ""
)

@JsonClass(generateAdapter = true)
data class VerifyAccessKeyRequest(
    @Json(name = "access_key") val accessKey: String
)

@JsonClass(generateAdapter = true)
data class VerifyAccessKeyResponse(
    @Json(name = "valid") val valid: Boolean = false,
    @Json(name = "school_name") val schoolName: String? = null,
    @Json(name = "domain_url") val domainUrl: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class StudentLoginRequest(
    @Json(name = "username") val username: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class StudentProfile(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "nisn") val nisn: String = "",
    @Json(name = "username") val username: String = "",
    @Json(name = "full_name") val fullName: String = "",
    @Json(name = "class_name") val className: String = ""
)

@JsonClass(generateAdapter = true)
data class StudentLoginResponse(
    @Json(name = "token") val token: String = "",
    @Json(name = "token_type") val tokenType: String = "Bearer",
    @Json(name = "student") val student: StudentProfile = StudentProfile()
)

@JsonClass(generateAdapter = true)
data class JoinExamRequest(
    @Json(name = "room_token") val roomToken: String? = null,
    @Json(name = "simulation_id") val simulationId: Int? = null,
    @Json(name = "simulation_type") val simulationType: String? = null,
    @Json(name = "reset_simulation") val resetSimulation: Boolean? = null,
    @Json(name = "device_info") val deviceInfo: String
)

@JsonClass(generateAdapter = true)
data class SimulationRoom(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String = "",
    @Json(name = "duration_minutes") val durationMinutes: Int = 60,
    @Json(name = "show_result") val showResult: Boolean = true,
    @Json(name = "shuffle_questions") val shuffleQuestions: Boolean = true,
    @Json(name = "max_violations") val maxViolations: Int = 3,
    @Json(name = "status") val status: String = "active",
    @Json(name = "simulation_question_type") val simulationQuestionType: String = "multiple_choice",
    @Json(name = "question_count") val questionCount: Int = 0,
    @Json(name = "requires_token") val requiresToken: Boolean = false
)

@JsonClass(generateAdapter = true)
data class SimulationsResponse(
    @Json(name = "simulations") val simulations: List<SimulationRoom> = emptyList()
)

data class ExamRoomListItem(
    val id: Int,
    val title: String,
    val subjectName: String,
    val subjectCode: String,
    val durationMinutes: Int,
    val status: String,
    val maxViolations: Int,
    val showResult: Boolean,
    val scheduleSubtitle: String? = null
)

@JsonClass(generateAdapter = true)
data class ExamSessionInfo(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "status") val status: String = "in_progress",
    @Json(name = "remaining_seconds") val remainingSeconds: Int = 0,
    @Json(name = "violation_count") val violationCount: Int = 0,
    @Json(name = "saved_answers") val savedAnswers: Map<String, List<String>>? = null
)

@JsonClass(generateAdapter = true)
data class ExamRoomInfo(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String = "",
    @Json(name = "room_token") val roomToken: String? = null,
    @Json(name = "subject_code") val subjectCode: String = "",
    @Json(name = "subject_name") val subjectName: String = "",
    @Json(name = "duration_minutes") val durationMinutes: Int = 0,
    @Json(name = "show_result") val showResult: Boolean = false,
    @Json(name = "shuffle_questions") val shuffleQuestions: Boolean = false,
    @Json(name = "max_violations") val maxViolations: Int = 3,
    @Json(name = "keyboard_locked") val keyboardLocked: Boolean = true
)

@JsonClass(generateAdapter = true)
data class QuestionOption(
    @Json(name = "id") val id: String = "",
    @Json(name = "text") val text: String = ""
)

@JsonClass(generateAdapter = true)
data class ExamQuestion(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "question_type") val questionType: String = "multiple_choice",
    @Json(name = "prompt") val prompt: String = "",
    @Json(name = "options") val options: List<QuestionOption> = emptyList(),
    @Json(name = "points") val points: Int = 0,
    @Json(name = "order_index") val orderIndex: Int = 0
)

@JsonClass(generateAdapter = true)
data class JoinExamResponse(
    @Json(name = "session") val session: ExamSessionInfo,
    @Json(name = "exam_room") val examRoom: ExamRoomInfo,
    @Json(name = "questions") val questions: List<ExamQuestion> = emptyList()
)

@JsonClass(generateAdapter = true)
data class HeartbeatRequest(
    @Json(name = "exam_room_id") val examRoomId: Int,
    @Json(name = "remaining_seconds") val remainingSeconds: Int,
    @Json(name = "answers") val answers: Map<String, List<String>>,
    @Json(name = "violation_event") val violationEvent: String?,
    @Json(name = "device_info") val deviceInfo: String
)

@JsonClass(generateAdapter = true)
data class HeartbeatResponse(
    @Json(name = "status") val status: String = "in_progress",
    @Json(name = "force_submitted") val forceSubmitted: Boolean = false,
    @Json(name = "remaining_seconds") val remainingSeconds: Int = 0,
    @Json(name = "violation_count") val violationCount: Int = 0,
    @Json(name = "max_violations") val maxViolations: Int = 3
)

@JsonClass(generateAdapter = true)
data class SubmitExamRequest(
    @Json(name = "exam_room_id") val examRoomId: Int,
    @Json(name = "remaining_seconds") val remainingSeconds: Int,
    @Json(name = "auto_submitted") val autoSubmitted: Boolean,
    @Json(name = "answers") val answers: Map<String, List<String>>
)

@JsonClass(generateAdapter = true)
data class SubmitExamResponse(
    @Json(name = "submitted") val submitted: Boolean = true,
    @Json(name = "auto_submitted") val autoSubmitted: Boolean = false,
    @Json(name = "show_result") val showResult: Boolean = false,
    @Json(name = "score_hidden") val scoreHidden: Boolean = true,
    @Json(name = "message") val message: String? = null,
    @Json(name = "score") val score: Int? = null,
    @Json(name = "max_score") val maxScore: Int? = null,
    @Json(name = "correct_count") val correctCount: Int? = null,
    @Json(name = "total_questions") val totalQuestions: Int? = null
)

@JsonClass(generateAdapter = true)
data class JadwalResponse(
    @Json(name = "img") val img: String? = null
)

data class JadwalTableRow(
    val fields: List<Pair<String, String>>,
    val subjectTitle: String,
    val scheduleLine: String,
    val classLabel: String?
)

sealed interface JadwalPayload {
    data object Empty : JadwalPayload
    data class Image(val imageUrl: String) : JadwalPayload
    data class Text(val text: String, val isUrl: Boolean = false) : JadwalPayload
    data class Table(val rows: List<JadwalTableRow>) : JadwalPayload
}

@JsonClass(generateAdapter = true)
data class ApiErrorResponse(
    @Json(name = "error") val error: String? = null,
    @Json(name = "message") val message: String? = null
)
