# Freetime Core Design

Material 3 Expressive, Material You, floating Liquid Glass navigation and an opt-in Material/Expressive glass component toolkit.

The default app theme uses Liquid Glass only for the floating bottom navigation. The opt-in full-glass templates additionally provide refracting content surfaces; normal app UI remains Material 3 Expressive unless these components are chosen explicitly.

## Shared status UI (Android and Desktop)

`com.freetime.design.DesignStatusContent(status, title, modifier, message,
actionLabel, onAction)` renders Material3 typography, a loading indicator and an
optional native text button. `DesignStatus` has `Loading`, `Empty`, `Offline`
and `Error`. The host supplies **all** strings, including translated titles,
messages and action labels; there is no exception-to-message mapping or network
monitor. `actionLabel` and `onAction` must both be present or both absent.

```kotlin
DesignStatusContent(
    status = DesignStatus.Offline,
    title = strings.offlineTitle,
    message = strings.offlineMessage,
    actionLabel = strings.retry,
    onAction = ::retry,
)
```

The title is a semantic heading and the status region is a polite live region.
The action has a minimum 48dp height. With reduced motion, loading remains a
static host-owned title rather than an indeterminate animation. Non-loading
states intentionally share the same neutral presentation: their meaning comes
from host text, not only color or an unlabelled icon. This is inline content,
not a full-screen replacement: keep navigation, filters and back controls outside
it. The host resolves loading/empty/error precedence and provides scrolling if
needed for large font sizes or small heights.

## Adaptive navigation

All APIs are in `com.freetime.design` and work under an app-owned Material3 or
Expressive theme. No navigation dependency or route/back-stack ownership is added.

```kotlin
val destinations =
    listOf(
        DesignNavigationDestination("home", strings.home) {
            Icon(homeIcon, contentDescription = null)
        },
        DesignNavigationDestination("settings", strings.settings) {
            Icon(settingsIcon, contentDescription = null)
        },
    )

DesignAdaptiveNavigation(
    destinations = destinations,
    selectedId = selectedDestinationId,
    onDestinationSelected = { selectedDestinationId = it },
    windowWidth = windowWidthDp,
    modifier = Modifier.fillMaxSize(),
) {
    // Render the host's selected route here.
}
```

`designNavigationType(windowWidth)` chooses bottom navigation below 600dp,
`NavigationRail` from 600dp, and a 280dp `PermanentDrawerSheet` from 840dp.
Compact navigation reads `LocalFloatingBottomNavigationGlassEnabled`: when true,
it uses the existing `FloatingBottomNavigationBar` capsule with **all** destinations
in their original order, without a separate search action. Index/ID conversion is
confined to this boundary; null or missing selected IDs remain `-1`, with no
selected semantics or visible indicator on the first destination. When false,
it uses native `NavigationBar`. Accessibility flags still override glass optics
with the opaque floating fallback. Rail and drawer remain native Material3;
they do not render Liquid Glass, regardless of the flag.

For refraction, wrap the shell in `FloatingBottomNavigationGlassRoot(source =
{ AppBackground() }) { DesignAdaptiveNavigation(/* host arguments */) { /* route */ } }`.
The source must be a sibling background, never the shell/content itself. Without
that root, the enabled compact capsule uses its existing Material fallback.
The new capsule-only `FloatingBottomNavigationBar(items, selectedItemIndex,
onItemSelected, modifier)` overload also works independently; it leaves system
and IME insets to its host. The original search-enabled overload is unchanged.
Supply the **full available window width**, not the remaining content width;
width must be finite and non-negative. Give the shell bounded height. The host
owns system-bar, display-cutout and IME insets (the new surfaces use zero insets),
state saving, routing and back handling. Content has one composition location
across width changes; resizing does not itself invoke selection callbacks.
Rail and drawer destinations scroll vertically for short windows.

IDs must be unique, non-blank, stable and independent of translated labels or list
position. Selection is completely hoisted. `designNavigationSelectedIndex(ids,
selectedId)` returns `-1` for null/removed IDs; no destination is silently selected
and no callback fires. Hosts must choose a route fallback when removing the active
destination. An empty list hides navigation. Native components retain selection,
click, focus and accessibility semantics and at least 48dp-high hit areas; use
unlabelled decorative icons because labels already name each destination.
Bottom bars are intended for a small top-level set (typically 3–5); there is no
custom overflow menu. Native Material3 rendering deliberately reuses the current
theme rather than adding another component framework. The original standalone
floating Liquid Glass API retains its optional-at-call-site search split; the
adaptive shell never infers a search destination from a label or position.

## Central accessibility policy

```kotlin
ProvideDesignAccessibility(
    DesignAccessibilitySettings(
        reduceTransparency = settings.reduceTransparency,
        reduceMotion = settings.reduceMotion,
        highContrast = settings.highContrast,
    ),
) {
    AppTheme { AppContent() }
}
```

`LocalDesignAccessibilitySettings` defaults to all flags false, preserving opt-in
glass behavior. The host loads/persists preferences and combines OS preferences;
this library does not detect system settings. Each of the three flags disables
`glassEffectsEnabled`: existing floating navigation and the full-glass
`LiquidGlassSurface` primitive use opaque Material surfaces with no blur,
refraction or backdrop sampling in that surface. Full-glass foregrounds use
`onSurface`; floating selection uses `secondaryContainer/onSecondaryContainer`.
No theme wrapper signature has changed. The provider also works with app-owned
themes and should wrap every separately rooted window.

`reduceMotion` additionally removes floating-navigation indicator travel,
scale/squash, decorative press animations and drag-to-select; ordinary clicks and
keyboard/accessibility actions still work, selection changes immediately, and
floating geometry stays unchanged. `DesignStatusContent` omits its animated
spinner. The policy is **not** a global animation override: native Material
animations, custom host animation and full-glass adapters' native foreground
animations still follow Compose/OS behavior. `highContrast` enforces opaque,
paired Material roles, not a WCAG guarantee for arbitrary host color schemes or
icon slot colors. Supply an accessible host color scheme and test large text,
TalkBack/Desktop screen readers and keyboard traversal in the actual app.
Backdrop roots may still record the host background; disabled surfaces never
sample it. Existing floating navigation expects enough width for its tabs and
separate search action; the adaptive compact capsule omits that separate action
but still requires enough width for its destination set. Disable the floating
glass flag to use the native compact bar in especially narrow windows. Its search button now exposes its host label and selection semantics,
and floating tabs expose selected semantics as well.

### Validation

Pure common tests cover width boundaries/invalid widths, ID reorder/removal,
invalid IDs, and all combinations of accessibility flags:

```sh
sh gradlew :Design:desktopTest
sh gradlew :Design:checkTemplates
```

There is no Compose UI-test harness in this module; screen-reader output,
minimum target geometry and visual contrast require host/device UI checks.

## Dependency

Version **4.1.0** becomes available here once it is published.

```kotlin
implementation("com.freetime:Design:4.1.0")
```

Add `https://repo.free-time.me/maven/` to your repositories. See the root [installation and JitPack migration guide](../README.md#installation) for repository setup and access requirements. Anonymous access and complete KMP metadata must be verified before release. See the [publishing requirements](../README.md#publishing); the historical AAR-only public uploader is not suitable for KMP.

## Theme

```kotlin
AppTheme {
    AppContent()
}
```

`AppTheme` uses `MaterialExpressiveTheme`, `MotionScheme.expressive()` and Material You dynamic colors on Android 12+. Older devices keep the same Expressive component and motion system with regular Material light/dark color schemes.

Available modes:

- `SYSTEM`
- `LIGHT`
- `DARK`
- `OLED`
- `AUTO_TIME`

`AUTO_TIME` defaults to light from **07:00** and dark from **19:00**.

## App-owned theme templates (without Liquid Glass)

[`templates/`](src/commonMain/kotlin/com/freetime/design/templates/README.md) provides two copyable variants with a structure
similar to GeoWeather **v4.1.0**, but without its branding or design tokens:

- [`material3/`](src/commonMain/kotlin/com/freetime/design/templates/material3/): classic `MaterialTheme`.
- [`expressive/`](src/commonMain/kotlin/com/freetime/design/templates/expressive/): `MaterialExpressiveTheme` with expressive motion.

Their packages are `com.freetime.design.templates.material3` and
`com.freetime.design.templates.expressive`. Copy the desired variant into your app
and change the package to your own `templates` subpackage.

Each variant separates colors (`Color.kt`), typography (`Type.kt`), shapes
(`Shapes.kt`) and theme composition (`Theme.kt`). Optional `Preview.kt` files
show light and dark examples. Optional `FreetimeTheme.kt` adapters disable
floating-navigation glass; the core templates depend only on Compose.

Apps own all design values and theme behavior. The starting values are Material
3 defaults, Material You is opt-in, and there is no prescribed schedule or OLED
behavior. The existing library `AppTheme` remains unchanged.

Templates live in `src/commonMain/kotlin/com/freetime/design/templates` and are included
in the Design library. Normal library builds compile all four variants, including
previews and optional adapters. You can also run the dedicated compilation check:

```sh
sh gradlew :Design:checkTemplates
```

This check also runs through `:Design:check` and the build workflow. See the
[template guide](src/commonMain/kotlin/com/freetime/design/templates/README.md) for setup, previews, custom fonts and settings.

## Additional Liquid Glass templates

`templates/material3glass/` and `templates/expressiveglass/` add glass-enabled counterparts to the two plain themes. Each provides a `FreetimeTheme` wrapper and a `NavigationTemplate()` with light/dark previews. Navigation taps only move the selected highlight, including the separate search button; the screen content never changes. See the [template guide](src/commonMain/kotlin/com/freetime/design/templates/README.md#liquid-glass-variants) for integration.

## Liquid Glass component toolkit

[`templates/fullglass/`](src/commonMain/kotlin/com/freetime/design/templates/fullglass/README.md) now provides native Material-based glass variants for actions, icon buttons, FABs, cards, selection controls, chips, text/search inputs, lists, badges, progress, app bars, navigation, overlays, pickers and layouts. Expressive adapters include toggle/split buttons, button groups, toolbars, wavy progress, loading and carousels.

Use `LiquidGlassRoot` to supply a sibling background layer to arbitrary app content, or open `LiquidGlassCatalog()` under the Material 3 glass theme. Under the Expressive glass theme, use `LiquidGlassCatalog(expressive = true)`. The catalog has four light/dark previews and interactive controls; navigation remains highlight-only.

These are explicit opt-in adapters, not automatic replacements for every Material API or overload. Native foreground indicators remain visible. Separate-window dialogs, sheets, menus and tooltips deliberately use an opaque fallback rather than unsafe cross-window backdrop sampling. See the toolkit guide for component inventory, integration, sizing and runtime limitations.

## Liquid Glass policy

In the default theme and navigation-only examples, Liquid Glass is used only by the floating bottom navigation. Existing cards, buttons, text fields, dialogs and donation surfaces remain unchanged.

For a complete glass screen, use `FullGlassTemplate()` from `templates.material3glass` or `templates.expressiveglass`. Each owns its theme and includes a glass header, cards, buttons, text-field container and preferences panel over a refracting gradient background. Their reusable opt-in components live in `templates.fullglass`. Standard Material components are not automatically converted into glass.

The navigation follows SimpMusic's current Android geometry and interaction: a 64dp glass capsule, 56dp sliding/frosted selection pill, tabs capped at 96dp, 6dp inner inset, 12dp gap and a separate 56dp circular search action. The selection pill can be dragged and uses spring scale/squash animation.

```kotlin
AppTheme(
    floatingBottomNavigationGlassEnabled =
        settings.floatingBottomNavigationGlassEnabled,
) {
    FloatingBottomNavigationGlassRoot(
        source = { AppBackground() },
    ) {
        FloatingBottomNavigationBar(
            items = tabs,
            selectedItemIndex = selectedIndex,
            onItemSelected = { selectedIndex = it },
            searchItem = searchItem,
            searchSelected = isSearchSelected,
            onSearchSelected = ::openSearch,
        )
    }
}
```

When disabled, the bar keeps the same floating geometry and automatically falls back to Material surfaces.

## Glass optics

The floating navigation uses the shared SimpMusic-inspired recipe:

- backdrop vibrancy
- saturation **1.5**
- brightness **0.05**
- adaptive blur from **2dp to 16dp**
- refraction up to half the surface height
- adaptive scrim from **0.12 to 0.50**

Navigation optics remain encapsulated inside `FloatingBottomNavigationBar`. The separate `templates.fullglass` package exposes a shared `LiquidGlassRoot`, `LiquidGlassSurface` and Material-based component families for complete opt-in glass layouts. These sample a dedicated background, never their own rendered output.

The module currently pins `androidx.compose.material3:material3:1.5.0-rc01` for the current Expressive APIs.
