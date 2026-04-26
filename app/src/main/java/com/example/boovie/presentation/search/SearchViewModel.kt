package com.example.boovie.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.domain.usecase.AudiobookUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class SearchUiState(
    val query: String = "",
    val results: List<Audiobook> = emptyList(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false
)

@HiltViewModel
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel @Inject constructor(
    private val useCases: AudiobookUseCases
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val searchQuery = _searchQuery.asStateFlow()
    val uiState: StateFlow<SearchUiState> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {

                flowOf(SearchUiState(query = query, results = emptyList(), isSearching = false, hasSearched = false))
            } else {
                useCases.search(query).map { books ->
                    SearchUiState(query = query, results = books, isSearching = false, hasSearched = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchUiState()
        )

    fun onQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun clearQuery() {
        _searchQuery.value = ""
    }
}