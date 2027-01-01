package dev.wifisecuritylab.app.feature.overview

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.domain.wifi.*
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun formatTime(ms: Long): String = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofPattern("dd.MM · HH:mm:ss"))

@Composable
fun rememberScanAction(model: OverviewViewModel): () -> Unit {
    val context = LocalContext.current
    fun granted() = context.checkSelfPermission(ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var pending by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (granted()) pending = true else model.permissionLost()
    }
    LifecycleResumeEffect(model, pending) {
        if (pending && granted()) {
            pending = false
            model.scan()
        } else if (!granted() && model.state.value.refreshedAtMs != null) {
            model.permissionLost()
        }
        onPauseOrDispose { }
    }
    LifecycleStartEffect(model) {
        onStopOrDispose { model.interruptScan() }
    }
    return {
        if (granted()) model.scan()
        else permission.launch(arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION))
    }
}

@Composable
fun ScanControls(
    state: ScanState,
    scan: () -> Unit,
    examples: (Boolean) -> Unit,
    @StringRes intro: Int = R.string.no_scan,
    @StringRes start: Int = R.string.scan,
) {
    if (state.demo) {
        Text(stringResource(R.string.demo_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = { examples(false) }) { Text(stringResource(R.string.device_mode)) }
        return
    }
    val busy = state.status == ScanStatus.SCANNING
    val retry = state.retryAtElapsedMs
    val remaining by produceState(0L, retry) {
        if (retry != null) do {
            value = ((retry - SystemClock.elapsedRealtime() + 999) / 1000).coerceAtLeast(0)
            if (value > 0) delay(1000)
        } while (value > 0)
    }
    Panel(Modifier.testTag("scan-${state.status}")) {
        val message = when (state.status) {
            ScanStatus.IDLE -> intro
            ScanStatus.SCANNING -> R.string.scanning
            ScanStatus.EMPTY -> R.string.empty_scan
            ScanStatus.STALE -> R.string.stale
            ScanStatus.DENIED -> R.string.denied
            ScanStatus.LOCATION_OFF -> R.string.location_off
            ScanStatus.WIFI_OFF -> R.string.wifi_off
            ScanStatus.UNSUPPORTED -> R.string.unsupported
            ScanStatus.LIMITED -> if (remaining > 0) R.string.limited else R.string.ready
            ScanStatus.REJECTED -> R.string.rejected
            ScanStatus.TIMEOUT -> R.string.timeout
            ScanStatus.INTERRUPTED -> R.string.interrupted
            ScanStatus.ERROR -> R.string.load_error
            ScanStatus.FRESH -> null
        }
        message?.let { Text(stringResource(it, remaining)) }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.refreshedAtMs?.let {
            if (state.overview.networks.isNotEmpty() && state.status != ScanStatus.FRESH) {
                Text(stringResource(R.string.previous), color = MaterialTheme.colorScheme.tertiary)
            }
            Text(stringResource(R.string.last_scan, formatTime(it)), color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = scan, enabled = !busy && remaining == 0L && state.status != ScanStatus.UNSUPPORTED) {
                Text(stringResource(if (state.refreshedAtMs == null) start else R.string.refresh))
            }
            if (state.refreshedAtMs != null) {
                TextButton(onClick = { examples(false) }) { Text(stringResource(R.string.clear)) }
            }
        }
        SettingsLink(state.status)
    }
    if (state.status == ScanStatus.IDLE) Text(stringResource(R.string.empty))
    if (!busy && state.refreshedAtMs == null) {
        OutlinedButton(onClick = { examples(true) }) { Text(stringResource(R.string.show_samples)) }
    }
}

@Composable
private fun SettingsLink(status: ScanStatus) {
    val context = LocalContext.current
    val intent = when (status) {
        ScanStatus.LOCATION_OFF -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        ScanStatus.WIFI_OFF -> Intent(Settings.ACTION_WIFI_SETTINGS)
        ScanStatus.DENIED -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null))
        else -> return
    }
    TextButton(onClick = {
        try {
            context.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }) { Text(stringResource(R.string.settings)) }
}

private val Band.label get() = when (this) {
    Band.LOW -> R.string.band_low
    Band.FIVE -> R.string.band_five
    Band.SIX -> R.string.band_six
    Band.OTHER -> R.string.unknown
}

@Composable
fun NetworkExplorer(data: Overview) {
    var band by remember(data) { mutableStateOf<Band?>(null) }
    var byName by remember { mutableStateOf(false) }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(band == null, { band = null }, { Text(stringResource(R.string.all_bands)) })
        remember(data) { data.networks.map { it.band }.distinct() }.forEach { option ->
            FilterChip(band == option, { band = option }, { Text(stringResource(option.label)) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!byName, { byName = false }, { Text(stringResource(R.string.sort_signal)) })
        FilterChip(byName, { byName = true }, { Text(stringResource(R.string.sort_name)) })
    }
    val points = remember(data, band, byName) {
        val filtered = data.networks.filter { band == null || it.band == band }
        if (byName) filtered.sortedBy { it.name.lowercase() } else filtered.sortedByDescending { it.dbm }
    }
    NetworkList(points)
    Panel {
        Text(stringResource(R.string.channels), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.channel_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
        data.channels.filter { band == null || it.key.first == band }.forEach { (channel, count) ->
            Text(stringResource(R.string.channel_count, stringResource(channel.first.label), channel.second, count))
            LinearProgressIndicator(progress = { count.toFloat() / points.size }, modifier = Modifier.fillMaxWidth())
        }
    }
}
