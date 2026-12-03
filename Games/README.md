# Games

Kotlin Multiplatform API for per-game player services on Android and desktop JVM. Add `implementation(project(":Games"))` to shared code. Once published, use `com.freetime:Games:<version>` without a platform suffix.

`LumaGames(backend).forGame(gameId)` gives the app a `GameServices` instance for a single game. The API covers achievements, revisioned save slots, currency balances and transactions, analytics events, push notification registration, Live Ops events, verified external player links, and leaderboard scores.

Implement `GamesBackend` and `GameServices` against your authenticated transport. This module does not ship an HTTP adapter, store player data, or require a Luma Store account. Enforce game and player authorization on the server for every request; the local game binding is not a security boundary. The server owns currency changes and deduplication, save revision checks, account-link verification, and score validation. Reuse the same currency transaction idempotency key when retrying the same action. Treat analytics properties as application data, not a place for credentials or player secrets.

## Push notifications

The host app obtains a token from a push provider supported by its platform and backend (for example, FCM on Android). After signing in, register that token for the current game:

```kotlin
val game = LumaGames(backend).forGame(gameId)
game.registerPush(GamePushRegistration(installationId, "fcm", token))
```

Use a stable, app-generated ID per installation. Repeat registration with the same ID when the token rotates. Call `game.unregisterPush(installationId)` before signing out or when the player opts out. The backend must scope registrations to the authenticated game and player and send notifications through the registered provider. Don't log device tokens.

The host handles platform permission, receipt and notification display. The KMP module does not include a push provider SDK, poll an inbox, or guarantee background delivery on desktop.
