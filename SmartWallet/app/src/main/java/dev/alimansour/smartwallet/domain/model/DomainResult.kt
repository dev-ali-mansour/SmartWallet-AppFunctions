package dev.alimansour.smartwallet.domain.model

sealed class DomainResult<out T> {
    data class Success<out T>(val value: T) : DomainResult<T>()
    data class Error(
        val code: String,
        val message: String,
        val recoverySuggestion: String? = null
    ) : DomainResult<Nothing>()
}
