package com.example.movieapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.BuildConfig
import com.example.movieapp.data.model.MovieDetail
import com.example.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = false,
    val movie: MovieDetail? = null,
    val error: String? = null
)

class DetailViewModel(
    private val repository: MovieRepository = MovieRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val apiKey = BuildConfig.TMDB_API_KEY

    fun loadMovieDetail(movieId: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)

            val result = repository.getMovieDetail(apiKey, movieId)

            result.onSuccess { detail ->
                _uiState.value = DetailUiState(movie = detail)
            }.onFailure { e ->
                _uiState.value = DetailUiState(
                    error = when {
                        e is java.net.UnknownHostException -> "İnternet bağlantısı yok."
                        e.message?.contains("404") == true -> "Film bulunamadı."
                        else -> "Bir hata oluştu: ${e.message}"
                    }
                )
            }
        }
    }
}
