package com.example.rostelecom

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Главный Application-класс.
 * Нужен для инициализации Hilt во всём приложении.
 */
@HiltAndroidApp
class RostelecomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Инициализация при необходимости
    }
}