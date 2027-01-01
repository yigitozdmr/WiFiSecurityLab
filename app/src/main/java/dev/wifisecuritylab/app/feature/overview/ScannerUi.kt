package dev.wifisecuritylab.app.feature.overview

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
    .format(DateTimeFormatter.ofPattern("dd.MM · HH:mm"))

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

internal class ScanProblem(@get:DrawableRes val icon: Int, @get:StringRes val title: Int, @get:StringRes val line: Int)

internal val ScanStatus.problem get() = when (this) {
    ScanStatus.IDLE, ScanStatus.SCANNING, ScanStatus.FRESH -> null
    ScanStatus.DENIED -> ScanProblem(R.drawable.ic_pin, R.string.denied, R.string.denied_line)
    ScanStatus.LOCATION_OFF -> ScanProblem(R.drawable.ic_pin, R.string.location_off, R.string.location_off_line)
    ScanStatus.WIFI_OFF -> ScanProblem(R.drawable.ic_wifi, R.string.wifi_off, R.string.wifi_off_line)
    ScanStatus.LIMITED -> ScanProblem(R.drawable.ic_history, R.string.limited, R.string.limited_line)
    ScanStatus.UNSUPPORTED -> ScanProblem(R.drawable.ic_wifi, R.string.unsupported, R.string.unsupported_line)
    ScanStatus.REJECTED -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.rejected)
    ScanStatus.TIMEOUT -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.timeout)
    ScanStatus.STALE -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.stale)
    ScanStatus.EMPTY -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.empty_scan)
    ScanStatus.INTERRUPTED -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.interrupted)
    ScanStatus.ERROR -> ScanProblem(R.drawable.ic_question, R.string.no_result, R.string.scan_error)
}

/** Seconds until Android's scan limit allows another request. */
@Composable
internal fun rememberWait(retryAt: Long?): Long {
    val remaining by produceState(0L, retryAt) {
        value = 0
        if (retryAt != null) do {
            value = ((retryAt - SystemClock.elapsedRealtime() + 999) / 1000).coerceAtLeast(0)
            if (value > 0) delay(1000)
        } while (value > 0)
    }
    return remaining
}

/** Everything before a fresh result: the start, the running scan, or the one thing that blocks it. */
@Composable
fun ScanPage(
    state: ScanState,
    scan: () -> Unit,
    examples: (Boolean) -> Unit,
    @StringRes title: Int,
    @StringRes line: Int,
    @StringRes start: Int,
    old: @Composable () -> Unit = {},
) {
    val problem = state.status.problem
    val wait = rememberWait(state.retryAtElapsedMs)
    FocusPage(Modifier.testTag("scan-${state.status}"), bottom = {
        when {
            state.status == ScanStatus.SCANNING || state.status == ScanStatus.UNSUPPORTED -> Unit
            problem == null -> PrimaryButton(start, scan)
            else -> ProblemActions(state.status, wait, scan)
        }
        if (state.status != ScanStatus.SCANNING && state.refreshedAtMs == null) {
            TextButton({ examples(true) }) { Text(stringResource(R.string.show_samples)) }
        }
        if (state.status == ScanStatus.IDLE) PermissionNote()
    }) {
        when {
            state.status == ScanStatus.SCANNING -> Hero(R.drawable.ic_wifi, Tone.INFO,
                stringResource(R.string.scanning), stringResource(R.string.scanning_line), busy = true)
            problem == null -> Hero(R.drawable.ic_wifi, Tone.INFO, stringResource(title), stringResource(line))
            else -> Hero(problem.icon, Tone.NEUTRAL, stringResource(problem.title),
                if (state.status == ScanStatus.LIMITED && wait == 0L) stringResource(R.string.ready)
                else stringResource(problem.line, wait))
        }
        if (problem != null) old()
    }
}

@Composable
private fun ProblemActions(status: ScanStatus, wait: Long, scan: () -> Unit) {
    val context = LocalContext.current
    val settings = status.settings(context)
    if (settings == null) {
        PrimaryButton(R.string.retry, scan, enabled = wait == 0L)
    } else {
        PrimaryButton(R.string.open_settings, {
            try {
                context.startActivity(settings)
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        })
        TextButton(scan) { Text(stringResource(R.string.retry)) }
    }
}

private fun ScanStatus.settings(context: Context): Intent? = when (this) {
    ScanStatus.LOCATION_OFF -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    ScanStatus.WIFI_OFF -> Intent(Settings.ACTION_WIFI_SETTINGS)
    ScanStatus.DENIED -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null))
    else -> null
}

@Composable
private fun PermissionNote() {
    var open by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(R.string.permission_note), style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    TextButton({ open = !open }) { Text(stringResource(R.string.why)) }
    if (open) Text(stringResource(R.string.why_text), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
}

/** Keeps example data recognisable. Place it above the scrolling content so that it stays visible. */
@Composable
fun DemoBar(examples: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(start = 20.dp, top = 4.dp, end = 20.dp).testTag("demo-bar"), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Badge(R.string.demo)
        TextButton({ examples(false) }) { Text(stringResource(R.string.leave_samples)) }
    }
}
