package com.cryptopulse.app.domain.model

/**
 * Generic result wrapper for data operations.
 * Provides a clean way to represent success, failure, and loading states
 * without exposing implementation details to the UI layer.
 */
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val error: NetworkError) : Result<Nothing>
    data object Loading : Result<Nothing>
}

/**
 * Centralized error types mapped from HTTP/network exceptions.
 * Each variant carries a user-friendly message.
 */
sealed class NetworkError(val message: String) {
    data object NoInternet : NetworkError("No internet connection. Check your network and try again.")
    data object Timeout : NetworkError("Request timed out. Please try again.")
    data object RateLimited : NetworkError("Too many requests. Please wait a moment and try again.")
    data class ServerError(val code: Int) : NetworkError("Server error ($code). Please try again later.")
    data class ClientError(val code: Int) : NetworkError("Request error ($code). Please try again.")
    data object NotFound : NetworkError("The requested resource was not found.")
    data object Unauthorized : NetworkError("Authentication required. Please check API configuration.")
    data class Unknown(val throwable: Throwable? = null) : NetworkError("Something went wrong. Please try again.")
}
