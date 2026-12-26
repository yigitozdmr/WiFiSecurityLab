package dev.wifisecuritylab.app.feature.report

import android.content.res.Resources
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.domain.analysis.Risk
import dev.wifisecuritylab.app.domain.report.MaskedReport
import dev.wifisecuritylab.app.domain.wifi.Protocol
import dev.wifisecuritylab.app.feature.overview.label
import dev.wifisecuritylab.app.feature.overview.title
import java.time.Instant
import java.time.format.DateTimeFormatter

internal fun MaskedReport.render(resources: Resources): String = with(resources) {
    buildString {
        appendLine(getString(R.string.report_header))
        appendLine(scannedAtMs?.let {
            getString(R.string.report_live, DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochMilli(it)))
        } ?: getString(R.string.report_sample))
        appendLine(getString(R.string.report_omit))
        appendLine()
        appendLine(getString(R.string.observation))
        appendLine("${getString(R.string.network_total)} · $total")
        Protocol.entries.forEach { protocol ->
            protocols[protocol]?.let { appendLine("${getString(protocol.title)} · $it") }
        }
        appendLine()
        appendLine(getString(R.string.interpretation))
        appendLine("${getString(R.string.coverage)} · ${getString(R.string.ratio, rated, total)}")
        Risk.entries.forEach { risk ->
            risks[risk]?.let { appendLine(getString(R.string.risk_count, getString(risk.label), it)) }
        }
        appendLine(getString(R.string.scope))
        appendLine()
        appendLine(getString(R.string.guidance))
        if (priority > 0) appendLine(getString(R.string.priority_tip))
        if (rated < total) appendLine(getString(R.string.unknown_tip))
        if (priority == 0 && rated == total) appendLine(getString(R.string.all_rated_tip))
    }
}
