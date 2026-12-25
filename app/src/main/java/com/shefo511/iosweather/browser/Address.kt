package com.shefo511.iosweather.browser

import java.net.URLEncoder

object Address {
    val engines = linkedMapOf(
        "Google" to "https://www.google.com/search?q=",
        "Bing" to "https://www.bing.com/search?q=",
        "DuckDuckGo" to "https://duckduckgo.com/?q=")

    /** URL to open for typed text; [query] is non-null when it is a search. */
    data class Target(val url: String, val query: String?)

    fun resolve(input: String, engine: String): Target {
        val t = input.trim()
        if (t.startsWith("http://") || t.startsWith("https://")) return Target(t, null)
        val host = t.substringBefore('/').substringBefore(':')
        if (' ' !in t && host.contains('.') && !host.startsWith('.') && !host.endsWith('.'))
            return Target("https://$t", null)
        return Target((engines[engine] ?: engines.getValue("Google")) + URLEncoder.encode(t, "UTF-8"), t)
    }
}
