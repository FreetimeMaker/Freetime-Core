package com.freetime.browser

/**
 * Callback ownership without depending on Android, so navigation races can be
 * tested on the JVM.
 */
internal class BrowserDocumentCallbacks {
    private var owner: Any? = null
    private var generation = -1
    private var documentUrl: String? = null

    fun bind(view: Any, generation: Int) {
        owner = view
        this.generation = generation
        documentUrl = null
    }

    fun isActive(view: Any, generation: Int): Boolean =
        owner === view && this.generation == generation

    fun start(view: Any, generation: Int, url: String?): Boolean {
        if (!isActive(view, generation) || url == null) return false
        documentUrl = url
        return true
    }

    fun accepts(view: Any, generation: Int, url: String?): Boolean =
        isActive(view, generation) && url != null && url == documentUrl

    fun release(view: Any) {
        if (owner === view) {
            owner = null
            documentUrl = null
        }
    }
}
