package com.shefo511.iosweather.security

object Throttle {
    fun delayMs(fails: Int): Long =
        if (fails < 5) 0L else minOf(30_000L shl minOf(fails - 5, 7), 3_600_000L)
}
