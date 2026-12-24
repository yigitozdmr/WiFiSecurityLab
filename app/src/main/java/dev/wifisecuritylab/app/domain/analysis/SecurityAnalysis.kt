package dev.wifisecuritylab.app.domain.analysis

import dev.wifisecuritylab.app.domain.wifi.AccessPoint
import dev.wifisecuritylab.app.domain.wifi.LegacyOption
import dev.wifisecuritylab.app.domain.wifi.Protocol

enum class Risk { CRITICAL, HIGH, MODERATE, IMPROVABLE, LOW, UNRATED }

@ConsistentCopyVisibility
data class Assessment internal constructor(
    val protocol: Protocol,
    val legacy: Set<LegacyOption>,
    val baseScore: Int?,
) {
    // A legacy option limits the result once, even if both WPA and TKIP are advertised.
    val score = baseScore?.let { if (legacy.isEmpty()) it else minOf(it, LEGACY_LIMIT) }
    val risk = when {
        score == null -> Risk.UNRATED
        score < 25 -> Risk.CRITICAL
        score < 50 -> Risk.HIGH
        score < 75 -> Risk.MODERATE
        score < 90 -> Risk.IMPROVABLE
        else -> Risk.LOW
    }

    companion object {
        const val LEGACY_LIMIT = 35
    }
}

fun assess(point: AccessPoint): Assessment {
    val base = when (point.protocol) {
        Protocol.OPEN -> 0
        Protocol.WEP -> 10
        Protocol.WPA -> 30
        Protocol.OWE -> 60
        Protocol.WPA2 -> 80
        Protocol.MIXED -> 85
        Protocol.WPA3 -> 100
        Protocol.ENTERPRISE, Protocol.OWE_TRANSITION, Protocol.UNKNOWN -> null
    }
    return Assessment(point.protocol, point.legacy, base)
}

class AnalysisReport(points: List<AccessPoint>) {
    val entries = points.map { point -> point to assess(point) }
    val counts = entries.groupingBy { it.second.risk }.eachCount()
    val ratedCount = entries.size - (counts[Risk.UNRATED] ?: 0)
}
