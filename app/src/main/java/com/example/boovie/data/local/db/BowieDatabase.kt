package com.example.boovie.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(
    entities = [AudiobookEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BowieDatabase : RoomDatabase() {

    abstract fun audiobookDao(): AudiobookDao
}
