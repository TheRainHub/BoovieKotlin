package com.example.boovie.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.boovie.data.local.db.AudiobookDao
import com.example.boovie.data.local.db.AudiobookEntity // Проверьте этот импорт
import com.example.boovie.data.local.db.BowieDatabase
import com.example.boovie.data.repository.AudiobookRepositoryImpl
import com.example.boovie.domain.repository.AudiobookRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        daoProvider: Provider<AudiobookDao>
    ): BowieDatabase {
        return Room.databaseBuilder(
            context,
            BowieDatabase::class.java,
            "boovie.db"
        )

            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = daoProvider.get()

                        dao.insert(
                            AudiobookEntity(
                                title = "Harry Potter and the Prisoner of Azkaban",
                                author = "J.K. Rowling",
                                filePath = "",
                                coverPath = "https://m.media-amazon.com/images/I/81DkH0yVw5L._SL1500_.jpg",
                                durationMs = 36180000L,
                                progressMs = 673000L,
                                addedAt = System.currentTimeMillis() - 10000,
                                notes = ""
                            )
                        )

                        dao.insert(
                            AudiobookEntity(
                                title = "The Lord of the Rings: The Fellowship of the Ring",
                                author = "J.R.R. Tolkien",
                                filePath = "",
                                coverPath = "https://m.media-amazon.com/images/I/81XH+m22mjL._SL1500_.jpg",
                                durationMs = 68400000L,
                                progressMs = 3600000L,
                                addedAt = System.currentTimeMillis(),
                                notes = ""
                            )
                        )
                    }
                }
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideAudiobookDao(database: BowieDatabase): AudiobookDao {
        return database.audiobookDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindAudiobookRepository(
        impl: AudiobookRepositoryImpl
    ): AudiobookRepository
}