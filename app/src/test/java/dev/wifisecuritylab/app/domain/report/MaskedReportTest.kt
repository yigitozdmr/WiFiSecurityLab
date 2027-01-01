package dev.wifisecuritylab.app.domain.report

import dev.wifisecuritylab.app.domain.analysis.Risk
import dev.wifisecuritylab.app.domain.wifi.*
import org.junit.Assert.*
import org.junit.Test

class MaskedReportTest {
    private val points = listOf(
        AccessPoint("private", Protocol.OPEN, 2412, -42, "02:00:00:00:00:01"),
        AccessPoint("private", Protocol.UNKNOWN, 5200, -57),
        AccessPoint("private", Protocol.WPA2, 5180, -60, legacy = setOf(LegacyOption.TKIP))
    )
    private val state = ScanState(ScanStatus.FRESH, Overview(points), refreshedAtMs = 1234L)

    @Test fun identityAndRadioDetailsDoNotAffectReport() {
        val changed = points.map { it.copy(name = "different", bssid = null, frequency = 5300, dbm = -88) }
        val report = requireNotNull(state.maskedReportOrNull())
        assertEquals(report, state.copy(overview = Overview(changed)).maskedReportOrNull())
        assertEquals(3, report.total)
        assertEquals(2, report.rated)
        assertEquals(2, report.priority)
        assertEquals(1, report.risks[Risk.UNRATED])
        assertEquals(1234L, report.scannedAtMs)
        assertEquals(report, state.copy(overview = Overview(points, Connection.Known(points[2]))).maskedReportOrNull())
    }

    @Test fun staleFailedEmptyAndUndatedResultsAreExcluded() {
        ScanStatus.entries.filterNot { it == ScanStatus.FRESH }.forEach {
            assertNull(state.copy(status = it).maskedReportOrNull())
        }
        assertNull(state.copy(refreshedAtMs = null).maskedReportOrNull())
        assertNull(state.copy(overview = Overview()).maskedReportOrNull())
    }

    @Test fun examplesHaveNoDeviceTimestamp() {
        assertNull(requireNotNull(state.copy(demo = true).maskedReportOrNull()).scannedAtMs)
    }

    @Test fun largeScanReusesAnalysisAndBoundsReportSize() {
        val overview = Overview(List(5000) { points[it % points.size] })
        val report = requireNotNull(state.copy(overview = overview).maskedReportOrNull())
        assertSame(overview.analysis, overview.analysis)
        assertEquals(5000, report.risks.values.sum())
        assertEquals(3, report.protocols.size)
    }
}
