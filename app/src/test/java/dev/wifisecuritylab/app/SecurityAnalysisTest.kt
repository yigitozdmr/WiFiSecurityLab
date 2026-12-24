package dev.wifisecuritylab.app

import dev.wifisecuritylab.app.domain.analysis.*
import dev.wifisecuritylab.app.domain.wifi.*
import org.junit.Assert.*
import org.junit.Test

class SecurityAnalysisTest {
    private val sample = AccessPoint("Lab", Protocol.WPA3, 5180, -40)

    @Test fun everyScoredProfileHasAnExplicitRisk() {
        val expected = mapOf(
            Protocol.OPEN to (0 to Risk.CRITICAL),
            Protocol.WEP to (10 to Risk.CRITICAL),
            Protocol.WPA to (30 to Risk.HIGH),
            Protocol.OWE to (60 to Risk.MODERATE),
            Protocol.WPA2 to (80 to Risk.IMPROVABLE),
            Protocol.MIXED to (85 to Risk.IMPROVABLE),
            Protocol.WPA3 to (100 to Risk.LOW)
        )
        expected.forEach { (protocol, result) ->
            val assessment = assess(sample.copy(protocol = protocol))
            assertEquals(result, assessment.score to assessment.risk)
        }
    }

    @Test fun uncertainProfilesHaveNoNumericScore() {
        listOf(Protocol.UNKNOWN, Protocol.ENTERPRISE, Protocol.OWE_TRANSITION).forEach {
            val assessment = assess(sample.copy(protocol = it, legacy = setOf(LegacyOption.TKIP)))
            assertNull(assessment.score)
            assertEquals(Risk.UNRATED, assessment.risk)
        }
    }

    @Test fun legacyOptionsCapRatherThanStackOrIncreaseTheScore() {
        val caps = "[WPA-PSK-TKIP][RSN-PSK-CCMP][ESS]"
        val point = sample.copy(protocol = classify(caps), legacy = legacyOptions(caps))
        assertEquals(Protocol.WPA2, point.protocol)
        assertEquals(LegacyOption.entries.toSet(), point.legacy)
        assertEquals(80, assess(point).baseScore)
        assertEquals(35, assess(point).score)
        assertEquals(35, assess(point.copy(legacy = setOf(LegacyOption.TKIP))).score)
        assertEquals(10, assess(point.copy(protocol = Protocol.WEP)).score)
        assertTrue(legacyOptions("[WPA2-PSK-CCMP]").isEmpty())
    }

    @Test fun identicalNamesAreIndependentAndUnratedDoesNotCountAsSafe() {
        val report = AnalysisReport(listOf(sample, sample.copy(protocol = Protocol.OPEN),
            sample.copy(protocol = Protocol.UNKNOWN)))
        assertEquals(3, report.entries.size)
        assertEquals(2, report.ratedCount)
        assertEquals(mapOf(Risk.LOW to 1, Risk.CRITICAL to 1, Risk.UNRATED to 1), report.counts)
        assertEquals(0, AnalysisReport(emptyList()).ratedCount)
    }

    @Test fun signalAndIdentifiersDoNotChangeTheAssessment() {
        assertEquals(assess(sample), assess(sample.copy(name = "", dbm = -93, frequency = 2412)))
    }

    @Test fun transitionModesAreNotReportedAsExclusiveProtection() {
        assertEquals(Protocol.OWE_TRANSITION, classify("", owe = true, open = true))
        assertEquals(Protocol.OWE, classify("[RSN-OWE-CCMP]"))
        assertEquals(Protocol.WEP, classify("", wep = true))
        assertEquals(Protocol.UNKNOWN, classify("[WPA2-UNKNOWN]"))
        assertEquals(Protocol.MIXED, classify("[WPA2-PSK-CCMP][RSN-SAE-CCMP]"))
    }
}
