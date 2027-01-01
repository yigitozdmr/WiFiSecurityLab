package dev.wifisecuritylab.app.feature.overview

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.wifi.*
import dev.wifisecuritylab.app.feature.report.ReportAction

private val Band.label get() = when (this) {
    Band.LOW -> R.string.band_low
    Band.FIVE -> R.string.band_five
    Band.SIX -> R.string.band_six
    Band.OTHER -> R.string.unknown
}

@Composable
fun Surroundings(state: ScanState, scan: () -> Unit, examples: (Boolean) -> Unit, expanded: Boolean) {
    if (state.overview.networks.isEmpty()) {
        ScanPage(state, scan, examples, R.string.nearby_idle, R.string.nearby_idle_line, R.string.nearby_scan)
        return
    }
    // Keeps the analysis bars at 560 dp or less.
    val width = Modifier.widthIn(max = if (expanded) 1260.dp else 640.dp)
    Column(Modifier.testTag("scan-${state.status}").fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (state.demo) DemoBar(examples, width)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Column(width.fillMaxWidth().padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) { Nearby(state, scan, examples, expanded) }
        }
    }
}

@Composable
private fun Nearby(state: ScanState, scan: () -> Unit, examples: (Boolean) -> Unit, expanded: Boolean) {
    val data = state.overview
    var analysis by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(R.string.surroundings), Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    if (!state.demo) ScanStatusBar(state, scan) { examples(false) }
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        SegmentedButton(!analysis, { analysis = false }, SegmentedButtonDefaults.itemShape(0, 2),
            Modifier.heightIn(min = 48.dp).testTag("tab-list")) { Text(stringResource(R.string.networks)) }
        SegmentedButton(analysis, { analysis = true }, SegmentedButtonDefaults.itemShape(1, 2),
            Modifier.heightIn(min = 48.dp).testTag("tab-analysis")) { Text(stringResource(R.string.analysis)) }
    }
    if (analysis) {
        Dashboard(data, expanded)
        Analysis(data)
        ReportAction(state)
    } else {
        Networks(data)
    }
}

@Composable
private fun ScanStatusBar(state: ScanState, scan: () -> Unit, clear: () -> Unit) {
    val busy = state.status == ScanStatus.SCANNING
    val wait = rememberWait(state.retryAtElapsedMs)
    Column {
        state.status.problem?.let {
            Text("${stringResource(it.title)}. ${stringResource(R.string.previous)}", color = MaterialTheme.colorScheme.tertiary)
        }
        state.refreshedAtMs?.let {
            Text(stringResource(R.string.last_scan, formatTime(it)), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(scan, enabled = !busy && wait == 0L) { Text(stringResource(R.string.refresh)) }
            TextButton(clear) { Text(stringResource(R.string.clear)) }
        }
    }
}

@Composable
private fun Networks(data: Overview) {
    var band by remember(data) { mutableStateOf<Band?>(null) }
    var byName by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(band == null, { band = null }, { Text(stringResource(R.string.all_bands)) })
        remember(data) { data.networks.map { it.band }.distinct() }.forEach { option ->
            FilterChip(band == option, { band = option }, { Text(stringResource(option.label)) })
        }
        FilterChip(byName, { byName = !byName }, { Text(stringResource(R.string.sort_name)) })
    }
    NetworkList(remember(data, band, byName) {
        val filtered = data.networks.filter { band == null || it.band == band }
        if (byName) filtered.sortedBy { it.name.lowercase() } else filtered.sortedByDescending { it.dbm }
    })
}

@Composable
internal fun Channels(data: Overview) {
    Panel {
        Text(stringResource(R.string.channels), style = MaterialTheme.typography.titleMedium)
        data.channels.forEach { (channel, count) ->
            CountBar(stringResource(R.string.channel, stringResource(channel.first.label), channel.second),
                count, data.networks.size, MaterialTheme.colorScheme.primary)
        }
        Text(stringResource(R.string.channel_note), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
