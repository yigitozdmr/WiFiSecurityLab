package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.domain.history.*
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.overview.DemoCatalog
import org.junit.Assert.*
import org.junit.Test

class ScanSummaryTest {
    private val state = ScanState(ScanStatus.FRESH, DemoCatalog().overview, refreshedAtMs = 9000L)

    @Test fun countsAreDerivedFromAllObservations() {
        assertEquals(ScanSummary(9000L, 8, 1, 2, 1), state.summaryOrNull())
        assertEquals(ScanSummary(9000L, 0, 0, 0, 0),
            state.copy(status = ScanStatus.EMPTY, overview = Overview()).summaryOrNull())
    }

    @Test fun incompleteDemoAndPreviousResultsAreExcluded() {
        assertNull(state.copy(demo = true).summaryOrNull())
        assertNull(state.copy(refreshedAtMs = null).summaryOrNull())
        ScanStatus.entries.filterNot { it == ScanStatus.FRESH || it == ScanStatus.EMPTY }.forEach {
            assertNull(state.copy(status = it).summaryOrNull())
        }
    }

    @Test fun signalBandsAndBarsShareTheSameBoundaries() {
        val points = listOf(-50, -51, -65, -66, -75, -76).map {
            AccessPoint("Lab", Protocol.UNKNOWN, 2412, it)
        }
        assertEquals(listOf(4, 3, 3, 2, 2, 1), points.map { it.signal.bars })
        assertEquals(mapOf(Signal.STRONG to 1, Signal.GOOD to 2, Signal.FAIR to 2, Signal.WEAK to 1),
            Overview(points).signals)
    }
}
