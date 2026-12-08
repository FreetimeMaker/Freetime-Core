# Freetime Browser

Common URL routing for Freetime Android and desktop JVM apps without forcing a particular navigation stack or browser implementation.

## Dependency

Version **4.1.0** becomes available here once it is published.

```kotlin
implementation("com.freetime:Browser:4.1.0")
```

Add `https://repo.free-time.me/maven/` to your repositories. See the root [installation and JitPack migration guide](../README.md#installation) for repository setup and access requirements. Anonymous access and complete KMP metadata must be verified before release. See the [publishing requirements](../README.md#publishing); the historical AAR-only public uploader is not suitable for KMP.

## External browser

```kotlin
FreetimeBrowser.openExternal(context, "https://example.org")
```

This starts an Android `ACTION_VIEW` intent.

## In-app browser

The host app can own its WebView or Custom Tabs implementation:

```kotlin
FreetimeBrowser.open(
    context = context,
    url = url,
    options = BrowserOptions(mode = BrowserMode.IN_APP),
    openInApp = { requestedUrl ->
        openMyWebView(requestedUrl)
        true
    },
)
```

Return `true` when the app handled the URL. Returning `false` allows the external-browser fallback when `allowExternalFallback` is enabled.

To prevent fallback:

```kotlin
BrowserOptions(
    mode = BrowserMode.IN_APP,
    allowExternalFallback = false,
)
```

The module also provides `FreetimeBrowserScreen` for apps that want the reusable Compose browser UI.

Browser uses Material 3 exported by `:Design`.

### Loading, errors and navigation

The public screen, state and launcher signatures are unchanged.

- Android displays WebView loading progress (0–100%) and visible main-document
  network/HTTP errors. Subresource errors do not replace a working page with an error.
  Certificate errors are always cancelled; a matching main-document SSL failure is
  shown without offering an unsafe bypass. Error/finish callbacks must match the active
  WebView instance, view generation and document URL; late callbacks for A after B starts
  are ignored. Released/replaced views cannot publish state. Progress has no request ID
  in the Android API: it is guarded by active ownership/current view URL and is monotonic
  within an attempt. Callbacks for separate attempts at the exact same URL, or late
  progress already reporting the new view URL, cannot be fully distinguished by this API.
- **Retry** reloads the current document without recreating a healthy WebView, so its
  back history and session remain intact. Constructor/setup failures have a visible
  fallback and Retry attempts a fresh instance.
- Renderer exit is handled with `onRenderProcessGone`: the dead view is removed and
  destroyed, and Retry creates a fresh view at the last URL. Its old back history
  cannot be recovered. Cookies are not cleared on Retry.
- **Open in browser** explicitly launches the current allowed URL on Android and
  desktop, showing launch failures. It is independent of automatic routing fallback.
  Blocked links are not automatically launched; `onExternalNavigation` remains a
  host-owned callback. The screen's external action still applies `BrowserOptions`.
  Navigation callbacks apply the same policy to subframes: blocked iframe navigations
  are cancelled without launching an external app or failing the main document. This
  is a navigation policy, not comprehensive interception of all network subresources.
- Toolbar Back uses WebView history, otherwise Close calls `onClose`. Android system
  Back consumes available web history; at the root it falls through to the host.
  History is refreshed via `doUpdateVisitedHistory` as well as page lifecycle events.
  Changing `initialUrl` starts a new view/history; ordinary recomposition does not reload.
- WebViews are explicitly stopped/destroyed when released. Construction is guarded
  separately from setup so setup failures do not leak the partially configured view.

JavaScript and DOM storage remain opt-in via `javaScriptEnabled`. No desktop embedded
engine or asynchronous Android WebView startup dependency was added. The first provider
startup can still block the UI thread; this change does not claim to solve startup ANRs,
page-level JavaScript/rendering bugs, or the GeoWeather white screen without reproduction.

### Validation

Run from the repository root with Java 17 and a configured Android SDK:

```sh
./gradlew :Browser:desktopTest :Browser:compileAndroidMain :Browser:testAndroidHostTest
```

Shared tests cover URL/routing policy, bounded progress, retaining failures through
completion, clearing errors on a new attempt, explicit-only Retry dispatch, and callback
ownership/URL races (including start A → start B → error A). Host
unit tests do not instantiate a real WebView.

Android Compose UI tests live in `src/androidDeviceTest` and use the same device-test
runner setup as `:Core`. The existing catalog's Android Compose BOM supplies versions
for `ui-test-junit4` and `ui-test-manifest`; no catalog changes are required. Tests use
`createAndroidComposeRule` from the current JUnit v2 API and a state-driven host to check:

- Invalid URLs and allowlist-blocked `.invalid` hosts display the header, policy error,
  enabled Retry/Close controls and a disabled external-open action.
- Retry keeps the URL blocked, with no remote navigation.
- Close removes the screen/error/Retry, and the host can reopen it twice with the
  correct header and error state each time.

Build the instrumentation APK without a connected device:

```sh
./gradlew :Browser:assembleAndroidDeviceTest
```

Run the tests on a connected emulator/device with a working WebView provider:

```sh
./gradlew :Browser:connectedAndroidDeviceTest
```

These UI tests compile/package successfully, but have not yet been run on a device.
They exercise the real Android screen/WebView lifecycle without remote network pages;
renderer failure, real web history, external intents and provider failure still need
separate device validation. A narrowly scoped build workaround disables the unused
`copyAndroidDeviceTestComposeResourcesToAndroidAssets` task because the Compose plugin
leaves its output directory unconfigured for this target. The tests use no Compose
resources; revisit this workaround before adding any.

Suggested Android manual checks (debug host app, no production debug-URL controls):

1. Load A, follow a link to B, then use toolbar/system Back to return to A; verify
   same-document/SPA history, root Close, recomposition and a changed `initialUrl`.
2. Test offline/DNS failure, main-document HTTP 404/503 and an invalid certificate;
   verify visible errors, Retry after recovery, and that failed images do not fail the page.
3. Open externally, including a device without an intent handler; verify launch feedback.
4. In a debug-only host, trigger `chrome://crash`/`chrome://kill`; verify the app survives,
   Retry uses a fresh view, the current URL is restored, and the session survives.
5. Test a missing/broken provider and repeated enter/leave under memory pressure.
   Validate on older providers/low-RAM devices too; emulator success alone is insufficient.

## Android and desktop KMP

Shared models, routing, and Compose chrome live in `commonMain`. Android retains
`openExternal(context, url)` and `open(context, url, options, openInApp)` and the
embedded WebView (including opt-in JavaScript). Desktop uses `java.awt.Desktop`
to launch the system browser; no embedded desktop HTML/JavaScript engine is bundled.
`FreetimeBrowserScreen` explicitly offers an “Open in browser” action on desktop,
validates the URL, and displays launch failures instead of silently doing nothing.
The screen action is an explicit external launch, not an automatic routing fallback.
`FreetimeBrowser.open` still respects `allowExternalFallback` for host-driven IN_APP routing.

For shared Compose callbacks on either platform:

```kotlin
val launcher = rememberBrowserLauncher()

// Inside an event callback; inspect the Result to present errors:
launcher.openExternal("https://example.org")
```

Non-Compose desktop code can call `FreetimeBrowser.openExternal(url)` directly.
Android requires a context-bound launcher or the preserved Context overload;
context-free object calls return a descriptive failure rather than retaining a global Context.
Host allowlists require exact, case-insensitive host matches (not suffix matches).
