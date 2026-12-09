package com.myexam.app.data.remote

import com.myexam.app.data.local.SecureSessionStore
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

class NetworkModule(
    private val sessionStore: SecureSessionStore
) {
    companion object {
        const val REGISTRY_BASE_URL = "https://myexam-urlandkeys-production.up.railway.app/"

        private val PUBLIC_PATHS = setOf(
            "/api/health",
            "/api/auth/verify-access-key",
            "/api/auth/student-login",
            "/api/jadwal",
            "/api/jadwal/excel"
        )
    }

    private val heartbeatAdapterFactory = object : JsonAdapter.Factory {
        override fun create(
            type: Type,
            annotations: MutableSet<out Annotation>,
            moshi: Moshi
        ): JsonAdapter<*>? {
            if (Types.getRawType(type) != HeartbeatRequest::class.java) return null
            val listType = Types.newParameterizedType(List::class.java, String::class.java)
            val mapType = Types.newParameterizedType(Map::class.java, String::class.java, listType)
            val mapAdapter: JsonAdapter<Map<String, List<String>>> = moshi.adapter(mapType)

            return object : JsonAdapter<HeartbeatRequest>() {
                override fun fromJson(reader: JsonReader): HeartbeatRequest? = null

                override fun toJson(writer: JsonWriter, value: HeartbeatRequest?) {
                    if (value == null) {
                        writer.nullValue()
                        return
                    }
                    val previousSerializeNulls = writer.serializeNulls
                    writer.beginObject()
                    writer.name("exam_room_id").value(value.examRoomId)
                    writer.name("remaining_seconds").value(value.remainingSeconds)
                    writer.name("answers")
                    mapAdapter.toJson(writer, value.answers)
                    writer.serializeNulls = true
                    writer.name("violation_event").value(value.violationEvent)
                    writer.serializeNulls = previousSerializeNulls
                    writer.name("device_info").value(value.deviceInfo)
                    writer.endObject()
                }
            }
        }
    }

    val moshi: Moshi = Moshi.Builder()
        .add(heartbeatAdapterFactory)
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val token = sessionStore.getJwtToken()

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (path !in PUBLIC_PATHS && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val schoolOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val registryOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val registryApi: RegistryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(REGISTRY_BASE_URL)
            .client(registryOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RegistryApiService::class.java)
    }

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var cachedApiService: MyExamApiService? = null

    fun getSchoolApi(baseUrlOverride: String? = null): MyExamApiService {
        val rawUrl = baseUrlOverride ?: sessionStore.getServerUrl()
            ?: throw IllegalStateException("URL server sekolah belum dikonfigurasi.")
        val normalized = normalizeBaseUrl(rawUrl)
            ?: throw IllegalArgumentException("Format URL server sekolah tidak valid.")

        val existing = cachedApiService
        if (existing != null && cachedBaseUrl == normalized) {
            return existing
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(normalized)
            .client(schoolOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val created = retrofit.create(MyExamApiService::class.java)
        cachedBaseUrl = normalized
        cachedApiService = created
        return created
    }

    fun normalizeBaseUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        val withTrailingSlash = if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        val parsed = withTrailingSlash.toHttpUrlOrNull() ?: return null
        if (parsed.scheme != "https" && parsed.scheme != "http") return null
        return parsed.toString()
    }
}
