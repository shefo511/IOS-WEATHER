package com.shefo511.iosweather

import com.shefo511.iosweather.download.Hls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HlsTest {
    private val base = "https://x.org/v/index.m3u8"

    @Test fun plainPlaylist() {
        val media = Hls.media(base, "#EXTM3U\n#EXTINF:4.0,\na.ts\n#EXTINF:2.0,\nb.ts\n#EXT-X-ENDLIST")!!
        assertEquals("https://x.org/v/a.ts", media.parts.first())
        assertEquals(6.0, media.seconds, 0.01)
    }

    @Test fun encryptedIsRefused() {
        assertNull(Hls.media(base, "#EXT-X-KEY:METHOD=AES-128,URI=\"k\"\n#EXTINF:4,\na.ts\n#EXT-X-ENDLIST"))
    }
}
