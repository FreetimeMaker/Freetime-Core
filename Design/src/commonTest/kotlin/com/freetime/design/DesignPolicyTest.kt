package com.freetime.design

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignPolicyTest {
    @Test
    fun widthBoundaries() {
        assertEquals(DesignNavigationType.BottomBar, designNavigationType(0.dp))
        assertEquals(
            DesignNavigationType.BottomBar,
            designNavigationType(599.dp),
        )
        assertEquals(DesignNavigationType.Rail, designNavigationType(600.dp))
        assertEquals(DesignNavigationType.Rail, designNavigationType(839.dp))
        assertEquals(DesignNavigationType.Drawer, designNavigationType(840.dp))
        assertFailsWith<IllegalArgumentException> {
            designNavigationType((-1).dp)
        }
        assertFailsWith<IllegalArgumentException> {
            designNavigationType(Float.NaN.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            designNavigationType(Float.POSITIVE_INFINITY.dp)
        }
    }

    @Test
    fun selectionUsesIdentityNotPosition() {
        assertEquals(
            1,
            designNavigationSelectedIndex(listOf("home", "search"), "search"),
        )
        assertEquals(
            0,
            designNavigationSelectedIndex(listOf("search", "home"), "search"),
        )
        assertEquals(
            -1,
            designNavigationSelectedIndex(listOf("home"), "search"),
        )
        assertEquals(-1, designNavigationSelectedIndex(emptyList(), null))
        assertEquals(
            -1,
            designNavigationSelectedIndex(listOf("home", "search"), null),
        )
        assertFailsWith<IllegalArgumentException> {
            designNavigationSelectedIndex(listOf("home", "home"), "home")
        }
        assertFailsWith<IllegalArgumentException> {
            designNavigationSelectedIndex(listOf(" "), null)
        }
    }

    @Test
    fun accessibilityAlwaysOverridesGlass() {
        assertTrue(DesignAccessibilitySettings().glassEffectsEnabled)
        for (transparency in listOf(false, true)) {
            for (motion in listOf(false, true)) {
                for (contrast in listOf(false, true)) {
                    val settings =
                        DesignAccessibilitySettings(
                            transparency,
                            motion,
                            contrast,
                        )
                    if (transparency || motion || contrast)
                        assertFalse(settings.glassEffectsEnabled)
                }
            }
        }
    }
}
