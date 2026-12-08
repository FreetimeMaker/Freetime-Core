# Freetime Core module

Small, dependency-light base module shared by the other Freetime Core libraries.

## Dependency

Version **4.1.0** becomes available here once it is published.

```kotlin
implementation("com.freetime:Core:4.1.0")
```

Add `https://repo.free-time.me/maven/` to your repositories. See the root [installation and JitPack migration guide](../README.md#installation) for repository setup and access requirements. Anonymous access and complete KMP metadata must be verified before release. See the [publishing requirements](../README.md#publishing); the historical AAR-only public uploader is not suitable for KMP.

## What it provides

- `FreetimeCore` — SDK metadata and platform helpers.
- `FreetimeAppInfo` — package/version information shared between modules.
- `FreetimeResult<T>` — lightweight success/error result type.

## Example

```kotlin
val name = FreetimeCore.appName(context)

val app =
    FreetimeAppInfo(
        packageName = context.packageName,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE.toLong(),
    )
```

The module intentionally stays small. It does not require Luma Store, authentication, Compose, Material 3 or a Freetime backend. UI belongs in the separate `Design` module.

## Manual, privacy-limited diagnostics

`FreetimeDiagnostics.createReport(statuses = emptyMap())` returns a plain `String`
for an explicit host-controlled export. Nothing runs at startup; there are no
network calls, logging, storage, background collection or additional dependencies.
The host should call it only after the user chooses to create a report and should
let the user review it before exporting through the host's own UI.

```kotlin
import com.freetime.core.FreetimeDiagnostics
import com.freetime.core.FreetimeModule
import com.freetime.core.FreetimeModuleStatus

// In the host's explicit "Create diagnostic report" action:
val report: String =
    FreetimeDiagnostics.createReport(
        statuses =
            mapOf(
                FreetimeModule.Core to FreetimeModuleStatus.Available,
                FreetimeModule.Browser to FreetimeModuleStatus.Unavailable,
            ),
    )
// Display report for review; host handles any subsequent save/share action.
```

Public API:

- `FreetimeDiagnostics.platform: FreetimePlatform` uses Android/Desktop
  `expect`/`actual`, not system properties or device inspection.
- `FreetimeModuleStatus`: `Available`, `Unavailable`, `Unknown`. These are host
  assertions, not probes; omitted modules are always `Unknown`, including Core.
- `FreetimeModule`: `Core`, `Browser`, `Design`, `Donations`, `FreetimeWarn`,
  `Games`, `Notifications`, `Store`, `Updater`. The stable `id` strings are
  `core`, `browser`, `design`, `donations`, `freetime-warn`, `games`,
  `notifications`, `store`, `updater`.
- `FreetimeModule.fromId(id)` validates an exact whitelist ID and throws
  `IllegalArgumentException` with a fixed message for any other input. There
  are no custom module IDs or free-text status fields.

Format version 1 has LF line endings (including a final LF), fixed module order,
and one line per module. Example prefix on desktop:

```text
freetime-diagnostics: 1
sdk-version: 4.1.0
platform: Desktop
module.core: Available
module.browser: Unavailable
module.design: Unknown
```

The remaining whitelisted modules follow in the order above. The SDK version
comes from `FreetimeCore.SDK_VERSION`. Reports accept no app/package metadata,
user identifiers, URLs, tokens, preferences, arbitrary fields, error messages or
throwables/stack traces. Statuses are not retained between calls. Platform is
only the SDK target (`Android` or `Desktop`), not OS version/model/architecture.
Adding custom diagnostics requires a separately reviewed API change, not a map
of arbitrary sensitive fields. The library performs **no transmission**; host
export behavior and consent remain the host's responsibility.

## Multiplatform

`Core` targets Android (the Android KMP library plugin) and desktop JVM.
Models, preference state, and the `read`/`update`/`reset` API live in common code.
Android retains `FreetimeCore.appName(context)` and
`FreetimePreferences.from(context, name = "freetime_preferences")`, backed by
application-context SharedPreferences with the existing file name and keys.
Desktop creates a store with `FreetimePreferences.from(name = "freetime_preferences")`,
backed by `java.util.prefs.Preferences` under `com/freetime/<name>`; writes flush
before returning and storage failures propagate to the caller. Use an app-specific
name when multiple desktop applications use this library.

Platform entry points create the preferences instance and can pass it to shared UI.
