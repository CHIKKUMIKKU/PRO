package com.example.fastdownloader

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import org.json.JSONObject

/**
 * Isolated visual configuration for the single top-right Snagly extension toolbar button.
 * Adjust size, margin, corner radius, background tint, or logo size in one place.
 */
data class SnaglyToolbarIconConfig(
    val buttonSize: Dp = 34.dp,
    val logoSize: Dp = 22.dp,
    val cornerRadius: Dp = 11.dp,
    val horizontalMargin: Dp = 2.dp,
    val containerColor: Color = Color(0xFF161E31),
    val activeBorderColor: Color = Color(0xFF6366F1),
    val glowAlpha: Float = 0.22f
)

/**
 * Single isolated Snagly toolbar button placed in the top-right browser bar.
 * Built-in extension manager menus, puzzle drawers, and settings pages are hidden completely.
 */
@Composable
fun SnaglyToolbarIconButton(
    isPopupOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    config: SnaglyToolbarIconConfig = SnaglyToolbarIconConfig()
) {
    Surface(
        shape = RoundedCornerShape(config.cornerRadius),
        color = config.containerColor,
        border = if (isPopupOpen) BorderStroke(1.2.dp, config.activeBorderColor) else BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier
            .padding(horizontal = config.horizontalMargin)
            .size(config.buttonSize)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            SnaglyLogoMark(size = config.logoSize, glowAlpha = config.glowAlpha)
        }
    }
}

class SnaglyPopupJsBridge(
    private val context: Context,
    private val tabState: BrowserTabState,
    private val onHeightMeasured: (Int) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun getStorageAllJson(): String = SnaglyExtensionStore.exportAllAsJson(context)

    @JavascriptInterface
    fun setStoragePatchJson(patchJson: String) {
        SnaglyExtensionStore.applyPatchJson(context, patchJson)
    }

    @JavascriptInterface
    fun removeStorageKeysJson(keysJson: String) {
        SnaglyExtensionStore.removeKeysJson(context, keysJson)
    }

    @JavascriptInterface
    fun getActiveTabJson(): String {
        val count = maxOf(tabState.streams.count { !it.isAudio }, tabState.extensionDetectedCards)
        return JSONObject()
            .put("tabId", tabState.id.hashCode() and 0x7FFFFFFF)
            .put("url", tabState.currentPageUrl())
            .put("title", tabState.pageTitle)
            .put("foundCount", count)
            .toString()
    }

    @JavascriptInterface
    fun setBulkSelectForActiveTab(origin: String, enabled: Boolean) {
        SnaglyExtensionStore.setBulkSelectForOrigin(context, origin, enabled)
    }

    @JavascriptInterface
    fun notifyStateChanged() {
        tabState.extensionBridge?.pushStreamsUpdated()
    }

    @JavascriptInterface
    fun setPopupHeight(heightCssPx: Int) {
        if (heightCssPx in 180..480) {
            mainHandler.post { onHeightMeasured(heightCssPx) }
        }
    }
}

/**
 * Desktop-style compact floating dropdown PopupWindow (~292dp wide, dynamic wrap_content height)
 * anchored directly below the top-right Snagly toolbar icon.
 * Renders assets/snagly_ext/popup.html directly — never a full-screen tab or bottom sheet.
 * Tapping outside the popup card dismisses it cleanly.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SnaglyAnchoredExtensionPopup(
    expanded: Boolean,
    tabState: BrowserTabState,
    onDismiss: () -> Unit
) {
    if (!expanded) return

    val context = LocalContext.current
    val density = LocalDensity.current
    var contentHeightDp by remember { mutableIntStateOf(308) }
    val detectedCount = maxOf(tabState.streams.count { !it.isAudio }, tabState.extensionDetectedCards)

    val yOffsetPx = with(density) { 42.dp.roundToPx() }
    val xOffsetPx = with(density) { (-6).dp.roundToPx() }

    val popupBridge = remember(tabState.id) {
        SnaglyPopupJsBridge(
            context = context,
            tabState = tabState,
            onHeightMeasured = { measuredDp -> contentHeightDp = measuredDp }
        )
    }

    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(x = xOffsetPx, y = yOffsetPx),
        onDismissRequest = onDismiss,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = true
        )
    ) {
        var webViewRef by remember { mutableStateOf<WebView?>(null) }

        LaunchedEffect(detectedCount, tabState.pageUrl, webViewRef) {
            webViewRef?.evaluateJavascript(
                "window.__snaglyPopupRefresh && window.__snaglyPopupRefresh($detectedCount);",
                null
            )
        }

        DisposableEffect(Unit) {
            onDispose {
                val view = webViewRef
                webViewRef = null
                if (view != null) {
                    runCatching {
                        view.removeJavascriptInterface("__snaglyNative")
                        view.stopLoading()
                        view.destroy()
                    }
                }
            }
        }

        AndroidView(
            modifier = Modifier
                .width(292.dp)
                .height(contentHeightDp.dp),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    overScrollMode = WebView.OVER_SCROLL_NEVER
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                    addJavascriptInterface(popupBridge, "__snaglyNative")
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            view?.evaluateJavascript(
                                "window.__snaglyPopupRefresh && window.__snaglyPopupRefresh($detectedCount);",
                                null
                            )
                        }
                    }
                    loadUrl("file:///android_asset/snagly_ext/popup.html")
                    webViewRef = this
                }
            }
        )
    }
}
