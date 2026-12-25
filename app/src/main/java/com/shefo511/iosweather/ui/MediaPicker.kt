package com.shefo511.iosweather.ui

import android.app.Activity
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.view.Gravity
import android.widget.*
import com.shefo511.iosweather.download.Downloads
import com.shefo511.iosweather.download.Hls
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Lists media found on a page with size and a frame; very small files (usually ads) are hidden. */
class MediaPicker(
    private val a: Activity, private val agent: String, private val page: String,
    private val pageTitle: String, private val poster: Bitmap?,
) {
    private val pool = Executors.newFixedThreadPool(2)

    private fun headers(url: String) = HashMap<String, String>().apply {
        put("User-Agent", agent)
        put("Referer", page)
        Downloads.cookie(url)?.let { put("Cookie", it) }
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).also { c ->
        c.connectTimeout = 10000
        c.readTimeout = 10000
        headers(url).forEach { c.setRequestProperty(it.key, it.value) }
    }

    fun show(links: List<String>) {
        val panel = Panel(a, if (links.isEmpty()) "No video found" else "Videos", listOf(
            Ios.Item("Downloads") { a.startActivity(android.content.Intent(a, DownloadsActivity::class.java)) })).show()
        if (links.isEmpty()) panel.body.addView(GlassUi.text(a,
            "Start playing the video, then tap download again. Protected streams cannot be saved.", 15f, GlassUi.MUTED))
        links.take(30).forEach { url ->
            val row = LinearLayout(a).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = Ios.round(context, Ios.SURFACE, 16)
                setPadding(a.dp(10), a.dp(10), a.dp(10), a.dp(10))
            }
            val image = ImageView(a).apply {
                setImageDrawable(Ios.Icon("play", Ios.BLUE))
                poster?.let { setImageBitmap(it) }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            row.addView(image, LinearLayout.LayoutParams(a.dp(96), a.dp(60)))
            val name = Uri.parse(url).lastPathSegment ?: "video"
            val text = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(a.dp(12), 0, 0, 0) }
            text.addView(GlassUi.text(a, name, 14f).apply { maxLines = 2 })
            val info = GlassUi.text(a, "Checking size…", 13f, GlassUi.MUTED)
            text.addView(info)
            row.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            GlassUi.add(panel.body, row, 8)
            pool.execute { inspect(url, row, image, info, panel) }
        }
    }

    private fun inspect(url: String, row: LinearLayout, image: ImageView, info: TextView, panel: Panel) {
        var label = "Size unknown"
        var action: (() -> Unit)? = null
        var tiny = false
        val title = pageTitle.ifEmpty { "video" }.take(80).replace('/', ' ')
        fun add(link: String, ext: String, mime: String, hls: Boolean) {
            panel.dismiss()
            Downloads.add(a.applicationContext, link, "$title.$ext", mime, agent, page, hls)
            Toast.makeText(a, "Added to Downloads", Toast.LENGTH_SHORT).show()
        }
        try {
            if (".m3u8" in url) {
                val text = open(url).inputStream.bufferedReader().use { it.readText() }
                val variants = Hls.variants(url, text)
                val first = variants.firstOrNull()?.url ?: url
                val media = Hls.media(first, if (first == url) text else open(first).inputStream.bufferedReader().use { it.readText() })
                if (media == null) label = "Protected or unsupported stream"
                else {
                    val choices = variants.ifEmpty { listOf(Hls.Variant(url, "Stream", 0)) }
                    fun estimate(v: Hls.Variant) =
                        if (v.bandwidth > 0) "≈ " + Downloads.size((v.bandwidth / 8 * media.seconds).toLong()) else ""
                    label = "${(media.seconds / 60).toInt()} min · ${estimate(choices.first())}"
                    action = {
                        Ios.sheet(a, "Quality", choices.map { v ->
                            Ios.Item("${v.label}  ${estimate(v)}") { add(v.url, "ts", "video/mp2t", true) }
                        })
                    }
                }
            } else {
                val conn = open(url)
                conn.setRequestProperty("Range", "bytes=0-0")
                val code = conn.responseCode
                val size = if (code == 206) conn.getHeaderField("Content-Range")?.substringAfter('/')?.toLongOrNull()
                    else conn.contentLengthLong.takeIf { it > 0 }
                val type = conn.contentType.orEmpty().substringBefore(';')
                conn.disconnect()
                tiny = size != null && size < 700_000
                if (size != null) label = Downloads.size(size)
                if (code in 200..206 && !type.startsWith("text")) {
                    val mime = if (type.startsWith("video") || type.startsWith("audio")) type else "video/mp4"
                    val ext = url.substringBefore('?').substringAfterLast('.', "mp4").takeIf { it.length <= 4 } ?: "mp4"
                    action = { add(url, ext, mime, false) }
                } else label = "Not available"
            }
        } catch (_: Exception) {
            label = "Not available"
        }
        a.runOnUiThread {
            if (tiny) row.visibility = android.view.View.GONE
            info.text = label
            action?.let { run -> row.setOnClickListener { run() }; Ios.press(row) }
        }
        if (!tiny && action != null && ".m3u8" !in url) runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(url, headers(url))
            val frame = retriever.getScaledFrameAtTime(3_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 320, 200)
            retriever.release()
            if (frame != null) a.runOnUiThread { image.setImageBitmap(frame) }
        }
    }
}
