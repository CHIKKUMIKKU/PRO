# Snagly Browser — Android APK Repository (v4.3.1)

Built with **Kotlin**, **Jetpack Compose**, **Media3 (ExoPlayer & MediaSession)**, **AndroidX WebKit**, **NanoHTTPD**, **ZXing**, **yt-dlp**, **FFmpeg**, and **aria2c**.

## What's New in v4.3.1
- **Fullscreen fixes**: Player and in-page (web) video fullscreen now hide the status bar + navigation bar completely, use the notch area, keep the screen on, auto-rotate to match the video, and re-hide the bars after rotation/dialogs.
- **Smooth TS / HLS playback**: ffmpeg is now launched with the correct `LD_LIBRARY_PATH` (it previously failed silently, leaving raw `.ts` files). HLS downloads are remuxed to MP4 with regenerated timestamps, ffmpeg output is drained (no more hangs / half-written files) and success is judged by exit code. The player also got MPEG-TS extractor flags, decoder fallback and a larger buffer so existing `.ts` files stop stuttering.

## What's New in v4.3.0
- **Browser-Internal Downloads Only (Until Moved)**: Downloaded videos remain inside Snagly's private browser library/vault directories hidden from system Gallery/Files (`.nomedia`) unless you explicitly choose **Move to System Files** from the overflow menu or action icon.
- **Clean Downloads Tab**: Removed `All`, `Active`, `Saved`, and `Stopped` filter chips so downloads appear in a direct, uncluttered list.
- **Redesigned Home & Multi-Engine Search**: Positioned the **Snagly** header and search pill slightly above vertical center on the start page with an integrated **Incognito Eye** toggle on the far left and a clickable **Search Engine Picker** (**Google**, **Bing**, **DuckDuckGo**, **Baidu**, **Yahoo**). Hid the top URL bar on the Home screen and placed the active search engine badge directly left of the Ad-Blocker shield when browsing webpages.
- **Clean Home ↔ Webpage Navigation**: Cleared stale tab WebView history when returning Home and opening new URLs/searches so previous webpages never flash or leak into Back history.
- **True Immersive Fullscreen Player**: Replaced dialog-based player insets with a full-bleed root overlay, completely hiding the system notification/navigation bars while rendering a crisp transparent **Time & Battery %** indicator directly over the video canvas.

## Previous v4.2.0 Refinements
- Dynamic `N Tabs` switcher with **Close All**, slimmer top/bottom bars, +1–2sp font scaling, **Private** terminology, Next/Previous playlist playback, single Rotate button, Save Location & Folder Picker, lifecycle-bound 12s video scan, permanent delete tombstones, and Chrome stealth with Ad Blocker intact.

## Core Capabilities
- **True Resume & Auto-Resume**: Per-download SHA-1 work directories (`work_<sha1>`), 4-thread chunker state checkpointing (`.state`), HLS segment skipping (`.seg`), yt-dlp `--continue`, `NetworkType.CONNECTED` WorkManager constraints with exponential backoff retry on connection drops, duplicate-job protection, and automatic 7-day partial cache pruning.
- **Gallery-Hidden Private Vault**: Saves private downloads directly inside app-private storage (`/vault/` with `.nomedia`), excludes vault files from Android Auto-Backup, provides verified copy-before-delete locking and one-tap migration for older private files, exposes files safely for sharing via `FileProvider`, and includes optional `FLAG_SECURE` Recents/Screenshot protection plus foreground **Shake to Hide (Private)**.
- **QR "Share to Phone"**: Built-in `LocalShareServer` (NanoHTTPD with HTTP `Range` 206 support) inside a foreground `ShareService`, paired with a pure black-on-white ZXing QR sheet, automatic screen brightness boost, LAN/Hotspot IPv4 detection, and live transfer percentage.
- **Background Audio & Subtitles**: `PlaybackService` (`MediaSessionService`) with `-10s` / `+10s` custom media controls, per-stream `Referer`/`User-Agent` headers, hold-to-2x speed, `-0.5s` / `+0.5s` subtitle sync, and optional 24h watched auto-cleanup with per-video `Keep` pinning.

## Build the APK

### Option 1: GitHub Actions (No Android Studio Needed)
1. Push `Snagly-Android-Repo.zip` + `.github/workflows/build-apk.yml` (or extract `final-apk-repo.zip`) to your GitHub repo (`main` or `master`).
2. Open **Actions** -> **Build Android Debug APK** -> **Run workflow**.
3. Download the compiled `app-debug.apk` from **Artifacts** (`Snagly-APKs`) or **Releases**.

### Option 2: Android Studio
1. Open this folder in **Android Studio** (Jellyfish / Koala or newer) with JDK 17.
2. Let Gradle sync, then choose **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
