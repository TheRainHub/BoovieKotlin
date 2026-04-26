package com.example.boovie.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "audiobooks")
data class AudiobookEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,
    val author: String,
    val filePath: String,

    val coverPath: String?,

    val durationMs: Long,
    val progressMs: Long,
    val addedAt: Long,
    val notes: String


)
