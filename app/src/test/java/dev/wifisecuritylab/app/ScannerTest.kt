package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.domain.wifi.*
import org.junit.Assert.*
import org.junit.Test

class ScannerTest {
    @Test fun channelsCoverSpecialFrequenciesAndRejectInvalidValues() {
        val cases = mapOf(2412 to 1, 2484 to 14, 5180 to 36, 5935 to 2, 5955 to 1, 7115 to 233)
        cases.forEach { (frequency, expected) -> assertEquals(expected, channelOf(frequency)) }
        assertNull(channelOf(2413))
        assertNull(channelOf(0))
    }

    @Test fun channelCountsUseBandAndDoNotMergeIdenticalNames() {
        val first = AccessPoint("Lab", Protocol.OPEN, 2412, -40)
        val summary = Overview(listOf(first, first.copy(dbm = -60), first.copy(frequency = 5955)))
        assertEquals(2, summary.channels.size)
        assertEquals(2, summary.channels.first().value)
        assertEquals(Band.LOW to 1, summary.channels.first().key)
    }

    @Test fun unknownSecurityIsNotOpen() {
        assertEquals(Protocol.UNKNOWN, classify(""))
        assertEquals(Protocol.UNKNOWN, classify("[RSN][ESS]"))
        assertEquals(Protocol.OPEN, classify("[ESS]"))
        assertEquals(Protocol.OPEN, classify("[ESS][WPS]"))
        assertEquals(Protocol.OPEN, classify("[WPS][ESS]"))
        assertEquals(Protocol.OWE_TRANSITION, classify("[OWE_TRANSITION][ESS]", open = true))
        assertEquals(Protocol.ENTERPRISE, classify("[WPA2-EAP-CCMP]"))
    }

    @Test fun securityDistinguishesTransitionAndPersonalModes() {
        assertEquals(Protocol.WPA2, classify("[WPA2-PSK-CCMP][ESS]"))
        assertEquals(Protocol.WPA3, classify("[RSN-SAE-CCMP]"))
        assertEquals(Protocol.MIXED, classify("[RSN-PSK+SAE-CCMP]"))
        assertEquals(Protocol.MIXED, classify("", sae = true, psk = true))
    }

    @Test fun limiterUsesRollingWindow() {
        val quota = ScanQuota()
        repeat(4) { assertNull(quota.acquire(it * 1000L)) }
        assertEquals(120000L, quota.acquire(119999))
        assertNull(quota.acquire(120000))
        assertEquals(121000L, quota.acquire(120001))
    }

    @Test fun failuresPreserveOnlyPreviousResultsAndPermissionLossClearsThem() {
        val data = Overview(listOf(AccessPoint("Lab", Protocol.OPEN, 2412, -44)))
        val state = ScanState(ScanStatus.FRESH, data, refreshedAtMs = 1000)
        listOf(ScanStatus.REJECTED, ScanStatus.TIMEOUT, ScanStatus.STALE).forEach {
            assertEquals(state.copy(status = it), state.failure(it))
        }
        assertEquals(ScanState(ScanStatus.DENIED), state.failure(ScanStatus.DENIED))
    }
}
