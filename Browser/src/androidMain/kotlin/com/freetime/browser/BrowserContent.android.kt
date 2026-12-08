package com.freetime.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.view.View
import android.webkit.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal actual fun BrowserContent(
    initialUrl: String,
    modifier: Modifier,
    options: BrowserOptions,
    javaScriptEnabled: Boolean,
    state: FreetimeBrowserState,
    onState: (FreetimeBrowserState) -> Unit,
    onBackHandler: (() -> Unit) -> Unit,
    onExternalNavigation: ((String) -> Unit)?,
    load: BrowserLoadState,
) {
    val callbacks = remember { BrowserDocumentCallbacks() }
    var webView by remember(initialUrl) { mutableStateOf<WebView?>(null) }
    var generation by remember(initialUrl) { mutableStateOf(0) }
    var rendererGone by remember(initialUrl) { mutableStateOf(false) }
    var retryUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    val currentOptions by rememberUpdatedState(options)
    val currentExternal by rememberUpdatedState(onExternalNavigation)
    val publish by rememberUpdatedState(onState)
    var snapshot by
        remember(initialUrl) {
            mutableStateOf(FreetimeBrowserState(initialUrl))
        }

    fun update(
        view: WebView?,
        url: String? = null,
        loading: Boolean = snapshot.loading,
    ) {
        snapshot =
            snapshot.copy(
                url = url ?: snapshot.url,
                title = view?.title,
                loading = loading,
                canGoBack = !rendererGone && view?.canGoBack() == true,
            )
        publish(snapshot)
    }
    fun fail(message: String) {
        load.fail(message)
        update(if (rendererGone) null else webView, loading = false)
    }
    androidx.activity.compose.BackHandler(
        enabled = snapshot.canGoBack && !rendererGone,
    ) {
        webView
            ?.takeIf { it.canGoBack() }
            ?.let {
                load.start()
                it.goBack()
            }
    }
    SideEffect {
        onBackHandler {
            webView
                ?.takeIf { !rendererGone && it.canGoBack() }
                ?.let {
                    load.start()
                    it.goBack()
                }
        }
        load.retry = {
            load.start()
            if (webView == null || rendererGone) {
                retryUrl = snapshot.url
                rendererGone = false
                generation++
            } else if (
                FreetimeBrowser.isAllowed(snapshot.url, currentOptions)
            ) {
                webView?.let { view ->
                    if (view.url == snapshot.url) view.reload()
                    else view.loadUrl(snapshot.url)
                }
            } else fail("This URL is not allowed by BrowserOptions.")
        }
    }
    if (rendererGone) return
    key(initialUrl, generation) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                val callbackGeneration = generation
                val view = runCatching {
                    WebView(context)
                }
                    .getOrElse {
                        fail(
                            "WebView is unavailable: ${it.message ?: it.javaClass.simpleName}",
                        )
                        return@AndroidView View(context)
                    }
                callbacks.bind(view, callbackGeneration)
                fun isActive(candidate: WebView): Boolean =
                    !rendererGone &&
                        generation == callbackGeneration &&
                        webView === candidate &&
                        callbacks.isActive(candidate, callbackGeneration)
                fun acceptsDocument(candidate: WebView, url: String?): Boolean =
                    isActive(candidate) &&
                        callbacks.accepts(candidate, callbackGeneration, url)
                try {
                    view.settings.javaScriptEnabled = javaScriptEnabled
                    view.settings.domStorageEnabled = javaScriptEnabled
                    view.webChromeClient =
                        object : WebChromeClient() {
                            override fun onProgressChanged(
                                view: WebView,
                                newProgress: Int,
                            ) {
                                // WebChromeClient provides no document
                                // URL/request ID. The view's
                                // current URL and monotonic progress are the
                                // strongest available guard.
                                if (acceptsDocument(view, view.url))
                                    load.advance(
                                        maxOf(load.progress, newProgress),
                                    )
                            }
                        }
                    view.webViewClient =
                        object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest,
                            ): Boolean {
                                if (!isActive(view)) return true
                                val requested = request.url.toString()
                                if (
                                    FreetimeBrowser.isAllowed(
                                        requested,
                                        currentOptions,
                                    )
                                )
                                    return false
                                // Apply policy to subframes too, but never
                                // launch external apps or
                                // fail the main document in response to an
                                // iframe navigation.
                                if (request.isForMainFrame) {
                                    currentExternal?.invoke(requested)
                                    fail(
                                        "Navigation blocked by BrowserOptions.",
                                    )
                                }
                                return true
                            }

                            override fun onPageStarted(
                                view: WebView,
                                url: String?,
                                favicon: Bitmap?,
                            ) {
                                if (
                                    !isActive(view) ||
                                        !callbacks.start(
                                            view,
                                            callbackGeneration,
                                            url,
                                        )
                                )
                                    return
                                load.start()
                                update(view, url, true)
                            }

                            override fun doUpdateVisitedHistory(
                                view: WebView,
                                url: String?,
                                isReload: Boolean,
                            ) {
                                // History also includes same-document/SPA
                                // navigations, which need
                                // not emit onPageStarted. Reject history
                                // notifications for older URLs.
                                if (
                                    !isActive(view) ||
                                        url == null ||
                                        url != view.url ||
                                        (snapshot.loading &&
                                            !acceptsDocument(view, url))
                                )
                                    return
                                callbacks.start(view, callbackGeneration, url)
                                update(view, url)
                            }

                            override fun onPageFinished(
                                view: WebView,
                                url: String?,
                            ) {
                                if (acceptsDocument(view, url))
                                    update(view, url, false)
                            }

                            override fun onReceivedError(
                                view: WebView,
                                request: WebResourceRequest,
                                error: WebResourceError,
                            ) {
                                if (
                                    request.isForMainFrame &&
                                        acceptsDocument(
                                            view,
                                            request.url.toString(),
                                        )
                                )
                                    fail(
                                        "Page could not be loaded (${error.errorCode}): ${error.description}",
                                    )
                            }

                            override fun onReceivedHttpError(
                                view: WebView,
                                request: WebResourceRequest,
                                response: WebResourceResponse,
                            ) {
                                if (
                                    request.isForMainFrame &&
                                        acceptsDocument(
                                            view,
                                            request.url.toString(),
                                        )
                                )
                                    fail(
                                        "Page could not be loaded (HTTP ${response.statusCode}).",
                                    )
                            }

                            override fun onReceivedSslError(
                                view: WebView,
                                handler: SslErrorHandler,
                                error: SslError,
                            ) {
                                handler.cancel()
                                // SSL callbacks do not identify the frame.
                                // Never bypass certificate errors.
                                if (acceptsDocument(view, error.url))
                                    fail(
                                        "The secure connection could not be verified.",
                                    )
                            }

                            override fun onRenderProcessGone(
                                view: WebView,
                                detail: RenderProcessGoneDetail,
                            ): Boolean {
                                if (!isActive(view)) return true
                                callbacks.release(view)
                                rendererGone = true
                                fail(
                                    "The web renderer stopped. Retry to reopen the page.",
                                )
                                return true
                            }
                        }
                    webView = view
                    if (FreetimeBrowser.isAllowed(retryUrl, currentOptions))
                        view.loadUrl(retryUrl)
                    else fail("This URL is not allowed by BrowserOptions.")
                    view
                } catch (error: Throwable) {
                    callbacks.release(view)
                    webView = null
                    view.destroy()
                    fail(
                        "WebView setup failed: ${error.message ?: error.javaClass.simpleName}",
                    )
                    View(context)
                }
            },
            update = { view ->
                if (view is WebView && !rendererGone) {
                    view.settings.javaScriptEnabled = javaScriptEnabled
                    view.settings.domStorageEnabled = javaScriptEnabled
                }
            },
            onRelease = { view ->
                if (view is WebView) {
                    callbacks.release(view)
                    if (webView === view) webView = null
                    if (!rendererGone) view.stopLoading()
                    view.destroy()
                }
            },
        )
    }
}
