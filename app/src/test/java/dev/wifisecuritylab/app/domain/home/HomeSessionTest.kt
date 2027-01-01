package dev.wifisecuritylab.app.domain.home

import dev.wifisecuritylab.app.domain.home.HomeIssue.*
import dev.wifisecuritylab.app.domain.wifi.*
import org.junit.Assert.*
import org.junit.Test

class HomeSessionTest {
    private val weak = AccessPoint("Home", Protocol.WPA2, 2412, -50, "02:00:00:00:00:0a",
        legacy = setOf(LegacyOption.TKIP), wps = true)
    private val strong = weak.copy(protocol = Protocol.MIXED, legacy = emptySet(), wps = false)

    private fun scan(point: AccessPoint, vararg others: AccessPoint) =
        Overview(listOf(point) + others, Connection.Known(point))

    @Test fun fixedIssuesAccumulateAcrossChecks() {
        val first = HomeSession().after(scan(weak)).copy(owned = true)
        assertTrue(first.fixed.isEmpty())
        assertFalse(first.unchanged)
        val second = first.after(scan(weak.copy(wps = false)))
        assertEquals(listOf(WPS), second.fixed)
        val third = second.after(scan(strong))
        assertEquals(listOf(OLD_ENCRYPTION, WPS), third.fixed)
        assertEquals(true, third.owned)
        assertEquals(3, third.checks)
    }

    @Test fun unchangedResultIsReportedOnlyAfterARepeatedCheck() {
        val first = HomeSession().after(scan(weak))
        assertTrue(first.after(scan(weak)).unchanged)
        val clean = HomeSession().after(scan(strong)).after(scan(strong))
        assertFalse(clean.unchanged)
    }

    @Test fun missingBandIsNotReportedAsFixed() {
        val other = strong.copy(frequency = 5180, bssid = "02:00:00:00:00:0b")
        val both = HomeSession().after(scan(other, weak))
        val partial = both.after(scan(other))
        assertTrue(partial.incomplete)
        assertTrue(partial.fixed.isEmpty())
        assertFalse(partial.unchanged)
        val complete = partial.after(scan(other, strong))
        assertFalse(complete.incomplete)
        assertEquals(listOf(OLD_ENCRYPTION, WPS), complete.fixed)
    }

    @Test fun lostConnectionKeepsTheSession() {
        val session = HomeSession().after(scan(weak)).copy(owned = true)
        listOf(Connection.None, Connection.Unverified).forEach {
            assertEquals(session, session.after(Overview(listOf(weak), it)))
        }
    }

    @Test fun anotherNetworkStartsWithoutAnAnswer() {
        val session = HomeSession().after(scan(weak)).copy(owned = true)
        val next = session.after(scan(strong.copy(name = "Cafe", bssid = "02:00:00:00:00:0c")))
        assertNull(next.owned)
        assertEquals(1, next.checks)
        assertTrue(next.fixed.isEmpty())
        val hidden = strong.copy(name = "", bssid = null)
        assertNull(HomeSession().after(scan(hidden)).copy(owned = true).after(scan(hidden)).owned)
    }

    @Test fun renamedNetworkIsRecognizedByItsAccessPoint() {
        val session = HomeSession().after(scan(weak)).copy(owned = true)
        val renamed = session.after(scan(strong.copy(name = "New", bssid = "02:00:00:00:00:0A")))
        assertEquals(true, renamed.owned)
        assertEquals(listOf(OLD_ENCRYPTION, WPS), renamed.fixed)
    }

    @Test fun onlyPrivateGatewaysAreOffered() {
        fun address(a: Int, b: Int, c: Int, d: Int) = a or (b shl 8) or (c shl 16) or (d shl 24)
        assertEquals("192.168.1.1", privateGateway(address(192, 168, 1, 1)))
        assertEquals("10.0.0.254", privateGateway(address(10, 0, 0, 254)))
        assertEquals("172.20.10.1", privateGateway(address(172, 20, 10, 1)))
        assertNull(privateGateway(address(172, 32, 0, 1)))
        assertNull(privateGateway(address(8, 8, 8, 8)))
        assertNull(privateGateway(0))
    }
}
