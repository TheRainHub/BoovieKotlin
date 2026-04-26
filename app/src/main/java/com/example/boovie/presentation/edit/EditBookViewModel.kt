package com.example.boovie.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.domain.usecase.AudiobookUseCases
import com.example.boovie.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditBookUiState(
    val title: String = "",
    val author: String = "",
    val notes: String = "",
    val filePath: String = "",
    val durationMs: Long = 0L,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isNewBook: Boolean = true
)

@HiltViewModel
class EditBookViewModel @Inject constructor(
    private val useCases: AudiobookUseCases,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val audiobookId: Long =
        savedStateHandle.get<Long>("audiobookId") ?: Screen.EditBook.NEW_BOOK_ID

    private val _uiState = MutableStateFlow(EditBookUiState())
    val uiState: StateFlow<EditBookUiState> = _uiState.asStateFlow()

    init {
        if (audiobookId != Screen.EditBook.NEW_BOOK_ID) {
            loadBook()
        } else {
            _uiState.update { it.copy(isNewBook = true) }
        }
    }

    private fun loadBook() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val book = useCases.getById(audiobookId)
            if (book != null) {
                _uiState.update {
                    it.copy(
                        title = book.title,
                        author = book.author,
                        notes = book.notes,
                        filePath = book.filePath,
                        durationMs = book.durationMs,
                        isLoading = false,
                        isNewBook = false
                    )
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }

    fun onFilePicked(uri: String, displayName: String, durationMs: Long) {
        _uiState.update {
            it.copy(
                filePath = uri,
                durationMs = durationMs,
                title = if (it.title.isBlank())
                    displayName.removeSuffix(".mp3").removeSuffix(".m4b")
                else it.title
            )
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Write title") }
            return
        }

        viewModelScope.launch {
            if (state.isNewBook) {
                if (state.filePath.isBlank()) {
                    _uiState.update { it.copy(error = "Select audio file") }
                    return@launch
                }
                val newBook = Audiobook(
                    title = state.title.trim(),
                    author = state.author.trim().ifBlank { "Unknown author" },
                    filePath = state.filePath,
                    durationMs = state.durationMs,
                    notes = state.notes.trim()
                )
                useCases.add(newBook)
            } else {

                val existing = useCases.getById(audiobookId) ?: return@launch
                useCases.update(
                    existing.copy(
                        title = state.title.trim(),
                        author = state.author.trim().ifBlank { "Unknown author" },
                        notes = state.notes.trim()
                    )
                )
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
