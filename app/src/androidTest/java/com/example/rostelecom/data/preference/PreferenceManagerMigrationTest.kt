package com.example.rostelecom.data.preference

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.rostelecom.security.EncryptionManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferenceManagerMigrationTest {

    private lateinit var context: Context
    private lateinit var encryptionManager: EncryptionManager
    private lateinit var preferenceManager: PreferenceManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        encryptionManager = EncryptionManager(context)
        preferenceManager = PreferenceManager(context, encryptionManager)

        // Чистим всё перед тестом, чтобы не было влияния от прошлых запусков
        preferenceManager.clearAll()
    }

    @Test
    fun legacyToken_isMigratedToSecure_andRemovedFromLegacyPrefs() {
        val legacyToken = "legacy-token-123"

        // 1) Имитируем старое хранение токена в обычных SharedPreferences (app_prefs)
        val legacyPrefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        legacyPrefs.edit().putString("auth_token", legacyToken).apply()

        // Убедимся, что secure storage пустой до миграции
        assertNull(encryptionManager.getString("auth_token"))

        // 2) Вызываем getToken() -> должен сработать механизм миграции
        val token = preferenceManager.getToken()

        // 3) Проверяем: вернул старый токен
        assertEquals(legacyToken, token)

        // 4) Проверяем: токен перенесён в secure storage
        assertEquals(legacyToken, encryptionManager.getString("auth_token"))

        // 5) Проверяем: токен удалён из legacy prefs
        assertNull(legacyPrefs.getString("auth_token", null))
    }

    @Test
    fun secureToken_hasPriority_overLegacyPrefs() {
        val secureToken = "secure-token-abc"
        val legacyToken = "legacy-token-zzz"

        // legacy кладём в обычные prefs
        val legacyPrefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        legacyPrefs.edit().putString("auth_token", legacyToken).apply()

        // secure кладём через EncryptionManager (как делает saveToken)
        encryptionManager.putString("auth_token", secureToken)

        val token = preferenceManager.getToken()

        // Должен вернуться secure, а legacy можно оставить/мигрировать не надо
        assertEquals(secureToken, token)
    }
}
