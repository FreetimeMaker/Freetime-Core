# Games

Kotlin Multiplatform API for per-game player services on Android and desktop JVM. Add `implementation(project(":Games"))` to shared code. Once published, use `com.freetime:Games:<version>` without a platform suffix.

`LumaGames(backend).forGame(gameId)` gives the app a `GameServices` instance for a single game. The API covers achievements, revisioned save slots, currency balances and transactions, analytics events, an in-game notifications inbox, Live Ops events, verified external player links, and leaderboard scores. Notifications are inbox records, not OS push notifications.

Implement `GamesBackend` and `GameServices` against your authenticated transport. This module does not ship an HTTP adapter, store player data, or require a Luma Store account. Enforce game and player authorization on the server for every request; the local game binding is not a security boundary. The server owns currency changes and deduplication, save revision checks, account-link verification, and score validation. Reuse the same currency transaction idempotency key when retrying the same action. Treat analytics properties as application data, not a place for credentials or player secrets.
