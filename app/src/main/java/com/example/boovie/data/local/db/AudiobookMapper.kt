package com.example.boovie.data.local.db

import com.example.boovie.domain.model.Audiobook


fun AudiobookEntity.toDomain(): Audiobook = Audiobook(
    id = id,
    title = title,
    author = author,
    filePath = filePath,
    coverPath = coverPath,
    durationMs = durationMs,
    progressMs = progressMs,
    addedAt = addedAt,
    notes = notes
)

fun Audiobook.toEntity(): AudiobookEntity = AudiobookEntity(
    id = id,
    title = title,
    author = author,
    filePath = filePath,
    coverPath = coverPath,
    durationMs = durationMs,
    progressMs = progressMs,
    addedAt = addedAt,
    notes = notes
)
