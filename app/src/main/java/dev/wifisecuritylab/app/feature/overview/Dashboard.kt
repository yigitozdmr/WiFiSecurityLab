package dev.wifisecuritylab.app.feature.overview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.LabColors
import dev.wifisecuritylab.app.core.designsystem.Panel

private val Protocol.title get() = when (this) {
    Protocol.WPA3 -> R.string.wpa3
    Protocol.WPA2 -> R.string.wpa2
    Protocol.OPEN -> R.string.open
}

private val Protocol.tint get() = when (this) {
    Protocol.WPA3 -> LabColors.primary
    Protocol.WPA2 -> LabColors.secondary
    Protocol.OPEN -> LabColors.tertiary
}

@Composable
fun Dashboard(data: Overview, expanded: Boolean, onNetworks: () -> Unit, onAnalysis: () -> Unit) {
    Text(stringResource(R.string.no_scan), color = LabColors.onSurfaceVariant)
    if (expanded) {
        Row(Modifier.testTag("twoColumns"), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f)) { Distribution(data, onAnalysis) }
            Column(Modifier.weight(1f)) { NetworkList(data.networks, onNetworks) }
        }
    } else {
        Distribution(data, onAnalysis)
        NetworkList(data.networks.take(3), onNetworks)
    }
}

@Composable
private fun Distribution(data: Overview, onAnalysis: (() -> Unit)? = null) {
    Panel {
        Text(stringResource(R.string.protocols), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.sizeIn(maxWidth = 154.dp).fillMaxWidth().aspectRatio(1f).padding(9.dp)) {
                    var angle = -90f
                    Protocol.entries.forEach { protocol ->
                        val sweep = 360f * (data.counts[protocol] ?: 0) / data.networks.size
                        if (sweep > 5f) drawArc(protocol.tint, angle, sweep - 5f, false,
                            style = Stroke(12.dp.toPx()))
                        angle += sweep
                    }
                }
                Text(data.networks.size.toString(), style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.network_total), style = MaterialTheme.typography.labelMedium,
                    color = LabColors.onSurfaceVariant)
                Protocol.entries.forEach { protocol ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).background(protocol.tint, CircleShape))
                        Text(stringResource(protocol.title), Modifier.weight(1f).padding(start = 8.dp))
                        Text((data.counts[protocol] ?: 0).toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        HorizontalDivider(color = LabColors.surfaceVariant)
        data.strongest?.let {
            Text(stringResource(R.string.strongest), style = MaterialTheme.typography.labelLarge,
                color = LabColors.onSurfaceVariant)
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
fun NetworkList(networks: List<SampleNetwork>, onNetworks: (() -> Unit)? = null) {
    Panel {
        Text(stringResource(R.string.networks), style = MaterialTheme.typography.titleMedium)
        networks.forEach {
            HorizontalDivider(color = LabColors.surfaceVariant)
            NetworkRow(it)
        }
        if (onNetworks != null) {
            OutlinedButton(onClick = onNetworks, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.all_networks))
            }
        }
    }
}

@Composable
private fun NetworkRow(network: SampleNetwork) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(26.dp)) {
            val count = when {
                network.dbm >= -50 -> 4
                network.dbm >= -65 -> 3
                network.dbm >= -75 -> 2
                else -> 1
            }
            repeat(4) { i ->
                val x = (i + 0.5f) * size.width / 4
                drawLine(if (i < count) network.protocol.tint else LabColors.surfaceVariant,
                    Offset(x, size.height * 0.88f), Offset(x, size.height * (0.7f - i * 0.2f)),
                    strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(network.name, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.details, network.channel, stringResource(network.protocol.title)),
                style = MaterialTheme.typography.bodySmall, color = LabColors.onSurfaceVariant)
        }
        Text(stringResource(R.string.signal, network.dbm), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun Analysis(data: Overview) {
    Distribution(data)
    Panel {
        val open = data.counts[Protocol.OPEN] ?: 0
        Text(stringResource(R.string.finding, open), color = LabColors.tertiary)
        if (open > 0) Text(stringResource(R.string.finding_body))
        Text(stringResource(R.string.analysis_note), color = LabColors.onSurfaceVariant)
    }
}
