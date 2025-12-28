package com.example.rostelecom.data.preference

import android.content.Context
import com.example.rostelecom.security.EncryptionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PreferenceManager @Inject constructor(
    @ApplicationContext context: Context,
    private val encryptionManager: EncryptionManager
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ----------------------------
    // Token (SECURE) + migration
    // ----------------------------
    fun saveToken(token: String) {
        if (token.isBlank()) return

        // 1) Пишем в secure storage
        encryptionManager.putString(KEY_AUTH_TOKEN, token)

        // 2) На всякий случай удаляем из обычных prefs (чтобы не светился в xml)
        prefs.edit().remove(KEY_AUTH_TOKEN).apply()
    }

    fun getToken(): String? {
        // 1) Сначала пытаемся прочитать secure storage
        val secureToken = encryptionManager.getString(KEY_AUTH_TOKEN)
        if (!secureToken.isNullOrBlank()) return secureToken

        // 2) Если secure пустой — возможно токен лежит по-старому в app_prefs.
        // Тогда мигрируем: переносим в secure и удаляем из app_prefs.
        val legacyToken = prefs.getString(KEY_AUTH_TOKEN, null)
        if (!legacyToken.isNullOrBlank()) {
            encryptionManager.putString(KEY_AUTH_TOKEN, legacyToken)
            prefs.edit().remove(KEY_AUTH_TOKEN).apply()
            return legacyToken
        }

        return null
    }

    fun clearToken() {
        encryptionManager.remove(KEY_AUTH_TOKEN)
        prefs.edit().remove(KEY_AUTH_TOKEN).apply()
    }

    // На будущее под refresh token (тоже в secure)
    fun saveRefreshToken(refreshToken: String) {
        encryptionManager.putString(KEY_REFRESH_TOKEN, refreshToken)
        prefs.edit().remove(KEY_REFRESH_TOKEN).apply()
    }

    fun getRefreshToken(): String? {
        val secure = encryptionManager.getString(KEY_REFRESH_TOKEN)
        if (!secure.isNullOrBlank()) return secure

        val legacy = prefs.getString(KEY_REFRESH_TOKEN, null)
        if (!legacy.isNullOrBlank()) {
            encryptionManager.putString(KEY_REFRESH_TOKEN, legacy)
            prefs.edit().remove(KEY_REFRESH_TOKEN).apply()
            return legacy
        }

        return null
    }

    fun clearRefreshToken() {
        encryptionManager.remove(KEY_REFRESH_TOKEN)
        prefs.edit().remove(KEY_REFRESH_TOKEN).apply()
    }

    // ----------------------------
    // UserId (NOT SECURE)
    // ----------------------------
    fun saveUserId(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Long? {
        val value = prefs.getLong(KEY_USER_ID, DEFAULT_LONG)
        return if (value == DEFAULT_LONG) null else value
    }

    fun clearUserId() {
        prefs.edit().remove(KEY_USER_ID).apply()
    }

    // ----------------------------
    // Remember Me (NOT SECURE)
    // ----------------------------
    fun setRememberMe(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, enabled).apply()
    }

    fun isRememberMeEnabled(): Boolean {
        return prefs.getBoolean(KEY_REMEMBER_ME, false)
    }

    // ----------------------------
    // Helpers
    // ----------------------------
    fun clearAll() {
        encryptionManager.clear()
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val DEFAULT_LONG = -1L
        private const val KEY_REMEMBER_ME = "remember_me"
    }
}
