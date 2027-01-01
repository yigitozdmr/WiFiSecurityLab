package dev.wifisecuritylab.app.feature.overview

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.LocalStatusColors
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.analysis.*
import dev.wifisecuritylab.app.domain.wifi.*

internal val Risk.label get() = when (this) {
    Risk.CRITICAL -> R.string.risk_critical
    Risk.HIGH -> R.string.risk_high
    Risk.MODERATE -> R.string.risk_moderate
    Risk.IMPROVABLE -> R.string.risk_improvable
    Risk.LOW -> R.string.risk_low
    Risk.UNRATED -> R.string.risk_unrated
}

internal val Risk.color @Composable @ReadOnlyComposable get() = when (this) {
    Risk.CRITICAL -> MaterialTheme.colorScheme.error
    Risk.HIGH, Risk.MODERATE -> MaterialTheme.colorScheme.tertiary
    Risk.IMPROVABLE -> MaterialTheme.colorScheme.primary
    Risk.LOW -> LocalStatusColors.current.good
    Risk.UNRATED -> MaterialTheme.colorScheme.onSurfaceVariant
}

internal val Protocol.explanation get() = when (this) {
    Protocol.OPEN -> R.string.detail_open
    Protocol.WEP -> R.string.detail_wep
    Protocol.WPA -> R.string.detail_wpa
    Protocol.WPA2 -> R.string.detail_wpa2
    Protocol.MIXED -> R.string.detail_mixed
    Protocol.WPA3 -> R.string.detail_wpa3
    Protocol.OWE -> R.string.detail_owe
    Protocol.OWE_TRANSITION -> R.string.detail_transition
    Protocol.ENTERPRISE -> R.string.detail_enterprise
    Protocol.UNKNOWN -> R.string.detail_unknown
}

internal val Protocol.advice get() = when (this) {
    Protocol.OPEN, Protocol.WEP, Protocol.WPA -> R.string.upgrade
    Protocol.WPA2, Protocol.MIXED -> R.string.prefer_sae
    Protocol.WPA3 -> R.string.maintain
    Protocol.OWE, Protocol.OWE_TRANSITION -> R.string.verify_provider
    Protocol.ENTERPRISE -> R.string.verify_admin
    Protocol.UNKNOWN -> R.string.verify_settings
}

@Composable
fun Analysis(data: Overview) {
    val report = data.analysis
    var filter by remember(report) { mutableStateOf<Risk?>(null) }
    Coverage(report)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(filter == null, { filter = null }, { Text(stringResource(R.string.all_risks)) })
        Risk.entries.forEach { risk ->
            report.counts[risk]?.let { count ->
                FilterChip(filter == risk, { filter = risk }, {
                    Text(stringResource(R.string.risk_count, stringResource(risk.label), count))
                }, modifier = Modifier.testTag("risk-$risk"))
            }
        }
    }
    report.entries.forEachIndexed { index, (point, assessment) ->
        if (filter == null || filter == assessment.risk) {
            key(report, index) { Finding(point, assessment) }
        }
    }
}

@Composable
private fun Coverage(report: AnalysisReport) {
    var expanded by remember { mutableStateOf(false) }
    Panel {
        Text(stringResource(R.string.coverage), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.ratio, report.ratedCount, report.entries.size),
            style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.finding, report.entries.count { it.second.protocol == Protocol.OPEN }))
        Text(stringResource(R.string.scope), color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.method)) }
        if (expanded) Text(stringResource(R.string.method_text))
    }
}

@Composable
private fun Finding(point: AccessPoint, assessment: Assessment) {
    var expanded by remember { mutableStateOf(false) }
    val risk = assessment.risk
    Panel(Modifier.testTag("finding")) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(point.name.ifBlank { stringResource(R.string.hidden) }, Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium)
            assessment.score?.let {
                Text(stringResource(R.string.ratio, it, 100), style = MaterialTheme.typography.titleLarge,
                    color = risk.color)
            }
        }
        Text(stringResource(risk.label), color = risk.color)
        Text(stringResource(R.string.details, point.channel?.toString() ?: "—", stringResource(point.protocol.title)),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (expanded) R.string.hide_details else R.string.show_details))
        }
        if (expanded) Evidence(point, assessment)
    }
}

@Composable
private fun Evidence(point: AccessPoint, assessment: Assessment) {
    val protocol = stringResource(point.protocol.title)
    val legacy = assessment.legacy.joinToString(" / ") { it.name }
    Text(stringResource(R.string.observation), color = MaterialTheme.colorScheme.primary)
    Text(listOf(protocol, legacy).filter { it.isNotBlank() }.distinct().joinToString(" · "))
    point.bssid?.let { Text(stringResource(R.string.bssid, it)) }
    point.seenAtMs?.let { Text(stringResource(R.string.seen, formatTime(it))) }
    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
    Text(stringResource(R.string.interpretation), color = MaterialTheme.colorScheme.primary)
    Text(stringResource(point.protocol.explanation))
    assessment.baseScore?.let {
        Text(stringResource(R.string.base_points, protocol, it))
        if (assessment.legacy.isNotEmpty()) {
            Text(stringResource(R.string.legacy_cap, legacy, Assessment.LEGACY_LIMIT))
        }
    }
    Text(stringResource(R.string.guidance), color = MaterialTheme.colorScheme.primary)
    if (assessment.legacy.isNotEmpty()) Text(stringResource(R.string.legacy_advice))
    Text(stringResource(point.protocol.advice))
}
