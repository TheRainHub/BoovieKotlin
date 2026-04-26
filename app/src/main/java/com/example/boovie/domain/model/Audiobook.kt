package com.example.boovie.domain.model


data class Audiobook(

    val id: Long = 0,

    val title: String,
    val author: String,

    val filePath: String,

    val coverPath: String? = null,

    val durationMs: Long = 0L,
    val progressMs: Long = 0L,

    val addedAt: Long = System.currentTimeMillis(),

    val notes: String = ""
) {
    val progressFraction: Float
        get() = if (durationMs > 0) (progressMs / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isFinished: Boolean
        get() = progressFraction >= 0.98f
}
