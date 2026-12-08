package com.freetime.browser

import kotlin.test.*

class BrowserDocumentCallbacksTest {
    private val a = "https://example.org/a"
    private val b = "https://example.org/b"

    @Test
    fun startAStartBThenErrorADoesNotFailB() {
        val callbacks = BrowserDocumentCallbacks()
        val view = Any()
        val load = BrowserLoadState()
        var state = FreetimeBrowserState(a)
        callbacks.bind(view, 1)
        fun start(url: String) {
            if (callbacks.start(view, 1, url)) {
                load.start()
                state = state.copy(url = url, loading = true)
            }
        }
        fun error(url: String) {
            if (callbacks.accepts(view, 1, url)) {
                load.fail("HTTP 503")
                state = state.copy(loading = false)
            }
        }
        start(a)
        start(b)
        error(a)
        assertEquals(b, state.url)
        assertTrue(state.loading)
        assertNull(load.error)
        error(b)
        assertFalse(state.loading)
        assertEquals("HTTP 503", load.error)
    }

    @Test
    fun staleFinishAndUrlBearingProgressAreRejected() {
        val callbacks = BrowserDocumentCallbacks()
        val view = Any()
        callbacks.bind(view, 1)
        callbacks.start(view, 1, a)
        callbacks.start(view, 1, b)
        assertFalse(callbacks.accepts(view, 1, a))
        assertFalse(callbacks.accepts(view, 1, null))
        assertTrue(callbacks.accepts(view, 1, b))
    }

    @Test
    fun replacingViewOrGenerationRejectsOldCallbacksEvenForSameUrl() {
        val callbacks = BrowserDocumentCallbacks()
        val oldView = Any()
        val newView = Any()
        callbacks.bind(oldView, 1)
        callbacks.start(oldView, 1, a)
        callbacks.bind(newView, 2)
        callbacks.start(newView, 2, a)
        assertFalse(callbacks.accepts(oldView, 1, a))
        assertFalse(callbacks.start(oldView, 1, b))
        assertFalse(callbacks.accepts(newView, 1, a))
        callbacks.release(oldView)
        assertTrue(callbacks.accepts(newView, 2, a))
    }

    @Test
    fun releasedViewCannotPublishOrStartAnotherDocument() {
        val callbacks = BrowserDocumentCallbacks()
        val view = Any()
        callbacks.bind(view, 1)
        callbacks.start(view, 1, a)
        callbacks.release(view)
        assertFalse(callbacks.isActive(view, 1))
        assertFalse(callbacks.accepts(view, 1, a))
        assertFalse(callbacks.start(view, 1, b))
    }

    @Test
    fun newViewMustStartDocumentBeforePublishing() {
        val callbacks = BrowserDocumentCallbacks()
        val view = Any()
        callbacks.bind(view, 1)
        assertFalse(callbacks.accepts(view, 1, a))
        assertFalse(callbacks.start(view, 1, null))
        assertTrue(callbacks.start(view, 1, a))
        assertTrue(callbacks.accepts(view, 1, a))
    }
}
