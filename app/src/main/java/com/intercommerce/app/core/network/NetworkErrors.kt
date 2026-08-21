package com.intercommerce.app.core.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Centralized mapping of low-level network/serialization exceptions to a small, stable
 * domain-facing error type. Callers (repositories) use this instead of catching raw
 * exceptions everywhere, and decide from a single [AppError] whether to fall back to
 * the local database.
 */
sealed class AppError(message: String) : Exception(message) {
    data object Timeout : AppError("La conexión tardó demasiado. Intenta de nuevo.")
    data object NoConnectivity : AppError("Sin conexión a internet.")
    data class Http(val code: Int) : AppError("Error del servidor ($code).")
    data object Serialization : AppError("No se pudo interpretar la respuesta del servidor.")
    data class Unknown(val original: String?) : AppError(original ?: "Ocurrió un error inesperado.")
}

suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: SocketTimeoutException) {
    Result.failure(AppError.Timeout)
} catch (e: UnknownHostException) {
    Result.failure(AppError.NoConnectivity)
} catch (e: HttpException) {
    Result.failure(AppError.Http(e.code()))
} catch (e: SerializationException) {
    Result.failure(AppError.Serialization)
} catch (e: IOException) {
    Result.failure(AppError.NoConnectivity)
}
