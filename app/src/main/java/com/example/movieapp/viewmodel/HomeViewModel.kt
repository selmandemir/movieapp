package com.example.movieapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.BuildConfig
import com.example.movieapp.data.model.Movie
import com.example.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val nowPlaying: List<Movie> = emptyList(),
    val popular: List<Movie> = emptyList(),
    val topRated: List<Movie> = emptyList(),
    val upcoming: List<Movie> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val repository: MovieRepository = MovieRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val apiKey = BuildConfig.TMDB_API_KEY

    init {
        loadAllMovies()
    }

    fun loadAllMovies() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // 4 grubu paralel olarak yükle
            val nowPlayingDeferred = async { repository.getNowPlaying(apiKey) }
            val popularDeferred = async { repository.getPopular(apiKey) }
            val topRatedDeferred = async { repository.getTopRated(apiKey) }
            val upcomingDeferred = async { repository.getUpcoming(apiKey) }

            val nowPlayingResult = nowPlayingDeferred.await()
            val popularResult = popularDeferred.await()
            val topRatedResult = topRatedDeferred.await()
            val upcomingResult = upcomingDeferred.await()

            // Herhangi birinde hata varsa göster
            val error = listOf(nowPlayingResult, popularResult, topRatedResult, upcomingResult)
                .firstOrNull { it.isFailure }
                ?.exceptionOrNull()
                ?.let { getErrorMessage(it) }

            _uiState.value = HomeUiState(
                isLoading = false,
                nowPlaying = nowPlayingResult.getOrDefault(com.example.movieapp.data.model.MovieResponse(1, emptyList(), 1, 0)).results,
                popular = popularResult.getOrDefault(com.example.movieapp.data.model.MovieResponse(1, emptyList(), 1, 0)).results,
                topRated = topRatedResult.getOrDefault(com.example.movieapp.data.model.MovieResponse(1, emptyList(), 1, 0)).results,
                upcoming = upcomingResult.getOrDefault(com.example.movieapp.data.model.MovieResponse(1, emptyList(), 1, 0)).results,
                error = error
            )
        }
    }

    private fun getErrorMessage(e: Throwable): String {
        return when {
            e is java.net.UnknownHostException -> "İnternet bağlantısı yok. Lütfen bağlantınızı kontrol edin."
            e is java.net.SocketTimeoutException -> "Sunucu yanıt vermiyor. Lütfen tekrar deneyin."
            e.message?.contains("401") == true -> "Geçersiz API anahtarı."
            else -> "Bir hata oluştu: ${e.message}"
        }
    }
}
