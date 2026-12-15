package com.example.fastdownloader

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.net.Uri
import android.os.Build
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChromeReaderMode
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayInputStream

/**
 * Crisp infinite-resolution Canvas Snagly logo mark matching the exact borderless brand silhouette.
 */
@Composable
fun SnaglyLogoMark(
    size: Dp = 64.dp,
    glowAlpha: Float = 0.28f
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (glowAlpha > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF3B82F6).copy(alpha = glowAlpha),
                            Color(0xFF7C3AED).copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = w * 0.62f
                    ),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = w * 0.62f
                )
            }
            val path = Path().apply {
                // Rounded inverted triangular chevron with subtle concave top dip
                moveTo(w * 0.21f, h * 0.165f)
                lineTo(w * 0.455f, h * 0.248f)
                cubicTo(w * 0.484f, h * 0.258f, w * 0.516f, h * 0.258f, w * 0.545f, h * 0.248f)
                lineTo(w * 0.790f, h * 0.165f)
                cubicTo(w * 0.880f, h * 0.135f, w * 0.955f, h * 0.222f, w * 0.908f, h * 0.306f)
                lineTo(w * 0.578f, h * 0.844f)
                cubicTo(w * 0.542f, h * 0.903f, w * 0.458f, h * 0.903f, w * 0.422f, h * 0.844f)
                lineTo(w * 0.092f, h * 0.306f)
                cubicTo(w * 0.045f, h * 0.222f, w * 0.120f, h * 0.135f, w * 0.210f, h * 0.165f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1D4ED8),
                        Color(0xFF3B43E8),
                        Color(0xFF6D28D9)
                    ),
                    start = Offset(w * 0.32f, h * 0.14f),
                    end = Offset(w * 0.68f, h * 0.90f)
                ),
                style = Fill
            )
        }
    }
}

private fun darkWebPagesJs(enable: Boolean): String = if (enable) {
    """
    (function(){
      var id = '__snagly_dark_style';
      if (!document.getElementById(id)) {
        var s = document.createElement('style');
        s.id = id;
        s.textContent = 'html{filter:invert(0.92) hue-rotate(180deg);background:#111!important;} img,video,picture,canvas,iframe{filter:invert(1) hue-rotate(180deg)!important;}';
        (document.head || document.documentElement).appendChild(s);
      }
    })();
    """.trimIndent()
} else {
    "var el=document.getElementById('__snagly_dark_style'); if(el) el.remove();"
}

data class HistoryVisit(
    val url: String,
    val title: String,
    val blockedCount: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

fun formatRelativeTime(timestampMs: Long): String {
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> if (hours == 1L) "1 hour ago" else "$hours hours ago"
        days == 1L -> "Yesterday"
        else -> "$days days ago"
    }
}

sealed interface TabNavEntry {
    data object Home : TabNavEntry
    data class Web(val url: String) : TabNavEntry
}

@SuppressLint("SetJavaScriptEnabled")
class BrowserTabState(
    private val context: Context,
    val id: String,
    val incognito: Boolean = false,
    private val onHistoryVisit: (url: String, title: String, blocked: Int) -> Unit
) {
    var pageUrl by mutableStateOf("")
    var pageTitle by mutableStateOf(if (incognito) "Private Tab" else "New Tab")
    var progress by mutableIntStateOf(100)
    val streams = mutableStateListOf<DetectedStream>()
    val subtitles = mutableStateListOf<WebSubtitleTrack>()
    var isRescanning by mutableStateOf(false)
    var blockedOnPage by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var isStartPage by mutableStateOf(true)
    var desktopMode by mutableStateOf(false)
    var readerApplied by mutableStateOf(false)
    var forceDarkPages by mutableStateOf(false)
    var previewSnapshot by mutableStateOf<Bitmap?>(null)
    var loadErrorMessage by mutableStateOf<String?>(null)

    var customView by mutableStateOf<View?>(null)
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    var popupWindowWebView by mutableStateOf<WebView?>(null)
    var blockedRedirectUrl by mutableStateOf<String?>(null)

    private val navStack = mutableStateListOf<TabNavEntry>(TabNavEntry.Home)
    private var navCursor by mutableIntStateOf(0)
    private var navigatingViaStack = false

    // Prevents flashing the previous webpage frame when navigating Home -> New Webpage
    var awaitingFreshPageLoad by mutableStateOf(false)
    @Volatile
    private var ignoringBlankUrl = false

    val canNavigateBack: Boolean get() = navCursor > 0
    val canNavigateForward: Boolean get() = navCursor < navStack.lastIndex

    @Volatile
    private var allowedOnceUrl: String? = null

    @Volatile
    private var cachedPageUrl: String = ""

    @Volatile
    private var cachedUserAgent: String = UserAgentProfile.MOBILE_CHROME.ua

    private val probedUrls = HashSet<String>()
    private val probeScope = CoroutineScope(Dispatchers.IO)
    private var rescanJob: Job? = null

    @Volatile
    private var activeScanGeneration: Long = 0L

    private val streamRegex = Regex(
        "(\\.(m3u8|mpd|mp4|webm|m4a|mp3|mkv|mov|ts)(\\?|$)|videoplayback\\?|mime=video|mime=audio)",
        RegexOption.IGNORE_CASE
    )
    private val subtitleRegex = Regex("\\.(srt|vtt)(\\?|$)", RegexOption.IGNORE_CASE)

    fun currentUa(): String = cachedUserAgent
    fun currentPageUrl(): String = cachedPageUrl.ifBlank { pageUrl }

    fun cancelActiveScan() {
        activeScanGeneration++
        rescanJob?.cancel()
        rescanJob = null
        isRescanning = false
    }

    private fun syncNavFlags() {
        canGoBack = navCursor > 0 || (!isStartPage && web.canGoBack())
        canGoForward = navCursor < navStack.lastIndex || (!isStartPage && web.canGoForward())
    }

    /**
     * Returns cleanly to the Home start page and flushes WebView history + blank frame
     * so previous webpages never flash or appear in the back stack when opening a new URL from Home.
     */
    fun goHome() {
        cancelActiveScan()
        exitFullscreen()
        // Pause active video/audio tags and clear the WebView surface so no prior frame lingers
        runCatching {
            web.evaluateJavascript(
                "document.querySelectorAll('video,audio').forEach(function(m){m.pause();});",
                null
            )
        }
        web.stopLoading()
        ignoringBlankUrl = true
        web.clearHistory()
        web.loadUrl("about:blank")
        navStack.clear()
        navStack.add(TabNavEntry.Home)
        navCursor = 0
        isStartPage = true
        awaitingFreshPageLoad = false
        streams.clear()
        subtitles.clear()
        probedUrls.clear()
        previewSnapshot = null
        pageUrl = ""
        cachedPageUrl = ""
        pageTitle = if (incognito) "Private Tab" else "New Tab"
        loadErrorMessage = null
        blockedRedirectUrl = null
        syncNavFlags()
    }

    fun goBack() {
        cancelActiveScan()
        if (navCursor > 0) {
            navCursor--
            when (val target = navStack[navCursor]) {
                TabNavEntry.Home -> {
                    // Wipe stale webpage pixels when stepping back onto Home
                    web.stopLoading()
                    ignoringBlankUrl = true
                    web.loadUrl("about:blank")
                    awaitingFreshPageLoad = false
                    isStartPage = true
                    pageUrl = ""
                    cachedPageUrl = ""
                    pageTitle = if (incognito) "Private Tab" else "New Tab"
                    loadErrorMessage = null
                    blockedRedirectUrl = null
                }
                is TabNavEntry.Web -> {
                    ignoringBlankUrl = false
                    awaitingFreshPageLoad = false
                    isStartPage = false
                    loadErrorMessage = null
                    pageUrl = target.url
                    cachedPageUrl = target.url
                    val currentWebUrl = web.url?.substringBefore('#')
                    val targetBase = target.url.substringBefore('#')
                    if (currentWebUrl != targetBase) {
                        navigatingViaStack = true
                        val list = web.copyBackForwardList()
                        val prevItem = list.getItemAtIndex(list.currentIndex - 1)?.url?.substringBefore('#')
                        if (web.canGoBack() && prevItem == targetBase) {
                            web.goBack()
                        } else {
                            web.loadUrl(target.url)
                        }
                    } else {
                        pageTitle = sanitizeMediaTitle(web.title?.takeIf { it.isNotBlank() } ?: target.url)
                    }
                }
            }
            syncNavFlags()
            return
        }
        if (!isStartPage && web.canGoBack()) {
            web.goBack()
        } else {
            goHome()
        }
    }

    fun goForward() {
        cancelActiveScan()
        if (navCursor < navStack.lastIndex) {
            navCursor++
            when (val target = navStack[navCursor]) {
                TabNavEntry.Home -> {
                    isStartPage = true
                    pageUrl = ""
                    pageTitle = if (incognito) "Private Tab" else "New Tab"
                    loadErrorMessage = null
                }
                is TabNavEntry.Web -> {
                    isStartPage = false
                    loadErrorMessage = null
                    pageUrl = target.url
                    cachedPageUrl = target.url
                    val currentWebUrl = web.url?.substringBefore('#')
                    val targetBase = target.url.substringBefore('#')
                    if (currentWebUrl != targetBase) {
                        navigatingViaStack = true
                        val list = web.copyBackForwardList()
                        val nextItem = list.getItemAtIndex(list.currentIndex + 1)?.url?.substringBefore('#')
                        if (web.canGoForward() && nextItem == targetBase) {
                            web.goForward()
                        } else {
                            web.loadUrl(target.url)
                        }
                    } else {
                        pageTitle = sanitizeMediaTitle(web.title?.takeIf { it.isNotBlank() } ?: target.url)
                    }
                }
            }
            syncNavFlags()
            return
        }
        if (!isStartPage && web.canGoForward()) {
            web.goForward()
        }
    }

    fun captureSnapshot() {
        if (isStartPage || web.width <= 0 || web.height <= 0) return
        runCatching {
            val targetW = (web.width * 0.28f).toInt().coerceIn(160, 360)
            val targetH = (web.height * 0.28f).toInt().coerceIn(100, 240)
            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
            val canvas = AndroidCanvas(bmp)
            val scaleX = targetW.toFloat() / web.width.toFloat()
            val scaleY = targetH.toFloat() / web.height.toFloat()
            canvas.scale(scaleX, scaleY)
            web.draw(canvas)
            previewSnapshot = bmp
        }
    }

    fun exitFullscreen() {
        runCatching { customViewCallback?.onCustomViewHidden() }
        customView = null
        customViewCallback = null
    }

    var extensionDetectedCards by mutableIntStateOf(0)
    var extensionBridge: SnaglyExtensionBridge? = null

    val web: WebView = WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(-1, -1)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        settings.setSupportMultipleWindows(true)
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        val nativeUa = UserAgentProfile.MOBILE_CHROME.resolveUserAgent(context)
        settings.userAgentString = nativeUa
        cachedUserAgent = nativeUa
        runCatching {
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(this, true)
            cm.flush()
        }
        runCatching {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                WebViewCompat.addDocumentStartJavaScript(this, AdBlock.chromeStealthJs(), setOf("*"))
            }
        }
        runCatching {
            val bridge = SnaglyExtensionBridge(context, this@BrowserTabState)
            extensionBridge = bridge
            addJavascriptInterface(bridge, "__snaglyNative")
        }

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                this@BrowserTabState.progress = newProgress
            }

            override fun onReceivedTitle(view: WebView, title: String?) {
                if (!title.isNullOrBlank()) {
                    pageTitle = sanitizeMediaTitle(title)
                }
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customViewCallback?.onCustomViewHidden()
                customView = view
                customViewCallback = callback
            }

            override fun onHideCustomView() {
                customView = null
                customViewCallback = null
            }

            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val pageHost = runCatching { Uri.parse(cachedPageUrl).host }.getOrNull()
                val isTrustedPage = AdBlock.isTrustedPopupSite(pageHost) || AdBlock.isAuthOrCaptchaDomain(pageHost, cachedPageUrl)

                // Preserve window.opener & persistent cookies for interactive auth/OAuth/captcha dialogs and user-tapped popups
                if ((isTrustedPage || isDialog || isUserGesture) && resultMsg != null) {
                    val transport = resultMsg.obj as? WebView.WebViewTransport
                    if (transport != null) {
                        val popupWeb = WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.allowFileAccess = true
                            settings.allowContentAccess = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.setSupportMultipleWindows(true)
                            settings.javaScriptCanOpenWindowsAutomatically = true
                            settings.userAgentString = cachedUserAgent
                            runCatching {
                                val cm = CookieManager.getInstance()
                                cm.setAcceptCookie(true)
                                cm.setAcceptThirdPartyCookies(this, true)
                            }
                            runCatching {
                                if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                                    WebViewCompat.addDocumentStartJavaScript(this, AdBlock.chromeStealthJs(), setOf("*"))
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onCloseWindow(window: WebView?) {
                                    runCatching { CookieManager.getInstance().flush() }
                                    popupWindowWebView = null
                                    runCatching { window?.destroy() }
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    v: WebView,
                                    req: WebResourceRequest
                                ): Boolean {
                                    val target = req.url
                                    val targetStr = target.toString()
                                    if (target.scheme in listOf("about", "data", "blob")) return false
                                    val isAuthTarget = AdBlock.isTrustedPopupSite(target.host) || AdBlock.isAuthOrCaptchaDomain(target.host, targetStr)
                                    val blocked = AdBlock.evaluateRequest(pageHost, target.host, targetStr)
                                    if (blocked != null || (!isAuthTarget && AdBlock.isSuspiciousRedirectDomain(target.host))) {
                                        view.post {
                                            blockedOnPage++
                                            AdBlock.recordBlocked(context, blocked ?: BlockedEvent(target.host ?: "popup", "Popup", "Blocked popup", 32_000L))
                                            popupWindowWebView = null
                                        }
                                        return true
                                    }
                                    return false
                                }

                                override fun onPageStarted(v: WebView, u: String, f: Bitmap?) {
                                    v.evaluateJavascript(AdBlock.chromeStealthJs(), null)
                                    runCatching { CookieManager.getInstance().flush() }
                                }

                                override fun onPageFinished(v: WebView, u: String) {
                                    v.evaluateJavascript(AdBlock.chromeStealthJs(), null)
                                    runCatching { CookieManager.getInstance().flush() }
                                }

                                override fun shouldInterceptRequest(v: WebView, req: WebResourceRequest): WebResourceResponse? {
                                    val blocked = AdBlock.evaluateRequest(pageHost, req.url.host, req.url.toString())
                                    if (blocked != null) {
                                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                                    }
                                    return null
                                }
                            }
                        }
                        popupWindowWebView = popupWeb
                        transport.webView = popupWeb
                        resultMsg.sendToTarget()
                        return true
                    }
                }

                if (AdBlock.masterEnabled && AdBlock.popupsEnabled && !isTrustedPage) {
                    view.post {
                        blockedOnPage++
                        AdBlock.recordBlocked(
                            context,
                            BlockedEvent("popup-window", "Popup", "Blocked popup", 32_000L)
                        )
                    }
                }
                return false
            }
        }

        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val targetUri = request.url
                val targetUrlStr = targetUri.toString()

                if (allowedOnceUrl == targetUrlStr) {
                    allowedOnceUrl = null
                    return false
                }

                val scheme = targetUri.scheme?.lowercase().orEmpty()
                if (scheme in listOf("about", "data", "blob")) {
                    return false
                }

                if (scheme == "intent") {
                    val fallbackUrl = runCatching {
                        Intent.parseUri(targetUrlStr, Intent.URI_INTENT_SCHEME)
                            .getStringExtra("browser_fallback_url")
                    }.getOrNull()
                    if (!fallbackUrl.isNullOrBlank() && (fallbackUrl.startsWith("http://") || fallbackUrl.startsWith("https://"))) {
                        view.post { view.loadUrl(fallbackUrl) }
                    }
                    return true
                }

                if (scheme !in listOf("http", "https")) {
                    return true
                }

                val pageHost = runCatching { Uri.parse(cachedPageUrl).host }.getOrNull()
                val blocked = AdBlock.evaluateRequest(pageHost, targetUri.host, targetUrlStr)
                if (blocked != null) {
                    view.post {
                        blockedOnPage++
                        AdBlock.recordBlocked(context, blocked)
                    }
                    return true
                }

                // Never block auth/OAuth/captcha flows or whitelisted/search pages in redirect lock
                val isAuthOrChallengeFlow = AdBlock.isAuthOrCaptchaDomain(targetUri.host, targetUrlStr) ||
                    AdBlock.isAuthOrCaptchaDomain(pageHost, cachedPageUrl) ||
                    AdBlock.isTrustedPopupSite(targetUri.host)
                if (
                    AdBlock.masterEnabled &&
                    AdBlock.strictRedirectLock &&
                    request.isForMainFrame &&
                    !isAuthOrChallengeFlow &&
                    !AdBlock.isWhitelisted(pageHost) &&
                    pageHost != null &&
                    !AdBlock.isSearchEngine(pageHost)
                ) {
                    val currentRoot = AdBlock.rootDomain(pageHost)
                    val targetRoot = AdBlock.rootDomain(targetUri.host)
                    if (currentRoot.isNotEmpty() && targetRoot.isNotEmpty() && currentRoot != targetRoot) {
                        val isUnsolicitedOrSuspicious =
                            !request.hasGesture() ||
                            AdBlock.isSuspiciousRedirectDomain(targetUri.host)
                        if (isUnsolicitedOrSuspicious) {
                            view.post {
                                blockedOnPage++
                                blockedRedirectUrl = targetUrlStr
                                AdBlock.recordBlocked(
                                    context,
                                    BlockedEvent(targetUri.host ?: targetRoot, "Redirect", "Prevented off-site redirect", 42_000L)
                                )
                            }
                            return true
                        }
                    }
                }
                return false
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                // Ignore the internal about:blank reset used to wipe old WebView frames on Home
                if (url == "about:blank" || isStartPage || (ignoringBlankUrl && !url.startsWith("http"))) {
                    return
                }
                awaitingFreshPageLoad = false
                cancelActiveScan()
                pageUrl = url
                cachedPageUrl = url
                loadErrorMessage = null
                blockedRedirectUrl = null
                streams.clear()
                extensionDetectedCards = 0
                subtitles.clear()
                probedUrls.clear()
                blockedOnPage = 0
                readerApplied = false
                syncNavFlags()
                view.evaluateJavascript(AdBlock.chromeStealthJs(), null)
                runCatching { CookieManager.getInstance().flush() }
                val pageHost = runCatching { Uri.parse(url).host }.getOrNull()
                if (AdBlock.masterEnabled && !AdBlock.isWhitelisted(pageHost)) {
                    view.evaluateJavascript(
                        AdBlock.earlyHardcoreShieldJs(
                            cosmetic = AdBlock.cosmeticEnabled,
                            blockPopups = AdBlock.popupsEnabled,
                            isSearchEnginePage = AdBlock.isSearchEngine(pageHost),
                            isTrustedPopupSite = AdBlock.isTrustedPopupSite(pageHost)
                        ),
                        null
                    )
                }
                if (forceDarkPages) {
                    view.evaluateJavascript(darkWebPagesJs(true), null)
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (url == "about:blank" || isStartPage) {
                    return
                }
                awaitingFreshPageLoad = false
                pageTitle = sanitizeMediaTitle(view.title?.takeIf { it.isNotBlank() } ?: url)
                cachedPageUrl = url
                syncNavFlags()
                view.evaluateJavascript(AdBlock.chromeStealthJs(), null)
                runCatching { CookieManager.getInstance().flush() }
                val pageHost = runCatching { Uri.parse(url).host }.getOrNull()
                if (AdBlock.masterEnabled && !AdBlock.isWhitelisted(pageHost)) {
                    view.evaluateJavascript(
                        AdBlock.earlyHardcoreShieldJs(
                            cosmetic = AdBlock.cosmeticEnabled,
                            blockPopups = AdBlock.popupsEnabled,
                            isSearchEnginePage = AdBlock.isSearchEngine(pageHost),
                            isTrustedPopupSite = AdBlock.isTrustedPopupSite(pageHost)
                        ),
                        null
                    )
                }
                if (forceDarkPages) {
                    view.evaluateJavascript(darkWebPagesJs(true), null)
                }
                val ua = cachedUserAgent
                view.evaluateJavascript(AdBlock.streamSnifferJs()) { raw ->
                    val cleaned = raw?.trim('"')?.replace("\\n", "\n").orEmpty()
                    cleaned.lines().filter { it.startsWith("http") }.forEach { candidate ->
                        discoverStream(candidate, url, ua)
                    }
                }
                view.evaluateJavascript(AdBlock.subtitleSnifferJs()) { raw ->
                    val cleaned = raw?.trim('"')?.replace("\\n", "\n").orEmpty()
                    cleaned.lines().forEach { entry ->
                        val parts = entry.split('|')
                        val subUrl = parts.getOrNull(0)?.trim().orEmpty()
                        if (subUrl.startsWith("http")) {
                            val rawLang = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: parts.getOrNull(2)
                            registerWebSubtitle(subUrl, rawLang)
                        }
                    }
                }
                if (!incognito && !isStartPage) {
                    onHistoryVisit(url, pageTitle, blockedOnPage)
                }
                extensionBridge?.injectIntoPage(view, url)
                view.postDelayed({ captureSnapshot() }, 450L)
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (!request.isForMainFrame || isStartPage || request.url?.toString() == "about:blank") return
                awaitingFreshPageLoad = false
                val desc = error.description?.toString().orEmpty()
                if (error.errorCode == ERROR_UNSAFE_RESOURCE || desc.contains("ERR_ABORTED", ignoreCase = true)) {
                    return
                }
                loadErrorMessage = desc.ifBlank { "Unable to load this page" }
            }

            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                // Ignore blank surface clears so about:blank never enters navigation history
                if (url == "about:blank" || isStartPage) {
                    return
                }
                if (url.substringBefore('#') != pageUrl.substringBefore('#')) {
                    streams.clear()
                    subtitles.clear()
                    probedUrls.clear()
                }
                if (!isReload && !isStartPage && url.startsWith("http")) {
                    if (navigatingViaStack) {
                        navigatingViaStack = false
                        if (navCursor in navStack.indices && navStack[navCursor] is TabNavEntry.Web) {
                            navStack[navCursor] = TabNavEntry.Web(url)
                        }
                    } else {
                        val cur = navStack.getOrNull(navCursor) as? TabNavEntry.Web
                        if (cur?.url?.substringBefore('#') != url.substringBefore('#')) {
                            if (navCursor < navStack.lastIndex) {
                                navStack.subList(navCursor + 1, navStack.size).clear()
                            }
                            navStack.add(TabNavEntry.Web(url))
                            navCursor = navStack.lastIndex
                        }
                    }
                }
                pageUrl = url
                cachedPageUrl = url
                syncNavFlags()
            }

            @android.annotation.TargetApi(Build.VERSION_CODES.O)
            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                view.stopLoading()
                return true
            }

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val snapPageUrl = cachedPageUrl
                val snapUa = cachedUserAgent
                val pageHost = runCatching { Uri.parse(snapPageUrl).host }.getOrNull()
                val reqUrl = request.url.toString()

                if (!request.isForMainFrame) {
                    val blocked = AdBlock.evaluateRequest(pageHost, request.url.host, reqUrl)
                    if (blocked != null) {
                        view.post {
                            blockedOnPage++
                            AdBlock.recordBlocked(context, blocked)
                        }
                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                    }
                }
                if (subtitleRegex.containsMatchIn(reqUrl)) {
                    view.post { registerWebSubtitle(reqUrl, null) }
                } else if (streamRegex.containsMatchIn(reqUrl)) {
                    view.post { discoverStream(reqUrl, snapPageUrl, snapUa) }
                }
                return null
            }
        }
    }

    private fun registerWebSubtitle(subUrl: String, rawLangOrLabel: String?) {
        if (subtitles.any { it.url == subUrl }) return
        val (code, niceName) = SubtitleManager.resolveLanguageName(rawLangOrLabel, subUrl)
        val fmt = if (".vtt" in subUrl.lowercase()) "VTT" else "SRT"
        subtitles.add(WebSubtitleTrack(url = subUrl, languageCode = code, languageName = niceName, format = fmt))
    }

    private fun reRankStreams() {
        val sorted = StreamDetector.pairSplitStreams(streams.toList())
        streams.clear()
        streams.addAll(sorted)
        extensionBridge?.pushStreamsUpdated()
    }

    fun rescanStreams(maxResolution: MaxResolution, userAgentProfile: UserAgentProfile) {
        if (isStartPage || pageUrl.isBlank()) {
            cancelActiveScan()
            return
        }
        cancelActiveScan()
        val scanGen = activeScanGeneration
        isRescanning = true
        val targetUrl = pageUrl
        val ua = if (desktopMode) UserAgentProfile.DESKTOP_CHROME.ua else userAgentProfile.resolveUserAgent(context)
        streams.clear()
        probedUrls.clear()

        web.evaluateJavascript(AdBlock.streamSnifferJs()) { raw ->
            if (activeScanGeneration == scanGen) {
                val cleaned = raw?.trim('"')?.replace("\\n", "\n").orEmpty()
                cleaned.lines().filter { it.startsWith("http") }.forEach { candidate ->
                    discoverStream(candidate, targetUrl, ua)
                }
            }
        }

        rescanJob = probeScope.launch {
            try {
                val result = withTimeoutOrNull(12_500L) {
                    StreamDetector.detectFromUrl(context, targetUrl, maxResolution.height)
                }
                if (activeScanGeneration == scanGen && result != null) {
                    val (_, detected) = result
                    withContext(Dispatchers.Main) {
                        if (activeScanGeneration == scanGen) {
                            detected.forEach { d ->
                                if (streams.none { it.url == d.url && it.height == d.height }) streams.add(d)
                            }
                            reRankStreams()
                        }
                    }
                }
            } finally {
                withContext(Dispatchers.Main + NonCancellable) {
                    if (activeScanGeneration == scanGen) {
                        isRescanning = false
                    }
                }
            }
        }
    }

    private fun discoverStream(streamUrl: String, referer: String, userAgent: String) {
        if (StreamDetector.isChunkOrRangeUrl(streamUrl)) return
        if (streamUrl in probedUrls || streams.size >= 18) return
        probedUrls.add(streamUrl)

        val lower = streamUrl.lowercase()
        val isHls = ".m3u8" in lower
        val isAudio = ".m4a" in lower || ".mp3" in lower || "mime=audio" in lower
        val fmt = when {
            isHls -> "HLS"
            ".mpd" in lower -> "DASH"
            ".webm" in lower -> "WEBM"
            ".m4a" in lower -> "M4A"
            ".mp3" in lower -> "MP3"
            else -> "MP4"
        }
        val inferredH = if (isAudio) 0 else (StreamDetector.inferHeightFromUrlOrNull(streamUrl) ?: 0)
        val initial = DetectedStream(
            url = streamUrl,
            label = StreamDetector.formatStreamLabel(inferredH, isAudio = isAudio, format = fmt),
            height = inferredH,
            format = fmt,
            isHls = isHls,
            isAudio = isAudio
        )
        streams.add(initial)
        reRankStreams()

        probeScope.launch {
            if (isHls) {
                val bundle = StreamDetector.parseHlsPlaylistWithSubtitles(streamUrl, referer, userAgent)
                if (bundle.streams.isNotEmpty() || bundle.subtitles.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        streams.removeAll { it.url == streamUrl }
                        bundle.streams.forEach { v ->
                            if (streams.none { it.url == v.url && it.height == v.height }) streams.add(v)
                        }
                        bundle.subtitles.forEach { st ->
                            if (subtitles.none { it.url == st.url }) subtitles.add(st)
                        }
                        reRankStreams()
                    }
                }
            } else {
                val size = StreamDetector.probeStreamSize(streamUrl, referer, userAgent)
                val dimMeta = if (!isAudio) StreamDetector.probeVideoDimensions(streamUrl, referer, userAgent) else null
                withContext(Dispatchers.Main) {
                    val idx = streams.indexOfFirst { it.url == streamUrl }
                    if (idx >= 0) {
                        val cur = streams[idx]
                        val realH = if (isAudio) 0 else (dimMeta?.first?.takeIf { it > 0 } ?: cur.height)
                        streams[idx] = cur.copy(
                            height = realH,
                            label = StreamDetector.formatStreamLabel(realH, isAudio = isAudio, format = fmt),
                            sizeBytes = size?.takeIf { it > 1024L } ?: cur.sizeBytes,
                            durationSec = dimMeta?.second ?: cur.durationSec
                        )
                        reRankStreams()
                    }
                }
            }
        }
    }

    fun allowRedirectOnce(url: String, profile: UserAgentProfile) {
        blockedRedirectUrl = null
        allowedOnceUrl = url
        open(url, profile)
    }

    fun applyUserAgent(profile: UserAgentProfile) {
        val ua = if (desktopMode) UserAgentProfile.DESKTOP_CHROME.ua else profile.resolveUserAgent(context)
        web.settings.userAgentString = ua
        cachedUserAgent = ua
        web.settings.useWideViewPort = desktopMode
        web.settings.loadWithOverviewMode = desktopMode
    }

    /**
     * Navigates to a direct URL or performs a search using the currently active SearchEngine.
     * Clears any residual stale webpage state if opened directly from the Home screen.
     */
    fun open(
        input: String,
        profile: UserAgentProfile,
        searchEngine: SearchEngine = SearchEngine.GOOGLE
    ) {
        val text = input.trim()
        if (text.isEmpty()) return
        cancelActiveScan()
        val openingFromHome = isStartPage
        if (openingFromHome) {
            // Keep Home as clean root and wipe any pre-Home back-forward WebView history
            navStack.clear()
            navStack.add(TabNavEntry.Home)
            navCursor = 0
            web.stopLoading()
            web.clearHistory()
            awaitingFreshPageLoad = true
        }
        ignoringBlankUrl = false
        isStartPage = false
        loadErrorMessage = null
        blockedRedirectUrl = null
        applyUserAgent(profile)
        val rawTarget = when {
            text.startsWith("http://") || text.startsWith("https://") -> text
            "." in text && " " !in text -> "https://$text"
            else -> searchEngine.searchUrlPrefix + Uri.encode(text)
        }
        val clean = AdBlock.cleanUrl(rawTarget)
        if (navCursor < navStack.lastIndex) {
            navStack.subList(navCursor + 1, navStack.size).clear()
        }
        val curEntry = navStack.getOrNull(navCursor) as? TabNavEntry.Web
        if (curEntry?.url != clean) {
            navStack.add(TabNavEntry.Web(clean))
            navCursor = navStack.lastIndex
        }
        navigatingViaStack = true
        pageUrl = clean
        cachedPageUrl = clean
        syncNavFlags()
        web.loadUrl(clean)
    }

    fun toggleDesktop(profile: UserAgentProfile) {
        desktopMode = !desktopMode
        applyUserAgent(profile)
        if (!isStartPage) web.reload()
    }

    fun toggleForceDark() {
        forceDarkPages = !forceDarkPages
        if (!isStartPage) web.evaluateJavascript(darkWebPagesJs(forceDarkPages), null)
    }

    fun applyReaderMode() {
        readerApplied = !readerApplied
        if (readerApplied) web.evaluateJavascript(AdBlock.readerModeJs(), null)
        else web.reload()
    }

    fun resetCleanToGoogle(profile: UserAgentProfile) {
        cancelActiveScan()
        exitFullscreen()
        web.stopLoading()
        web.clearHistory()
        streams.clear()
        subtitles.clear()
        probedUrls.clear()
        previewSnapshot = null
        loadErrorMessage = null
        blockedRedirectUrl = null
        popupWindowWebView = null
        navStack.clear()
        navStack.add(TabNavEntry.Web("https://www.google.com"))
        navCursor = 0
        navigatingViaStack = true
        isStartPage = false
        pageUrl = "https://www.google.com"
        cachedPageUrl = "https://www.google.com"
        pageTitle = "Google"
        syncNavFlags()
        applyUserAgent(profile)
        web.loadUrl("https://www.google.com")
    }

    fun destroy() {
        extensionBridge?.detach()
        extensionBridge = null
        cancelActiveScan()
        exitFullscreen()
        web.stopLoading()
        web.destroy()
    }
}

class MultiTabBrowserController(private val context: Context) {
    val tabs = mutableStateListOf<BrowserTabState>()
    var activeTabId by mutableStateOf("")
    val historyLog = mutableStateListOf<HistoryVisit>()

    init {
        val initial = createTab(incognito = false)
        tabs.add(initial)
        activeTabId = initial.id
    }

    val activeTab: BrowserTabState?
        get() = tabs.find { it.id == activeTabId } ?: tabs.firstOrNull()

    fun createTab(incognito: Boolean = false): BrowserTabState {
        return BrowserTabState(
            context = context,
            id = "tab-${System.currentTimeMillis()}-${tabs.size}",
            incognito = incognito
        ) { url, title, blocked ->
            historyLog.removeAll { it.url == url }
            historyLog.add(0, HistoryVisit(url, sanitizeMediaTitle(title), blocked, System.currentTimeMillis()))
            if (historyLog.size > 60) historyLog.removeAt(historyLog.lastIndex)
        }
    }

    fun openNewTab(
        incognito: Boolean = false,
        url: String? = null,
        profile: UserAgentProfile = UserAgentProfile.MOBILE_CHROME
    ) {
        activeTab?.captureSnapshot()
        val t = createTab(incognito)
        tabs.add(t)
        activeTabId = t.id
        if (!url.isNullOrBlank()) t.open(url, profile)
    }

    fun switchTab(id: String) {
        activeTab?.captureSnapshot()
        activeTabId = id
    }

    fun toggleIncognitoOneTap() {
        val current = activeTab
        if (current != null && current.incognito) {
            val normal = tabs.lastOrNull { !it.incognito }
            if (normal != null) {
                switchTab(normal.id)
                if (tabs.size > 1 && current.isStartPage) closeTab(current.id)
            } else {
                openNewTab(incognito = false)
            }
        } else {
            val existingIncognito = tabs.lastOrNull { it.incognito && it.isStartPage }
            if (existingIncognito != null) {
                switchTab(existingIncognito.id)
            } else {
                openNewTab(incognito = true)
            }
        }
    }

    fun closeTab(id: String) {
        if (tabs.size <= 1) return
        val idx = tabs.indexOfFirst { it.id == id }
        val removed = tabs.find { it.id == id }
        tabs.removeAll { it.id == id }
        removed?.destroy()
        if (activeTabId == id && tabs.isNotEmpty()) {
            activeTabId = tabs[(idx - 1).coerceAtLeast(0)].id
        }
    }

    fun closeAllTabs() {
        val previous = tabs.toList()
        val fresh = createTab(incognito = false)
        tabs.clear()
        tabs.add(fresh)
        activeTabId = fresh.id
        previous.forEach { it.destroy() }
    }

    fun privateReset(profile: UserAgentProfile = UserAgentProfile.MOBILE_CHROME) {
        val privTabs = tabs.filter { it.incognito }
        if (tabs.none { !it.incognito }) {
            val fresh = createTab(incognito = false)
            tabs.add(fresh)
        }
        privTabs.forEach { t ->
            tabs.remove(t)
            t.destroy()
        }
        val target = tabs.firstOrNull { !it.incognito } ?: tabs.first()
        activeTabId = target.id
        target.resetCleanToGoogle(profile)
        historyLog.clear()
    }
}

enum class DownloadIndicatorState {
    IDLE,
    DOWNLOADING_YELLOW,
    PAUSED_YELLOW,
    DOWNLOADING_ERROR_RED,
    ALL_FAILED_RED,
    COMPLETED_GREEN
}

@Composable
fun SnaglyBottomToolbar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    isHomeActive: Boolean,
    tabCount: Int,
    downloadState: DownloadIndicatorState,
    hasDetectedStreams: Boolean,
    accentTheme: AccentTheme,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onTabs: () -> Unit,
    onDownloads: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val containerColor = if (darkTheme) Color(0xFF131A1D) else Color(0xFFFFFFFF)
    val activeContainer = if (darkTheme) accentTheme.containerDark else accentTheme.containerLight
    val activeTint = if (darkTheme) accentTheme.darkPrimary else accentTheme.lightPrimary
    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant

    val sweepTransition = rememberInfiniteTransition(label = "download_sweep")
    val sweepProgress by sweepTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_progress"
    )

    val isDynamicLighting = downloadState == DownloadIndicatorState.DOWNLOADING_YELLOW ||
        downloadState == DownloadIndicatorState.DOWNLOADING_ERROR_RED

    val downloadBaseColor = when (downloadState) {
        DownloadIndicatorState.DOWNLOADING_YELLOW,
        DownloadIndicatorState.PAUSED_YELLOW -> Color(0xFFF59E0B)
        DownloadIndicatorState.DOWNLOADING_ERROR_RED,
        DownloadIndicatorState.ALL_FAILED_RED -> Color(0xFFEF4444)
        DownloadIndicatorState.COMPLETED_GREEN -> Color(0xFF22C55E)
        DownloadIndicatorState.IDLE -> if (hasDetectedStreams) activeTint else MaterialTheme.colorScheme.onSurface
    }
    val downloadHighlightColor = when (downloadState) {
        DownloadIndicatorState.DOWNLOADING_YELLOW -> Color(0xFFFEF08A)
        DownloadIndicatorState.DOWNLOADING_ERROR_RED -> Color(0xFFFCA5A5)
        else -> downloadBaseColor
    }

    Surface(
        color = containerColor,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Back (exact 1/5 column)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                        enabled = canGoBack
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (canGoBack) MaterialTheme.colorScheme.onSurface else inactiveTint.copy(alpha = 0.38f)
                        )
                    }
                }

                // 2. Forward (exact 1/5 column)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onForward()
                        },
                        enabled = canGoForward
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (canGoForward) MaterialTheme.colorScheme.onSurface else inactiveTint.copy(alpha = 0.38f)
                        )
                    }
                }

                // 3. Home (EXACT horizontal 50% center aligned with system home bar)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 30.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(if (isHomeActive) activeContainer else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onHome()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Home",
                            tint = if (isHomeActive) activeTint else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                // 4. Tabs (exact 1/5 column)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabs()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(23.dp)
                                .border(
                                    width = 1.6.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(7.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$tabCount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 5. Downloads (Clean standalone arrow icon only — no circular background/border)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDownloads()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Downloads",
                            tint = downloadBaseColor,
                            modifier = Modifier
                                .size(24.dp)
                                .then(
                                    if (isDynamicLighting) {
                                        Modifier
                                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                            .drawWithContent {
                                                drawContent()
                                                val h = size.height
                                                val centerY = sweepProgress * h
                                                val bandHalf = h * 0.48f
                                                drawRect(
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            downloadBaseColor,
                                                            downloadHighlightColor,
                                                            Color.White.copy(alpha = 0.92f),
                                                            downloadHighlightColor,
                                                            downloadBaseColor
                                                        ),
                                                        startY = centerY - bandHalf,
                                                        endY = centerY + bandHalf
                                                    ),
                                                    blendMode = BlendMode.SrcAtop
                                                )
                                            }
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAccessTile(
    name: String,
    site: String,
    elevatedSurface: Color,
    cardSurface: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val domain = remember(site) {
        val clean = if (site.startsWith("http")) site else "https://$site"
        runCatching { Uri.parse(clean).host ?: site }.getOrDefault(site).removePrefix("www.")
    }
    val faviconUrl = remember(domain) {
        "https://www.google.com/s2/favicons?domain=$domain&sz=128"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardSurface,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(elevatedSurface),
                contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(faviconUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)),
                    error = {
                        Text(
                            text = name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    loading = {
                        Text(
                            text = name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    }
                )
            }
            Text(
                text = name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FullScreenTabsManager(
    controller: MultiTabBrowserController,
    accentTheme: AccentTheme,
    darkTheme: Boolean,
    userAgentProfile: UserAgentProfile,
    onDismiss: () -> Unit
) {
    var privateGroupSelected by remember { mutableStateOf(controller.activeTab?.incognito == true) }
    val primaryAccent = if (privateGroupSelected) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.primary
    val filteredTabs = remember(controller.tabs.toList(), privateGroupSelected) {
        val subset = controller.tabs.filter { it.incognito == privateGroupSelected }
        subset.ifEmpty { controller.tabs.toList() }
    }

    BackHandler(onBack = onDismiss)

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "${controller.tabs.size} Tabs",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            controller.closeAllTabs()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Close All", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (privateGroupSelected) Color(0xFF8B5CF6).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (privateGroupSelected) BorderStroke(1.dp, Color(0xFF8B5CF6)) else null,
                        modifier = Modifier
                            .height(36.dp)
                            .clickable { privateGroupSelected = !privateGroupSelected }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.VisibilityOff,
                                null,
                                tint = if (privateGroupSelected) Color(0xFFA78BFA) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Private",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (privateGroupSelected) Color(0xFFA78BFA) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = {
                            controller.openNewTab(incognito = privateGroupSelected, profile = userAgentProfile)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryAccent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (privateGroupSelected) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2E1065).copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VisibilityOff, null, tint = Color(0xFFA78BFA), modifier = Modifier.size(16.dp))
                        Text(
                            text = "Private tabs don't save history or cookies",
                            fontSize = 13.sp,
                            color = Color(0xFFE9D5FF)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredTabs, key = { it.id }) { t ->
                    val active = t.id == controller.activeTabId
                    val cardAccent = if (t.incognito) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.primary
                    val domain = if (t.isStartPage) "snagly.home" else runCatching { Uri.parse(t.pageUrl).host ?: "Web" }.getOrDefault("Web")
                    val favUrl = if (t.isStartPage) null else "https://www.google.com/s2/favicons?domain=${domain.removePrefix("www.")}&sz=64"

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (t.incognito) Color(0xFF1A1626) else MaterialTheme.colorScheme.surface,
                        border = if (active) BorderStroke(1.5.dp, cardAccent) else null,
                        modifier = Modifier.clickable {
                            controller.switchTab(t.id)
                            onDismiss()
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Header with favicon + title + 36dp touch target close button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (favUrl != null) {
                                    SubcomposeAsyncImage(
                                        model = favUrl,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)),
                                        error = {
                                            Icon(Icons.Default.Public, null, tint = cardAccent, modifier = Modifier.size(16.dp))
                                        }
                                    )
                                } else {
                                    Icon(
                                        if (t.incognito) Icons.Default.VisibilityOff else Icons.Default.Home,
                                        null,
                                        tint = cardAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (t.isStartPage) (if (t.incognito) "Private Tab" else "New Tab") else t.pageTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (t.incognito) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (controller.tabs.size > 1) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clickable { controller.closeTab(t.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Close tab",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Live 16:10 Webpage Preview or Mini Start Page Preview
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (t.incognito) Color(0xFF130F1F) else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                val snap = t.previewSnapshot
                                if (!t.isStartPage && snap != null) {
                                    Image(
                                        bitmap = snap.asImageBitmap(),
                                        contentDescription = t.pageTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (t.isStartPage) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SnaglyLogoMark(size = 28.dp, glowAlpha = 0.22f)
                                        Text(
                                            text = if (t.incognito) "Private" else "Snagly",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.Default.Public,
                                        null,
                                        tint = cardAccent.copy(alpha = 0.6f),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            // Footer
                            Column {
                                Text(
                                    text = if (t.isStartPage) "Snagly Start Page" else t.pageTitle,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (t.incognito) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = domain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Distinctive color badge showing the active Search Engine (Google, Bing, DuckDuckGo, Baidu, Yahoo).
 */
@Composable
fun SearchEngineBadge(
    engine: SearchEngine,
    size: Dp = 26.dp,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = CircleShape,
        color = Color(engine.badgeColorHex).copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color(engine.badgeColorHex).copy(alpha = 0.72f)),
        modifier = Modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = engine.shortBadge,
                fontSize = (size.value * 0.48f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(engine.badgeColorHex)
            )
        }
    }
}

/**
 * Popup selector window displaying the 5 built-in search engines when user taps the engine icon.
 */
@Composable
fun SearchEnginePickerDialog(
    currentEngine: SearchEngine,
    accentColor: Color,
    onSelect: (SearchEngine) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Choose Search Engine", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchEngine.entries.forEach { engine ->
                    val selected = engine == currentEngine
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selected) BorderStroke(1.2.dp, accentColor) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(engine) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SearchEngineBadge(engine = engine, size = 32.dp)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = engine.displayName,
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = engine.homeUrl.removePrefix("https://"),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(Icons.Default.Check, null, tint = accentColor, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    controller: MultiTabBrowserController,
    fastAria: Boolean,
    audioFormat: String = "m4a",
    userAgentProfile: UserAgentProfile,
    searchEngine: SearchEngine,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    accentTheme: AccentTheme,
    darkTheme: Boolean,
    maxResolution: MaxResolution,
    sortBiggestFirst: Boolean,
    downloadState: DownloadIndicatorState,
    tabSwitcherOpen: Boolean,
    onSetTabSwitcherOpen: (Boolean) -> Unit,
    onToggleDarkTheme: () -> Unit,
    onPlayStream: (List<PlayerLaunchRequest>, Int) -> Unit,
    onNavigateDownloads: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val bookmarkPrefs = remember { context.getSharedPreferences("bookmarks", 0) }
    var bookmarkTick by remember { mutableIntStateOf(0) }

    val state = controller.activeTab ?: return
    var address by remember(state.id, state.pageUrl, state.isStartPage) {
        mutableStateOf(if (state.isStartPage) "" else state.pageUrl)
    }
    var homeQuery by remember(state.id, state.isStartPage) { mutableStateOf("") }
    var searchEnginePickerOpen by remember { mutableStateOf(false) }
    var omniboxFocused by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var historyScreenOpen by remember { mutableStateOf(false) }
    var bookmarksScreenOpen by remember { mutableStateOf(false) }
    var chooseQualityOpen by remember { mutableStateOf(false) }
    var pendingDownloadRequest by remember { mutableStateOf<PendingDownloadRequest?>(null) }
    var findMode by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var adBlockSheetOpen by remember { mutableStateOf(false) }
    var extensionPopupOpen by remember { mutableStateOf(false) }

    val copiedUrl = remember(omniboxFocused, state.isStartPage) {
        findUrl(clipboard.getText()?.text)
    }

    BackHandler(state.customView != null) { state.exitFullscreen() }
    BackHandler(
        state.customView == null &&
            !tabSwitcherOpen &&
            !historyScreenOpen &&
            !bookmarksScreenOpen &&
            state.canNavigateBack
    ) {
        state.goBack()
    }
    BackHandler(omniboxFocused && state.customView == null) {
        omniboxFocused = false
        focus.clearFocus()
    }

    val isBookmarked = remember(state.pageUrl, state.isStartPage, bookmarkTick) {
        !state.isStartPage && state.pageUrl.isNotBlank() && bookmarkPrefs.contains(state.pageUrl)
    }

    val bookmarkPairs = remember(bookmarkTick) {
        bookmarkPrefs.all.map { (url, title) -> sanitizeMediaTitle("$title") to url }
    }

    if (state.customView != null) {
        DisposableEffect(state.customView) {
            val activity = context.findFragmentActivity() ?: (context as? Activity)
            val win = activity?.window
            val previousOrientation = activity?.requestedOrientation
            if (win != null) {
                WindowCompat.setDecorFitsSystemWindows(win, false)
                win.statusBarColor = android.graphics.Color.TRANSPARENT
                win.navigationBarColor = android.graphics.Color.TRANSPARENT
                win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val lp = win.attributes
                    lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    win.attributes = lp
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val lp = win.attributes
                    lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    win.attributes = lp
                }
                val ctrl = WindowCompat.getInsetsController(win, win.decorView)
                ctrl.isAppearanceLightStatusBars = false
                ctrl.isAppearanceLightNavigationBars = false
                // True fullscreen for in-page videos: hide notification bar + nav bar, play in landscape
                ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                ctrl.hide(WindowInsetsCompat.Type.systemBars())
                activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
            onDispose {
                if (win != null) {
                    val ctrl = WindowCompat.getInsetsController(win, win.decorView)
                    ctrl.show(WindowInsetsCompat.Type.systemBars())
                    ctrl.isAppearanceLightStatusBars = !darkTheme
                    ctrl.isAppearanceLightNavigationBars = !darkTheme
                    win.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val lp = win.attributes
                        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                        win.attributes = lp
                    }
                    activity?.requestedOrientation = previousOrientation
                        ?: android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { state.customView!! }
            )
            IconButton(
                onClick = { state.exitFullscreen() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(Icons.Default.Close, "Exit Fullscreen", tint = Color.White)
            }
        }
        return
    }

    val activeAccent = if (darkTheme) accentTheme.darkPrimary else accentTheme.lightPrimary
    val activeContainer = if (darkTheme) accentTheme.containerDark else accentTheme.containerLight

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top Bar: completely hides URL bar on Home (shows only compact Shield + Menu controls).
            // When a webpage is open, displays: [Search Engine Icon] [Ad Shield] [URL Bar] [3-dot Menu].
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (state.isStartPage) Arrangement.End else Arrangement.spacedBy(8.dp)
                ) {
                    // When webpage is open, place Search Engine icon to the LEFT of the Ad-Blocker shield
                    if (!state.isStartPage) {
                        SearchEngineBadge(
                            engine = searchEngine,
                            size = 32.dp,
                            onClick = { searchEnginePickerOpen = true }
                        )
                    }

                    // Ad-Blocker Shield Button
                    val adBlockEnabled = AdBlock.masterEnabled
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (adBlockEnabled) activeContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { adBlockSheetOpen = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = "Ad Blocker",
                                tint = if (adBlockEnabled) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Top URL Omnibox is ONLY shown when a webpage is open (hidden on Home start page)
                    if (!state.isStartPage) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (state.incognito) Color(0xFF1F1D2C) else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (omniboxFocused) BorderStroke(1.5.dp, activeAccent) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isHttp = state.pageUrl.startsWith("http://")
                                val isHttps = state.pageUrl.startsWith("https://")
                                Icon(
                                    when {
                                        state.incognito -> Icons.Default.VisibilityOff
                                        isHttps -> Icons.Default.Lock
                                        isHttp -> Icons.Default.Warning
                                        else -> Icons.Default.Search
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        state.incognito -> Color(0xFFA78BFA)
                                        isHttps -> activeAccent
                                        isHttp -> Color(0xFFEF4444)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(17.dp)
                                )

                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (address.isEmpty()) {
                                        Text(
                                            text = if (state.incognito) "Search privately or enter URL" else "Search ${searchEngine.displayName} or enter URL",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = address,
                                        onValueChange = { address = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = if (state.incognito) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.sp
                                        ),
                                        cursorBrush = SolidColor(activeAccent),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                        keyboardActions = KeyboardActions(onGo = {
                                            state.open(address, userAgentProfile, searchEngine)
                                            omniboxFocused = false
                                            focus.clearFocus()
                                        }),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onFocusChanged { omniboxFocused = it.isFocused }
                                    )
                                }

                                if (address.isNotEmpty() && omniboxFocused) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { address = "" }
                                    )
                                } else {
                                    Icon(
                                        if (state.progress < 100) Icons.Default.Close else Icons.Default.Refresh,
                                        contentDescription = "Reload",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable {
                                                if (state.progress < 100) state.web.stopLoading() else state.web.reload()
                                            }
                                    )
                                }
                            }
                        }
                    }

                    if (state.isStartPage) {
                        Spacer(Modifier.width(6.dp))
                    }

                    // Isolated Snagly Extension Toolbar Icon + Desktop-Style Anchored Floating Popup
                    Box {
                        SnaglyToolbarIconButton(
                            isPopupOpen = extensionPopupOpen,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                extensionPopupOpen = !extensionPopupOpen
                            }
                        )
                        SnaglyAnchoredExtensionPopup(
                            expanded = extensionPopupOpen,
                            tabState = state,
                            onDismiss = { extensionPopupOpen = false }
                        )
                    }

                    // 3-dot Overflow Menu
                    Box {
                        IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.MoreVert, "Menu", tint = MaterialTheme.colorScheme.onSurface)
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = { Text("New Tab") },
                                leadingIcon = { Icon(Icons.Default.Add, null) },
                                onClick = {
                                    menuOpen = false
                                    controller.openNewTab(incognito = false, profile = userAgentProfile)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("New Private Tab") },
                                leadingIcon = { Icon(Icons.Default.VisibilityOff, null, tint = Color(0xFFA78BFA)) },
                                onClick = {
                                    menuOpen = false
                                    controller.openNewTab(incognito = true, profile = userAgentProfile)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bookmarks") },
                                leadingIcon = { Icon(Icons.Default.Star, null) },
                                onClick = {
                                    menuOpen = false
                                    bookmarksScreenOpen = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("History") },
                                leadingIcon = { Icon(Icons.Default.History, null) },
                                onClick = {
                                    menuOpen = false
                                    historyScreenOpen = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Dark Mode")
                                        Spacer(Modifier.width(12.dp))
                                        Switch(
                                            checked = darkTheme,
                                            onCheckedChange = {
                                                onToggleDarkTheme()
                                            }
                                        )
                                    }
                                },
                                leadingIcon = { Icon(Icons.Default.DarkMode, null) },
                                onClick = {
                                    onToggleDarkTheme()
                                }
                            )
                            if (!state.isStartPage) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Find Videos") },
                                    leadingIcon = { Icon(Icons.Default.Movie, null, tint = activeAccent) },
                                    onClick = {
                                        menuOpen = false
                                        state.rescanStreams(maxResolution, userAgentProfile)
                                        chooseQualityOpen = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isBookmarked) "Remove Bookmark" else "Bookmark Page") },
                                    leadingIcon = { Icon(if (isBookmarked) Icons.Default.Star else Icons.Default.StarBorder, null) },
                                    onClick = {
                                        menuOpen = false
                                        if (isBookmarked) bookmarkPrefs.edit().remove(state.pageUrl).apply()
                                        else bookmarkPrefs.edit().putString(state.pageUrl, state.pageTitle).apply()
                                        bookmarkTick++
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (state.desktopMode) "Mobile Site" else "Desktop Site") },
                                    leadingIcon = { Icon(Icons.Default.DesktopWindows, null) },
                                    onClick = { menuOpen = false; state.toggleDesktop(userAgentProfile) }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (state.forceDarkPages) "Light Web Pages" else "Dark Web Pages") },
                                    leadingIcon = { Icon(Icons.Default.DarkMode, null) },
                                    onClick = { menuOpen = false; state.toggleForceDark() }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (state.readerApplied) "Exit Reader View" else "Reader View") },
                                    leadingIcon = { Icon(Icons.Default.ChromeReaderMode, null) },
                                    onClick = { menuOpen = false; state.applyReaderMode() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Find in Page") },
                                    leadingIcon = { Icon(Icons.Default.Search, null) },
                                    onClick = { menuOpen = false; findMode = !findMode }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share Link") },
                                    leadingIcon = { Icon(Icons.Default.Share, null) },
                                    onClick = {
                                        menuOpen = false
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, state.pageUrl)
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share link"))
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                leadingIcon = { Icon(Icons.Default.Settings, null) },
                                onClick = {
                                    menuOpen = false
                                    onNavigateSettings()
                                }
                            )
                        }
                    }
                }

                // Flush 2dp top loading progress line
                if (!state.isStartPage && state.progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { state.progress / 100f },
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = activeAccent,
                        trackColor = Color.Transparent
                    )
                }
            }

            // Live Omnibox Suggestions + Quick Clipboard Paste (only while editing top URL bar on webpage)
            AnimatedVisibility(visible = !state.isStartPage && omniboxFocused) {
                val q = address.trim()
                val matches = (bookmarkPairs + controller.historyLog.map { it.title to it.url })
                    .distinctBy { it.second }
                    .filter { q.isEmpty() || it.first.contains(q, ignoreCase = true) || it.second.contains(q, ignoreCase = true) }
                    .take(4)

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        if (copiedUrl != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        address = copiedUrl
                                        state.open(copiedUrl, userAgentProfile, searchEngine)
                                        omniboxFocused = false
                                        focus.clearFocus()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, null, tint = activeAccent, modifier = Modifier.size(18.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "Go to copied link",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = activeAccent
                                    )
                                    Text(
                                        text = copiedUrl,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (q.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        state.open(q, userAgentProfile, searchEngine)
                                        omniboxFocused = false
                                        focus.clearFocus()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    if ("." in q && " " !in q) Icons.Default.Public else Icons.Default.Search,
                                    null,
                                    tint = activeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if ("." in q && " " !in q) "Open $q" else "Search ${searchEngine.displayName} for \"$q\"",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        matches.forEach { (title, url) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        state.open(url, userAgentProfile, searchEngine)
                                        omniboxFocused = false
                                        focus.clearFocus()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            if (findMode && !state.isStartPage) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = findQuery,
                        onValueChange = {
                            findQuery = it
                            state.web.findAllAsync(it)
                        },
                        singleLine = true,
                        placeholder = { Text("Find in page...") },
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { state.web.findNext(true) }) { Text("Next") }
                    IconButton(onClick = {
                        findMode = false
                        findQuery = ""
                        state.web.clearMatches()
                    }) { Icon(Icons.Default.Close, "Close find") }
                }
            }

            // Blocked Off-Site Redirect Banner
            val blockedRedir = state.blockedRedirectUrl
            AnimatedVisibility(visible = blockedRedir != null && !state.isStartPage) {
                if (blockedRedir != null) {
                    val redirHost = runCatching { Uri.parse(blockedRedir).host ?: blockedRedir }.getOrDefault(blockedRedir)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(activeContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Shield, null, tint = activeAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Blocked redirect to $redirHost",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { state.allowRedirectOnce(blockedRedir, userAgentProfile) }) {
                            Text("Open", fontSize = 12.sp)
                        }
                        IconButton(onClick = { state.blockedRedirectUrl = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, "Dismiss", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Main Viewport
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (state.isStartPage) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Positions Snagly brand + Home search bar cleanly slightly above vertical center
                        Spacer(Modifier.height(64.dp))

                        // Snagly Icon + Brand Header directly above the Home URL Bar
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SnaglyLogoMark(size = 64.dp, glowAlpha = 0.28f)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (state.incognito) "Snagly Private" else "Snagly",
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (state.incognito) {
                                    "Private tab · History is not saved"
                                } else {
                                    "Fast browser with built-in ad blocker & video saver"
                                },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Centered-Upper Home URL / Search Bar:
                        // [Incognito Eye Toggle] | [Search Engine Picker Icon] | [Search or URL Input] | [Go]
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = if (state.incognito) Color(0xFF1F1D2C) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.2.dp,
                                if (state.incognito) Color(0xFFA78BFA).copy(alpha = 0.72f) else activeAccent.copy(alpha = 0.45f)
                            ),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Left Start: Eye Icon to toggle Incognito directly from Home bar
                                Surface(
                                    shape = CircleShape,
                                    color = if (state.incognito) Color(0xFF3B1F6E) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            controller.toggleIncognitoOneTap()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (state.incognito) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (state.incognito) "Exit Incognito" else "Incognito Mode",
                                            tint = if (state.incognito) Color(0xFFD8B4FE) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                // Subtle vertical separator between Incognito toggle and Search Engine icon
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                )

                                // Built-in Search Engine Icon (tap opens popup selector: Google, Bing, DuckDuckGo, Baidu, Yahoo)
                                SearchEngineBadge(
                                    engine = searchEngine,
                                    size = 30.dp,
                                    onClick = { searchEnginePickerOpen = true }
                                )

                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (homeQuery.isEmpty()) {
                                        Text(
                                            text = if (state.incognito) "Search privately (${searchEngine.displayName})" else "Search ${searchEngine.displayName} or enter URL",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = homeQuery,
                                        onValueChange = { homeQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = if (state.incognito) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 15.sp
                                        ),
                                        cursorBrush = SolidColor(activeAccent),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                        keyboardActions = KeyboardActions(onGo = {
                                            if (homeQuery.isNotBlank()) {
                                                state.open(homeQuery, userAgentProfile, searchEngine)
                                                focus.clearFocus()
                                            }
                                        }),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (homeQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { homeQuery = "" },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = activeAccent,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable {
                                            val target = homeQuery.trim().ifBlank { searchEngine.homeUrl }
                                            state.open(target, userAgentProfile, searchEngine)
                                            focus.clearFocus()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Go",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Access Grid Only
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Quick Access",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                (portalSites + bookmarkPairs).chunked(4).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        row.forEach { (name, site) ->
                                            QuickAccessTile(
                                                name = name,
                                                site = site,
                                                elevatedSurface = MaterialTheme.colorScheme.surfaceVariant,
                                                cardSurface = MaterialTheme.colorScheme.surface,
                                                onClick = { state.open(site, userAgentProfile, searchEngine) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                } else {
                    key(state.id) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = {
                                (state.web.parent as? ViewGroup)?.removeView(state.web)
                                state.web
                            }
                        )
                    }

                    // Smooth transition shield while navigating Home -> New Webpage so no prior webpage flashes
                    if (state.awaitingFreshPageLoad) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = activeAccent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    val errText = state.loadErrorMessage
                    if (errText != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "Unable to load page",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = errText,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                state.goHome()
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Home")
                                        }
                                        Button(
                                            onClick = {
                                                state.loadErrorMessage = null
                                                state.web.reload()
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Try Again")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val displayStreams = remember(state.streams.toList(), sortBiggestFirst) {
                        if (sortBiggestFirst) StreamDetector.sortStreamsBiggestFirst(state.streams.toList())
                        else state.streams.toList()
                    }
                    val fiftyMbBytes = 50L * 1024L * 1024L
                    val topVideo = displayStreams.firstOrNull { !it.isAudio } ?: displayStreams.firstOrNull()
                    val topVideoSize = topVideo?.let { it.sizeBytes ?: StreamDetector.effectiveStreamSizeBytes(it) } ?: 0L
                    val isLargeVideo = topVideo != null && topVideoSize >= fiftyMbBytes

                    // Smart Adaptive Download Bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !omniboxFocused,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut(),
                            modifier = Modifier.align(if (isLargeVideo) Alignment.BottomCenter else Alignment.BottomEnd)
                        ) {
                            if (isLargeVideo && topVideo != null) {
                                val qualityTxt = when {
                                    topVideo.height >= 2160 -> "4K"
                                    topVideo.height > 0 -> "${topVideo.height}p"
                                    else -> topVideo.format
                                }
                                val sizeTxt = formatHumanBytes(topVideoSize)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    border = BorderStroke(1.2.dp, activeAccent.copy(alpha = 0.65f)),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize()
                                        .clickable { chooseQualityOpen = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(activeContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Movie, null, tint = activeAccent, modifier = Modifier.size(18.dp))
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = "Video Ready · $qualityTxt",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (sizeTxt.isNotEmpty()) "$sizeTxt · Tap for options" else "Tap to choose",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val playlist = displayStreams.map { st ->
                                                    PlayerLaunchRequest(
                                                        title = sanitizeMediaTitle(state.pageTitle),
                                                        uriString = st.url,
                                                        webSubtitles = state.subtitles.toList(),
                                                        referer = state.pageUrl,
                                                        userAgent = state.currentUa()
                                                    )
                                                }
                                                val idx = displayStreams.indexOf(topVideo).coerceAtLeast(0)
                                                onPlayStream(playlist, idx)
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, "Play", tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Button(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                pendingDownloadRequest = PendingDownloadRequest(
                                                    streamUrl = topVideo.url,
                                                    height = topVideo.downloadHeight,
                                                    title = state.web.title,
                                                    agent = state.currentUa(),
                                                    referer = state.pageUrl,
                                                    knownSize = topVideo.sizeBytes ?: 0L,
                                                    audioUrl = topVideo.audioUrl,
                                                    mediaList = displayStreams.joinToString("\n") { it.url },
                                                    defaultPrivate = state.incognito
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Icon(Icons.Default.Download, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Save", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.4f)),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .height(38.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            chooseQualityOpen = true
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (state.isRescanning) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Default.Download, null, tint = activeAccent, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = if (state.isRescanning) "Checking..." else "Download",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Unified 5-Slot Bottom Toolbar (Exact horizontal center Home button + in-tab navigation stack)
            SnaglyBottomToolbar(
                canGoBack = state.canNavigateBack,
                canGoForward = state.canNavigateForward,
                isHomeActive = state.isStartPage,
                tabCount = controller.tabs.size,
                downloadState = downloadState,
                hasDetectedStreams = !state.isStartPage && state.streams.isNotEmpty(),
                accentTheme = accentTheme,
                darkTheme = darkTheme,
                onBack = { state.goBack() },
                onForward = { state.goForward() },
                onHome = { state.goHome() },
                onTabs = {
                    state.captureSnapshot()
                    onSetTabSwitcherOpen(true)
                },
                onDownloads = onNavigateDownloads
            )
        }

        // Full-Screen Open Tabs Manager Overlay
        AnimatedVisibility(
            visible = tabSwitcherOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FullScreenTabsManager(
                controller = controller,
                accentTheme = accentTheme,
                darkTheme = darkTheme,
                userAgentProfile = userAgentProfile,
                onDismiss = { onSetTabSwitcherOpen(false) }
            )
        }

        // Full-Screen Bookmarks View
        AnimatedVisibility(
            visible = bookmarksScreenOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FullScreenBookmarksScreen(
                bookmarks = bookmarkPairs,
                currentPageUrl = if (!state.isStartPage) state.pageUrl else null,
                currentPageTitle = state.pageTitle,
                isCurrentBookmarked = isBookmarked,
                accentColor = activeAccent,
                onAddCurrentBookmark = {
                    if (!state.isStartPage && state.pageUrl.isNotBlank()) {
                        bookmarkPrefs.edit().putString(state.pageUrl, state.pageTitle).apply()
                        bookmarkTick++
                    }
                },
                onOpenUrl = { url ->
                    bookmarksScreenOpen = false
                    state.open(url, userAgentProfile, searchEngine)
                },
                onRemoveBookmark = { url ->
                    bookmarkPrefs.edit().remove(url).apply()
                    bookmarkTick++
                },
                onDismiss = { bookmarksScreenOpen = false }
            )
        }

        // Full-Screen History View
        AnimatedVisibility(
            visible = historyScreenOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FullScreenHistoryScreen(
                history = controller.historyLog,
                accentColor = activeAccent,
                onOpenUrl = { url ->
                    historyScreenOpen = false
                    state.open(url, userAgentProfile, searchEngine)
                },
                onRemoveEntry = { visit ->
                    controller.historyLog.remove(visit)
                },
                onClearAll = {
                    controller.historyLog.clear()
                },
                onDismiss = { historyScreenOpen = false }
            )
        }
    }

    // Search Engine Popup Selector Dialog (Google, Bing, DuckDuckGo, Baidu, Yahoo)
    if (searchEnginePickerOpen) {
        SearchEnginePickerDialog(
            currentEngine = searchEngine,
            accentColor = activeAccent,
            onSelect = { selected ->
                searchEnginePickerOpen = false
                onSelectSearchEngine(selected)
                toast(context, "Search engine set to ${selected.displayName}")
            },
            onDismiss = { searchEnginePickerOpen = false }
        )
    }

    // Trusted Popup / OAuth Dialog Window (e.g. Google Sign-In, payment & auth modals)
    state.popupWindowWebView?.let { popupWeb ->
        Dialog(
            onDismissRequest = {
                state.popupWindowWebView = null
                runCatching { popupWeb.destroy() }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Secure Window", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        IconButton(
                            onClick = {
                                state.popupWindowWebView = null
                                runCatching { popupWeb.destroy() }
                            }
                        ) {
                            Icon(Icons.Default.Close, "Close window")
                        }
                    }
                    AndroidView(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        factory = {
                            (popupWeb.parent as? ViewGroup)?.removeView(popupWeb)
                            popupWeb
                        }
                    )
                }
            }
        }
    }

    // Quick Per-Site Ad-Block Popover Sheet
    if (adBlockSheetOpen) {
        val pageHost = remember(state.pageUrl, state.isStartPage) {
            if (state.isStartPage) null else runCatching { Uri.parse(state.pageUrl).host }.getOrNull()
        }
        val whitelisted = remember(pageHost, adBlockSheetOpen) { AdBlock.isWhitelisted(pageHost) }
        ModalBottomSheet(
            onDismissRequest = { adBlockSheetOpen = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(activeContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, null, tint = activeAccent)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Ad Blocker Shield", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = if (AdBlock.masterEnabled) "Blocking ads, pop-ups & trackers" else "Ad Blocker is disabled",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = AdBlock.masterEnabled,
                        onCheckedChange = { enabled ->
                            AdBlock.masterEnabled = enabled
                            AdBlock.savePreferences(context)
                            if (!state.isStartPage) state.web.reload()
                        }
                    )
                }

                if (pageHost != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val added = AdBlock.toggleWhitelist(context, pageHost)
                                toast(context, if (added) "Paused Ad Blocker on $pageHost" else "Enabled Ad Blocker on $pageHost")
                                state.web.reload()
                                adBlockSheetOpen = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (whitelisted) "Resume protection on $pageHost" else "Pause protection on $pageHost", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (whitelisted) Icon(Icons.Default.Check, null, tint = activeAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        adBlockSheetOpen = false
                        onNavigateSettings()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Full Ad-Block Settings")
                }
            }
        }
    }



    // Video Chooser Bottom Sheet
    if (chooseQualityOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                chooseQualityOpen = false
                state.cancelActiveScan()
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Videos on this page", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "Choose a video to watch or save",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state.rescanStreams(maxResolution, userAgentProfile)
                        },
                        enabled = !state.isRescanning && !state.isStartPage,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (state.isRescanning) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Find Videos", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (state.isRescanning) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Spacer(Modifier.size(12.dp))
                        Text("Checking for videos...", fontSize = 15.sp)
                    }
                } else if (state.streams.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No videos found yet. Play the video first or check again.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { state.rescanStreams(maxResolution, userAgentProfile) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Find Videos", fontSize = 14.sp)
                        }
                    }
                } else {
                    val ordered = remember(state.streams.toList(), sortBiggestFirst) {
                        if (sortBiggestFirst) StreamDetector.sortStreamsBiggestFirst(state.streams.toList())
                        else state.streams.toList()
                    }
                    LazyColumn(
                        modifier = Modifier.height(290.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ordered) { st ->
                            val estSize = st.sizeBytes ?: StreamDetector.effectiveStreamSizeBytes(st)
                            val sizeTxt = formatHumanBytes(estSize)
                            val subtitle = buildString {
                                if (sizeTxt.isNotEmpty()) {
                                    append(sizeTxt)
                                    append(" · ")
                                }
                                append(if (st.isAudio) "Audio · ${audioFormat.uppercase()}" else st.format)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        if (st.isAudio) Icons.Default.MusicNote else Icons.Default.Movie,
                                        null,
                                        tint = activeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(st.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(
                                        onClick = {
                                            chooseQualityOpen = false
                                            val playlist = ordered.map { item ->
                                                PlayerLaunchRequest(
                                                    title = sanitizeMediaTitle(state.pageTitle),
                                                    uriString = item.url,
                                                    webSubtitles = state.subtitles.toList(),
                                                    referer = state.pageUrl,
                                                    userAgent = state.currentUa()
                                                )
                                            }
                                            val clickedIdx = ordered.indexOf(st).coerceAtLeast(0)
                                            onPlayStream(playlist, clickedIdx)
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, "Play", tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Button(
                                        onClick = {
                                            chooseQualityOpen = false
                                            pendingDownloadRequest = PendingDownloadRequest(
                                                streamUrl = st.url,
                                                height = st.downloadHeight,
                                                title = state.web.title,
                                                agent = state.currentUa(),
                                                referer = state.pageUrl,
                                                knownSize = st.sizeBytes ?: 0L,
                                                audioUrl = st.audioUrl,
                                                mediaList = ordered.joinToString("\n") { it.url },
                                                defaultPrivate = state.incognito
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Save", fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDownloadRequest?.let { pendingReq ->
        DownloadSaveLocationSheet(
            request = pendingReq,
            accentColor = activeAccent,
            activeContainer = activeContainer,
            onDismiss = { pendingDownloadRequest = null },
            onConfirmDownload = { isPriv, chosenFolder ->
                pendingDownloadRequest = null
                enqueue(
                    context = context,
                    url = pendingReq.streamUrl,
                    height = pendingReq.height,
                    fastAria = fastAria,
                    media = pendingReq.mediaList,
                    title = pendingReq.title,
                    agent = pendingReq.agent,
                    referer = pendingReq.referer,
                    knownSize = pendingReq.knownSize,
                    audioUrl = pendingReq.audioUrl,
                    folder = chosenFolder,
                    audioFormat = audioFormat,
                    isPrivate = isPriv
                )
                onNavigateDownloads()
            }
        )
    }
}

@Composable
fun FullScreenBookmarksScreen(
    bookmarks: List<Pair<String, String>>,
    currentPageUrl: String?,
    currentPageTitle: String,
    isCurrentBookmarked: Boolean,
    accentColor: Color,
    onAddCurrentBookmark: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    BackHandler(onBack = onDismiss)

    val filtered = remember(bookmarks, search) {
        if (search.isBlank()) bookmarks
        else bookmarks.filter { (t, u) -> t.contains(search, true) || u.contains(search, true) }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                    Text("Bookmarks", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (!currentPageUrl.isNullOrBlank() && !isCurrentBookmarked) {
                    TextButton(onClick = onAddCurrentBookmark) {
                        Icon(Icons.Default.StarBorder, null, tint = accentColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Page", color = accentColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                singleLine = true,
                placeholder = { Text("Search bookmarks...") },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.StarBorder, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                        Text("No bookmarks saved yet", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Tap the star option from any webpage menu to save it here.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.second }) { (title, url) ->
                        val domain = remember(url) { runCatching { Uri.parse(url).host.orEmpty().removePrefix("www.") }.getOrDefault("") }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUrl(url) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Star, null, tint = accentColor, modifier = Modifier.size(18.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(if (domain.isNotEmpty()) "$domain · $url" else url, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onRemoveBookmark(url) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenHistoryScreen(
    history: List<HistoryVisit>,
    accentColor: Color,
    onOpenUrl: (String) -> Unit,
    onRemoveEntry: (HistoryVisit) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    BackHandler(onBack = onDismiss)

    val filtered = remember(history.toList(), search) {
        if (search.isBlank()) history.toList()
        else history.filter { it.title.contains(search, true) || it.url.contains(search, true) }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                    Text("History", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear All", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                singleLine = true,
                placeholder = { Text("Search history...") },
                leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp)
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                        Text("No browsing history yet", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Websites you visit outside Private tabs appear here.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { "${it.url}-${it.timestampMs}" }) { visit ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUrl(visit.url) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.History, null, tint = accentColor, modifier = Modifier.size(18.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(visit.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${formatRelativeTime(visit.timestampMs)} · ${visit.url}", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onRemoveEntry(visit) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
