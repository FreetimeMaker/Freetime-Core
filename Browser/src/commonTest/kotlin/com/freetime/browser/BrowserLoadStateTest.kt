package com.freetime.browser

import kotlin.test.*

class BrowserLoadStateTest {
    @Test
    fun progressIsBounded() {
        val load = BrowserLoadState()
        load.advance(-1)
        assertEquals(0, load.progress)
        load.advance(42)
        assertEquals(42, load.progress)
        load.advance(150)
        assertEquals(100, load.progress)
    }

    @Test
    fun completionDoesNotEraseFailure() {
        val load = BrowserLoadState()
        load.fail("HTTP 503")
        load.advance(100)
        assertEquals("HTTP 503", load.error)
    }

    @Test
    fun newNavigationClearsFailureAndProgress() {
        val load = BrowserLoadState()
        load.advance(90)
        load.fail("Offline")
        load.start()
        assertNull(load.error)
        assertEquals(0, load.progress)
    }

    @Test
    fun retryOnlyRunsOnExplicitAction() {
        val load = BrowserLoadState()
        var calls = 0
        load.retry = {
            calls++
            load.start()
        }
        load.fail("Renderer stopped")
        assertEquals(0, calls)
        load.retry()
        assertEquals(1, calls)
        assertNull(load.error)
    }
}
