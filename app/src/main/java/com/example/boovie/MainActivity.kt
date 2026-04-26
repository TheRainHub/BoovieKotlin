package com.example.boovie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.boovie.presentation.theme.BowieTheme
import com.example.boovie.presentation.theme.Gold400
import com.example.boovie.presentation.theme.Stone900
import dagger.hilt.android.AndroidEntryPoint

/**
 * Единственная Activity приложения.
 *
 * @AndroidEntryPoint — говорит Hilt: "В эту Activity (и все её
 * Composable-функции) можно внедрять зависимости".
 *
 * enableEdgeToEdge() — разрешает контенту рисоваться под
 * системными барами (статус-бар, нав-бар).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BowieTheme {
                // Временная заглушка — потом заменим на AppNavigation
                BowieAppContent()
            }
        }
    }
}

/**
 * Временный экран-заглушка. Показывает название приложения
 * чтобы убедиться что тема работает правильно.
 * Заменим на NavHost в Часе 4.
 */
@Composable
fun BowieAppContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone900)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Boowie 🎧",
            style = MaterialTheme.typography.headlineLarge,
            color = Gold400
        )
    }
}