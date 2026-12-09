package com.myexam.app.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface RegistryApiService {
    @GET("api/views")
    suspend fun fetchAccessKeyDirectory(
        @Query("keys") accessKey: String
    ): Response<ResponseBody>
}

interface MyExamApiService {
    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("api/auth/verify-access-key")
    suspend fun verifyAccessKey(
        @Body request: VerifyAccessKeyRequest
    ): Response<VerifyAccessKeyResponse>

    @POST("api/auth/student-login")
    suspend fun studentLogin(
        @Body request: StudentLoginRequest
    ): Response<StudentLoginResponse>

    @GET("api/exam/simulations")
    suspend fun getSimulations(): Response<SimulationsResponse>

    @GET("api/exam-rooms")
    suspend fun getExamRooms(): Response<ResponseBody>

    @POST("api/exam/join")
    suspend fun joinExam(
        @Body request: JoinExamRequest
    ): Response<JoinExamResponse>

    @POST("api/exam/heartbeat")
    suspend fun sendHeartbeat(
        @Body request: HeartbeatRequest
    ): Response<HeartbeatResponse>

    @POST("api/exam/submit")
    suspend fun submitExam(
        @Body request: SubmitExamRequest
    ): Response<SubmitExamResponse>

    @GET("api/jadwal")
    suspend fun getJadwalRaw(): Response<ResponseBody>

    @GET("api/jadwal/excel")
    suspend fun getJadwalExcelRaw(): Response<ResponseBody>
}
