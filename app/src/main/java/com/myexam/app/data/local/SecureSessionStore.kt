package com.myexam.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.myexam.app.data.remote.StudentProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class SecureSessionStore(context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val profileAdapter = moshi.adapter(StudentProfile::class.java)

    private val prefs: SharedPreferences by lazy {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        EncryptedSharedPreferences.create(
            PREFS_FILE_NAME,
            masterKeyAlias,
            context.applicationContext,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    @Volatile
    private var inMemoryToken: String? = null

    fun saveSchoolConfig(serverUrl: String, schoolName: String, accessKey: String) {
        prefs.edit()
            .putString(KEY_SERVER_URL, serverUrl)
            .putString(KEY_SCHOOL_NAME, schoolName)
            .putString(KEY_ACCESS_KEY, accessKey)
            .apply()
    }

    fun getServerUrl(): String? = prefs.getString(KEY_SERVER_URL, null)

    fun getSchoolName(): String? = prefs.getString(KEY_SCHOOL_NAME, null)

    fun getAccessKey(): String? = prefs.getString(KEY_ACCESS_KEY, null)

    fun hasSchoolConfig(): Boolean = !getServerUrl().isNullOrBlank()

    fun saveAuthSession(token: String, student: StudentProfile) {
        inMemoryToken = token
        val profileJson = profileAdapter.toJson(student)
        prefs.edit()
            .putString(KEY_JWT_TOKEN, token)
            .putString(KEY_STUDENT_PROFILE, profileJson)
            .apply()
    }

    fun getJwtToken(): String? {
        val cached = inMemoryToken
        if (!cached.isNullOrBlank()) return cached
        val persisted = prefs.getString(KEY_JWT_TOKEN, null)
        inMemoryToken = persisted
        return persisted
    }

    fun getStudentProfile(): StudentProfile? {
        val raw = prefs.getString(KEY_STUDENT_PROFILE, null) ?: return null
        return runCatching { profileAdapter.fromJson(raw) }.getOrNull()
    }

    fun hasActiveAuthSession(): Boolean {
        return !getJwtToken().isNullOrBlank() && getStudentProfile() != null
    }

    fun clearAuthSession() {
        inMemoryToken = null
        prefs.edit()
            .remove(KEY_JWT_TOKEN)
            .remove(KEY_STUDENT_PROFILE)
            .apply()
    }

    fun clearAll() {
        inMemoryToken = null
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_FILE_NAME = "myexam_secure_prefs"
        private const val KEY_SERVER_URL = "server_url"
        private const val KEY_SCHOOL_NAME = "school_name"
        private const val KEY_ACCESS_KEY = "access_key"
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_STUDENT_PROFILE = "student_profile"
    }
}
