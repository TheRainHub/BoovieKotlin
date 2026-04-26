package com.example.boovie.presentation.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.domain.usecase.AudiobookUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val audiobooks: List<Audiobook> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedIds: Set<Long> = emptySet(),
    val isSelectionMode: Boolean = false,
    val bookToDelete: Audiobook? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val useCases: AudiobookUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadAudiobooks()
    }

    private fun loadAudiobooks() {
        viewModelScope.launch {
            useCases.getAll()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
                }
                .collect { books ->
                    _uiState.update { it.copy(audiobooks = books, isLoading = false) }
                }
        }
    }


    fun onFilePicked(uri: Uri, displayName: String, durationMs: Long) {
        viewModelScope.launch {
            try {
                val audiobook = Audiobook(
                    title = displayName.removeSuffix(".mp3").removeSuffix(".m4b"),
                    author = "Unknown author",
                    filePath = uri.toString(),
                    durationMs = durationMs
                )
                useCases.add(audiobook)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Error message: ${e.message}") }
            }
        }
    }


    fun showDeleteDialog(audiobook: Audiobook) {
        _uiState.update { it.copy(bookToDelete = audiobook) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(bookToDelete = null) }
    }

    fun confirmDelete() {
        val book = _uiState.value.bookToDelete ?: return
        viewModelScope.launch {
            useCases.delete(book.id)
            _uiState.update { it.copy(bookToDelete = null) }
        }
    }

    fun enterSelectionMode(id: Long) {
        _uiState.update {
            it.copy(isSelectionMode = true, selectedIds = setOf(id))
        }
    }

    fun toggleSelection(id: Long) {
        _uiState.update { state ->
            val newSet = if (id in state.selectedIds)
                state.selectedIds - id
            else
                state.selectedIds + id
            state.copy(
                selectedIds = newSet,
                isSelectionMode = newSet.isNotEmpty()
            )
        }
    }

    fun exitSelectionMode() {
        _uiState.update { it.copy(isSelectionMode = false, selectedIds = emptySet()) }
    }

    // Удалить все выбранные книги одним запросом в БД
    fun deleteSelected() {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            useCases.deleteMultiple(ids)
            exitSelectionMode()
        }
    }

    // ── Сброс ошибки ─────────────────────────────────────────

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
