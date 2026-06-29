package com.hyperflow.operator.ui.components

import com.hyperflow.operator.data.repository.NotConfiguredException

/** Generic screen state shared by every list/detail ViewModel in this app. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object NotConfigured : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

/** Shared translation from a repository [Result] failure into a [UiState],
 * used by every feature's ViewModel so "no server configured" always renders
 * the same NotConfiguredState composable instead of a generic error. */
fun Throwable.toUiState(): UiState<Nothing> = when (this) {
    is NotConfiguredException -> UiState.NotConfigured
    else -> UiState.Error(message ?: "Something went wrong")
}
