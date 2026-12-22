package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.feature.overview.*
import org.junit.Assert.*
import org.junit.Test

class OverviewTest {
    @Test fun emptyOverviewHasNoSignalOrCounts() {
        assertNull(Overview().strongest)
        assertTrue(Overview().counts.isEmpty())
    }

    @Test fun countsIncludeEverySampleOnce() {
        val overview = DemoCatalog().overview
        assertEquals(mapOf(Protocol.WPA3 to 3, Protocol.WPA2 to 2, Protocol.OPEN to 1), overview.counts)
        assertEquals(overview.networks.size, overview.counts.values.sum())
    }

    @Test fun strongestUsesHighestSignedDbm() {
        val sample = SampleNetwork("Lab", Protocol.WPA3, 36, -80)
        val better = sample.copy(dbm = -30)
        assertEquals(better, Overview(listOf(sample, better)).strongest)
    }

    @Test fun disablingExamplesClearsAllDerivedValues() {
        val catalog = DemoCatalog()
        val model = OverviewViewModel(catalog)
        model.showExamples(false)
        assertEquals(Overview(), model.overview.value)
        model.showExamples(true)
        assertEquals(catalog.overview, model.overview.value)
    }
}
