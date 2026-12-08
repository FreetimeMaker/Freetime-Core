package com.freetime.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FreetimeDiagnosticsTest {
    @Test
    fun reportHasExactWhitelistedFormat() {
        assertEquals(
            "freetime-diagnostics: 1\n" +
                "sdk-version: 4.1.0\n" +
                "platform: ${FreetimeDiagnostics.platform.name}\n" +
                "module.core: Unknown\n" +
                "module.browser: Unknown\n" +
                "module.design: Unknown\n" +
                "module.donations: Unknown\n" +
                "module.freetime-warn: Unknown\n" +
                "module.games: Unknown\n" +
                "module.notifications: Unknown\n" +
                "module.store: Unknown\n" +
                "module.updater: Unknown\n",
            FreetimeDiagnostics.createReport(),
        )
    }

    @Test
    fun statusesAreExplicitAndNotRetained() {
        for (status in FreetimeModuleStatus.entries) {
            val report =
                FreetimeDiagnostics.createReport(
                    mapOf(FreetimeModule.Browser to status),
                )
            assertTrue("module.browser: ${status.name}\n" in report)
            assertTrue("module.core: Unknown\n" in report)
        }
        assertTrue(
            "module.browser: Unknown\n" in FreetimeDiagnostics.createReport(),
        )
    }

    @Test
    fun reportOrderDoesNotDependOnInputOrder() {
        val first = FreetimeModule.Core to FreetimeModuleStatus.Available
        val second = FreetimeModule.Store to FreetimeModuleStatus.Unavailable
        assertEquals(
            FreetimeDiagnostics.createReport(mapOf(first, second)),
            FreetimeDiagnostics.createReport(mapOf(second, first)),
        )
    }

    @Test
    fun moduleIdsAreStableUniqueAndRoundTrip() {
        val ids =
            listOf(
                "core",
                "browser",
                "design",
                "donations",
                "freetime-warn",
                "games",
                "notifications",
                "store",
                "updater",
            )
        assertEquals(ids, FreetimeModule.entries.map { it.id })
        assertEquals(ids.size, ids.toSet().size)
        for (module in FreetimeModule.entries) assertEquals(
            module,
            FreetimeModule.fromId(module.id),
        )
    }

    @Test
    fun untrustedIdsCannotEnterReportOrErrorMessages() {
        for (id in
            listOf(
                "",
                "Core",
                " core",
                "core\nuser: secret",
                "user@example.com",
                "/home/private",
                "custom",
                "browser\r\n",
            )) {
            val error =
                assertFailsWith<IllegalArgumentException> {
                    FreetimeModule.fromId(id)
                }
            assertEquals("Unsupported Freetime module ID", error.message)
        }
    }

    @Test
    fun platformUsesActualTargetNotHostProperties() {
        // android.* is intentionally not used: this test also runs in Android
        // host tests.
        assertTrue(FreetimeDiagnostics.platform in FreetimePlatform.entries)
        assertEquals(2, FreetimePlatform.entries.size)
    }
}
