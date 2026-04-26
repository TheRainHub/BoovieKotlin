package com.example.boovie.domain.usecase

import com.example.boovie.domain.model.Audiobook
import com.example.boovie.domain.repository.AudiobookRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllAudiobooksUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    operator fun invoke(): Flow<List<Audiobook>> = repository.getAll()
}

class SearchAudiobooksUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    operator fun invoke(query: String): Flow<List<Audiobook>> =
        repository.search(query)
}

class GetAudiobookByIdUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(id: Long): Audiobook? =
        repository.getById(id)
}

class AddAudiobookUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(audiobook: Audiobook): Long =
        repository.add(audiobook)
}

class UpdateAudiobookUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(audiobook: Audiobook) =
        repository.update(audiobook)
}

class DeleteAudiobookUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(id: Long) =
        repository.deleteById(id)
}

class DeleteMultipleAudiobooksUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(ids: Set<Long>) =
        repository.deleteByIds(ids.toList())
}

class SaveProgressUseCase @Inject constructor(
    private val repository: AudiobookRepository
) {
    suspend operator fun invoke(id: Long, positionMs: Long) =
        repository.saveProgress(id, positionMs)
}

data class AudiobookUseCases @Inject constructor(
    val getAll: GetAllAudiobooksUseCase,
    val search: SearchAudiobooksUseCase,
    val getById: GetAudiobookByIdUseCase,
    val add: AddAudiobookUseCase,
    val update: UpdateAudiobookUseCase,
    val delete: DeleteAudiobookUseCase,
    val deleteMultiple: DeleteMultipleAudiobooksUseCase,
    val saveProgress: SaveProgressUseCase
)
