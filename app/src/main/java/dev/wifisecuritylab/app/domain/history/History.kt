package dev.wifisecuritylab.app.domain.history

import dev.wifisecuritylab.app.domain.analysis.AnalysisReport
import dev.wifisecuritylab.app.domain.analysis.Risk
import dev.wifisecuritylab.app.domain.wifi.Protocol
import dev.wifisecuritylab.app.domain.wifi.ScanState
import dev.wifisecuritylab.app.domain.wifi.ScanStatus
import kotlinx.coroutines.flow.Flow

const val HISTORY_LIMIT = 30

data class ScanSummary(
    val scannedAt: Long,
    val total: Int,
    val open: Int,
    val highOrCritical: Int,
    val unrated: Int,
)

fun ScanState.summaryOrNull(): ScanSummary? {
    val timestamp = refreshedAtMs ?: return null
    if (demo || status !in setOf(ScanStatus.FRESH, ScanStatus.EMPTY)) return null
    val risks = AnalysisReport(overview.networks).counts
    return ScanSummary(
        scannedAt = timestamp,
        total = overview.networks.size,
        open = overview.counts[Protocol.OPEN] ?: 0,
        highOrCritical = (risks[Risk.CRITICAL] ?: 0) + (risks[Risk.HIGH] ?: 0),
        unrated = risks[Risk.UNRATED] ?: 0,
    )
}

data class SavedScan(val id: Long, val summary: ScanSummary)

data class History(val enabled: Boolean = false, val scans: List<SavedScan> = emptyList())

interface ScanHistory {
    val history: Flow<History>
    suspend fun record(summary: ScanSummary)
    suspend fun setEnabled(enabled: Boolean)
    suspend fun clear()
    suspend fun delete(id: Long)
}
