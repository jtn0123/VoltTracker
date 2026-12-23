package com.volttracker.obdpoc.hub

import android.net.Uri
import com.volttracker.obdpoc.widget.WidgetSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** What the Hub is told about the car, and that nobody else is told anything. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HubStatusTest {
    private val context = RuntimeEnvironment.getApplication()
    private val nowMs = 1_700_000_000_000L

    private fun line(
        soc: Int = 82,
        charging: Boolean = false,
        connected: Boolean = true,
        ageMs: Long = 0L,
    ): HubStatus {
        val state = if (charging) "charging" else "parked"
        return hubStatus(WidgetSnapshot(soc, charging, connected, state, nowMs - ageMs), nowMs, context.resources)
    }

    @Test
    fun aCurrentReadingIsOk() {
        assertEquals(HubStatus("ok", "Battery 82%", nowMs), line())
        assertEquals("Battery 82%, charging", line(charging = true).text)
    }

    @Test
    fun anOldReadingKeepsTheChargeButNotTheCharging() {
        val hour = 3_600_000L
        assertEquals(HubStatus("unknown", "Battery 82%", nowMs - hour), line(charging = true, ageMs = hour))
        assertEquals("Battery 82%", line(charging = true, connected = false).text)
    }

    @Test
    fun noReadingIsSaid() {
        assertEquals(
            HubStatus("unknown", "No charge reading yet", null),
            hubStatus(WidgetSnapshot.EMPTY, nowMs, context.resources),
        )
        assertEquals(HubStatus("unknown", "No charge reading yet", nowMs), line(soc = WidgetSnapshot.UNKNOWN_SOC))
    }

    @Test
    fun onlyTheHubMayReadAndNothingMayWrite() {
        val provider = Robolectric.setupContentProvider(HubStatusProvider::class.java)
        assertThrows(SecurityException::class.java) { provider.query(Uri.EMPTY, null, null, null, null) }
        assertThrows(UnsupportedOperationException::class.java) { provider.insert(Uri.EMPTY, null) }
        assertThrows(UnsupportedOperationException::class.java) { provider.delete(Uri.EMPTY, null, null) }
        assertThrows(UnsupportedOperationException::class.java) { provider.update(Uri.EMPTY, null, null, null) }
    }

    @Test
    fun theHubIsKnownByItsNameAndItsCertificateTogether() {
        val hubKey = "9a3ba1fbd81f962ff3fa5eed02b641f724e8efb9e4b3089aa6cc0077628ebdb5"
        assertTrue(HubApp.isHub("com.jtn.hub") { name, key -> name == "com.jtn.hub" && key.toHexString() == hubKey })
        assertFalse(HubApp.isHub("com.jtn.hub") { _, _ -> false })
        assertFalse(HubApp.isHub("com.example.other") { _, _ -> true })
        assertFalse(HubApp.isHub(null) { _, _ -> true })
    }

    @Test
    @Config(sdk = [27])
    fun phonesThatCannotCheckTheCertificateRefuse() {
        assertFalse(HubApp.isHub(context.packageManager, "com.jtn.hub"))
    }
}
