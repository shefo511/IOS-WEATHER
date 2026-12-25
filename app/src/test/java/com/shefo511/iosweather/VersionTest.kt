package com.shefo511.iosweather
import org.junit.Assert.assertEquals
import org.junit.Test
class VersionTest {
    @Test fun firstDevelopmentVersionIsStable() {
        assertEquals("0.1.0", BuildConfig.VERSION_NAME)
        assertEquals(1, BuildConfig.VERSION_CODE)
    }
}
