package dev.wifisecuritylab.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.domain.history.*
import dev.wifisecuritylab.app.feature.overview.formatTime

private sealed class Removal(val title: Int) {
    data object Disable : Removal(R.string.history_disable)
    data object Clear : Removal(R.string.history_clear)
    class One(val scan: SavedScan) : Removal(R.string.history_remove)
}

@Composable
fun HistoryScreen(
    history: History?,
    failed: Boolean,
    scanning: Boolean,
    setEnabled: (Boolean) -> Unit,
    delete: (Long) -> Unit,
    clear: () -> Unit,
) {
    var pending by remember { mutableStateOf<Removal?>(null) }
    if (failed) Text(stringResource(R.string.history_failed), color = MaterialTheme.colorScheme.error)
    if (history == null) {
        if (!failed) LoadingPanel()
        return
    }
    Panel {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("history-toggle")
            .toggleable(history.enabled, enabled = !scanning, role = Role.Switch) {
                if (it) setEnabled(true) else pending = Removal.Disable
            }, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.save_history), Modifier.weight(1f))
            Switch(history.enabled, onCheckedChange = null, enabled = !scanning)
        }
        Text(stringResource(R.string.retention, HISTORY_LIMIT), color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (history.enabled) Text(stringResource(R.string.history_disabled_note))
    }
    when {
        !history.enabled -> Text(stringResource(R.string.history_off))
        history.scans.isEmpty() -> Text(stringResource(R.string.history_empty))
        else -> {
            Trend(history.scans)
            OutlinedButton(onClick = { pending = Removal.Clear }) {
                Text(stringResource(R.string.history_clear))
            }
            history.scans.forEach { scan ->
                key(scan.id) { HistoryCard(scan.summary) { pending = Removal.One(scan) } }
            }
        }
    }
    pending?.let { action ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(action.title)) },
            text = {
                Column {
                    if (action is Removal.One) Text(formatTime(action.scan.summary.scannedAt))
                    Text(stringResource(R.string.history_confirm))
                }
            },
            confirmButton = {
                TextButton(modifier = Modifier.testTag("confirm-removal"), onClick = {
                    when (action) {
                        Removal.Disable -> setEnabled(false)
                        Removal.Clear -> clear()
                        is Removal.One -> delete(action.scan.id)
                    }
                    pending = null
                }) { Text(stringResource(action.title), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun HistoryCard(summary: ScanSummary, delete: () -> Unit) {
    Panel {
        Text(stringResource(R.string.scan_time, formatTime(summary.scannedAt)),
            style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.history_totals, summary.total, summary.open, summary.unrated))
        Text(stringResource(R.string.priority_total, summary.highOrCritical), color = MaterialTheme.colorScheme.tertiary)
        TextButton(onClick = delete) { Text(stringResource(R.string.history_remove)) }
    }
}

@Composable
private fun Trend(scans: List<SavedScan>) {
    val peak = scans.maxOf { it.summary.total }.coerceAtLeast(1)
    Panel {
        Text(stringResource(R.string.trend), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().height(92.dp), verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            scans.asReversed().forEach { scan ->
                val color = if (scan.id == scans.first().id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                Box(Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.widthIn(max = 32.dp).fillMaxWidth()
                        .fillMaxHeight(scan.summary.total.toFloat() / peak)
                        .background(color, RoundedCornerShape(4.dp)))
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        Text(stringResource(R.string.trend_order), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
