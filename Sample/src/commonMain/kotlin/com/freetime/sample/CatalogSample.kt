package com.freetime.sample

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.freetime.core.*
import com.freetime.design.*
import com.freetime.games.Achievement
import com.freetime.store.LumaStoreRating
import com.freetime.updater.*
import com.freetime.warn.FreetimeWarnDialog
import kotlinx.coroutines.launch

internal expect fun notificationCatalogPreview(): String

@Suppress("DEPRECATION")
@Composable
internal fun CatalogSample(showMessage: (String) -> Unit) {
    var report by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf("No local example executed yet") }
    var warning by remember { mutableStateOf(false) }
    var retries by remember { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("SDK catalog", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Selected examples, not exhaustive API coverage. No background checks, downloads, installation, notification polling or analytics. Browser and donation links run only on explicit interaction.",
        )
        Text(
            "Design: theme, adaptive navigation, floating glass preview and status gallery. Settings: appearance controls. Browser: embedded Android / external Desktop. Donate: links and example wallet (not a real payment address).",
        )
        Text("Status gallery", style = MaterialTheme.typography.titleLarge)
        DesignStatus.entries.forEach { status ->
            Card(Modifier.fillMaxWidth()) {
                DesignStatusContent(
                    status = status,
                    title = status.name,
                    message =
                        if (status == DesignStatus.Loading)
                            "Static demo; no operation is running."
                        else
                            "Simulated state; Retry only updates local feedback.",
                    actionLabel =
                        if (
                            status == DesignStatus.Offline ||
                                status == DesignStatus.Error
                        )
                            "Retry"
                        else null,
                    onAction =
                        if (
                            status == DesignStatus.Offline ||
                                status == DesignStatus.Error
                        )
                            ({
                                retries++
                                showMessage(
                                    "Retry received: $retries (local simulation)",
                                )
                            })
                        else null,
                )
            }
        }
        Text("Retry actions received: $retries")
        Text(
            "Core diagnostics · " + FreetimeDiagnostics.platform,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            "Generate creates a local allowlisted report. Copy exports only that generated text to the system clipboard. No automatic export. Unknown is not a health-check failure.",
        )
        Button(
            onClick = {
                report =
                    FreetimeDiagnostics.createReport(
                        mapOf(
                            FreetimeModule.Core to
                                FreetimeModuleStatus.Available,
                            FreetimeModule.Design to
                                FreetimeModuleStatus.Available,
                        ),
                    )
            },
        ) {
            Text("Generate")
        }
        Button(
            enabled = report != null,
            onClick = {
                report?.let {
                    clipboard.setText(AnnotatedString(it))
                    showMessage("Diagnostics copied")
                }
            },
        ) {
            Text("Copy")
        }
        report?.let { Text(it) }
        Text(
            "Local module examples",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            "Store: read-only catalog client; this demo constructs a rating, not a live catalog query. See Store/README.md.",
        )
        Button(onClick = { result = LumaStoreRating(4.5, 12).toString() }) {
            Text("Store: sample rating")
        }
        Text(
            "Updater: real AppUpdater comparison against an in-memory release source, not LumaUpdater network checks. No installer. See Updater/README.md.",
        )
        Button(
            onClick = {
                scope.launch {
                    val updater = AppUpdater {
                        AndroidRelease("com.freetime.sample", 2, "Demo 2")
                    }
                    result =
                        updater
                            .check("local-demo", "com.freetime.sample", 1)
                            .toString()
                }
            },
        ) {
            Text("Updater: compare local release")
        }
        Text(
            "Games: local achievement model only. GameServices requires a host-supplied authenticated backend; no server or analytics is configured. See Games/README.md and Games/BACKEND.md.",
        )
        Button(
            onClick = {
                result = Achievement("sample-first-step", true).toString()
            },
        ) {
            Text("Games: sample achievement")
        }
        Text(
            "Notifications: construct configuration only; no permission request, worker, polling, OS notification or persistence. See Notifications/README.md.",
        )
        Button(onClick = { result = notificationCatalogPreview() }) {
            Text("Notifications: preview configuration")
        }
        Text(
            "Warn: manually opened dialog, without persisted acknowledgement or frequency policy. See FreetimeWarn/README.md.",
        )
        Button(onClick = { warning = true }) { Text("Warn: open dialog") }
        Text(result)
        Text(
            "Optional full-glass templates remain in Design/src/commonMain/kotlin/com/freetime/design/templates/fullglass; this catalog does not showcase every template.",
        )
    }
    FreetimeWarnDialog(
        appName = "Freetime Sample",
        visible = warning,
        onAcknowledge = {
            warning = false
            showMessage("Warning acknowledged (session only)")
        },
        onDismissRequest = { warning = false },
    )
}
