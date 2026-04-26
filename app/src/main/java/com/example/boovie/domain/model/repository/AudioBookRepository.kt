package com.example.boovie.domain.model.repository

import kotlinx.coroutines.flow.Flow
import com.example.boovie.domain.model.Audiobook


interface AudiobookRepository {
    fun getAll(): Flow<List<Audiobook>>
    fun search(query: String): Flow<List<Audiobook>> 
    suspend fun getById(id: Long): Audiobook?
    suspend fun add(audiobook: Audiobook): Long
    suspend fun update(audiobook: Audiobook)
    suspend fun deleteById(id: Long)
    suspend fun deleteByIds(ids: List<Long>) 
    suspend fun saveProgress(id: Long, positionMs: Long)
}
