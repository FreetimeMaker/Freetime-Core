package com.freetime.core

/**
 * Coarse SDK target only; never an OS version, device model or host identifier.
 */
enum class FreetimePlatform {
    Android,
    Desktop,
}

/** Host-reported availability, not an automatic health check. */
enum class FreetimeModuleStatus {
    Available,
    Unavailable,
    Unknown,
}

/**
 * Fixed, stable export IDs. Custom IDs cannot carry user data into a report.
 */
enum class FreetimeModule(val id: String) {
    Core("core"),
    Browser("browser"),
    Design("design"),
    Donations("donations"),
    FreetimeWarn("freetime-warn"),
    Games("games"),
    Notifications("notifications"),
    Store("store"),
    Updater("updater");

    companion object {
        /**
         * Accepts only an exact whitelist ID. Errors never echo untrusted
         * input.
         */
        fun fromId(id: String): FreetimeModule =
            entries.firstOrNull { it.id == id }
                ?: throw IllegalArgumentException(
                    "Unsupported Freetime module ID",
                )
    }
}

internal expect fun diagnosticPlatform(): FreetimePlatform

/**
 * Explicit, local-only diagnostics. No initialization, probes, persistence or
 * transport. The host decides when to call this and whether/how to export the
 * returned text.
 */
object FreetimeDiagnostics {
    val platform: FreetimePlatform
        get() = diagnosticPlatform()

    /**
     * Produces deterministic, versioned plain text using only whitelisted
     * metadata. Omitted modules are Unknown (including Core); no status is
     * inferred. No free text, app info, preferences or Throwable is accepted.
     */
    fun createReport(
        statuses: Map<FreetimeModule, FreetimeModuleStatus> = emptyMap(),
    ): String = buildString {
        append("freetime-diagnostics: 1\n")
        append("sdk-version: ").append(FreetimeCore.SDK_VERSION).append('\n')
        append("platform: ").append(platform.name).append('\n')
        for (module in FreetimeModule.entries) {
            append("module.").append(module.id).append(": ")
            append((statuses[module] ?: FreetimeModuleStatus.Unknown).name)
                .append('\n')
        }
    }
}
