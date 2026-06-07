package com.example.movieapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.BuildConfig
import com.example.movieapp.data.model.Movie
import com.example.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val results: List<Movie> = emptyList(),
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

class SearchViewModel(
    private val repository: MovieRepository = MovieRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val apiKey = BuildConfig.TMDB_API_KEY
    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                results = emptyList(),
                currentPage = 1,
                totalPages = 1,
                error = null
            )
            return
        }

        // Kullanıcı yazmayı bırakınca 500ms sonra arama yap (debounce)
        searchJob = viewModelScope.launch {
            delay(500)
            searchMovies(query, page = 1)
        }
    }

    private suspend fun searchMovies(query: String, page: Int) {
        if (page == 1) {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        } else {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
        }

        val result = repository.searchMovies(apiKey, query, page)

        result.onSuccess { response ->
            val newMovies = if (page == 1) response.results
                           else _uiState.value.results + response.results

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isLoadingMore = false,
                results = newMovies,
                currentPage = response.page,
                totalPages = response.totalPages,
                error = null
            )
        }.onFailure { e ->
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isLoadingMore = false,
                error = getErrorMessage(e)
            )
        }
    }

    // Sonsuz kaydırma: sonraki sayfayı yükle
    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || state.currentPage >= state.totalPages || state.query.isBlank()) return

        viewModelScope.launch {
            searchMovies(state.query, state.currentPage + 1)
        }
    }

    private fun getErrorMessage(e: Throwable): String {
        return when {
            e is java.net.UnknownHostException -> "İnternet bağlantısı yok."
            else -> "Bir hata oluştu: ${e.message}"
        }
    }
}
