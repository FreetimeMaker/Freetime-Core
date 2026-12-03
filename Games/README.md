# Games

Kotlin Multiplatform API for per-game player services on Android and desktop JVM. Add `implementation(project(":Games"))` to shared code. Once published, use `com.freetime:Games:<version>` without a platform suffix.

`LumaGames(backend).forGame(gameId)` gives the app a `GameServices` instance for a single game. The API covers achievements, revisioned save slots, currency balances and transactions, analytics events, an in-game notification inbox, Live Ops events, verified external player links, and leaderboard scores.

Implement `GamesBackend` and `GameServices` against your authenticated transport. This module does not ship an HTTP adapter, store player data, or require a Luma Store account. Enforce game and player authorization on the server for every request; the local game binding is not a security boundary. The server owns currency changes and deduplication, save revision checks, account-link verification, and score validation. Reuse the same currency transaction idempotency key when retrying the same action. Treat analytics properties as application data, not a place for credentials or player secrets.

## Self-hosted backend

A normal HTTPS API backed by SQL can implement these services without Luma infrastructure. See the [v1 backend contract](BACKEND.md) for routes, SQL constraints, authorization, retries and error-code mapping. Client adapters can expose those failures as `GamesServiceException`.

## In-game notifications

Load the inbox when the player opens it or when the game returns to the foreground. Pass `nextCursor` when loading another page, and mark a message as read after the player opens it:

```kotlin
val game = LumaGames(backend).forGame(gameId)
val firstPage = game.notifications()

// After the player opens a message:
game.markNotificationRead(openedNotification.id)
```

The backend stores messages and read states per game and player. Messages appear inside the game; the library does not request OS notification permissions or deliver messages in the background.
