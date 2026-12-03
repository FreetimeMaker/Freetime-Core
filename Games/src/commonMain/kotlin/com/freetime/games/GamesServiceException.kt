package com.freetime.games

/** Stable failure codes for hosted or self-managed game services. */
enum class GamesErrorCode {
    INVALID_REQUEST,
    UNAUTHENTICATED,
    FORBIDDEN,
    NOT_FOUND,
    SAVE_CONFLICT,
    IDEMPOTENCY_CONFLICT,
    ACTION_REJECTED,
    SCORE_REJECTED,
    RATE_LIMITED,
    UNAVAILABLE,
    UNKNOWN,
}

/**
 * Adapters report domain and transport failures without exposing server
 * internals.
 */
class GamesServiceException(
    val code: GamesErrorCode,
    val retryAfterSeconds: Long? = null,
    cause: Throwable? = null,
) : Exception(code.name, cause)
