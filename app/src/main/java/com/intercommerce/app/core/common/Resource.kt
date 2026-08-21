package com.intercommerce.app.core.common

/**
 * Generic wrapper used by non-paged reads (e.g. product detail) so the data layer can
 * decide, transparently for the UI, whether to serve fresh network data or a local
 * fallback when the network call fails.
 */
sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T, val fromCache: Boolean = false) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
