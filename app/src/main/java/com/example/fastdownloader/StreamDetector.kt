package com.example.fastdownloader

import android.content.Context
import android.media.MediaMetadataRetriever
import android.webkit.CookieManager
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.HttpURLConnection
import java.net.URL

data class DetectedStream(
    val url: String,
    val label: String,
    val height: Int,
    val format: String,
    val sizeBytes: Long? = null,
    val bandwidth: Long? = null,
    val durationSec: Double? = null,
    val isHls: Boolean = false,
    val isAudio: Boolean = false,
    val audioUrl: String? = null
) {
    // The download worker reads 0 as "audio only", so a video with unknown resolution must ask for best quality.
    val downloadHeight: Int
        get() = when {
            isAudio -> 0
            height > 0 -> height
            else -> MaxResolution.BEST.height
        }
}

fun formatHumanBytes(bytes: Long?): String {
    if (bytes == null || bytes <= 0L) return ""
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) String.format("%.2f GB", mb / 1024.0)
    else if (mb >= 1.0) String.format("%.1f MB", mb)
    else String.format("%.0f KB", bytes / 1024.0)
}

fun sanitizeMediaTitle(raw: String): String {
    return raw
        .replace(Regex("""\[?(2160p|1440p|1080p|720p|480p|360p|4K|UHD|FHD|HD|MP4)\]?""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\s+on\s*$""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\s{2,}"""), " ")
        .trim()
        .ifBlank { "Video" }
}

object StreamDetector {
    private const val PREVIEW_THRESHOLD_BYTES = 256L * 1024L

    fun formatStreamLabel(height: Int, isAudio: Boolean, format: String): String {
        if (isAudio) return "Audio Only ($format)"
        return when {
            height >= 2160 -> "4K UHD (2160p)"
            height > 0 -> "${height}p Video"
            else -> "Video ($format)"
        }
    }

    fun snapStandardHeight(rawHeight: Int): Int {
        if (rawHeight <= 0) return 0
        return when {
            rawHeight >= 2000 -> 2160
            rawHeight >= 1350 -> 1440
            rawHeight >= 1000 -> 1080
            rawHeight >= 680 -> 720
            rawHeight >= 440 -> 480
            rawHeight >= 320 -> 360
            else -> rawHeight
        }
    }

    fun fallbackBitrateForHeight(height: Int, isAudio: Boolean): Long {
        if (isAudio) return 192_000L
        return when {
            height >= 2160 -> 14_000_000L
            height >= 1440 -> 8_500_000L
            height >= 1080 -> 4_500_000L
            height >= 720 -> 2_200_000L
            height >= 480 -> 1_100_000L
            height >= 360 -> 650_000L
            else -> 1_200_000L
        }
    }

    fun effectiveStreamSizeBytes(stream: DetectedStream): Long {
        val exact = stream.sizeBytes
        if (exact != null && exact > 0L) return exact
        val bw = stream.bandwidth ?: fallbackBitrateForHeight(stream.height, stream.isAudio)
        val dur = stream.durationSec ?: 120.0
        return ((bw.toDouble() / 8.0) * dur).toLong().coerceAtLeast(1024L)
    }

    fun isPreviewOrAdStream(stream: DetectedStream): Boolean {
        val exact = stream.sizeBytes ?: return false
        return exact in 1L until PREVIEW_THRESHOLD_BYTES
    }

    /**
     * Strictly sorts detected streams by file size in descending order (largest file size at the top).
     */
    fun sortStreamsBiggestFirst(streams: List<DetectedStream>): List<DetectedStream> {
        return streams
            .distinctBy { it.url to it.height }
            .sortedWith(
                compareBy<DetectedStream> { isPreviewOrAdStream(it) }
                    .thenByDescending { effectiveStreamSizeBytes(it) }
                    .thenBy { it.isAudio }
                    .thenByDescending { it.height }
                    .thenByDescending { it.bandwidth ?: 0L }
            )
    }

    /**
     * Pairs split video + audio tracks from the same page so split-stream sites mux into full MP4.
     */
    fun pairSplitStreams(streams: List<DetectedStream>): List<DetectedStream> {
        val bestAudio = streams.filter { it.isAudio }
            .maxByOrNull { effectiveStreamSizeBytes(it) }
            ?.url
        val hasVideoStreams = streams.any { !it.isAudio }
        val updated = streams.map { s ->
            if (!s.isAudio && s.audioUrl.isNullOrBlank() && !bestAudio.isNullOrBlank()) {
                s.copy(audioUrl = bestAudio)
            } else s
        }
        // When full video streams exist, keep only meaningful audio options (avoid partial fragment m4a clutter)
        val filtered = if (hasVideoStreams) {
            updated.filter { !it.isAudio || (it.sizeBytes ?: 0L) > 512_000L }
        } else {
            updated
        }
        return sortStreamsBiggestFirst(filtered)
    }

    fun isChunkOrRangeUrl(urlStr: String): Boolean {
        val lower = urlStr.lowercase()
        return "bytestart=" in lower ||
            "byteend=" in lower ||
            Regex("([?&]range=\\d+-|/seg-\\d+|/chunk[-_]\\d+|/frag[-_]\\d+|\\.m4s(\\?|$)|\\.ts(\\?|$))")
                .containsMatchIn(lower)
    }

    /**
     * Strictly extracts an explicit resolution token from a URL/attribute string.
     */
    fun inferHeightFromUrlOrNull(u: String): Int? {
        val pMatch = Regex("(?:^|[^0-9])(2160|1440|1080|720|480|360)p(?![a-z0-9])", RegexOption.IGNORE_CASE).find(u)
        if (pMatch != null) return pMatch.groupValues[1].toIntOrNull()

        val sepMatch = Regex("(?:^|[_/=&.-])(2160|1440|1080|720|480|360)(?=[_/.?&-]|$)").find(u)
        if (sepMatch != null) return sepMatch.groupValues[1].toIntOrNull()

        val uhdToken = Regex("(?:^|[_/=&.-])(4k|2160p?)(?:[_/.?&-]|$)", RegexOption.IGNORE_CASE).find(u)
        if (uhdToken != null) return 2160

        return null
    }

    fun inferHeightFromUrl(u: String): Int = inferHeightFromUrlOrNull(u) ?: 0

    fun inferHeightFromBandwidth(bandwidth: Long?): Int {
        if (bandwidth == null || bandwidth <= 0L) return 0
        return when {
            bandwidth >= 10_000_000L -> 2160
            bandwidth >= 6_000_000L -> 1440
            bandwidth >= 3_000_000L -> 1080
            bandwidth >= 1_400_000L -> 720
            bandwidth >= 650_000L -> 480
            else -> 360
        }
    }

    suspend fun probeVideoDimensions(
        urlStr: String,
        referer: String,
        ua: String
    ): Pair<Int, Double?>? = withTimeoutOrNull(4500L) {
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                val headers = buildMap {
                    put("User-Agent", ua)
                    if (referer.isNotBlank()) put("Referer", referer)
                    val cookies = runCatching { CookieManager.getInstance().getCookie(urlStr) }.getOrNull()
                    if (!cookies.isNullOrBlank()) put("Cookie", cookies)
                }
                retriever.setDataSource(urlStr, headers)
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                val shortSide = when {
                    w > 0 && h > 0 -> snapStandardHeight(minOf(w, h))
                    h > 0 -> snapStandardHeight(h)
                    else -> 0
                }
                if (shortSide > 0 || (durMs != null && durMs > 0L)) {
                    shortSide to durMs?.let { it / 1000.0 }
                } else null
            } catch (_: Exception) {
                null
            } finally {
                runCatching { retriever.release() }
            }
        }
    }

    fun probeStreamSize(urlStr: String, referer: String, ua: String): Long? {
        return runCatching {
            val cookies = runCatching { CookieManager.getInstance().getCookie(urlStr) }.getOrNull()
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                requestMethod = "HEAD"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", ua)
                setRequestProperty("Accept", "*/*")
                setRequestProperty("Accept-Encoding", "identity")
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            }
            val len = conn.contentLengthLong
            conn.disconnect()
            if (len > 1024L) return@runCatching len

            val rConn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", ua)
                setRequestProperty("Accept", "*/*")
                setRequestProperty("Accept-Encoding", "identity")
                setRequestProperty("Range", "bytes=0-0")
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            }
            val cr = rConn.getHeaderField("Content-Range")
            val rLen = rConn.contentLengthLong
            rConn.disconnect()
            val total = cr?.substringAfterLast('/')?.toLongOrNull() ?: rLen.takeIf { it > 1024L }
            if (total != null && total > 1024L) total else null
        }.getOrNull()
    }

    private fun estimateHlsDuration(variantUrl: String, referer: String, ua: String): Double? {
        return runCatching {
            val cookies = runCatching { CookieManager.getInstance().getCookie(variantUrl) }.getOrNull()
            val conn = (URL(variantUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", ua)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            }
            val text = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            var totalSec = 0.0
            Regex("#EXTINF:([0-9.]+)").findAll(text).forEach { m ->
                totalSec += m.groupValues[1].toDoubleOrNull() ?: 0.0
            }
            if (totalSec > 0.5) totalSec else null
        }.getOrNull()
    }

    data class HlsParseBundle(
        val streams: List<DetectedStream>,
        val subtitles: List<WebSubtitleTrack>
    )

    fun parseHlsPlaylistWithSubtitles(masterUrl: String, referer: String, ua: String): HlsParseBundle {
        return runCatching {
            val cookies = runCatching { CookieManager.getInstance().getCookie(masterUrl) }.getOrNull()
            val conn = (URL(masterUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", ua)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            }
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()

            if ("#EXT-X-STREAM-INF" !in body && "#EXTINF:" in body) {
                var sec = 0.0
                Regex("#EXTINF:([0-9.]+)").findAll(body).forEach { sec += it.groupValues[1].toDoubleOrNull() ?: 0.0 }
                val h = inferHeightFromUrlOrNull(masterUrl) ?: 0
                val bw = if (h > 0) fallbackBitrateForHeight(h, false) else null
                val estBytes = if (sec > 1.0 && bw != null) ((bw.toDouble() / 8.0) * sec).toLong() else null
                return@runCatching HlsParseBundle(
                    streams = listOf(
                        DetectedStream(
                            url = masterUrl,
                            label = formatStreamLabel(h, isAudio = false, format = "HLS"),
                            height = h,
                            format = "HLS",
                            sizeBytes = estBytes,
                            bandwidth = bw,
                            durationSec = if (sec > 0) sec else null,
                            isHls = true
                        )
                    ),
                    subtitles = emptyList()
                )
            }

            if ("#EXT-X-STREAM-INF" !in body) return@runCatching HlsParseBundle(emptyList(), emptyList())
            val lines = body.lines().map { it.trim() }
            val result = mutableListOf<DetectedStream>()
            val subtitleList = mutableListOf<WebSubtitleTrack>()
            val baseUri = URL(masterUrl)

            // Parse #EXT-X-MEDIA companion AUDIO groups and SUBTITLES tracks
            val audioGroupUris = mutableMapOf<String, String>()
            var defaultAudioUri: String? = null
            for (line in lines) {
                if (line.startsWith("#EXT-X-MEDIA:")) {
                    val type = Regex("TYPE=([A-Z-]+)", RegexOption.IGNORE_CASE).find(line)?.groupValues?.get(1)?.uppercase()
                    val uri = Regex("URI=\"([^\"]+)\"").find(line)?.groupValues?.get(1)
                    val groupId = Regex("GROUP-ID=\"([^\"]+)\"").find(line)?.groupValues?.get(1).orEmpty()
                    val lang = Regex("LANGUAGE=\"([^\"]+)\"").find(line)?.groupValues?.get(1)
                    val name = Regex("NAME=\"([^\"]+)\"").find(line)?.groupValues?.get(1)
                    val isDefault = line.contains("DEFAULT=YES", ignoreCase = true)
                    if (!uri.isNullOrBlank()) {
                        val absMedia = runCatching { URL(baseUri, uri).toString() }.getOrDefault(uri)
                        if (type == "AUDIO") {
                            if (groupId.isNotEmpty() && (isDefault || groupId !in audioGroupUris)) {
                                audioGroupUris[groupId] = absMedia
                            }
                            if (defaultAudioUri == null || isDefault) defaultAudioUri = absMedia
                        } else if (type == "SUBTITLES" || type == "CLOSED-CAPTIONS") {
                            val (code, niceName) = SubtitleManager.resolveLanguageName(lang ?: name, absMedia)
                            subtitleList.add(WebSubtitleTrack(absMedia, code, niceName, "VTT"))
                        }
                    }
                }
            }

            var sharedDuration: Double? = null

            for (i in lines.indices) {
                if (lines[i].startsWith("#EXT-X-STREAM-INF:")) {
                    val info = lines[i]
                    val next = lines.getOrNull(i + 1) ?: continue
                    if (next.startsWith("#") || next.isBlank()) continue
                    val abs = URL(baseUri, next).toString()

                    val resMatch = Regex("RESOLUTION=(\\d+)x(\\d+)", RegexOption.IGNORE_CASE).find(info)
                    val bw = Regex("(?:AVERAGE-)?BANDWIDTH=(\\d+)", RegexOption.IGNORE_CASE).find(info)?.groupValues?.get(1)?.toLongOrNull()
                    val audioGroup = Regex("AUDIO=\"([^\"]+)\"").find(info)?.groupValues?.get(1).orEmpty()
                    val companionAudio = audioGroupUris[audioGroup] ?: defaultAudioUri

                    val resH = if (resMatch != null) {
                        val rw = resMatch.groupValues[1].toIntOrNull() ?: 0
                        val rh = resMatch.groupValues[2].toIntOrNull() ?: 0
                        snapStandardHeight(if (rw > 0 && rh > 0) minOf(rw, rh) else rh)
                    } else {
                        inferHeightFromUrlOrNull(info)
                            ?: inferHeightFromUrlOrNull(next)
                            ?: inferHeightFromBandwidth(bw)
                    }

                    if (sharedDuration == null) {
                        sharedDuration = estimateHlsDuration(abs, referer, ua)
                    }
                    val dur = sharedDuration
                    val effectiveBw = bw ?: if (resH > 0) fallbackBitrateForHeight(resH, false) else 1_500_000L
                    val estBytes = if (dur != null) ((effectiveBw.toDouble() / 8.0) * dur).toLong() else null

                    result.add(
                        DetectedStream(
                            url = abs,
                            label = formatStreamLabel(resH, isAudio = false, format = "HLS"),
                            height = resH,
                            format = "HLS",
                            sizeBytes = estBytes,
                            bandwidth = bw,
                            durationSec = dur,
                            isHls = true,
                            audioUrl = companionAudio
                        )
                    )
                }
            }
            HlsParseBundle(sortStreamsBiggestFirst(result), subtitleList.distinctBy { it.url })
        }.getOrDefault(HlsParseBundle(emptyList(), emptyList()))
    }

    fun parseHlsPlaylist(masterUrl: String, referer: String, ua: String): List<DetectedStream> =
        parseHlsPlaylistWithSubtitles(masterUrl, referer, ua).streams

    suspend fun detectFromUrl(
        context: Context,
        inputUrl: String,
        preferredMaxHeight: Int = 9999
    ): Pair<String, List<DetectedStream>> = withContext(Dispatchers.IO) {
        withTimeoutOrNull(12_000L) {
            val ua = UserAgentProfile.MOBILE_CHROME.resolveUserAgent(context)
            val results = mutableListOf<DetectedStream>()
            var pageTitle = "Video"

            val headCheck = runCatching {
                val conn = (URL(inputUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("User-Agent", ua)
                    setRequestProperty("Range", "bytes=0-32767")
                }
                val ct = conn.contentType.orEmpty().lowercase()
                val finalUrl = conn.url?.toString() ?: inputUrl
                val cr = conn.getHeaderField("Content-Range")
                val len = cr?.substringAfterLast('/')?.toLongOrNull() ?: conn.contentLengthLong
                val bytes = runCatching { conn.inputStream.readBytes() }.getOrDefault(ByteArray(0))
                val snippet = String(bytes, Charsets.UTF_8)
                conn.disconnect()
                Triple(ct, finalUrl, Pair(len, snippet))
            }.getOrNull()

        if (headCheck != null) {
            val (ct, finalUrl, meta) = headCheck
            val (len, snippet) = meta
            if ("mpegurl" in ct || snippet.trimStart().startsWith("#EXTM3U") || ".m3u8" in finalUrl.lowercase()) {
                val hls = parseHlsPlaylist(finalUrl, inputUrl, ua)
                if (hls.isNotEmpty()) {
                    val capped = if (preferredMaxHeight in 1..4000) {
                        hls.filter { it.height <= preferredMaxHeight || it.isAudio }.ifEmpty { hls }
                    } else hls
                    return@withTimeoutOrNull pageTitle to sortStreamsBiggestFirst(capped)
                }
            }
            if (ct.startsWith("video/") || ct.startsWith("audio/") || ("octet-stream" in ct && len > 64 * 1024L)) {
                val isAudio = ct.startsWith("audio/")
                val dimMeta = if (!isAudio) probeVideoDimensions(finalUrl, inputUrl, ua) else null
                val h = if (isAudio) 0 else (dimMeta?.first?.takeIf { it > 0 } ?: inferHeightFromUrl(finalUrl))
                val fmt = if ("webm" in ct) "WEBM" else if (isAudio) "M4A" else "MP4"
                return@withTimeoutOrNull pageTitle to listOf(
                    DetectedStream(
                        url = finalUrl,
                        label = formatStreamLabel(h, isAudio = isAudio, format = fmt),
                        height = h,
                        format = fmt,
                        sizeBytes = len.takeIf { it > 1024L },
                        durationSec = dimMeta?.second,
                        isAudio = isAudio
                    )
                )
            }
            if ("html" in ct) {
                Regex("<title[^>]*>([^<]+)</title>", RegexOption.IGNORE_CASE).find(snippet)?.let {
                    pageTitle = sanitizeMediaTitle(it.groupValues[1].trim())
                }
                Regex("https?://[^\\s\"'<>\\\\]+\\.(?:m3u8|mpd|mp4|webm|m4a)(?:\\?[^\\s\"'<>\\\\]*)?", RegexOption.IGNORE_CASE)
                    .findAll(snippet)
                    .map { it.value.replace("\\/", "/") }
                    .distinct()
                    .filterNot { isChunkOrRangeUrl(it) }
                    .take(8)
                    .forEach { cand ->
                        val lowerCand = cand.lowercase()
                        if (".m3u8" in lowerCand) {
                            results.addAll(parseHlsPlaylist(cand, finalUrl, ua))
                        } else if (".mpd" in lowerCand) {
                            results.add(
                                DetectedStream(
                                    url = inputUrl,
                                    label = "Video (DASH MP4)",
                                    height = 1080,
                                    format = "MP4",
                                    bandwidth = 4_500_000L
                                )
                            )
                        } else {
                            val isAud = ".m4a" in lowerCand
                            val sz = probeStreamSize(cand, finalUrl, ua)
                            val dimMeta = if (!isAud) probeVideoDimensions(cand, finalUrl, ua) else null
                            val h = if (isAud) 0 else (dimMeta?.first?.takeIf { it > 0 } ?: inferHeightFromUrl(cand))
                            val fmt = if (".webm" in lowerCand) "WEBM" else if (isAud) "M4A" else "MP4"
                            results.add(
                                DetectedStream(
                                    url = cand,
                                    label = formatStreamLabel(h, isAudio = isAud, format = fmt),
                                    height = h,
                                    format = fmt,
                                    sizeBytes = sz,
                                    durationSec = dimMeta?.second,
                                    isAudio = isAud
                                )
                            )
                        }
                    }
            }
        }

        // Extractor resolution detection: pairs split DASH/HLS video+audio automatically via yt-dlp + FFmpeg
        runCatching {
            EngineManager.ensureInitialized(context)
            val req = YoutubeDLRequest(inputUrl).apply {
                addOption("--no-playlist")
                addOption("--no-warnings")
                addOption("--no-check-certificate")
                addOption("--skip-download")
                addOption("--socket-timeout", "10")
                addOption("--user-agent", ua)
            }
            val info = YoutubeDL.getInstance().getInfo(req)
            if (!info.title.isNullOrBlank()) pageTitle = sanitizeMediaTitle(info.title!!)

            val formats = info.formats.orEmpty()
            val durationSec = info.duration.takeIf { it > 0 }?.toDouble()

            val bestAudio = formats
                .filter { (it.vcodec == "none" || it.height <= 0) && it.acodec != "none" && !it.url.isNullOrBlank() }
                .maxByOrNull { it.abr }
            val bestAudioBytes: Long = bestAudio?.let { af ->
                af.fileSize.takeIf { it > 0L }
                    ?: af.fileSizeApproximate.takeIf { it > 0L }
                    ?: if (af.tbr > 0 && durationSec != null) ((af.tbr.toLong() * 1000L / 8L) * durationSec).toLong() else null
            } ?: 0L

            val videoFormats = formats.filter { it.height > 0 && it.vcodec != "none" }
            if (videoFormats.isNotEmpty()) {
                val groupedByHeight = videoFormats.groupBy { f ->
                    val shortSide = if (f.width > 0 && f.height > 0) minOf(f.width, f.height) else f.height
                    snapStandardHeight(shortSide)
                }

                groupedByHeight.entries
                    .filter { (h, _) ->
                        h > 0 && (preferredMaxHeight >= 9999 || preferredMaxHeight == 0 || h <= preferredMaxHeight)
                    }
                    .sortedByDescending { it.key }
                    .forEach { (h, list) ->
                        val chosen = list.maxWithOrNull(
                            compareBy<com.yausername.youtubedl_android.mapper.VideoFormat> { it.acodec != "none" }
                                .thenBy { it.ext == "mp4" }
                                .thenBy { it.fileSize.takeIf { s -> s > 0L } ?: it.fileSizeApproximate }
                                .thenBy { it.tbr }
                        ) ?: return@forEach

                        val videoBytes = chosen.fileSize.takeIf { it > 0L }
                            ?: chosen.fileSizeApproximate.takeIf { it > 0L }
                            ?: if (chosen.tbr > 0 && durationSec != null) ((chosen.tbr.toLong() * 1000L / 8L) * durationSec).toLong() else null

                        val totalBytes = if (videoBytes != null && videoBytes > 0L) {
                            if (chosen.acodec == "none") videoBytes + bestAudioBytes else videoBytes
                        } else null

                        val fmtExt = if (chosen.acodec == "none") "MP4" else (chosen.ext ?: "MP4").uppercase()
                        // Remove redundant raw audio-only HTML probe hits when extractor provides full muxed video
                        results.removeAll { it.isAudio && it.url != inputUrl }
                        results.add(
                            DetectedStream(
                                url = inputUrl,
                                label = formatStreamLabel(h, isAudio = false, format = fmtExt),
                                height = h,
                                format = fmtExt,
                                sizeBytes = totalBytes,
                                bandwidth = if (chosen.tbr > 0) chosen.tbr.toLong() * 1000L else null,
                                durationSec = durationSec,
                                audioUrl = if (chosen.acodec == "none") bestAudio?.url else null
                            )
                        )
                    }

                if (bestAudio != null && preferredMaxHeight == 0) {
                    results.add(
                        DetectedStream(
                            url = inputUrl,
                            label = "Audio Only (M4A)",
                            height = 0,
                            format = "M4A",
                            sizeBytes = bestAudioBytes.takeIf { it > 0L },
                            durationSec = durationSec,
                            isAudio = true
                        )
                    )
                }
            } else {
                val reqFormats = info.requestedFormats.orEmpty()
                val reqHeight = if (reqFormats.isNotEmpty()) {
                    reqFormats.maxOf { it.height }
                } else {
                    info.height
                }
                val reqSize = if (reqFormats.isNotEmpty()) {
                    reqFormats.sumOf { it.fileSize.takeIf { s -> s > 0L } ?: it.fileSizeApproximate.takeIf { s -> s > 0L } ?: 0L }
                        .takeIf { it > 0L }
                } else {
                    info.fileSize.takeIf { it > 0L } ?: info.fileSizeApproximate.takeIf { it > 0L }
                }

                val snappedH = snapStandardHeight(reqHeight)
                if (snappedH > 0 && preferredMaxHeight != 0) {
                    results.add(
                        DetectedStream(
                            url = inputUrl,
                            label = formatStreamLabel(snappedH, isAudio = false, format = "MP4"),
                            height = snappedH,
                            format = "MP4",
                            sizeBytes = reqSize,
                            durationSec = durationSec
                        )
                    )
                } else if (preferredMaxHeight == 0) {
                    results.add(
                        DetectedStream(
                            url = inputUrl,
                            label = "Audio Only (M4A)",
                            height = 0,
                            format = "M4A",
                            sizeBytes = null,
                            durationSec = durationSec,
                            isAudio = true
                        )
                    )
                }
            }
            Unit
        }

            if (results.isEmpty()) {
                val h = if (preferredMaxHeight in 1..4000) preferredMaxHeight else 0
                if (preferredMaxHeight == 0) {
                    results.add(
                        DetectedStream(
                            url = inputUrl,
                            label = "Audio Only (M4A)",
                            height = 0,
                            format = "M4A",
                            isAudio = true
                        )
                    )
                } else {
                    results.add(
                        DetectedStream(
                            url = inputUrl,
                            label = formatStreamLabel(h, isAudio = false, format = "MP4"),
                            height = h,
                            format = "MP4"
                        )
                    )
                }
            }
            pageTitle to pairSplitStreams(results)
        } ?: ("Video" to emptyList())
    }
}
