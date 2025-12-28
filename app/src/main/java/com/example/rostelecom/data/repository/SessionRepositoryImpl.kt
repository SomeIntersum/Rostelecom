package com.example.rostelecom.data.repository

import com.example.rostelecom.data.preference.PreferenceManager
import com.example.rostelecom.domain.repository.SessionRepository
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val prefs: PreferenceManager
) : SessionRepository {

    override fun getToken(): String? = prefs.getToken()

    override fun getUserId(): Long? = prefs.getUserId()

    override fun clearSession() {
        prefs.clearAll()
    }
}
