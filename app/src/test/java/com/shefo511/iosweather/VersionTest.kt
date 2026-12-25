package com.shefo511.iosweather

import com.shefo511.iosweather.security.Throttle
import com.shefo511.iosweather.update.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {
    @Test fun onlyNewerVersionsAreUpdates() {
        assertTrue(Updater.isNewer("v0.10.0", "0.2.0"))
        assertFalse(Updater.isNewer("v0.2.0", "0.2.0"))
        assertFalse(Updater.isNewer("v0.1.0", "0.2.0"))
    }

    @Test fun lockoutStartsAtFiveFailuresAndIsCapped() {
        assertEquals(0L, Throttle.delayMs(4))
        assertEquals(30_000L, Throttle.delayMs(5))
        assertEquals(3_600_000L, Throttle.delayMs(100))
    }
}
