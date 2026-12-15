package com.example.fastdownloader

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArraySet

/**
 * Persistent storage for Snagly's built-in extension settings.
 * Mirrors chrome.storage.local keys 1:1 so popup.html, g1.js, and h5.js
 * stay seamlessly synchronized with native Android WebView tabs.
 */
object SnaglyExtensionStore {
    private const val PREFS_NAME = "snagly_extension_store"
    private const val KEY_AUTO_DETECT_ALL = "snagly_auto_detect_all"
    private const val KEY_SITE_OVERRIDES = "site_detect_overrides"
    private const val KEY_REMEMBERED_SITES = "rememberedSites"
    private const val KEY_REMEMBERED_ORIGINS = "remembered_sites"
    private const val KEY_BULK_SITES = "bulk_sites"
    private const val KEY_BULK_SETTINGS = "bulk_settings"

    private val listeners = CopyOnWriteArraySet<(String) -> Unit>()

    fun addChangeListener(listener: (String) -> Unit) {
        listeners.add(listener)
    }

    fun removeChangeListener(listener: (String) -> Unit) {
        listeners.remove(listener)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun extractHost(rawUrl: String?): String {
        if (rawUrl.isNullOrBlank()) return ""
        return runCatching {
            val uri = Uri.parse(rawUrl)
            val scheme = uri.scheme?.lowercase().orEmpty()
            if (scheme != "http" && scheme != "https") return ""
            (uri.host ?: "").removePrefix("www.").lowercase()
        }.getOrDefault("")
    }

    fun extractOrigin(rawUrl: String?): String {
        if (rawUrl.isNullOrBlank()) return ""
        return runCatching {
            val uri = Uri.parse(rawUrl)
            val scheme = uri.scheme?.lowercase().orEmpty()
            val host = uri.host ?: return ""
            if (scheme != "http" && scheme != "https") return ""
            val portPart = if (uri.port > 0) ":${uri.port}" else ""
            "$scheme://$host$portPart"
        }.getOrDefault("")
    }

    fun isAutoDetectAllSites(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_DETECT_ALL, true)

    fun getTargetQualityRaw(context: Context): String {
        val raw = prefs(context).getString(KEY_BULK_SETTINGS, null) ?: return "1080"
        return runCatching {
            val obj = JSONObject(raw)
            if (obj.has("quality")) obj.get("quality").toString() else "1080"
        }.getOrDefault("1080")
    }

    fun getFallbackOrder(context: Context): String {
        val raw = prefs(context).getString(KEY_BULK_SETTINGS, null) ?: return "lower-first"
        return runCatching {
            val obj = JSONObject(raw)
            if (obj.optString("fallbackOrder") == "higher-first") "higher-first" else "lower-first"
        }.getOrDefault("lower-first")
    }

    fun isSiteDetectionEnabled(context: Context, pageUrl: String?): Boolean {
        val host = extractHost(pageUrl)
        val origin = extractOrigin(pageUrl)
        val autoAll = isAutoDetectAllSites(context)
        if (host.isBlank()) return autoAll

        val overrides = runCatching {
            JSONObject(prefs(context).getString(KEY_SITE_OVERRIDES, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        if (overrides.has(host)) {
            return overrides.optBoolean(host, autoAll)
        }

        val rememberedArr = runCatching {
            JSONArray(prefs(context).getString(KEY_REMEMBERED_SITES, "[]") ?: "[]")
        }.getOrDefault(JSONArray())
        for (i in 0 until rememberedArr.length()) {
            if (rememberedArr.optString(i).equals(host, ignoreCase = true)) return true
        }

        if (origin.isNotBlank()) {
            val remMap = runCatching {
                JSONObject(prefs(context).getString(KEY_REMEMBERED_ORIGINS, "{}") ?: "{}")
            }.getOrDefault(JSONObject())
            if (remMap.optBoolean(origin, false)) return true
        }

        return autoAll
    }

    fun isBulkSelectEnabled(context: Context, pageUrl: String?): Boolean {
        val origin = extractOrigin(pageUrl)
        if (origin.isBlank()) return false
        val bulkMap = runCatching {
            JSONObject(prefs(context).getString(KEY_BULK_SITES, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        return bulkMap.optBoolean(origin, false)
    }

    fun setBulkSelectForOrigin(context: Context, origin: String, enabled: Boolean) {
        if (origin.isBlank()) return
        val bulkMap = runCatching {
            JSONObject(prefs(context).getString(KEY_BULK_SITES, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        bulkMap.put(origin, enabled)
        val patch = JSONObject().put(KEY_BULK_SITES, bulkMap)
        applyPatchJson(context, patch.toString())
    }

    /**
     * Resolves the best stream height matching Target Quality + Quality Fallback
     * ("lower-first" picks closest lower resolution first; "higher-first" picks closest higher first).
     */
    fun pickBestStream(context: Context, streams: List<DetectedStream>): DetectedStream? {
        val videos = streams.filter { !it.isAudio }
        if (videos.isEmpty()) return streams.firstOrNull()

        val targetRaw = getTargetQualityRaw(context)
        if (targetRaw.equals("best", ignoreCase = true)) {
            return videos.maxByOrNull { it.height } ?: videos.first()
        }

        val targetH = targetRaw.toIntOrNull() ?: 1080
        videos.firstOrNull { it.height == targetH }?.let { return it }

        val known = videos.filter { it.height > 0 }
        if (known.isEmpty()) return videos.first()

        val lowerCandidates = known.filter { it.height < targetH }.sortedByDescending { it.height }
        val higherCandidates = known.filter { it.height > targetH }.sortedBy { it.height }

        return if (getFallbackOrder(context) == "higher-first") {
            higherCandidates.firstOrNull() ?: lowerCandidates.firstOrNull() ?: videos.first()
        } else {
            lowerCandidates.firstOrNull() ?: higherCandidates.firstOrNull() ?: videos.first()
        }
    }

    fun resolveTargetDownloadHeight(context: Context): Int {
        val raw = getTargetQualityRaw(context)
        if (raw.equals("best", ignoreCase = true)) return MaxResolution.BEST.height
        return raw.toIntOrNull()?.takeIf { it > 0 } ?: 1080
    }

    fun exportAllAsJson(context: Context): String {
        val p = prefs(context)
        val root = JSONObject()
        root.put(KEY_AUTO_DETECT_ALL, p.getBoolean(KEY_AUTO_DETECT_ALL, true))

        val jsonKeys = listOf(
            KEY_SITE_OVERRIDES to "{}",
            KEY_REMEMBERED_SITES to "[]",
            KEY_REMEMBERED_ORIGINS to "{}",
            KEY_BULK_SITES to "{}",
            KEY_BULK_SETTINGS to """{"quality":1080,"fallbackOrder":"lower-first","removeAds":true,"deepFallback":true,"autoEnable":false,"maxActive":2}"""
        )

        for ((k, fallback) in jsonKeys) {
            val raw = p.getString(k, fallback) ?: fallback
            val parsed: Any = runCatching {
                val trimmed = raw.trim()
                if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed)
            }.getOrElse { JSONObject() }
            root.put(k, parsed)
        }

        // Preserve any extra extension keys (e.g., bulk_sel_*)
        for ((k, v) in p.all) {
            if (!root.has(k) && v != null) {
                if (v is String) {
                    val trimmed = v.trim()
                    val parsed: Any = when {
                        trimmed.startsWith("{") -> runCatching { JSONObject(trimmed) }.getOrDefault(v)
                        trimmed.startsWith("[") -> runCatching { JSONArray(trimmed) }.getOrDefault(v)
                        else -> v
                    }
                    root.put(k, parsed)
                } else {
                    root.put(k, v)
                }
            }
        }
        return root.toString()
    }

    fun applyPatchJson(context: Context, patchJson: String) {
        val patch = runCatching { JSONObject(patchJson) }.getOrNull() ?: return
        val p = prefs(context)
        val editor = p.edit()
        val changes = JSONObject()

        val keys = patch.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = patch.opt(key)
            val changeEntry = JSONObject().put("newValue", value)
            changes.put(key, changeEntry)

            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is JSONObject -> editor.putString(key, value.toString())
                is JSONArray -> editor.putString(key, value.toString())
                null, JSONObject.NULL -> editor.remove(key)
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()

        val changesStr = changes.toString()
        listeners.forEach { listener ->
            runCatching { listener(changesStr) }
        }
    }

    fun removeKeysJson(context: Context, keysJson: String) {
        val arr = runCatching { JSONArray(keysJson) }.getOrNull() ?: return
        val editor = prefs(context).edit()
        val changes = JSONObject()
        for (i in 0 until arr.length()) {
            val k = arr.optString(i)
            if (k.isNotBlank()) {
                editor.remove(k)
                changes.put(k, JSONObject())
            }
        }
        editor.apply()
        val changesStr = changes.toString()
        listeners.forEach { listener -> runCatching { listener(changesStr) } }
    }
}
