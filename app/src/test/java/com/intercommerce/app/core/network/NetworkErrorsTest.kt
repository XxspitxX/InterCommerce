package com.intercommerce.app.core.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NetworkErrorsTest {

    @Test
    fun `maps a timeout to AppError Timeout`() = runTest {
        val result = safeApiCall<Unit> { throw SocketTimeoutException() }

        assertTrue(result.exceptionOrNull() is AppError.Timeout)
    }

    @Test
    fun `maps an unknown host to AppError NoConnectivity`() = runTest {
        val result = safeApiCall<Unit> { throw UnknownHostException() }

        assertTrue(result.exceptionOrNull() is AppError.NoConnectivity)
    }

    @Test
    fun `maps a generic IOException to AppError NoConnectivity`() = runTest {
        val result = safeApiCall<Unit> { throw IOException() }

        assertTrue(result.exceptionOrNull() is AppError.NoConnectivity)
    }

    @Test
    fun `maps a serialization failure to AppError Serialization`() = runTest {
        val result = safeApiCall<Unit> { throw SerializationException() }

        assertTrue(result.exceptionOrNull() is AppError.Serialization)
    }

    @Test
    fun `maps an HttpException to AppError Http with the status code`() = runTest {
        val response = Response.error<Unit>(404, "".toResponseBody("text/plain".toMediaType()))

        val result = safeApiCall<Unit> { throw HttpException(response) }

        val error = result.exceptionOrNull() as AppError.Http
        assertEquals(404, error.code)
    }

    @Test
    fun `returns success when the call does not throw`() = runTest {
        val result = safeApiCall { "ok" }

        assertEquals("ok", result.getOrNull())
    }
}
