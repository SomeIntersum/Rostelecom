package com.example.rostelecom.domain.repository

interface SessionRepository {
    fun getToken(): String?
    fun clearSession()
    fun getUserId(): Long?
}
