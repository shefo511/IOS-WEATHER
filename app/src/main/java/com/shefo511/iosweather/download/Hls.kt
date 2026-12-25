package com.shefo511.iosweather.download

import java.net.URL

/** Plain (unencrypted) HLS only. Encrypted or protected streams are refused. */
object Hls {
    data class Variant(val url: String, val label: String, val bandwidth: Long)
    data class Media(val parts: List<String>, val seconds: Double)

    fun resolve(base: String, ref: String) = URL(URL(base), ref).toString()

    fun variants(base: String, text: String): List<Variant> {
        // Separate audio renditions would give a silent file.
        if (text.lineSequence().any { it.startsWith("#EXT-X-MEDIA:") && "TYPE=AUDIO" in it && "URI=" in it }) return emptyList()
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return lines.indices.filter { lines[it].startsWith("#EXT-X-STREAM-INF") && it + 1 < lines.size }.map { i ->
            val bandwidth = Regex("[:,]BANDWIDTH=(\\d+)").find(lines[i])?.groupValues?.get(1)?.toLong() ?: 0L
            val height = Regex("RESOLUTION=\\d+x(\\d+)").find(lines[i])?.groupValues?.get(1)
            Variant(resolve(base, lines[i + 1]), height?.let { "${it}p" } ?: "${bandwidth / 1000} kbps", bandwidth)
        }.sortedByDescending { it.bandwidth }
    }

    /** Null when the playlist is live, encrypted or uses byte ranges. */
    fun media(base: String, text: String): Media? {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val protected = lines.any {
            (it.startsWith("#EXT-X-KEY") && "METHOD=NONE" !in it) || it.startsWith("#EXT-X-BYTERANGE")
        }
        if (protected || "#EXT-X-ENDLIST" !in lines) return null
        val parts = mutableListOf<String>()
        var seconds = 0.0
        lines.forEach {
            when {
                it.startsWith("#EXT-X-MAP") -> Regex("URI=\"([^\"]+)\"").find(it)?.let { m -> parts.add(resolve(base, m.groupValues[1])) }
                it.startsWith("#EXTINF:") -> seconds += it.substringAfter(':').substringBefore(',').toDoubleOrNull() ?: 0.0
                !it.startsWith("#") -> parts.add(resolve(base, it))
            }
        }
        return if (parts.isEmpty()) null else Media(parts, seconds)
    }
}
