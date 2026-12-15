package com.example.fastdownloader

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * Native Android WebView bridge for Snagly's built-in Chrome extension.
 *
 * Loads the original untouched detection/overlay scripts from assets/snagly_ext/
 * via a lightweight chrome.* compatibility shim and connects single-video card
 * downloads + bulk downloads directly to Snagly's native enqueue() downloader.
 */
class SnaglyExtensionBridge(
    private val context: Context,
    private val tabState: BrowserTabState
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val storageChangeListener: (String) -> Unit = { changesJson ->
        pushStorageChangesToPage(changesJson)
    }

    init {
        SnaglyExtensionStore.addChangeListener(storageChangeListener)
    }

    fun detach() {
        SnaglyExtensionStore.removeChangeListener(storageChangeListener)
    }

    /**
     * Injects the chrome.* shim + untouched extension core + single-video overlay (g1.js)
     * and straight bottom bulk control bar (h5.js) into the active webpage WebView.
     */
    fun injectIntoPage(webView: WebView, pageUrl: String) {
        if (!pageUrl.startsWith("http://") && !pageUrl.startsWith("https://")) return
        val scriptBundle = buildString {
            append(loadAsset(context, "snagly_ext/snagly_bridge_shim.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m1/a1.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m1/a2.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m1/a3.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m1/a8.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m7/g1.js"))
            append("\n;\n")
            append(loadAsset(context, "snagly_ext/m8/h5.js"))
        }
        mainHandler.post {
            runCatching { webView.evaluateJavascript(scriptBundle, null) }
        }
    }

    fun pushStreamsUpdated() {
        mainHandler.post {
            val payload = JSONObject().put("type", "snagly:streamsUpdated").toString()
            val quoted = JSONObject.quote(payload)
            runCatching {
                tabState.web.evaluateJavascript(
                    "window.__snaglyDispatchRuntimeMessage && window.__snaglyDispatchRuntimeMessage($quoted);",
                    null
                )
            }
        }
    }

    private fun pushStorageChangesToPage(changesJson: String) {
        mainHandler.post {
            val quoted = JSONObject.quote(changesJson)
            runCatching {
                tabState.web.evaluateJavascript(
                    "window.__snaglyDispatchStorageChanged && window.__snaglyDispatchStorageChanged($quoted, 'local');",
                    null
                )
            }
            pushStreamsUpdated()
        }
    }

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
            .put("url", tabState.cachedPageUrl)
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
        pushStreamsUpdated()
    }

    @JavascriptInterface
    fun handleMessage(msgJson: String): String {
        val msg = runCatching { JSONObject(msgJson) }.getOrNull() ?: return """{"ok":false}"""
        val type = msg.optString("type")

        return when (type) {
            "snagly:overlayGetState" -> {
                val pageUrl = msg.optString("pageUrl").ifBlank { tabState.cachedPageUrl }
                val siteEnabled = SnaglyExtensionStore.isSiteDetectionEnabled(context, pageUrl)
                val hints = msg.optJSONArray("srcHints")
                val hintCount = hints?.length() ?: 0
                if (hintCount > tabState.extensionDetectedCards) {
                    mainHandler.post { tabState.extensionDetectedCards = hintCount }
                }
                val hasStreams = tabState.streams.any { !it.isAudio } || hintCount > 0
                JSONObject()
                    .put("privacyOn", false)
                    .put("blocked", !siteEnabled)
                    .put("detected", siteEnabled && hasStreams)
                    .put("credits", JSONObject().put("isPro", true).put("unlimited", true))
                    .toString()
            }

            "snagly:overlayResolveResolutions" -> {
                val pageUrl = msg.optString("pageUrl").ifBlank { tabState.cachedPageUrl }
                val cardLink = msg.optString("cardLink")
                val videoSrc = msg.optString("videoSrc")
                val srcHints = msg.optJSONArray("srcHints")
                val options = JSONArray()
                val seenUrls = HashSet<String>()

                if (cardLink.startsWith("http")) {
                    val targetH = SnaglyExtensionStore.resolveTargetDownloadHeight(context)
                    val label = if (targetH >= 9999) "Best Available" else if (targetH >= 2160) "4K (2160p)" else "${targetH}p"
                    options.put(
                        JSONObject()
                            .put("url", cardLink)
                            .put("kind", "page")
                            .put("ext", "mp4")
                            .put("h", if (targetH >= 9999) 1080 else targetH)
                            .put("label", label)
                            .put("proOnly", false)
                    )
                    seenUrls.add(cardLink)
                }

                // Include all detected streams from Snagly's native interceptor & StreamDetector
                val detected = tabState.streams.filter { !it.isAudio }
                for (st in detected) {
                    if (seenUrls.add(st.url)) {
                        options.put(
                            JSONObject()
                                .put("url", st.url)
                                .put("audioUrl", st.audioUrl ?: "")
                                .put("kind", if (st.isHls) "hls" else if (st.format.equals("DASH", true)) "dash" else "file")
                                .put("ext", st.format.lowercase())
                                .put("h", st.height)
                                .put("size", st.sizeBytes ?: 0L)
                                .put("label", st.label)
                                .put("proOnly", false)
                        )
                    }
                }

                // Include DOM <video>/<source> hints from g1.js
                if (srcHints != null) {
                    for (i in 0 until srcHints.length()) {
                        val hObj = srcHints.optJSONObject(i) ?: continue
                        val u = hObj.optString("url")
                        if (u.startsWith("http") && seenUrls.add(u)) {
                            val hintLabel = hObj.optString("hintLabel").ifBlank { "Video" }
                            options.put(
                                JSONObject()
                                    .put("url", u)
                                    .put("kind", if (u.contains(".m3u8", true)) "hls" else "file")
                                    .put("ext", "mp4")
                                    .put("h", 0)
                                    .put("label", hintLabel)
                                    .put("proOnly", false)
                            )
                        }
                    }
                }
                if (videoSrc.startsWith("http") && seenUrls.add(videoSrc)) {
                    options.put(
                        JSONObject()
                            .put("url", videoSrc)
                            .put("kind", if (videoSrc.contains(".m3u8", true)) "hls" else "file")
                            .put("ext", "mp4")
                            .put("h", msg.optInt("videoH", 0))
                            .put("label", if (msg.optInt("videoH", 0) > 0) "${msg.optInt("videoH")}p" else "Video")
                            .put("proOnly", false)
                    )
                }

                JSONObject()
                    .put("ok", options.length() > 0)
                    .put("title", tabState.pageTitle)
                    .put("resolutions", options)
                    .put("credits", JSONObject().put("isPro", true).put("unlimited", true))
                    .toString()
            }

            "snagly:overlayStartDownload" -> {
                val option = msg.optJSONObject("option")
                val targetUrl = option?.optString("url").orEmpty().ifBlank { msg.optString("pageUrl") }
                val title = msg.optString("title").ifBlank { tabState.pageTitle }
                val pageUrl = msg.optString("pageUrl").ifBlank { tabState.cachedPageUrl }
                val optHeight = option?.optInt("h", 0) ?: 0
                val targetH = if (optHeight > 0) optHeight else SnaglyExtensionStore.resolveTargetDownloadHeight(context)
                val audioUrl = option?.optString("audioUrl")?.takeIf { it.startsWith("http") }
                val sizeBytes = option?.optLong("size", 0L) ?: 0L

                if (targetUrl.startsWith("http")) {
                    mainHandler.post {
                        enqueue(
                            context = context,
                            url = targetUrl,
                            height = targetH,
                            fastAria = true,
                            title = sanitizeMediaTitle(title),
                            agent = tabState.cachedUserAgent,
                            referer = pageUrl,
                            knownSize = sizeBytes,
                            audioUrl = audioUrl
                        )
                    }
                    JSONObject()
                        .put("ok", true)
                        .put("credits", JSONObject().put("isPro", true).put("unlimited", true))
                        .toString()
                } else {
                    JSONObject().put("ok", false).put("error", "Video URL unavailable").toString()
                }
            }

            "bulk:LIMITS" -> {
                JSONObject()
                    .put("ok", true)
                    .put("pro", true)
                    .put("maxSelect", 0)
                    .toString()
            }

            "bulk:SEL_SAVE" -> {
                val origin = msg.optString("origin")
                val pageUrl = msg.optString("pageUrl")
                val items = msg.optJSONArray("items") ?: JSONArray()
                val key = "bulk_sel_${origin.take(180)}"
                val payload = JSONObject().put("pageUrl", pageUrl).put("items", items)
                SnaglyExtensionStore.applyPatchJson(context, JSONObject().put(key, payload).toString())
                """{"ok":true}"""
            }

            "bulk:SEL_LOAD" -> {
                val origin = msg.optString("origin")
                val pageUrl = msg.optString("pageUrl")
                val all = JSONObject(SnaglyExtensionStore.exportAllAsJson(context))
                val key = "bulk_sel_${origin.take(180)}"
                val saved = all.optJSONObject(key)
                val items = if (saved != null && saved.optString("pageUrl") == pageUrl) {
                    saved.optJSONArray("items") ?: JSONArray()
                } else {
                    JSONArray()
                }
                JSONObject().put("ok", true).put("items", items).toString()
            }

            "bulk:ADD" -> {
                val items = msg.optJSONArray("items") ?: JSONArray()
                val targetHeight = SnaglyExtensionStore.resolveTargetDownloadHeight(context)
                val fallbackOrder = SnaglyExtensionStore.getFallbackOrder(context)
                var added = 0
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i) ?: continue
                    val itemUrl = item.optString("url")
                    val itemTitle = item.optString("title").ifBlank { tabState.pageTitle }
                    if (itemUrl.startsWith("http")) {
                        added++
                        val effectiveHeight = if (fallbackOrder == "higher-first" && targetHeight < 2160) {
                            targetHeight
                        } else {
                            targetHeight
                        }
                        mainHandler.post {
                            enqueue(
                                context = context,
                                url = itemUrl,
                                height = effectiveHeight,
                                fastAria = true,
                                title = sanitizeMediaTitle(itemTitle),
                                agent = tabState.cachedUserAgent,
                                referer = tabState.cachedPageUrl
                            )
                        }
                    }
                }
                JSONObject()
                    .put("ok", true)
                    .put("added", added)
                    .put("adMode", false)
                    .toString()
            }

            else -> """{"ok":true}"""
        }
    }

    companion object {
        private val assetCache = ConcurrentHashMap<String, String>()

        private fun loadAsset(context: Context, path: String): String {
            return assetCache.getOrPut(path) {
                runCatching {
                    context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
                }.getOrDefault("")
            }
        }
    }
}
