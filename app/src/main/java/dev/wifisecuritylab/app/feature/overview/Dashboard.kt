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

@Composable
fun Dashboard(data: Overview, expanded: Boolean, onNetworks: () -> Unit, onAnalysis: () -> Unit) {
    if (expanded) {
        Row(Modifier.testTag("twoColumns"), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                RiskSummary(data)
                Distribution(data, onAnalysis)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SignalSummary(data)
                NetworkList(data.networks.take(5), onNetworks)
            }
        }
    } else {
        RiskSummary(data)
        Distribution(data, onAnalysis)
        SignalSummary(data)
        NetworkList(data.networks.take(3), onNetworks)
    }
}

@Composable
private fun Distribution(data: Overview, onAnalysis: (() -> Unit)? = null) {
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
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        data.strongest?.let {
            Text(stringResource(R.string.strongest), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            NetworkRow(it)
        }
        if (onAnalysis != null) {
            Button(onClick = onAnalysis, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.review))
            }
        }
    }
}

@Composable
fun NetworkList(networks: List<AccessPoint>, onNetworks: (() -> Unit)? = null) {
    Panel {
        Text(stringResource(R.string.networks), style = MaterialTheme.typography.titleMedium)
        networks.forEach {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            NetworkRow(it, expandable = onNetworks == null)
        }
        if (onNetworks != null) {
            OutlinedButton(onClick = onNetworks, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.all_networks))
            }
        }
    }
}

@Composable
private fun NetworkRow(network: AccessPoint, expandable: Boolean = false) {
    var expanded by remember(network) { mutableStateOf(false) }
    val action = if (expandable) {
        val label = stringResource(if (expanded) R.string.row_collapse else R.string.row_expand)
        Modifier.clickable(onClickLabel = label, role = Role.Button) { expanded = !expanded }
    } else Modifier
    val tint = network.protocol.tint
    val track = MaterialTheme.colorScheme.surfaceVariant
    Row(action.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(26.dp)) {
            val count = network.signal.bars
            repeat(4) { i ->
                val x = (i + 0.5f) * size.width / 4
                drawLine(if (i < count) tint else track,
                    Offset(x, size.height * 0.88f), Offset(x, size.height * (0.7f - i * 0.2f)),
                    strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(network.name.ifBlank { stringResource(R.string.hidden) }, fontWeight = FontWeight.SemiBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.details, network.channel?.toString() ?: "—", stringResource(network.protocol.title)),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(stringResource(R.string.signal, network.dbm), style = MaterialTheme.typography.labelLarge)
        if (expandable) Text(if (expanded) "−" else "+", color = MaterialTheme.colorScheme.primary)
    }
    if (expanded) {
        Text(stringResource(R.string.frequency, network.frequency))
        network.widthMHz?.let { Text(stringResource(R.string.width, it)) }
        network.bssid?.let { Text(stringResource(R.string.bssid, it)) }
        network.seenAtMs?.let { Text(stringResource(R.string.seen, formatTime(it))) }
    }
}
