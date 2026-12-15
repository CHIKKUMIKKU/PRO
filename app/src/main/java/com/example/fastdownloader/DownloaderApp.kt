package com.example.fastdownloader

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

object EngineManager {
    private val lock = Any()
    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(lock) {
            if (initialized) return
            val appCtx = context.applicationContext
            YoutubeDL.getInstance().init(appCtx)
            FFmpeg.getInstance().init(appCtx)
            Aria2c.getInstance().init(appCtx)
            initialized = true
        }
    }

    fun updateExtractor(context: Context): String {
        ensureInitialized(context)
        synchronized(lock) {
            val status = YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext)?.name
            return if (status == "DONE") "yt-dlp updated to latest" else "Engine already up to date"
        }
    }
}

class DownloaderApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleCleanupWorker()
        appScope.launch { runCatching { AdBlock.load(this@DownloaderApp) } }
        appScope.launch {
            try {
                EngineManager.ensureInitialized(this@DownloaderApp)
                runCatching { EngineManager.updateExtractor(this@DownloaderApp) }
                Log.d("SnaglyApp", "Media engine initialized")
            } catch (e: Exception) {
                Log.e("SnaglyApp", "Engine init failed", e)
            }
        }
    }

    private fun scheduleCleanupWorker() {
        runCatching {
            val req = PeriodicWorkRequestBuilder<CleanupWorker>(6, TimeUnit.HOURS).build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "snagly_cleanup_worker",
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "download_channel",
                "Snagly Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows background video detection and download progress"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
