package com.example.ui.web

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.ArenaUrls
import com.example.ui.WebViewCommand
import kotlinx.coroutines.flow.SharedFlow
import org.json.JSONObject
import kotlin.math.abs

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private const val WEBVIEW_CANVAS_COLOR = 0xFF050B18.toInt()

class ScrollAwareWebView(context: Context) : WebView(context) {
    var onAtTopChanged: ((Boolean) -> Unit)? = null
    var pullProgressListener: ((Float) -> Unit)? = null
    var pullRefreshListener: (() -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val pullThresholdPx = 170f * resources.displayMetrics.density / 2.5f
    private var startX = 0f
    private var startY = 0f
    private var isPulling = false
    private var currentPullFraction = 0f

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        onAtTopChanged?.invoke(t <= 2)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
                isPulling = false
                currentPullFraction = 0f
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = event.y - startY
                val dx = event.x - startX
                if (scrollY <= 2 && dy > touchSlop && dy > abs(dx) * 1.4f) {
                    isPulling = true
                    val effectivePull = ((dy - touchSlop) * 0.55f).coerceAtLeast(0f)
                    currentPullFraction = (effectivePull / pullThresholdPx).coerceIn(0f, 1.25f)
                    pullProgressListener?.invoke(currentPullFraction)
                } else if (isPulling && dy <= 0f) {
                    isPulling = false
                    currentPullFraction = 0f
                    pullProgressListener?.invoke(0f)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isPulling) {
                    val shouldRefresh =
                        event.actionMasked == MotionEvent.ACTION_UP && currentPullFraction >= 1f
                    isPulling = false
                    currentPullFraction = 0f
                    pullProgressListener?.invoke(0f)
                    if (shouldRefresh) {
                        pullRefreshListener?.invoke()
                    }
                }
            }
        }
        return super.onTouchEvent(event)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArenaWebView(
    initialUrl: String,
    desktopMode: Boolean,
    commands: SharedFlow<WebViewCommand>,
    fileChooserBridge: WebFileChooserBridge,
    onPageStarted: (url: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onPageFinished: (url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onVisitedHistoryUpdated: (url: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onScrollAtTopChanged: (Boolean) -> Unit,
    onPullProgressChanged: (Float) -> Unit,
    onPullRefreshTriggered: () -> Unit,
    onMainFrameError: (String?) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestOnPageStarted by rememberUpdatedState(onPageStarted)
    val latestOnPageFinished by rememberUpdatedState(onPageFinished)
    val latestOnProgressChanged by rememberUpdatedState(onProgressChanged)
    val latestOnVisitedHistoryUpdated by rememberUpdatedState(onVisitedHistoryUpdated)
    val latestOnScrollAtTopChanged by rememberUpdatedState(onScrollAtTopChanged)
    val latestOnPullProgressChanged by rememberUpdatedState(onPullProgressChanged)
    val latestOnPullRefreshTriggered by rememberUpdatedState(onPullRefreshTriggered)
    val latestOnMainFrameError by rememberUpdatedState(onMainFrameError)
    val latestOnOpenExternalUrl by rememberUpdatedState(onOpenExternalUrl)
    val latestFileChooserBridge by rememberUpdatedState(fileChooserBridge)

    var webViewRef by remember { mutableStateOf<ScrollAwareWebView?>(null) }
    var defaultMobileUserAgent by remember { mutableStateOf("") }
    var appliedDesktopMode by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(webViewRef, desktopMode) {
        val webView = webViewRef ?: return@LaunchedEffect
        if (appliedDesktopMode == desktopMode) return@LaunchedEffect
        val isFirstApply = appliedDesktopMode == null
        appliedDesktopMode = desktopMode

        webView.settings.apply {
            userAgentString = if (desktopMode) {
                DESKTOP_USER_AGENT
            } else {
                defaultMobileUserAgent.ifBlank { sanitizeMobileUserAgent(userAgentString) }
            }
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        if (!isFirstApply) {
            webView.reload()
        }
    }

    LaunchedEffect(webViewRef, commands) {
        val webView = webViewRef ?: return@LaunchedEffect
        commands.collect { command ->
            when (command) {
                is WebViewCommand.LoadUrl -> webView.loadUrl(command.url)
                WebViewCommand.GoBack -> if (webView.canGoBack()) webView.goBack()
                WebViewCommand.GoForward -> if (webView.canGoForward()) webView.goForward()
                WebViewCommand.Reload -> webView.reload()
                WebViewCommand.StopLoading -> webView.stopLoading()
                WebViewCommand.ClearCacheAndReload -> {
                    webView.clearCache(true)
                    webView.clearFormData()
                    webView.reload()
                }
                is WebViewCommand.InjectPrompt -> {
                    injectPromptIntoActiveInput(webView, command.promptText)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                onAtTopChanged = null
                pullProgressListener = null
                pullRefreshListener = null
                destroy()
            }
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            ScrollAwareWebView(context).apply {
                val webViewInstance = this
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(WEBVIEW_CANVAS_COLOR)
                isVerticalScrollBarEnabled = true
                isHorizontalScrollBarEnabled = false
                overScrollMode = WebView.OVER_SCROLL_NEVER

                val sanitizedMobileUa = sanitizeMobileUserAgent(settings.userAgentString)
                defaultMobileUserAgent = sanitizedMobileUa

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    loadsImagesAutomatically = true
                    mediaPlaybackRequiresUserGesture = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    setSupportZoom(false)
                    setSupportMultipleWindows(false)
                    allowFileAccess = false
                    allowContentAccess = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    userAgentString = if (desktopMode) DESKTOP_USER_AGENT else sanitizedMobileUa
                }

                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(webViewInstance, true)
                }

                onAtTopChanged = { isAtTop ->
                    latestOnScrollAtTopChanged(isAtTop)
                }
                pullProgressListener = { fraction ->
                    latestOnPullProgressChanged(fraction)
                }
                pullRefreshListener = {
                    latestOnPullRefreshTriggered()
                }

                setDownloadListener { url, _, _, _, _ ->
                    if (!url.isNullOrBlank()) {
                        latestOnOpenExternalUrl(url)
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val targetUrl = request?.url?.toString() ?: return false
                        if (ArenaUrls.isInAppUrl(targetUrl)) {
                            return false
                        }
                        latestOnOpenExternalUrl(targetUrl)
                        return true
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        latestOnPageStarted(
                            url,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        CookieManager.getInstance().flush()
                        latestOnPageFinished(
                            url,
                            view?.title,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }

                    override fun doUpdateVisitedHistory(
                        view: WebView?,
                        url: String?,
                        isReload: Boolean
                    ) {
                        super.doUpdateVisitedHistory(view, url, isReload)
                        latestOnVisitedHistoryUpdated(
                            url,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true) {
                            val code = error?.errorCode
                            // Ignore user-cancelled navigations
                            if (code != ERROR_CONNECT && code != ERROR_HOST_LOOKUP &&
                                code != ERROR_TIMEOUT && code != ERROR_IO &&
                                code != ERROR_UNKNOWN && code != ERROR_FAILED_SSL_HANDSHAKE
                            ) {
                                return
                            }
                            latestOnMainFrameError(error.description?.toString())
                        }
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        super.onProgressChanged(view, newProgress)
                        latestOnProgressChanged(newProgress)
                    }

                    override fun onShowFileChooser(
                        webView: WebView?,
                        filePathCallback: ValueCallback<Array<Uri>>?,
                        fileChooserParams: FileChooserParams?
                    ): Boolean {
                        return latestFileChooserBridge.onShowFileChooser(
                            filePathCallback = filePathCallback,
                            fileChooserParams = fileChooserParams
                        )
                    }
                }

                webViewRef = this
                loadUrl(initialUrl)
            }
        }
    )
}

private fun sanitizeMobileUserAgent(originalUa: String?): String {
    if (originalUa.isNullOrBlank()) {
        return "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
    // Remove WebView marker "; wv" so OAuth providers accept mobile sign-in cleanly
    return originalUa.replace("; wv", "")
}

private fun injectPromptIntoActiveInput(webView: WebView, promptText: String) {
    val quotedPrompt = JSONObject.quote(promptText)
    val script = """
        (function(text) {
            try {
                var candidates = Array.prototype.slice.call(
                    document.querySelectorAll('textarea, [contenteditable="true"], input[type="text"]')
                ).filter(function(el) {
                    var rect = el.getBoundingClientRect();
                    return rect.width > 40 && rect.height > 20 && !el.disabled && !el.readOnly;
                });
                var target = document.activeElement;
                if (!target || candidates.indexOf(target) === -1) {
                    target = candidates.find(function(el) { return el.tagName === 'TEXTAREA'; }) || candidates[0];
                }
                if (!target) return false;
                target.focus();
                if (target.tagName === 'TEXTAREA' || target.tagName === 'INPUT') {
                    var proto = target.tagName === 'TEXTAREA'
                        ? window.HTMLTextAreaElement.prototype
                        : window.HTMLInputElement.prototype;
                    var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;
                    var nextValue = target.value ? (target.value + '\n' + text) : text;
                    if (setter) {
                        setter.call(target, nextValue);
                    } else {
                        target.value = nextValue;
                    }
                    target.dispatchEvent(new Event('input', { bubbles: true }));
                    target.dispatchEvent(new Event('change', { bubbles: true }));
                } else if (target.isContentEditable) {
                    target.textContent = target.textContent ? (target.textContent + '\n' + text) : text;
                    target.dispatchEvent(new InputEvent('input', { bubbles: true, data: text }));
                }
                return true;
            } catch (e) {
                return false;
            }
        })($quotedPrompt);
    """.trimIndent()
    webView.evaluateJavascript(script, null)
}
