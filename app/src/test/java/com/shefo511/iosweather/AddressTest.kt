package com.shefo511.iosweather

import com.shefo511.iosweather.browser.Address
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AddressTest {
    @Test fun urlsAndSearches() {
        assertEquals("https://example.com/a", Address.resolve("example.com/a", "Google").url)
        assertNull(Address.resolve("https://x.org", "Google").query)
        assertEquals("cats and dogs", Address.resolve("cats and dogs", "Bing").query)
        assertEquals("hello", Address.resolve("hello", "DuckDuckGo").query)
    }
}
