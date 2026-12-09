package com.myexam.app.data.repository

import android.os.Build
import com.myexam.app.data.local.SecureSessionStore
import com.myexam.app.data.remote.ApiErrorResponse
import com.myexam.app.data.remote.ExamRoomListItem
import com.myexam.app.data.remote.HealthResponse
import com.myexam.app.data.remote.HeartbeatRequest
import com.myexam.app.data.remote.HeartbeatResponse
import com.myexam.app.data.remote.JadwalPayload
import com.myexam.app.data.remote.JadwalTableRow
import com.myexam.app.data.remote.JoinExamRequest
import com.myexam.app.data.remote.JoinExamResponse
import com.myexam.app.data.remote.NetworkModule
import com.myexam.app.data.remote.SimulationRoom
import com.myexam.app.data.remote.StudentLoginRequest
import com.myexam.app.data.remote.StudentLoginResponse
import com.myexam.app.data.remote.SubmitExamRequest
import com.myexam.app.data.remote.SubmitExamResponse
import com.myexam.app.data.remote.VerifyAccessKeyRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import retrofit2.Response

data class VerifiedSchoolConfig(
    val accessKey: String,
    val schoolName: String,
    val serverUrl: String
)

class ExamRepository(
    private val sessionStore: SecureSessionStore,
    private val networkModule: NetworkModule
) {

    fun getDeviceInfo(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        return "Android ${Build.VERSION.RELEASE} · $manufacturer $model".trim()
    }

    suspend fun verifyAccessKey(rawAccessKey: String): Result<VerifiedSchoolConfig> =
        withContext(Dispatchers.IO) {
            val accessKey = rawAccessKey.trim()
            if (accessKey.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Kode akses sekolah wajib diisi."))
            }

            try {
                // 1. Ambil URL server & validasi key dari JSON https://myexam-urlandkey.vercel.app/api/views?keys=
                val registryResponse = networkModule.registryApi.fetchAccessKeyDirectory(accessKey)
                if (!registryResponse.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Gagal menghubungi layanan direktori sekolah (${registryResponse.code()}).")
                    )
                }

                val rawBody = registryResponse.body()?.string().orEmpty().trim()
                if (rawBody.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException("Kode akses sekolah tidak ditemukan.")
                    )
                }

                val matchedRegistry = parseRegistryMatch(rawBody, accessKey)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("Kode akses sekolah tidak cocok atau tidak terdaftar.")
                    )

                if (!matchedRegistry.valid) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Kode akses sekolah tidak aktif atau tidak valid.")
                    )
                }

                val discoveredUrl = networkModule.normalizeBaseUrl(matchedRegistry.url)
                    ?: return@withContext Result.failure(
                        IllegalStateException("URL server sekolah dari direktori tidak valid.")
                    )

                // 2. Verifikasi ke endpoint POST /api/auth/verify-access-key pada server sekolah
                val schoolApi = networkModule.getSchoolApi(discoveredUrl)
                val verifyResponse = schoolApi.verifyAccessKey(VerifyAccessKeyRequest(accessKey))

                if (!verifyResponse.isSuccessful) {
                    val errMsg = parseErrorMessage(verifyResponse)
                        ?: "Kode akses sekolah tidak valid."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }

                val body = verifyResponse.body()
                if (body == null || !body.valid) {
                    val errMsg = body?.error?.takeIf { it.isNotBlank() }
                        ?: "Kode akses sekolah tidak valid."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }

                val finalUrl = body.domainUrl
                    ?.let { networkModule.normalizeBaseUrl(it) }
                    ?: discoveredUrl
                val finalSchoolName = body.schoolName
                    ?.takeIf { it.isNotBlank() }
                    ?: matchedRegistry.schoolName.ifBlank { "Sekolah Terverifikasi" }

                sessionStore.saveSchoolConfig(
                    serverUrl = finalUrl,
                    schoolName = finalSchoolName,
                    accessKey = accessKey
                )

                Result.success(
                    VerifiedSchoolConfig(
                        accessKey = accessKey,
                        schoolName = finalSchoolName,
                        serverUrl = finalUrl
                    )
                )
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(e.message ?: "Terjadi kesalahan koneksi saat verifikasi.")
                )
            }
        }

    suspend fun loginStudent(username: String, password: String): Result<StudentLoginResponse> =
        withContext(Dispatchers.IO) {
            try {
                val api = networkModule.getSchoolApi()
                val response = api.studentLogin(
                    StudentLoginRequest(
                        username = username.trim(),
                        password = password
                    )
                )
                if (!response.isSuccessful) {
                    val errMsg = parseErrorMessage(response)
                        ?: "Username/NISN atau kata sandi salah."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }
                val body = response.body()
                    ?: return@withContext Result.failure(IllegalStateException("Respons login kosong."))
                if (body.token.isBlank()) {
                    return@withContext Result.failure(IllegalStateException("Token autentikasi tidak diterima."))
                }
                sessionStore.saveAuthSession(body.token, body.student)
                Result.success(body)
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(e.message ?: "Gagal terhubung ke server sekolah.")
                )
            }
        }

    suspend fun checkServerHealth(): Result<HealthResponse> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.checkHealth()
            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException("Server tidak merespons (${response.code()}).")
                )
            }
            val body = response.body()
                ?: return@withContext Result.failure(IllegalStateException("Respons health kosong."))
            if (body.status.equals("ok", ignoreCase = true)) {
                Result.success(body)
            } else {
                Result.failure(IllegalStateException("Status server: ${body.status}"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Tidak dapat menjangkau server."))
        }
    }

    suspend fun fetchSimulations(): Result<List<SimulationRoom>> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.getSimulations()
            if (!response.isSuccessful) {
                val errMsg = parseErrorMessage(response)
                    ?: "Gagal memuat ruang simulasi (${response.code()})."
                return@withContext Result.failure(IllegalStateException(errMsg))
            }
            val sims = response.body()?.simulations.orEmpty()
            Result.success(sims)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Gagal memuat ruang simulasi."))
        }
    }

    suspend fun fetchExamRooms(): Result<List<ExamRoomListItem>> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.getExamRooms()
            if (!response.isSuccessful) {
                // Jika endpoint khusus staf (401/403), kembalikan daftar kosong tanpa memblokir siswa
                return@withContext Result.success(emptyList())
            }
            val rawBody = response.body()?.string().orEmpty().trim()
            if (rawBody.isEmpty()) {
                return@withContext Result.success(emptyList())
            }
            Result.success(parseExamRoomsList(rawBody))
        } catch (_: Exception) {
            Result.success(emptyList())
        }
    }

    suspend fun joinExamRoom(roomToken: String): Result<JoinExamResponse> =
        withContext(Dispatchers.IO) {
            try {
                val api = networkModule.getSchoolApi()
                val response = api.joinExam(
                    JoinExamRequest(
                        roomToken = roomToken.trim().uppercase(),
                        deviceInfo = getDeviceInfo()
                    )
                )
                if (!response.isSuccessful) {
                    val errMsg = parseErrorMessage(response)
                        ?: "Gagal masuk ruang ujian (${response.code()})."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }
                val body = response.body()
                    ?: return@withContext Result.failure(IllegalStateException("Data ruang ujian kosong."))
                Result.success(body)
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(e.message ?: "Gagal terhubung ke ruang ujian.")
                )
            }
        }

    suspend fun joinSimulationRoom(
        simulationId: Int,
        resetSimulation: Boolean
    ): Result<JoinExamResponse> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.joinExam(
                JoinExamRequest(
                    simulationId = simulationId,
                    resetSimulation = resetSimulation,
                    deviceInfo = getDeviceInfo()
                )
            )
            if (!response.isSuccessful) {
                val errMsg = parseErrorMessage(response)
                    ?: "Gagal masuk ruang simulasi (${response.code()})."
                return@withContext Result.failure(IllegalStateException(errMsg))
            }
            val body = response.body()
                ?: return@withContext Result.failure(IllegalStateException("Data ruang simulasi kosong."))
            Result.success(body)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(e.message ?: "Gagal terhubung ke ruang simulasi.")
            )
        }
    }

    suspend fun sendHeartbeat(
        examRoomId: Int,
        remainingSeconds: Int,
        answers: Map<String, List<String>>,
        violationEvent: String?
    ): Result<HeartbeatResponse> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.sendHeartbeat(
                HeartbeatRequest(
                    examRoomId = examRoomId,
                    remainingSeconds = remainingSeconds,
                    answers = answers,
                    violationEvent = violationEvent,
                    deviceInfo = getDeviceInfo()
                )
            )
            if (!response.isSuccessful) {
                val errMsg = parseErrorMessage(response)
                    ?: "Heartbeat gagal (${response.code()})."
                return@withContext Result.failure(IllegalStateException(errMsg))
            }
            val body = response.body()
                ?: return@withContext Result.failure(IllegalStateException("Respons heartbeat kosong."))
            Result.success(body)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Koneksi heartbeat terputus."))
        }
    }

    suspend fun submitExam(
        examRoomId: Int,
        remainingSeconds: Int,
        autoSubmitted: Boolean,
        answers: Map<String, List<String>>
    ): Result<SubmitExamResponse> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.submitExam(
                SubmitExamRequest(
                    examRoomId = examRoomId,
                    remainingSeconds = remainingSeconds,
                    autoSubmitted = autoSubmitted,
                    answers = answers
                )
            )
            if (!response.isSuccessful) {
                val errMsg = parseErrorMessage(response)
                    ?: "Gagal mengumpulkan ujian (${response.code()})."
                return@withContext Result.failure(IllegalStateException(errMsg))
            }
            val body = response.body()
                ?: return@withContext Result.failure(IllegalStateException("Respons submit kosong."))
            Result.success(body)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Gagal mengirim jawaban ujian."))
        }
    }

    suspend fun fetchJadwalUjian(): Result<JadwalPayload> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.getJadwalRaw()
            if (!response.isSuccessful) {
                val errMsg = parseErrorMessage(response)
                    ?: "Gagal memuat jadwal ujian (${response.code()})."
                return@withContext Result.failure(IllegalStateException(errMsg))
            }
            val rawBody = response.body()?.string().orEmpty().trim()
            if (rawBody.isEmpty()) {
                return@withContext Result.success(JadwalPayload.Empty)
            }
            val payload = parseJadwalPayload(rawBody)
            Result.success(payload)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Gagal memuat jadwal ujian."))
        }
    }

    suspend fun fetchJadwalExcel(): Result<JadwalPayload> = withContext(Dispatchers.IO) {
        try {
            val api = networkModule.getSchoolApi()
            val response = api.getJadwalExcelRaw()
            if (!response.isSuccessful) {
                return@withContext Result.success(JadwalPayload.Empty)
            }
            val rawBody = response.body()?.string().orEmpty().trim()
            if (rawBody.isEmpty()) {
                return@withContext Result.success(JadwalPayload.Empty)
            }
            Result.success(parseJadwalPayload(rawBody))
        } catch (_: Exception) {
            Result.success(JadwalPayload.Empty)
        }
    }

    private fun parseJadwalPayload(rawJson: String): JadwalPayload {
        val obj = runCatching { JSONObject(rawJson) }.getOrNull() ?: return JadwalPayload.Empty

        // Mode Gambar: { "img": "https://..." }
        val imgRaw = obj.optString("img").trim()
        if (imgRaw.isNotEmpty() && !obj.isNull("img")) {
            val parsedUrl = imgRaw.toHttpUrlOrNull()
            if (parsedUrl != null && (parsedUrl.scheme == "https" || parsedUrl.scheme == "http")) {
                return JadwalPayload.Image(parsedUrl.toString())
            }
        }

        // Mode Excel: { "jadwal": [...] } atau { "jadwal": "..." }
        if (obj.has("jadwal") && !obj.isNull("jadwal")) {
            val rawJadwal = obj.opt("jadwal")
            when (rawJadwal) {
                is JSONArray -> {
                    val rows = mutableListOf<JadwalTableRow>()
                    for (i in 0 until rawJadwal.length()) {
                        val item = rawJadwal.optJSONObject(i) ?: continue
                        val fields = mutableListOf<Pair<String, String>>()
                        val keys = item.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = item.optString(k).trim()
                            if (v.isNotEmpty() && !item.isNull(k)) {
                                fields.add(k.replace('_', ' ') to v)
                            }
                        }
                        val subject = item.optString("Mata_Pelajaran")
                            .ifBlank { item.optString("mata_pelajaran") }
                            .ifBlank { item.optString("subject") }
                            .ifBlank { item.optString("title") }
                            .ifBlank { "Jadwal Ujian #${i + 1}" }
                        val datePart = item.optString("Hari_Tanggal")
                            .ifBlank { item.optString("tanggal") }
                        val timePart = item.optString("Jam")
                            .ifBlank { item.optString("waktu") }
                        val scheduleLine = listOf(datePart, timePart)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        val classLabel = item.optString("Kelas")
                            .ifBlank { item.optString("kelas") }
                            .takeIf { it.isNotBlank() }

                        if (fields.isNotEmpty()) {
                            rows.add(
                                JadwalTableRow(
                                    fields = fields,
                                    subjectTitle = subject,
                                    scheduleLine = scheduleLine,
                                    classLabel = classLabel
                                )
                            )
                        }
                    }
                    return if (rows.isEmpty()) JadwalPayload.Empty else JadwalPayload.Table(rows)
                }

                is String -> {
                    val text = rawJadwal.trim()
                    if (text.isEmpty()) return JadwalPayload.Empty
                    val parsedUrl = text.toHttpUrlOrNull()
                    val isHttpUrl = parsedUrl != null &&
                        (parsedUrl.scheme == "https" || parsedUrl.scheme == "http")
                    return JadwalPayload.Text(text = text, isUrl = isHttpUrl)
                }
            }
        }

        return JadwalPayload.Empty
    }

    private fun parseExamRoomsList(rawJson: String): List<ExamRoomListItem> {
        val parsed = runCatching { JSONTokener(rawJson).nextValue() }.getOrNull() ?: return emptyList()
        val array = when (parsed) {
            is JSONArray -> parsed
            is JSONObject -> parsed.optJSONArray("exam_rooms")
                ?: parsed.optJSONArray("rooms")
                ?: parsed.optJSONArray("data")
                ?: parsed.optJSONArray("items")
            else -> null
        } ?: return emptyList()

        val rooms = mutableListOf<ExamRoomListItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optInt("id", i + 1)
            val title = obj.optString("title").trim()
            if (title.isEmpty()) continue
            val subjectName = obj.optString("subject_name")
                .ifBlank { obj.optJSONObject("subject")?.optString("name").orEmpty() }
                .trim()
            val subjectCode = obj.optString("subject_code")
                .ifBlank { obj.optJSONObject("subject")?.optString("code").orEmpty() }
                .trim()
            val durationMinutes = obj.optInt("duration_minutes", 60)
            val status = obj.optString("status", "active").trim()
            val maxViolations = obj.optInt("max_violations", 3)
            val showResult = obj.optBoolean("show_result", false)

            rooms.add(
                ExamRoomListItem(
                    id = id,
                    title = title,
                    subjectName = subjectName,
                    subjectCode = subjectCode,
                    durationMinutes = durationMinutes,
                    status = status,
                    maxViolations = maxViolations,
                    showResult = showResult
                )
            )
        }
        return rooms
    }

    private data class RegistryMatch(
        val accessKey: String,
        val url: String,
        val schoolName: String,
        val valid: Boolean
    )

    private fun parseRegistryMatch(rawJson: String, targetKey: String): RegistryMatch? {
        val parsed = runCatching { JSONTokener(rawJson).nextValue() }.getOrNull() ?: return null
        return when (parsed) {
            is JSONArray -> findInJsonArray(parsed, targetKey)
            is JSONObject -> {
                if (parsed.has("access_key") || parsed.has("key")) {
                    extractIfMatching(parsed, targetKey)?.let { return it }
                }
                val listKeys = listOf("keys", "data", "views", "items", "results")
                for (listKey in listKeys) {
                    val arr = parsed.optJSONArray(listKey)
                    if (arr != null) {
                        findInJsonArray(arr, targetKey)?.let { return it }
                    }
                }
                val directEntry = parsed.optJSONObject(targetKey)
                    ?: parsed.keys().asSequence()
                        .firstOrNull { it.equals(targetKey, ignoreCase = true) }
                        ?.let { parsed.optJSONObject(it) }
                if (directEntry != null) {
                    val url = directEntry.optString("url")
                        .ifBlank { directEntry.optString("domain_url") }
                        .ifBlank { directEntry.optString("server_url") }
                    if (url.isNotBlank()) {
                        return RegistryMatch(
                            accessKey = targetKey,
                            url = url,
                            schoolName = directEntry.optString("school_name")
                                .ifBlank { directEntry.optString("name") },
                            valid = directEntry.optBoolean("valid", true)
                        )
                    }
                }
                val singleUrl = parsed.optString("url")
                    .ifBlank { parsed.optString("domain_url") }
                    .ifBlank { parsed.optString("server_url") }
                if (singleUrl.isNotBlank() && !parsed.has("access_key") && !parsed.has("key")) {
                    val validFlag = parsed.optBoolean("valid", true)
                    return RegistryMatch(
                        accessKey = targetKey,
                        url = singleUrl,
                        schoolName = parsed.optString("school_name")
                            .ifBlank { parsed.optString("name") },
                        valid = validFlag
                    )
                }
                null
            }
            else -> null
        }
    }

    private fun findInJsonArray(array: JSONArray, targetKey: String): RegistryMatch? {
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            extractIfMatching(obj, targetKey)?.let { return it }
        }
        return null
    }

    private fun extractIfMatching(obj: JSONObject, targetKey: String): RegistryMatch? {
        val itemKey = obj.optString("access_key").ifBlank { obj.optString("key") }.trim()
        if (!itemKey.equals(targetKey, ignoreCase = true)) return null
        val url = obj.optString("url")
            .ifBlank { obj.optString("domain_url") }
            .ifBlank { obj.optString("server_url") }
            .trim()
        if (url.isEmpty()) return null
        val schoolName = obj.optString("school_name")
            .ifBlank { obj.optString("name") }
            .trim()
        val valid = obj.optBoolean("valid", true)
        return RegistryMatch(
            accessKey = itemKey,
            url = url,
            schoolName = schoolName,
            valid = valid
        )
    }

    private fun <T> parseErrorMessage(response: Response<T>): String? {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()?.trim()
        if (raw.isNullOrEmpty()) return null
        return runCatching {
            val adapter = networkModule.moshi.adapter(ApiErrorResponse::class.java)
            val parsed = adapter.fromJson(raw)
            parsed?.error?.takeIf { it.isNotBlank() }
                ?: parsed?.message?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}
