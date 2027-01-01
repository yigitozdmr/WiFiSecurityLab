package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.feature.overview.*
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.data.wifi.Scanner
import dev.wifisecuritylab.app.domain.history.*
import dev.wifisecuritylab.app.domain.home.HomeSession
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test

class OverviewTest {
    @Test fun emptyOverviewHasNoSignalOrCounts() {
        assertNull(Overview().strongest)
        assertTrue(Overview().counts.isEmpty())
    }

    @Test fun countsIncludeEverySampleOnce() {
        val overview = DemoCatalog().overview
        assertEquals(mapOf(Protocol.WPA3 to 3, Protocol.WPA2 to 2, Protocol.OPEN to 1,
            Protocol.MIXED to 1, Protocol.UNKNOWN to 1), overview.counts)
        assertEquals(overview.networks.size, overview.counts.values.sum())
    }

    @Test fun strongestUsesHighestSignedDbm() {
        val sample = AccessPoint("Lab", Protocol.WPA3, 5180, -80)
        val better = sample.copy(dbm = -30)
        assertEquals(better, Overview(listOf(sample, better)).strongest)
    }

    @Test fun disablingExamplesClearsAllDerivedValues() {
        val catalog = DemoCatalog()
        val model = OverviewViewModel(catalog, object : Scanner {
            override suspend fun scan(previous: ScanState) = error("No scan expected")
        }, object : ScanHistory {
            override val history = flowOf(History())
            override suspend fun record(summary: ScanSummary) = error("Demo cannot be saved")
            override suspend fun setEnabled(enabled: Boolean) = Unit
            override suspend fun clear() = Unit
            override suspend fun delete(id: Long) = Unit
        })
        model.showExamples(true)
        model.answerOwnership(true)
        assertEquals(1, model.home.value.checks)
        model.showExamples(false)
        assertEquals(Overview(), model.state.value.overview)
        assertEquals(HomeSession(), model.home.value)
        model.showExamples(true)
        assertEquals(catalog.overview, model.state.value.overview)
    }
}
