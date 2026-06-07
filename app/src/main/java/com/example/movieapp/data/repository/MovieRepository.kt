package com.example.movieapp.data.repository

import com.example.movieapp.data.api.RetrofitInstance
import com.example.movieapp.data.api.TmdbApiService
import com.example.movieapp.data.model.MovieDetail
import com.example.movieapp.data.model.MovieResponse

class MovieRepository(
    private val api: TmdbApiService = RetrofitInstance.api
) {

    suspend fun getNowPlaying(apiKey: String, page: Int = 1): Result<MovieResponse> {
        return try {
            Result.success(api.getNowPlaying(apiKey, page = page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPopular(apiKey: String, page: Int = 1): Result<MovieResponse> {
        return try {
            Result.success(api.getPopular(apiKey, page = page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTopRated(apiKey: String, page: Int = 1): Result<MovieResponse> {
        return try {
            Result.success(api.getTopRated(apiKey, page = page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUpcoming(apiKey: String, page: Int = 1): Result<MovieResponse> {
        return try {
            Result.success(api.getUpcoming(apiKey, page = page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchMovies(apiKey: String, query: String, page: Int = 1): Result<MovieResponse> {
        return try {
            Result.success(api.searchMovies(apiKey, query, page = page))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMovieDetail(apiKey: String, movieId: Int): Result<MovieDetail> {
        return try {
            Result.success(api.getMovieDetail(movieId, apiKey))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
