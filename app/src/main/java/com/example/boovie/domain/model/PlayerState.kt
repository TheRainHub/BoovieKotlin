package com.example.boovie.domain.model


data class PlayerState(

    val audiobook: Audiobook? = null,
    val isPlaying: Boolean = false,

    val currentPositionMs: Long = 0L,

    val durationMs: Long = 0L,

    val playbackSpeed: Float = 1.0f,

    val sleepTimerRemainingMs: Long = 0L,

    val isSleepTimerActive: Boolean = false
)

val PLAYBACK_SPEEDS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)


val SLEEP_TIMER_OPTIONS = listOf(5, 10, 15, 30, 45, 60)
