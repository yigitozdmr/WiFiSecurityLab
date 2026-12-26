package dev.wifisecuritylab.app.domain.report

import dev.wifisecuritylab.app.domain.analysis.Risk
import dev.wifisecuritylab.app.domain.wifi.Protocol
import dev.wifisecuritylab.app.domain.wifi.ScanState
import dev.wifisecuritylab.app.domain.wifi.ScanStatus

// A null timestamp represents a fictional example. No individual observations cross this boundary.
@ConsistentCopyVisibility
data class MaskedReport internal constructor(
    val scannedAtMs: Long?,
    val protocols: Map<Protocol, Int>,
    val risks: Map<Risk, Int>,
) {
    val total = protocols.values.sum()
    val rated = total - risks.getOrDefault(Risk.UNRATED, 0)
    val priority = risks.getOrDefault(Risk.CRITICAL, 0) + risks.getOrDefault(Risk.HIGH, 0)
}

fun ScanState.maskedReportOrNull(): MaskedReport? {
    if (overview.networks.isEmpty()) return null
    val timestamp = when {
        demo -> null
        status == ScanStatus.FRESH -> refreshedAtMs ?: return null
        else -> return null
    }
    return MaskedReport(timestamp, overview.counts.toMap(), overview.analysis.counts.toMap())
}
