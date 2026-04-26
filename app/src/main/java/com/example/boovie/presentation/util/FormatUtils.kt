package com.example.boovie.presentation.util


fun formatDuration(ms: Long): String {
    if (ms <= 0) return "0:00"

    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}


fun formatTimerCountdown(remainingMs: Long): String = formatDuration(remainingMs)


fun formatSpeed(speed: Float): String {
    return if (speed % 1f == 0f) "${speed.toInt()}×" else "${speed}×"
}
