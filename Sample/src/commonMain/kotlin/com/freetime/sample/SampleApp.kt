@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.freetime.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.freetime.browser.BrowserMode
import com.freetime.browser.BrowserOptions
import com.freetime.browser.FreetimeBrowser
import com.freetime.browser.FreetimeBrowserScreen
import com.freetime.browser.rememberBrowserLauncher
import com.freetime.core.FreetimeCore
import com.freetime.design.AppTheme
import com.freetime.design.DesignAccessibilitySettings
import com.freetime.design.DesignAdaptiveNavigation
import com.freetime.design.DesignNavigationDestination
import com.freetime.design.FloatingBottomNavigationBar
import com.freetime.design.FloatingBottomNavigationGlassRoot
import com.freetime.design.FloatingBottomNavigationItem
import com.freetime.design.ProvideDesignAccessibility
import com.freetime.design.ThemeMode
import com.freetime.donations.DonationTarget
import com.freetime.donations.FreetimeDonationScreen
import com.freetime.donations.rememberDonationLauncher
import kotlinx.coroutines.launch

@Composable
fun SampleApp() {
    var floatingBottomNavigationGlassEnabled by remember {
        mutableStateOf(true)
    }
    var selectedTab by rememberSaveable { mutableStateOf("design") }
    var themeName by rememberSaveable {
        mutableStateOf(ThemeMode.AUTO_TIME.name)
    }
    var reduceMotion by rememberSaveable { mutableStateOf(false) }
    var reduceTransparency by rememberSaveable { mutableStateOf(false) }
    var highContrast by rememberSaveable { mutableStateOf(false) }
    val destinations =
        listOf(
            DesignNavigationDestination(
                "design",
                "Design",
                { Icon(Icons.Default.Home, null) },
            ),
            DesignNavigationDestination(
                "settings",
                "Settings",
                { Icon(Icons.Default.Settings, null) },
            ),
            DesignNavigationDestination(
                "browser",
                "Browser",
                { Icon(Icons.Default.Search, null) },
            ),
            DesignNavigationDestination(
                "donate",
                "Donate",
                { Icon(Icons.Default.Add, null) },
            ),
            DesignNavigationDestination(
                "catalog",
                "Catalog",
                { Icon(Icons.Default.Home, null) },
            ),
        )
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    AppTheme(
        themeMode = ThemeMode.valueOf(themeName),
        lightHour = 7,
        darkHour = 19,
        floatingBottomNavigationGlassEnabled =
            floatingBottomNavigationGlassEnabled,
    ) {
        ProvideDesignAccessibility(
            DesignAccessibilitySettings(
                reduceTransparency,
                reduceMotion,
                highContrast,
            ),
        ) {
            FloatingBottomNavigationGlassRoot(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                source = {
                    Box(
                        Modifier.fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background,
                                        MaterialTheme.colorScheme
                                            .primaryContainer
                                            .copy(alpha = 0.35f),
                                        MaterialTheme.colorScheme
                                            .tertiaryContainer
                                            .copy(alpha = 0.25f),
                                    ),
                                ),
                            ),
                    )
                },
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme
                                            .surfaceContainer,
                                    )
                                    .padding(
                                        horizontal = 18.dp,
                                        vertical = 14.dp,
                                    ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "Freetime Core",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                FreetimeCore.SDK_VERSION,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    },
                ) { innerPadding ->
                    BoxWithConstraints(
                        Modifier.fillMaxSize().padding(innerPadding),
                    ) {
                        DesignAdaptiveNavigation(
                            destinations,
                            selectedTab,
                            { selectedTab = it },
                            maxWidth,
                            Modifier.fillMaxSize(),
                        ) {
                            when (selectedTab) {
                                "design" -> DesignSample(Modifier, showMessage)
                                "settings" ->
                                    Column(
                                        Modifier.fillMaxSize()
                                            .verticalScroll(
                                                rememberScrollState(),
                                            )
                                            .padding(16.dp),
                                        verticalArrangement =
                                            Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text("Theme mode: " + themeName)
                                        ThemeMode.entries.forEach { mode ->
                                            Button(
                                                onClick = {
                                                    themeName = mode.name
                                                },
                                            ) {
                                                Text(mode.name)
                                            }
                                        }
                                        AppearanceToggle(
                                            "Floating navigation glass",
                                            floatingBottomNavigationGlassEnabled,
                                        ) {
                                            floatingBottomNavigationGlassEnabled =
                                                it
                                        }
                                        AppearanceToggle(
                                            "Reduce motion",
                                            reduceMotion,
                                        ) {
                                            reduceMotion = it
                                        }
                                        AppearanceToggle(
                                            "Reduce transparency",
                                            reduceTransparency,
                                        ) {
                                            reduceTransparency = it
                                        }
                                        AppearanceToggle(
                                            "High contrast",
                                            highContrast,
                                        ) {
                                            highContrast = it
                                        }
                                        Text(
                                            "Session preferences; accessibility controls affect participating Design components, not every Material animation or color. AUTO_TIME: light 07:00 to 19:00.",
                                        )
                                    }
                                "browser" ->
                                    BrowserSample(Modifier, showMessage)
                                "donate" ->
                                    DonationSample(Modifier, showMessage)
                                "catalog" -> CatalogSample(showMessage)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceToggle(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, Modifier.weight(1f))
        Switch(
            checked,
            onChange,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

@Composable
private fun ExpressiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier =
            modifier.heightIn(min = ButtonDefaults.MediumContainerHeight),
        contentPadding = ButtonDefaults.MediumContentPadding,
    ) {
        Text(text)
    }
}

@Composable
private fun DesignSample(
    modifier: Modifier,
    showMessage: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Material 3 Expressive",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            "Normal surfaces use Material 3 Expressive. Liquid Glass is reserved for the floating bottom navigation.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Core", style = MaterialTheme.typography.titleMedium)
                Text("SDK: ${FreetimeCore.SDK_VERSION}")
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search") },
            placeholder = { Text("Material 3 Expressive…") },
        )

        FloatingBottomNavigationBar(
            items =
                listOf(
                    FloatingBottomNavigationItem(
                        "Preview",
                        { Icon(Icons.Default.Home, null) },
                    ),
                    FloatingBottomNavigationItem(
                        "Action",
                        { Icon(Icons.Default.Add, null) },
                    ),
                ),
            selectedItemIndex = 0,
            onItemSelected = { showMessage("Glass preview action: $it") },
            searchItem =
                FloatingBottomNavigationItem(
                    "Search",
                    { Icon(Icons.Default.Search, null) },
                ),
            onSearchSelected = { showMessage("Glass preview search") },
        )

        ExpressiveButton(
            "Show message",
            { showMessage("Hello from Material 3 Expressive") },
        )
    }
}

@Composable
private fun BrowserSample(
    modifier: Modifier,
    showMessage: (String) -> Unit,
) {
    var showInAppBrowser by remember { mutableStateOf(false) }
    if (showInAppBrowser) {
        FreetimeBrowserScreen(
            initialUrl = "https://keepandroidopen.org",
            modifier = modifier,
            title = "In-app browser",
            javaScriptEnabled = true,
            onClose = { showInAppBrowser = false },
        )
        return
    }

    val browser = rememberBrowserLauncher()
    val url = "https://free-time.me"
    val options =
        BrowserOptions(
            mode = BrowserMode.EXTERNAL,
            allowedHosts = setOf("free-time.me"),
        )

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Browser", style = MaterialTheme.typography.headlineMedium)
        Text("Allowed: ${FreetimeBrowser.isAllowed(url, options)}")

        ExpressiveButton("Open in-app browser", { showInAppBrowser = true })

        ExpressiveButton(
            "Open website",
            {
                browser.open(url, options).onFailure {
                    showMessage(it.message ?: "Could not open URL")
                }
            },
        )
    }
}

@Composable
private fun DonationSample(
    modifier: Modifier,
    showMessage: (String) -> Unit,
) {
    val browser = rememberBrowserLauncher()

    val donations = rememberDonationLauncher()

    FreetimeDonationScreen(
        targets =
            listOf(
                DonationTarget.Link("Support page", "https://free-time.me"),
                DonationTarget.Wallet(
                    "Example wallet",
                    "LTC",
                    "ltc1qexampleaddress",
                ),
            ),
        onLinkClick = {
            browser.open(
                it.url,
                BrowserOptions(allowedHosts = setOf("free-time.me")),
            )
        },
        onWalletClick = {
            donations.openWallet(it).onFailure { error ->
                showMessage(error.message ?: "No wallet app found")
            }
        },
        onCopyWallet = {
            donations.copyWallet(it).onSuccess {
                showMessage("Wallet address copied")
            }
        },
        onShowQr = { showMessage("QR payload: " + it.qrPayload) },
        modifier = modifier.fillMaxSize(),
    )
}
