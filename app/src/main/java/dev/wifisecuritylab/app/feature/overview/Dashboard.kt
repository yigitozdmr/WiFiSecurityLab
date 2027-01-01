package dev.wifisecuritylab.app.feature.overview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.text.style.TextOverflow
import dev.wifisecuritylab.app.domain.wifi.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.core.designsystem.RowPanel

internal val Protocol.title get() = when (this) {
    Protocol.WPA3 -> R.string.wpa3
    Protocol.WPA2 -> R.string.wpa2
    Protocol.OPEN -> R.string.open
    Protocol.WPA -> R.string.legacy
    Protocol.MIXED -> R.string.mixed
    Protocol.UNKNOWN -> R.string.unknown
    Protocol.ENTERPRISE -> R.string.enterprise
    Protocol.WEP -> R.string.wep
    Protocol.OWE -> R.string.owe
    Protocol.OWE_TRANSITION -> R.string.owe_transition
}

private val Protocol.tint @Composable @ReadOnlyComposable get() = when (this) {
    Protocol.WPA3 -> MaterialTheme.colorScheme.primary
    Protocol.WPA2 -> MaterialTheme.colorScheme.secondary
    Protocol.OPEN, Protocol.WEP, Protocol.WPA -> MaterialTheme.colorScheme.tertiary
    Protocol.OWE, Protocol.OWE_TRANSITION, Protocol.MIXED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
    Protocol.ENTERPRISE, Protocol.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
}

internal val Signal.label get() = when (this) {
    Signal.STRONG -> R.string.signal_strong
    Signal.GOOD -> R.string.signal_good
    Signal.FAIR -> R.string.signal_fair
    Signal.WEAK -> R.string.signal_weak
}

@Composable
fun Dashboard(data: Overview, expanded: Boolean) {
    if (expanded) {
        Row(Modifier.testTag("twoColumns"), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                RiskSummary(data)
                Distribution(data)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SignalSummary(data)
                Channels(data)
            }
        }
    } else {
        RiskSummary(data)
        Distribution(data)
        SignalSummary(data)
        Channels(data)
    }
}

@Composable
private fun Distribution(data: Overview) {
    val tints = data.counts.keys.associateWith { it.tint }
    Panel {
        Text(stringResource(R.string.protocols), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.sizeIn(maxWidth = 154.dp).fillMaxWidth().aspectRatio(1f).padding(9.dp)) {
                    var angle = -90f
                    data.counts.keys.forEach { protocol ->
                        val sweep = 360f * (data.counts[protocol] ?: 0) / data.networks.size
                        drawArc(tints.getValue(protocol), angle, sweep - minOf(sweep / 10, 4f), false,
                            style = Stroke(12.dp.toPx()))
                        angle += sweep
                    }
                }
                Text(data.networks.size.toString(), style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.network_total), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                data.counts.keys.forEach { protocol ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).background(tints.getValue(protocol), CircleShape))
                        Text(stringResource(protocol.title), Modifier.weight(1f).padding(start = 8.dp))
                        Text((data.counts[protocol] ?: 0).toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkList(networks: List<AccessPoint>) {
    RowPanel {
        networks.forEachIndexed { index, network ->
            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant)
            NetworkRow(network)
        }
    }
}

@Composable
private fun SignalBars(signal: Signal) {
    val tint = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.size(24.dp)) {
        repeat(4) { i ->
            val x = (i + 0.5f) * size.width / 4
            drawLine(if (i < signal.bars) tint else track,
                Offset(x, size.height * 0.88f), Offset(x, size.height * (0.7f - i * 0.2f)),
                strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/** Technical values appear only after a tap. */
@Composable
private fun NetworkRow(network: AccessPoint) {
    var open by remember(network) { mutableStateOf(false) }
    val label = stringResource(if (open) R.string.detail_close else R.string.detail_open_row)
    Column(Modifier.fillMaxWidth().clickable(onClickLabel = label, role = Role.Button) { open = !open }
        .padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(network.name.ifBlank { stringResource(R.string.hidden) }, style = MaterialTheme.typography.titleMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(stringResource(network.protocol.title), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SignalBars(network.signal)
                Text(stringResource(network.signal.label), style = MaterialTheme.typography.labelMedium)
            }
        }
        if (open) {
            val values = listOfNotNull(
                stringResource(R.string.signal, network.dbm),
                network.channel?.let { stringResource(R.string.channel_number, it) },
                stringResource(R.string.frequency, network.frequency),
                network.widthMHz?.let { stringResource(R.string.width, it) },
                network.bssid?.let { stringResource(R.string.bssid, it) },
                network.seenAtMs?.let { stringResource(R.string.seen, formatTime(it)) },
            )
            values.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
