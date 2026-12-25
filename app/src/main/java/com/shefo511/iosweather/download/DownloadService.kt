package com.shefo511.iosweather.download

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.content.FileProvider
import com.shefo511.iosweather.browser.VaultStore
import com.shefo511.iosweather.update.Updater
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/** Keeps downloads and app updates running outside the app. Notifications never show file names. */
class DownloadService : Service() {
    private var active = 0
    private val handler = Handler(Looper.getMainLooper())
    private val manager by lazy { getSystemService(NotificationManager::class.java) }
    private val tick = object : Runnable {
        override fun run() {
            manager.notify(1, status())
            handler.postDelayed(this, 1000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        manager.createNotificationChannel(NotificationChannel("sync", "Updates", NotificationManager.IMPORTANCE_LOW))
    }

    private fun builder() = Notification.Builder(this, "sync").setSmallIcon(android.R.drawable.stat_sys_download)

    private fun status(): Notification {
        val all = Downloads.progress.values.toList() + listOfNotNull(Downloads.update)
        val done = all.sumOf { it.first }
        val total = all.sumOf { maxOf(it.second, 0L) }
        val known = total > 0 && all.all { it.second > 0 }
        val percent = if (known) (done * 100 / total).toInt() else 0
        val text = if (known) "${Downloads.size(done)} / ${Downloads.size(total)}  ($percent%)" else Downloads.size(done)
        return builder().setContentTitle("Updating weather data").setContentText(text)
            .setProgress(100, percent, !known).setOnlyAlertOnce(true).setOngoing(true).build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, status(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        handler.removeCallbacks(tick)
        handler.post(tick)
        val id = intent?.getStringExtra("id")
        val updateUrl = intent?.getStringExtra("update")
        when {
            updateUrl != null && Downloads.update == null -> work { update(updateUrl, intent.getStringExtra("digest").orEmpty()) }
            id != null && !Downloads.progress.containsKey(id) -> {
                Downloads.progress[id] = 0L to -1L
                work { file(id) }
            }
            else -> finishIfIdle()
        }
        return START_NOT_STICKY
    }

    private fun work(job: () -> Unit) {
        active++
        thread { job(); handler.post { active--; finishIfIdle() } }
    }

    private fun finishIfIdle() {
        if (active > 0) return
        handler.removeCallbacks(tick)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun file(id: String) {
        try {
            val item = Downloads.list().firstOrNull { it.optString("id") == id } ?: return
            val target = VaultStore.media(id)
            if (item.optBoolean("hls")) { stream(id, item, target); return }
            var have = target.length()
            val url = item.getString("url")
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.setRequestProperty("User-Agent", item.optString("agent"))
            conn.setRequestProperty("Accept-Encoding", "identity")
            item.optString("referer").takeIf { it.isNotEmpty() }?.let { conn.setRequestProperty("Referer", it) }
            Downloads.cookie(url)?.let { conn.setRequestProperty("Cookie", it) }
            if (have > 0) conn.setRequestProperty("Range", "bytes=$have-")
            val code = conn.responseCode
            check(code == 200 || code == 206) { "HTTP $code" }
            if (code == 200) have = 0
            val total = if (conn.contentLengthLong >= 0) have + conn.contentLengthLong else -1L
            conn.inputStream.use { input ->
                FileOutputStream(target, have > 0).use { out ->
                    val buffer = ByteArray(65536)
                    while (id !in Downloads.stop) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        have += n
                        Downloads.progress[id] = have to total
                    }
                }
            }
            val complete = id !in Downloads.stop && (total < 0 || have >= total)
            Downloads.edit(id) { it.put("state", if (complete) "done" else "paused").put("total", total) }
        } catch (_: Exception) {
            Downloads.edit(id) { it.put("state", "failed") }
        } finally {
            Downloads.progress.remove(id)
        }
    }

    /** Appends stream segments; resumes from the last complete one. */
    private fun stream(id: String, item: org.json.JSONObject, target: File) {
        fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).also { c ->
            c.connectTimeout = 15000
            c.readTimeout = 30000
            c.setRequestProperty("User-Agent", item.optString("agent"))
            c.setRequestProperty("Referer", item.optString("referer"))
            Downloads.cookie(url)?.let { c.setRequestProperty("Cookie", it) }
            check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
        }
        val url = item.getString("url")
        val media = checkNotNull(Hls.media(url, open(url).inputStream.bufferedReader().use { it.readText() }))
        var part = item.optInt("part")
        var offset = item.optLong("offset")
        java.io.RandomAccessFile(target, "rw").use { out ->
            out.setLength(offset)
            out.seek(offset)
            while (part < media.parts.size && id !in Downloads.stop) {
                open(media.parts[part]).inputStream.use { it.copyTo(object : java.io.OutputStream() {
                    override fun write(b: Int) = out.write(b)
                    override fun write(b: ByteArray, off: Int, len: Int) = out.write(b, off, len)
                }) }
                part++
                offset = out.filePointer
                Downloads.progress[id] = offset to offset / part * media.parts.size
                Downloads.edit(id) { it.put("part", part).put("offset", offset) }
            }
        }
        Downloads.edit(id) { it.put("state", if (part >= media.parts.size) "done" else "paused") }
    }

    private fun update(url: String, digest: String) {
        Downloads.update = 0L to -1L
        Downloads.updateStatus = null
        try {
            val apk: File = Updater.download(applicationContext, url, digest) { done, total -> Downloads.update = done to total }
            val uri = FileProvider.getUriForFile(this, "$packageName.files", apk)
            val install = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            val tap = PendingIntent.getActivity(this, 0, install, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            manager.notify(2, builder().setContentTitle("Update ready").setContentText("Tap to install")
                .setContentIntent(tap).setAutoCancel(true).build())
            Downloads.updateStatus = "ready"
        } catch (e: Exception) {
            Downloads.updateStatus = e.message ?: "Download failed."
        } finally {
            Downloads.update = null
        }
    }
}
