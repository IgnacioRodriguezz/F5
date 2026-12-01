package com.rodriguez.f5.ui.common

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    data class Success<T>(
        val data: T,

        val fromCache: Boolean = false,
        val syncedAtMillis: Long = 0L
    ) : UiState<T>

    data class Empty(val message: String) : UiState<Nothing>

    data class Error(val message: String) : UiState<Nothing>
}
