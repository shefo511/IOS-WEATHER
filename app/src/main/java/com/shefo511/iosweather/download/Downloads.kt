package com.shefo511.iosweather.download

import android.content.Context
import android.content.Intent
import android.webkit.CookieManager
import com.shefo511.iosweather.browser.VaultStore
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/** Download list kept in the vault folder; order is the order of adding. */
object Downloads {
    const val FILE = "downloads.dat"

    /** id -> (bytes done, total or -1) for downloads running now. */
    val progress = ConcurrentHashMap<String, Pair<Long, Long>>()
    val stop = ConcurrentHashMap.newKeySet<String>()
    @Volatile var update: Pair<Long, Long>? = null
    @Volatile var updateStatus: String? = null

    @Synchronized fun list() = VaultStore.list(FILE)

    @Synchronized fun edit(id: String, change: (JSONObject) -> Unit) {
        val all = VaultStore.list(FILE)
        all.firstOrNull { it.optString("id") == id }?.let(change)
        VaultStore.save(FILE, all)
    }

    @Synchronized fun add(c: Context, url: String, name: String, mime: String, agent: String, referer: String, hls: Boolean = false) {
        val id = System.currentTimeMillis().toString()
        val item = JSONObject().put("id", id).put("url", url).put("name", name).put("mime", mime)
            .put("agent", agent).put("referer", referer).put("state", "running").put("hls", hls)
        VaultStore.save(FILE, VaultStore.list(FILE) + item)
        start(c, id)
    }

    @Synchronized fun remove(id: String) {
        stop.add(id)
        VaultStore.save(FILE, VaultStore.list(FILE).filter { it.optString("id") != id })
        VaultStore.media(id).delete()
    }

    fun start(c: Context, id: String) {
        stop.remove(id)
        edit(id) { it.put("state", "running") }
        c.startForegroundService(Intent(c, DownloadService::class.java).putExtra("id", id))
    }

    fun cookie(url: String): String? = runCatching { CookieManager.getInstance().getCookie(url) }.getOrNull()

    fun size(bytes: Long) = "%.1f MB".format(java.util.Locale.US, bytes / 1048576.0)
}
