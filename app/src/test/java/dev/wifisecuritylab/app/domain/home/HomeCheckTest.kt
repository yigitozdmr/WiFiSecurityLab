package dev.wifisecuritylab.app.domain.home

import dev.wifisecuritylab.app.domain.home.HomeIssue.*
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.overview.DemoCatalog
import org.junit.Assert.*
import org.junit.Test

class HomeCheckTest {
    private val home = AccessPoint("Home", Protocol.WPA3, 5180, -48, "02:00:00:00:00:0a")

    private fun check(point: AccessPoint, vararg others: AccessPoint) =
        checkHome(point, listOf(point) + others)

    @Test fun connectionRequiresAMatchingFreshAccessPoint() {
        val points = listOf(home.copy(bssid = null), home)
        assertEquals(Connection.Known(home), connectionOf("02:00:00:00:00:0A", points))
        assertEquals(Connection.Unverified, connectionOf("02:00:00:00:00:00", points))
        assertEquals(Connection.Unverified, connectionOf(home.bssid, emptyList()))
        assertEquals(Connection.None, connectionOf(null, points))
        assertEquals(Connection.None, connectionOf("00:00:00:00:00:00", points))
    }

    @Test fun everyProtocolHasAVerdict() {
        val expected = mapOf(
            Protocol.OPEN to Verdict.ACTION,
            Protocol.WEP to Verdict.ACTION,
            Protocol.WPA to Verdict.ACTION,
            Protocol.WPA2 to Verdict.IMPROVE,
            Protocol.MIXED to Verdict.GOOD,
            Protocol.WPA3 to Verdict.GOOD,
            Protocol.OWE to Verdict.UNCLEAR,
            Protocol.OWE_TRANSITION to Verdict.UNCLEAR,
            Protocol.ENTERPRISE to Verdict.UNCLEAR,
            Protocol.UNKNOWN to Verdict.UNCLEAR,
        )
        assertEquals(Protocol.entries.toSet(), expected.keys)
        expected.forEach { (protocol, verdict) ->
            assertEquals(protocol.name, verdict, check(home.copy(protocol = protocol)).verdict)
        }
    }

    @Test fun legacyAndWpsAreReadFromAdvertisedCapabilities() {
        val caps = "[WPA-PSK-TKIP][WPA2-PSK-CCMP][ESS][WPS]"
        val result = check(home.copy(protocol = classify(caps), legacy = legacyOptions(caps),
            wps = advertisesWps(caps)))
        assertEquals(listOf(OLD_ENCRYPTION, WPS), result.issues)
        assertEquals(2, result.urgent)
        assertFalse(advertisesWps("[WPA2-PSK-CCMP][ESS]"))
    }

    @Test fun weakBandWithTheSameNameAffectsTheWholeNetwork() {
        val weak = home.copy(protocol = Protocol.WPA2, frequency = 2412, wps = true, bssid = null)
        val result = check(home, weak)
        assertEquals(2, result.broadcasts)
        assertEquals(listOf(WPS, NO_WPA3), result.issues)
        assertEquals(1, result.urgent)
    }

    @Test fun neighboursAndHiddenNamesAreNotGrouped() {
        val weak = home.copy(name = "Neighbour", protocol = Protocol.WEP, wps = true)
        assertTrue(check(home, weak).issues.isEmpty())
        val hidden = home.copy(name = "")
        val result = check(hidden, weak.copy(name = ""))
        assertEquals(1, result.broadcasts)
        assertTrue(result.issues.isEmpty())
    }

    @Test fun openTwinIsReportedFromEitherSide() {
        val open = home.copy(protocol = Protocol.OPEN, bssid = null)
        assertEquals(listOf(OPEN_TWIN), check(home, open).issues)
        assertEquals(listOf(OPEN, OPEN_TWIN), check(open, home).issues)
        assertEquals(listOf(OPEN_TWIN), check(home.copy(protocol = Protocol.ENTERPRISE), open).issues)
        // An open network with several access points, or with an OWE pair, has no protected twin.
        assertEquals(listOf(OPEN), check(open, open.copy(frequency = 2412)).issues)
        assertTrue(check(home.copy(protocol = Protocol.OWE), open).issues.isEmpty())
    }

    @Test fun exampleNetworkShowsProblemsToFix() {
        val overview = DemoCatalog().overview
        val point = (overview.connection as Connection.Known).point
        assertTrue(overview.networks.any { it === point })
        assertEquals(listOf(OLD_ENCRYPTION, WPS), checkHome(point, overview.networks).issues)
    }
}
