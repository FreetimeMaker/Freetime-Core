# Android and desktop sample catalog

The project release version is **4.2.0**. The Android sample uses version code **9**;
its version name follows the shared project release version.

Both Android `androidApp/` (`:Sample-android`) and the desktop Compose Window
render `SampleApp`. Only Android and desktop JVM are supported.

## Navigation and coverage

A single list of stable destination IDs feeds `DesignAdaptiveNavigation`.
`BoxWithConstraints` supplies the full available window width, before navigation
consumes any space: bottom bar below 600 dp, rail from 600 dp, permanent drawer
from 840 dp. The host applies safe drawing insets. Design, Settings, Browser and
Donate remain available; Catalog contains the additional module examples.

- **Core:** SDK version and diagnostics platform; explicit Generate creates a
  report, explicit Copy writes it to the system clipboard. Only Core and Design
  are host-reported Available; other modules remain Unknown, not Unavailable.
  These are not automatic health probes. No automatic export or upload occurs.
- **Design:** text input, expressive button/snackbar, floating navigation glass
  preview, adaptive navigation, all four status states (Loading/Empty/Offline/
  Error). Offline and Error Retry update a visible counter and snackbar, without
  pretending to retry a real service. Loading is a static demonstration.
- **Settings:** SYSTEM, LIGHT, DARK, OLED, AUTO_TIME (light 07:00–19:00), glass,
  reduced motion, reduced transparency and high contrast. Accessibility settings
  wrap all content but affect only participating Design components; they do not
  replace the entire Material color scheme or disable every Material animation.
  Accessibility flags suppress glass effects. Adaptive navigation itself uses
  ordinary Material surfaces; inspect the floating preview to test glass.
- **Browser:** explicit embedded-screen and external-launch actions. Android
  embeds WebView; desktop uses the external browser. The shared browser screen
  owns loading/error/Retry behavior. Opening a browser can access the network.
- **Donations:** explicit links, wallet launch/copy and QR payload feedback.
  The wallet address is a placeholder, not a valid payment destination. No real
  payment or QR image generation is demonstrated.
- **Store:** executable local `LumaStoreRating` model example, not a catalog
  request. Live list/details/rating APIs are deliberately not invoked.
- **Updater:** actual `AppUpdater.check` against an in-memory release source;
  no network check, download or installation. No platform installer integration.
- **Games:** executable local Achievement model, not a GameServices backend.
  Authentication, cloud saves, balances, leaderboards and analytics are not
  configured or simulated as successful remote operations.
- **Notifications:** constructs a real default NotificationConfiguration via a
  JVM-shared bridge (the module exposes its configuration in jvmSharedMain).
  No scheduler, persistence, permission prompt or OS notification is started.
- **FreetimeWarn:** manually opened real dialog with acknowledgement feedback;
  no persisted frequency/once-per-version policy is exercised.

These are selected examples, **not coverage of every public API**. Further API
contracts live in [Core](../Core/README.md), [Design](../Design/README.md),
[Browser](../Browser/README.md), [Donations](../Donations/README.md),
[Store](../Store/README.md), [Updater](../Updater/README.md),
[Games](../Games/README.md), [Games backend](../Games/BACKEND.md),
[Notifications](../Notifications/README.md), and
[Warn](../FreetimeWarn/README.md). Optional full-glass catalog source:
[LiquidGlassCatalog.kt](../Design/src/commonMain/kotlin/com/freetime/design/templates/fullglass/LiquidGlassCatalog.kt).

Navigation/theme/accessibility selection uses saveable host state (glass is
session state). Reports and demo results are ephemeral and reset when leaving
the catalog. No startup network operations are added by this catalog.

## Build and run

`Sample` is an Android KMP library and desktop JVM Compose app. `Sample-android`
is the thin Android host, kept separate for AGP 9 application/KMP compatibility.
Notifications configuration is bridged through Sample's `jvmSharedMain` source
set, shared by its Android and desktop targets.

```sh
ANDROID_HOME=C:/Users/jamie/AppData/Local/Android/Sdk sh gradlew :Sample-android:assembleDebug :Sample:compileKotlinDesktop --console=plain
```

Run desktop using `sh gradlew :Sample:run`; install Android using
`sh gradlew :Sample-android:installDebug` with an attached device/emulator.

Validation on 2026-12-08: the above Android/desktop build passed after correcting
the preview's required search callbacks. An initial build hit its 200-second
limit. GUI/device execution was not performed; compilation is not evidence of
runtime accessibility, clipboard, WebView or window behavior.

## Manual device/window scenarios (not yet executed)

1. Android phone portrait (~360 dp), landscape, tablet and split-screen;
   desktop resize through 599/600 and 839/840 dp in both directions. Verify all
   five destinations, highlight and selected content remain consistent. Keep
   typed Design input while resizing; check content and navigation do not overlap.
2. Short desktop windows and Android with large font/display scaling: all
   catalog controls and scrolling navigation must remain reachable. Test
   keyboard Tab/Shift-Tab/Enter and TalkBack labels, status announcements,
   touch targets and dialog dismissal. Check system bars, cutouts and keyboard.
3. Select every theme, compare OLED background and system changes. Check
   AUTO_TIME near 07:00/19:00 (minute polling). Toggle glass and each accessibility
   setting separately and together; inspect the floating preview and Loading
   indicator. Do not expect the ordinary adaptive bar to turn into glass.
4. Inspect all status states, invoke both Retry buttons repeatedly, check local
   counter/snackbar feedback. No service request should occur.
5. Before Generate, Copy must be disabled. Generate must display an allowlisted
   report with platform/version and typed module states; Copy only after explicit
   tap. Inspect clipboard output; leaving/reopening Catalog clears the report.
6. In airplane mode exercise all local module buttons and Warn open/acknowledge/
   dismiss. No network, workers, OS notification or installer should start.
7. Explicitly open Browser online/offline on Android; test loading, failure,
   Retry, external action and close. On desktop verify external fallback and
   launcher failure feedback where the environment permits reproducing it.
8. Exercise donation links/copy/QR feedback deliberately; never send funds to
   the placeholder address. External apps and network availability are platform
   prerequisites, not guaranteed by this sample.
