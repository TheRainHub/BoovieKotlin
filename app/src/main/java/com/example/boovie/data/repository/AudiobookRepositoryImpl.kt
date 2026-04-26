package com.example.boovie.data.repository

import com.example.boovie.data.local.db.AudiobookDao
import com.example.boovie.data.local.db.toDomain
import com.example.boovie.data.local.db.toEntity
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.domain.repository.AudiobookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class AudiobookRepositoryImpl @Inject constructor(
    private val dao: AudiobookDao
) : AudiobookRepository {

    override fun getAll(): Flow<List<Audiobook>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<Audiobook>> =
        dao.search(query).map { list -> list.map { it.toDomain() } }


    override suspend fun getById(id: Long): Audiobook? =
        dao.getById(id)?.toDomain()

    override suspend fun add(audiobook: Audiobook): Long =
        dao.insert(audiobook.toEntity())

    override suspend fun update(audiobook: Audiobook) =
        dao.update(audiobook.toEntity())

    override suspend fun deleteById(id: Long) =
        dao.deleteById(id)

    override suspend fun deleteByIds(ids: List<Long>) =
        dao.deleteByIds(ids)

    override suspend fun saveProgress(id: Long, positionMs: Long) =
        dao.saveProgress(id, positionMs)
}
