package com.example.data.ai

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.serialization.SerializationException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Converts technical network/SDK/validation failures into kind, actionable user messages.
 */
object AiChefErrorMapper {

    private val OFFLINE_PHRASES = listOf(
        "unable to resolve host",
        "network is unreachable",
        "no address associated",
        "failed to connect",
        "connection refused",
        "no internet",
        "offline"
    )

    private val TIMEOUT_PHRASES = listOf(
        "timed out",
        "timeout",
        "deadline exceeded"
    )

    private val QUOTA_PHRASES = listOf(
        "429",
        "quota",
        "rate limit",
        "too many requests",
        "resource_exhausted",
        "resource exhausted"
    )

    private val UNAVAILABLE_PHRASES = listOf(
        "503",
        "504",
        "unavailable",
        "overloaded",
        "high demand"
    )

    fun mapException(throwable: Throwable): AiRecipeError {
        val message = generateSequence(throwable) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()

        val simpleNameChain = generateSequence(throwable) { it.cause }
            .map { it.javaClass.simpleName.lowercase() }
            .toList()

        return when {
            throwable is TimeoutCancellationException ||
                throwable is SocketTimeoutException ||
                simpleNameChain.any { "timeout" in it } ||
                TIMEOUT_PHRASES.any { it in message } -> AiRecipeError.Timeout()

            throwable is UnknownHostException ||
                throwable is ConnectException ||
                throwable is NoRouteToHostException ||
                OFFLINE_PHRASES.any { it in message } -> AiRecipeError.Offline()

            simpleNameChain.any { "quota" in it } ||
                QUOTA_PHRASES.any { it in message } -> AiRecipeError.QuotaExceeded()

            UNAVAILABLE_PHRASES.any { it in message } -> AiRecipeError.ServiceUnavailable()

            throwable is SerializationException ||
                simpleNameChain.any { "responsestopped" in it } ||
                "empty response" in message -> AiRecipeError.InvalidResponse()

            else -> AiRecipeError.Generic()
        }
    }
}
