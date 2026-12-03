@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.freetime.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.freetime.browser.BrowserMode
import com.freetime.browser.BrowserOptions
import com.freetime.browser.FreetimeBrowser
import com.freetime.browser.FreetimeBrowserScreen
import com.freetime.browser.rememberBrowserLauncher
import com.freetime.core.FreetimeCore
import com.freetime.design.AppTheme
import com.freetime.design.FloatingBottomNavigationBar
import com.freetime.design.FloatingBottomNavigationGlassRoot
import com.freetime.design.FloatingBottomNavigationItem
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
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    AppTheme(
        themeMode = ThemeMode.AUTO_TIME,
        lightHour = 7,
        darkHour = 19,
        floatingBottomNavigationGlassEnabled =
            floatingBottomNavigationGlassEnabled,
    ) {
        FloatingBottomNavigationGlassRoot(
            modifier = Modifier.fillMaxSize(),
            source = {
                Box(
                    Modifier.fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.primaryContainer
                                        .copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.tertiaryContainer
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
                                    MaterialTheme.colorScheme.surfaceContainer,
                                )
                                .padding(horizontal = 18.dp, vertical = 14.dp),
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
                bottomBar = {
                    val barItems =
                        listOf(
                            FloatingBottomNavigationItem(
                                label = "Design",
                                icon = {
                                    Icon(
                                        Icons.Default.Home,
                                        contentDescription = "Design",
                                    )
                                },
                            ),
                            FloatingBottomNavigationItem(
                                label = "Settings",
                                icon = {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = "Settings",
                                    )
                                },
                            ),
                            FloatingBottomNavigationItem(
                                label = "Donate",
                                icon = {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = "Donate",
                                    )
                                },
                            ),
                        )

                    FloatingBottomNavigationBar(
                        items = barItems,
                        selectedItemIndex =
                            when (selectedTab) {
                                0 -> 0
                                1 -> 1
                                3 -> 2
                                else -> 0
                            },
                        onItemSelected = { position ->
                            selectedTab =
                                when (position) {
                                    0 -> 0
                                    1 -> 1
                                    else -> 3
                                }
                        },
                        searchItem =
                            FloatingBottomNavigationItem(
                                label = "Browser",
                                icon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Browser",
                                    )
                                },
                            ),
                        searchSelected = selectedTab == 2,
                        onSearchSelected = { selectedTab = 2 },
                    )
                },
            ) { innerPadding ->
                when (selectedTab) {
                    0 ->
                        DesignSample(
                            modifier = Modifier.padding(innerPadding),
                            showMessage = showMessage,
                        )
                    1 ->
                        SettingsSample(
                            modifier = Modifier.padding(innerPadding),
                            floatingBottomNavigationGlassEnabled =
                                floatingBottomNavigationGlassEnabled,
                            onFloatingBottomNavigationGlassEnabledChange = {
                                floatingBottomNavigationGlassEnabled = it
                            },
                        )
                    2 ->
                        BrowserSample(
                            modifier = Modifier.padding(innerPadding),
                            showMessage = showMessage,
                        )
                    else ->
                        DonationSample(
                            modifier = Modifier.padding(innerPadding),
                            showMessage = showMessage,
                        )
                }
            }
        }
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

        ExpressiveButton(
            "Show message",
            { showMessage("Hello from Material 3 Expressive") },
        )
    }
}

@Composable
private fun SettingsSample(
    modifier: Modifier,
    floatingBottomNavigationGlassEnabled: Boolean,
    onFloatingBottomNavigationGlassEnabledChange: (Boolean) -> Unit,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Global appearance",
            style = MaterialTheme.typography.headlineMedium,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Bottom navigation Liquid Glass",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Only the floating bottom navigation uses Liquid Glass.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Switch(
                    checked = floatingBottomNavigationGlassEnabled,
                    onCheckedChange =
                        onFloatingBottomNavigationGlassEnabledChange,
                )
            }
        }

        Text(
            "Theme mode defaults to light from 07:00 and dark from 19:00.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
