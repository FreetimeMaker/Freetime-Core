package com.freetime.games

/** Creates game-scoped services using the session authenticated by the backend adapter. */
class LumaGames(private val backend: GamesBackend) {
    fun forGame(gameId: String): GameServices {
        require(gameId.isNotBlank()) { "A game ID is required" }
        return backend.forGame(gameId)
    }
}

fun interface GamesBackend {
    /** Bind every operation to this exact game and the current authenticated player session. */
    fun forGame(gameId: String): GameServices
}

/** All IDs are scoped to this game. Player identity comes from the authenticated session. */
interface GameServices {
    suspend fun achievements(): List<Achievement>
    suspend fun unlockAchievement(achievementId: String): Achievement

    suspend fun loadSave(slotId: String): GameSave?
    /** Null expects an empty slot. A stale revision must fail rather than overwrite a newer save. */
    suspend fun writeSave(slotId: String, payload: String, expectedRevision: String?): GameSave

    suspend fun currencyBalances(): List<CurrencyBalance>
    /** Submit a server-defined action, never an arbitrary client-supplied delta. */
    suspend fun transact(actionId: String, idempotencyKey: String): CurrencyTransaction

    suspend fun recordAnalytics(event: AnalyticsEvent)

    /** Upsert for this game, player and installation; replace the previous token after rotation. */
    suspend fun registerPush(registration: GamePushRegistration)

    /** Stop push delivery for this game's current player on the given installation. */
    suspend fun unregisterPush(installationId: String)
    suspend fun liveOpsEvents(): List<LiveOpsEvent>

    suspend fun playerLinks(): List<PlayerLink>
    /** The backend must verify proof of control of the external account before linking it. */
    suspend fun linkPlayer(provider: String, proof: String): PlayerLink
    suspend fun unlinkPlayer(provider: String)

    suspend fun submitScore(leaderboardId: String, score: Long): LeaderboardScore
    suspend fun leaderboard(leaderboardId: String, cursor: String? = null): GamePage<LeaderboardScore>
}

data class Achievement(val id: String, val unlocked: Boolean)
data class GameSave(val slotId: String, val payload: String, val revision: String)
data class CurrencyBalance(val currencyId: String, val units: Long)
data class CurrencyTransaction(val id: String, val currencyId: String, val delta: Long, val balance: Long)
data class AnalyticsEvent(val name: String, val properties: Map<String, String> = emptyMap())
/** A device endpoint issued by the host app's push provider. Do not log the token. */
class GamePushRegistration(
    val installationId: String,
    val provider: String,
    val token: String,
) {
    init {
        require(installationId.isNotBlank()) { "A push installation ID is required" }
        require(provider.isNotBlank()) { "A push provider is required" }
        require(token.isNotBlank()) { "A push token is required" }
    }
}
data class LiveOpsEvent(
    val id: String,
    val name: String,
    val startsAtEpochMillis: Long,
    val endsAtEpochMillis: Long,
    val properties: Map<String, String> = emptyMap(),
)
data class PlayerLink(val provider: String, val externalPlayerId: String)
data class LeaderboardScore(val playerId: String, val score: Long, val rank: Long?)
data class GamePage<out T>(val items: List<T>, val nextCursor: String?)
