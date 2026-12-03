package com.freetime.games

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LumaGamesTest {
    @Test
    fun passesTheExactGameIdToTheAdapter() {
        val games = LumaGames { gameId -> throw GameSelected(gameId) }
        for (id in listOf("cat-empire", "dachopoly")) {
            assertEquals(id, assertFailsWith<GameSelected> { games.forGame(id) }.gameId)
        }
    }

    @Test
    fun rejectsBlankGameIdsBeforeInvokingTheAdapter() {
        val games = LumaGames { error("Backend should not be invoked") }
        assertFailsWith<IllegalArgumentException> { games.forGame(" ") }
    }

    @Test
    fun rejectsIncompletePushRegistrations() {
        assertFailsWith<IllegalArgumentException> { GamePushRegistration("", "fcm", "token") }
        assertFailsWith<IllegalArgumentException> { GamePushRegistration("install", "", "token") }
        assertFailsWith<IllegalArgumentException> { GamePushRegistration("install", "fcm", " ") }
    }

    private class GameSelected(val gameId: String) : RuntimeException()
}
