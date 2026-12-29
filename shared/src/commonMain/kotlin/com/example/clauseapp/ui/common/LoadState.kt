package com.example.clauseapp.ui.common

import com.example.clauseapp.data.network.toUserMessage
import kotlin.coroutines.cancellation.CancellationException

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Success<out T>(val data: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}

// The try/catch you were copying, written once
suspend fun <T> loadCatching(block: suspend () -> T): LoadState<T> =
    try {
        LoadState.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        LoadState.Error(e.toUserMessage())
    }