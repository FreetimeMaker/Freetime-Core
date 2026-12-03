# Games backend contract

A single HTTPS JSON API and a relational SQL database are enough for the game services. The API can run in any language and use parameterized SQL directly; no ORM, Luma account, hosted games service, queue broker or direct database connection from the client is required. Implement `GamesBackend`/`GameServices` as the client adapter. This document specifies the v1 protocol; it is not a server or HTTP adapter implementation.

## Authentication and ownership

The base path is `/v1/games/{gameId}`. Authenticate each request, for example with `Authorization: Bearer <session-token>`. Resolve the player from that session, never from a caller-supplied player ID. Check that the player is entitled to use the requested game and scope private reads and writes by **both** `gameId` and `playerId`. An adapter bound to a player session must stop using that session after logout; do not silently switch an in-flight write to another account. Keep DB credentials, provider credentials and account-link proof verification on the server.

URL-encode each path parameter and send JSON fields in lower camel case as named in `LumaGames.kt`. The API returns the corresponding model or a JSON array for list operations, and no body for `204`. Keep cursors opaque and bound to their game, player and endpoint. Encode all Kotlin `Long` fields as decimal JSON strings to preserve signed 64-bit precision across runtimes; nullable fields may be `null`.

| Method and path (relative to the game)              | Request and success response                                                                              |
| --------------------------------------------------- | --------------------------------------------------------------------------------------------------------- |
| `GET /achievements`                                 | `200` with achievement list                                                                               |
| `PUT /achievements/{achievementId}/unlock`          | `200` with unlocked achievement; repeat calls return the same state                                       |
| `GET /saves/{slotId}`                               | `200` with save; `404 NOT_FOUND` for an empty slot **after** authorization                                |
| `PUT /saves/{slotId}`                               | `{ "payload": "…", "expectedRevision": null }`; `200` with saved state and fresh revision                 |
| `GET /currency/balances`                            | `200` with balance list                                                                                   |
| `POST /currency/transactions`                       | `{ "actionId": "…" }` with `Idempotency-Key` header; `200` with transaction, including successful retries |
| `POST /analytics/events`                            | `AnalyticsEvent`; `204` once stored or accepted                                                           |
| `GET /notifications?cursor=…`                       | `200` with `{ "items": [...], "nextCursor": null }` or a continuation token                               |
| `PUT /notifications/{notificationId}/read`          | `204` once read, including repeats; `404` if not visible to this player                                   |
| `GET /live-ops/events`                              | `200` with events the player may see; use server time                                                     |
| `GET /player-links`                                 | `200` with the authenticated player's links                                                               |
| `PUT /player-links/{provider}`                      | `{ "proof": "…" }`; `200` with verified link                                                              |
| `DELETE /player-links/{provider}`                   | `204` including when already absent                                                                       |
| `POST /leaderboards/{leaderboardId}/scores`         | `{ "score": "123" }`; `200` with accepted score/rank                                                      |
| `GET /leaderboards/{leaderboardId}/scores?cursor=…` | `200` with `{ "items": [...], "nextCursor": null }` or a continuation token                               |

## SQL implementation rules

- **Membership:** key private records by `(game_id, player_id, …)` with a composite foreign key to game membership. Include `game_id` in references to game-defined achievements, currency actions and leaderboards. Never query a private record by its object ID alone. Apply size limits to payloads and metadata, and parameterize queries.
- **Saves:** unique `(game_id, player_id, slot_id)`. A null expected revision is create-only, not an unconditional overwrite. For updates, match the supplied revision in the same atomic write that replaces it; an occupied slot on create or a zero-row update is `SAVE_CONFLICT`. Issue a fresh opaque revision on each success. Preserve the client save on conflict and let it fetch and reconcile rather than retrying with a new revision automatically.
- **Currency:** unique `(game_id, player_id, idempotency_key)` on the ledger or reservation table. Record the action and original result, and commit the ledger and balance update together. Serialize concurrent writes to the same balance using the database's transaction facilities; enforce balance policy inside that transaction. Replaying the same key and action returns the original transaction even if the current balance changed. Reusing a key with a different action returns `IDEMPOTENCY_CONFLICT`. Derive amounts and action eligibility on the server; the client supplies neither the balance nor the delta.
- **Scores:** validate the game's submission rules on the server; bounds alone do not make a client-reported score trustworthy. For competitive scores, require server-owned game state or a server-verified result. Publish only public player identifiers in leaderboard responses. Define deterministic tie-breaking and page in the same order used to issue the cursor.
- **Player links:** verify short-lived, single-use provider proof server-side before writing a link. Use a uniqueness constraint if an external identity may belong to only one player per game.
- **Inbox:** key delivered messages by `(game_id, player_id, notification_id)`. Store read state per player, and only update it for messages visible in the authenticated game inbox. List in a stable order (for example server creation time descending, then ID descending) and use the same order for cursor pagination. The game fetches messages over HTTPS; no delivery worker or platform provider is needed.
- **Analytics and Live Ops:** validate allowed analytics fields and define retention; do not accept credentials or provider tokens in events. Store Live Ops times in UTC and use the server's clock to determine availability.

## Errors and retries

Return a non-2xx status with `{ "code": "SAVE_CONFLICT" }` (optional human-readable `message`; clients must not branch on it). Map the code to `GamesServiceException` in the adapter; map unrecognized codes to `UNKNOWN`. Translate an authorized missing-save response to `null`, not a failed authentication or forbidden request. Map transport failures to `UNAVAILABLE` without converting coroutine cancellation into a service failure.

| HTTP status | Code                                      |
| ----------- | ----------------------------------------- |
| `400`       | `INVALID_REQUEST`                         |
| `401`       | `UNAUTHENTICATED`                         |
| `403`       | `FORBIDDEN`                               |
| `404`       | `NOT_FOUND`                               |
| `409`       | `SAVE_CONFLICT` or `IDEMPOTENCY_CONFLICT` |
| `422`       | `ACTION_REJECTED` or `SCORE_REJECTED`     |
| `429`       | `RATE_LIMITED`                            |
| `503`       | `UNAVAILABLE`                             |

For `429` or `503`, the server may send `Retry-After` in seconds. Respect it, and retry only reads and writes with explicitly defined idempotency. In particular, retry a currency request with the **same** key and action; do not automatically retry analytics or score submissions.

Before deployment, test cross-game and cross-player access, concurrent writes to the same save revision, and concurrent currency retries with the same key. Only one save write and one currency debit may succeed as a new write in their respective races.
