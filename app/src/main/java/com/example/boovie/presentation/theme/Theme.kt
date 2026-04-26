package com.example.boovie.presentation.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ═══════════════════════════════════════════════════════
//  BowieTheme — тёмная тема Fantasy Nature
//  darkColorScheme маппит наши цвета на роли Material3
// ═══════════════════════════════════════════════════════

private val BowieDarkColorScheme = darkColorScheme(
    // Gold — основной акцент (кнопка Play, прогресс)
    primary = Gold400,
    onPrimary = Stone900,
    primaryContainer = Gold500,
    onPrimaryContainer = Stone50,

    // Ivy — вторичный акцент (таймер сна)
    secondary = Ivy400,
    onSecondary = Stone900,
    secondaryContainer = Ivy700,
    onSecondaryContainer = Ivy200,

    // Дополнительный
    tertiary = Gold300,
    onTertiary = Stone900,

    // Фон и поверхности
    background = Stone900,
    onBackground = Stone100,
    surface = Stone800,
    onSurface = Stone100,
    surfaceVariant = Stone700,
    onSurfaceVariant = Stone400,

    // Границы
    outline = Stone700,
    outlineVariant = Stone600,

    // Ошибки
    error = ErrorRed,
    onError = Stone50,

    // Инверсия (snackbar и т.д.)
    inverseSurface = Stone50,
    inverseOnSurface = Stone900,
    inversePrimary = Gold500,

    // Затемнение для модальных окон
    scrim = Color(0xCC000000)
)

@Composable
fun BowieTheme(content: @Composable () -> Unit) {
    val colorScheme = BowieDarkColorScheme

    // Красим системные бары в цвет фона
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Stone900.toArgb()
            window.navigationBarColor = Stone900.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BowieTypography,
        content = content
    )
}
