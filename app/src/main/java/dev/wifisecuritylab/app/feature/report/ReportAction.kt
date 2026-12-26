package dev.wifisecuritylab.app.feature.report

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.domain.report.maskedReportOrNull
import dev.wifisecuritylab.app.domain.wifi.ScanState
import kotlinx.coroutines.*

class ReportModel : ViewModel() {
    var preview by mutableStateOf<String?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<Int?>(null)
        private set

    fun show(text: String?) {
        if (busy) return
        preview = text
        message = null
    }

    fun start() {
        busy = true
        message = null
    }

    fun failed() {
        busy = false
        message = R.string.report_failed
    }

    fun save(resolver: ContentResolver, uri: Uri?) {
        if (!busy) return
        if (uri == null) {
            busy = false
            return
        }
        val text = preview ?: return failed()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    require(uri.scheme == ContentResolver.SCHEME_CONTENT)
                    val stream = checkNotNull(resolver.openOutputStream(uri, "wt"))
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(text) }
                }
                message = R.string.report_saved
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed()
            } finally {
                busy = false
            }
        }
    }
}

@Composable
fun ReportAction(state: ScanState, model: ReportModel = viewModel()) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val report = remember(state) { state.maskedReportOrNull() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) {
        model.save(context.contentResolver, it)
    }
    LaunchedEffect(report) { if (report == null) model.show(null) }
    if (report == null) return
    OutlinedButton(onClick = { model.show(report.render(resources)) }) {
        Text(stringResource(R.string.report_open))
    }
    val text = model.preview ?: return
    AlertDialog(
        onDismissRequest = { model.show(null) },
        title = { Text(stringResource(R.string.report_title), Modifier.semantics { heading() }) },
        text = {
            Column {
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    Text(text, Modifier.testTag("report-preview"))
                    Text(stringResource(R.string.report_privacy), style = MaterialTheme.typography.bodySmall)
                }
                model.message?.let {
                    Text(stringResource(it), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        },
        confirmButton = {
            Button(enabled = !model.busy, onClick = {
                model.start()
                try {
                    launcher.launch("WiFiSecurityLab.txt")
                } catch (_: ActivityNotFoundException) {
                    model.failed()
                } catch (_: SecurityException) {
                    model.failed()
                }
            }) { Text(stringResource(if (model.busy) R.string.report_saving else R.string.report_save)) }
        },
        dismissButton = {
            TextButton(enabled = !model.busy, onClick = { model.show(null) }) {
                Text(stringResource(R.string.report_close))
            }
        }
    )
}
