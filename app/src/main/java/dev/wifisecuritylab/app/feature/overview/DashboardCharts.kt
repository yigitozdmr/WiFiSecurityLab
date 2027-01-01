package dev.wifisecuritylab.app.feature.overview

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Panel

import dev.wifisecuritylab.app.domain.analysis.Risk
import dev.wifisecuritylab.app.domain.wifi.Overview
import dev.wifisecuritylab.app.domain.wifi.Signal

@Composable
internal fun RiskSummary(data: Overview) {
    val counts = data.analysis.counts
    val priority = (counts[Risk.CRITICAL] ?: 0) + (counts[Risk.HIGH] ?: 0)
    Panel {
        Text(stringResource(R.string.risk_summary), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.priority_total, priority),
            color = if (priority > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface)
        Risk.entries.forEach { risk ->
            counts[risk]?.let { CountBar(stringResource(risk.label), it, data.networks.size, risk.color) }
        }
        val tip = when {
            priority > 0 -> R.string.priority_tip
            Risk.UNRATED in counts -> R.string.unknown_tip
            else -> R.string.all_rated_tip
        }
        Text(stringResource(tip), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SignalSummary(data: Overview) {
    Panel {
        Text(stringResource(R.string.signal_summary), style = MaterialTheme.typography.titleMedium)
        Signal.entries.forEach { signal ->
            val title = when (signal) {
                Signal.STRONG -> R.string.strong_signal
                Signal.GOOD -> R.string.good_signal
                Signal.FAIR -> R.string.fair_signal
                Signal.WEAK -> R.string.weak_signal
            }
            CountBar(stringResource(title), data.signals[signal] ?: 0, data.networks.size, MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CountBar(label: String, count: Int, total: Int, color: Color) {
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(count.toString(), color = color)
        }
        LinearProgressIndicator(progress = { count.toFloat() / total.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(), color = color)
    }
}
