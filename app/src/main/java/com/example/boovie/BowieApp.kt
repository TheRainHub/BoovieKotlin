package com.example.boovie

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Точка входа приложения.
 *
 * @HiltAndroidApp — говорит Hilt: "Это корень DI-графа, сгенерируй
 * весь необходимый код для внедрения зависимостей".
 * Без этой аннотации Hilt не будет работать.
 */
@HiltAndroidApp
class BowieApp : Application()
