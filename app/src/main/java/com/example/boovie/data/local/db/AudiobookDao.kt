package com.example.boovie.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow


@Dao
interface AudiobookDao {

    @Query("SELECT * FROM audiobooks ORDER BY addedAt DESC")
    fun getAll(): Flow<List<AudiobookEntity>>

    @Query("""
        SELECT * FROM audiobooks 
        WHERE LOWER(title) LIKE '%' || LOWER(:q) || '%' 
           OR LOWER(author) LIKE '%' || LOWER(:q) || '%'
        ORDER BY addedAt DESC
    """)
    fun search(q: String): Flow<List<AudiobookEntity>>

    @Query("SELECT * FROM audiobooks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AudiobookEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AudiobookEntity): Long

    @Update
    suspend fun update(entity: AudiobookEntity)

    @Query("DELETE FROM audiobooks WHERE id = :id")
    suspend fun deleteById(id: Long)


    @Query("DELETE FROM audiobooks WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("UPDATE audiobooks SET progressMs = :positionMs WHERE id = :id")
    suspend fun saveProgress(id: Long, positionMs: Long)
}
