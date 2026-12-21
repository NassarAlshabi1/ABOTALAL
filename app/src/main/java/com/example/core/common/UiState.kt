package com.example.core.common

/**
 * Unified screen state for list/detail surfaces.
 *
 * New and restructured screens expose one [UiState] instead of separate
 * loading/error/empty booleans that can contradict each other (for example
 * "loading and error and empty" at once). Existing callback-based flows keep
 * working; this is the target shape as screens are touched.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Content<T>(val value: T) : UiState<T>
}

/** Maps content while preserving loading/empty/error exactly. */
inline fun <T, R> UiState<T>.map(transform: (T) -> R): UiState<R> = when (this) {
    UiState.Loading -> UiState.Loading
    UiState.Empty -> UiState.Empty
    is UiState.Error -> this
    is UiState.Content -> UiState.Content(transform(value))
}

/** Content value or null for every non-content state. */
fun <T> UiState<T>.contentOrNull(): T? = (this as? UiState.Content)?.value

/**
 * Builds a list state from the three signals screens already have, with one
 * precedence rule everywhere: error beats loading beats empty beats content.
 * A confirmed empty list is [UiState.Empty]; a failed load is never empty.
 */
fun <T> listUiState(
    loading: Boolean,
    error: String?,
    items: List<T>?,
): UiState<List<T>> = when {
    error != null -> UiState.Error(error)
    items == null && loading -> UiState.Loading
    items.isNullOrEmpty() -> UiState.Empty
    else -> UiState.Content(items)
}
