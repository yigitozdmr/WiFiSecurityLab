package dev.wifisecuritylab.app.feature.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.home.HomeCheck
import dev.wifisecuritylab.app.domain.home.HomeIssue
import dev.wifisecuritylab.app.domain.wifi.ScanStatus

// Menu names come from the official guides listed in docs/DECISIONS.md.
internal enum class Router(
    @get:StringRes val label: Int,
    @get:StringRes val security: Int,
    @get:StringRes val wps: Int = R.string.path_wps_other,
) {
    OTHER(R.string.router_other, R.string.path_other),
    TP_LINK(R.string.router_tplink, R.string.path_tplink, R.string.path_wps_tplink),
    VESTEL(R.string.router_vestel, R.string.path_vestel),
    HUAWEI(R.string.router_huawei, R.string.path_huawei),
    KEENETIC(R.string.router_keenetic, R.string.path_keenetic),
    PHONE(R.string.router_phone, R.string.guide_phone),
}

private fun Context.open(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}

@Composable
private fun Title(@StringRes text: Int) {
    Text(stringResource(text), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

/** [recheck] is null for examples, which cannot be scanned again. */
@Composable
internal fun RouterGuide(check: HomeCheck, gateway: String?, status: ScanStatus, recheck: (() -> Unit)?) {
    var router by rememberSaveable { mutableStateOf(Router.OTHER) }
    Panel(Modifier.testTag("router-guide")) {
        Title(R.string.guide_title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Router.entries.forEach { option ->
                FilterChip(router == option, { router = option }, { Text(stringResource(option.label)) })
            }
        }
        if (router == Router.PHONE) Text(stringResource(router.security)) else RouterSteps(check, router, gateway)
        if (recheck != null) {
            Button(onClick = recheck, enabled = status != ScanStatus.SCANNING, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.guide_recheck))
            }
            if (status != ScanStatus.FRESH && status != ScanStatus.SCANNING) {
                Text(stringResource(R.string.guide_failed), color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
private fun RouterSteps(check: HomeCheck, router: Router, gateway: String?) {
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    if (gateway == null) {
        Text(stringResource(R.string.guide_open_label))
    } else {
        Text(stringResource(R.string.guide_open, gateway))
        OutlinedButton(onClick = {
            failed = !context.open(Intent(Intent.ACTION_VIEW, Uri.parse("http://$gateway")))
        }) { Text(stringResource(R.string.guide_browser)) }
        if (failed) Text(stringResource(R.string.guide_browser_failed), color = MaterialTheme.colorScheme.tertiary)
    }
    Text(stringResource(R.string.guide_login))
    Text(stringResource(R.string.guide_model))
    if (check.issues.any { it != HomeIssue.WPS }) {
        Text(stringResource(R.string.guide_security, stringResource(router.security)), color = MaterialTheme.colorScheme.primary)
    }
    if (HomeIssue.WPS in check.issues) {
        Text(stringResource(R.string.guide_wps, stringResource(router.wps)), color = MaterialTheme.colorScheme.primary)
    }
    Text(stringResource(R.string.guide_save))
}

@Composable
internal fun OwnerChecklist(onPassword: () -> Unit) {
    Panel(Modifier.testTag("owner-checklist")) {
        Title(R.string.unseen_title)
        listOf(R.string.unseen_admin, R.string.unseen_update, R.string.unseen_password).forEach {
            Text(stringResource(R.string.bullet, stringResource(it)))
        }
        OutlinedButton(onClick = onPassword) { Text(stringResource(R.string.unseen_generate)) }
    }
}

@Composable
internal fun GuestGuide(check: HomeCheck) {
    val context = LocalContext.current
    val risky = check.issues.any { it in setOf(HomeIssue.OPEN, HomeIssue.OPEN_TWIN, HomeIssue.WEP, HomeIssue.OLD_ENCRYPTION) }
    val tips = buildList {
        if (risky) {
            add(R.string.guest_risky)
            add(R.string.guest_name)
        }
        add(R.string.guest_https)
        add(R.string.guest_install)
        add(R.string.guest_accounts)
        add(R.string.guest_forget)
    }
    Panel(Modifier.testTag("guest-guide")) {
        Title(R.string.guest_title)
        if (check.issues.isNotEmpty()) {
            Text(stringResource(R.string.guest_admin), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        tips.forEach { Text(stringResource(R.string.bullet, stringResource(it))) }
        OutlinedButton(onClick = { context.open(Intent(Settings.ACTION_WIFI_SETTINGS)) }) {
            Text(stringResource(R.string.guest_settings))
        }
    }
}
