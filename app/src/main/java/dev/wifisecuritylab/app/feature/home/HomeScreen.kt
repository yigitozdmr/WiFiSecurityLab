package dev.wifisecuritylab.app.feature.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.domain.home.*
import dev.wifisecuritylab.app.domain.wifi.Connection
import dev.wifisecuritylab.app.domain.wifi.ScanState
import dev.wifisecuritylab.app.domain.wifi.ScanStatus
import dev.wifisecuritylab.app.feature.overview.*

private class IssueText(val title: Int, val line: Int, val detail: Int, val short: Int)

private val HomeIssue.text get() = when (this) {
    HomeIssue.OPEN ->
        IssueText(R.string.issue_open, R.string.issue_open_line, R.string.issue_open_detail, R.string.short_open)
    HomeIssue.OPEN_TWIN ->
        IssueText(R.string.issue_twin, R.string.issue_twin_line, R.string.issue_twin_detail, R.string.short_twin)
    HomeIssue.WEP ->
        IssueText(R.string.issue_wep, R.string.issue_wep_line, R.string.issue_wep_detail, R.string.short_wep)
    HomeIssue.OLD_ENCRYPTION ->
        IssueText(R.string.issue_old, R.string.issue_old_line, R.string.issue_old_detail, R.string.short_old)
    HomeIssue.WPS ->
        IssueText(R.string.issue_wps, R.string.issue_wps_line, R.string.issue_wps_detail, R.string.short_wps)
    HomeIssue.NO_WPA3 ->
        IssueText(R.string.wpa3_tip, R.string.wpa3_tip_line, R.string.wpa3_detail, R.string.short_wpa3)
}

class HomeActions(
    val scan: () -> Unit,
    val examples: (Boolean) -> Unit,
    val answer: (Boolean?) -> Unit,
    val fix: () -> Unit,
    val password: () -> Unit,
)

internal fun Context.open(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}

@Composable
fun HomeScreen(state: ScanState, session: HomeSession, actions: HomeActions) {
    if (!state.demo && state.status != ScanStatus.FRESH) {
        ScanPage(state, actions.scan, actions.examples, R.string.home_idle, R.string.home_idle_line, R.string.home_check) {
            OldResult(state, session)
        }
        return
    }
    when (val connection = state.overview.connection) {
        Connection.None -> NoResult(R.string.home_none, R.string.home_none_line, actions.scan)
        Connection.Unverified -> NoResult(R.string.home_unverified, R.string.home_unverified_line, actions.scan)
        is Connection.Known -> session.check?.let { Result(it, state, session, actions) }
    }
}

@Composable
private fun NoResult(title: Int, line: Int, scan: () -> Unit) {
    FocusPage(Modifier.testTag("scan-FRESH"), bottom = { PrimaryButton(R.string.home_recheck, scan) }) {
        Hero(R.drawable.ic_wifi, Tone.NEUTRAL, stringResource(title), stringResource(line))
    }
}

@Composable
private fun headline(check: HomeCheck) = when (check.verdict) {
    Verdict.ACTION -> stringResource(R.string.home_action, check.urgent)
    Verdict.UNCLEAR -> stringResource(R.string.home_unclear)
    Verdict.IMPROVE, Verdict.GOOD -> stringResource(R.string.home_good)
}

@Composable
private fun HomeCheck.name() = network.name.ifBlank { stringResource(R.string.hidden) }

/** A failed refresh keeps the last result, but never as the current one. */
@Composable
private fun OldResult(state: ScanState, session: HomeSession) {
    val check = session.check ?: return
    val time = state.refreshedAtMs ?: return
    RowPanel {
        DetailRow(R.drawable.ic_history, Tone.NEUTRAL, stringResource(R.string.home_old, headline(check)),
            formatTime(time), null)
    }
}

@Composable
private fun Result(check: HomeCheck, state: ScanState, session: HomeSession, actions: HomeActions) {
    val guest = session.owned == false
    Column(Modifier.fillMaxSize().testTag("home-${check.verdict}"), horizontalAlignment = Alignment.CenterHorizontally) {
        if (state.demo) DemoBar(actions.examples, Modifier.widthIn(max = FocusWidth))
        FocusPage(Modifier.weight(1f), bottom = { ResultActions(check, state, session, actions) }) {
            ResultHero(check, guest)
            Progress(session)
            if (check.verdict != Verdict.ACTION) EncryptionRows(check)
            else if (!guest) RowPanel { check.issues.forEach { IssueRow(it) } }
            session.owned?.let { Ownership(it) { actions.answer(null) } }
            when (session.owned) {
                true -> if (check.urgent == 0) OwnerChecklist(actions.password)
                false -> GuestGuide(check)
                null -> Unit
            }
            if (check.broadcasts > 1) Text(stringResource(R.string.home_group, check.broadcasts),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ResultHero(check: HomeCheck, guest: Boolean) {
    when (check.verdict) {
        Verdict.ACTION -> if (guest) {
            val issues = check.issues.filter { it.urgent }.map { stringResource(it.text.short) }
            Hero(R.drawable.ic_alert, Tone.WARN, stringResource(R.string.home_guest_action),
                "${check.name()} · ${issues.joinToString(", ")}", compact = true)
        } else Hero(R.drawable.ic_alert, Tone.WARN, headline(check), check.name(), compact = true)
        Verdict.UNCLEAR -> Hero(R.drawable.ic_question, Tone.NEUTRAL, headline(check),
            stringResource(check.network.protocol.explanation), compact = true)
        Verdict.IMPROVE, Verdict.GOOD ->
            Hero(R.drawable.ic_check, Tone.GOOD, headline(check), check.name(), compact = true)
    }
}

@Composable
private fun ResultActions(check: HomeCheck, state: ScanState, session: HomeSession, actions: HomeActions) {
    val context = LocalContext.current
    val mine = session.owned == true
    when (session.owned) {
        null -> OwnershipQuestion(actions.answer)
        true -> {
            if (check.urgent > 0) PrimaryButton(R.string.owner_fix, actions.fix)
            if (check.verdict == Verdict.IMPROVE) TextButton(actions.fix) { Text(stringResource(R.string.wpa3_how)) }
        }
        false -> TonalButton(R.string.guest_settings, { context.open(Intent(Settings.ACTION_WIFI_SETTINGS)) },
            Modifier.fillMaxWidth())
    }
    if (!state.demo) {
        if (mine && check.urgent == 0) PrimaryButton(R.string.home_recheck, actions.scan)
        else TextButton(actions.scan) { Text(stringResource(R.string.home_recheck)) }
    }
}

@Composable
private fun IssueRow(issue: HomeIssue) = key(issue) {
    val text = issue.text
    DetailRow(if (issue.urgent) R.drawable.ic_alert else R.drawable.ic_shield, if (issue.urgent) Tone.WARN else Tone.INFO,
        stringResource(text.title), stringResource(text.line), stringResource(text.detail), Modifier.testTag("issue-$issue"))
}

@Composable
private fun EncryptionRows(check: HomeCheck) {
    val protocol = check.network.protocol
    RowPanel {
        if (check.verdict == Verdict.UNCLEAR) {
            DetailRow(R.drawable.ic_lock, Tone.NEUTRAL, check.name(), stringResource(protocol.title),
                stringResource(protocol.advice), Modifier.testTag("encryption"))
        } else {
            DetailRow(R.drawable.ic_lock, Tone.GOOD, stringResource(R.string.encryption), stringResource(protocol.title),
                stringResource(R.string.home_limits), Modifier.testTag("encryption"))
        }
        check.issues.forEach { IssueRow(it) }
    }
}

@Composable
private fun Progress(session: HomeSession) {
    val message = when {
        session.incomplete -> stringResource(R.string.home_incomplete)
        session.fixed.isNotEmpty() -> {
            val names = session.fixed.map { stringResource(it.text.short) }
            stringResource(R.string.home_fixed, names.joinToString(", "))
        }
        session.unchanged && session.owned == true -> stringResource(R.string.home_unchanged)
        else -> return
    }
    Text(message, Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
        color = if (session.fixed.isNotEmpty()) LocalStatusColors.current.good else LocalStatusColors.current.warn)
}

@Composable
private fun Ownership(mine: Boolean, change: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(if (mine) R.string.owner_mine else R.string.owner_other), Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(change) { Text(stringResource(R.string.owner_change)) }
    }
}

@Composable
private fun OwnershipQuestion(answer: (Boolean?) -> Unit) {
    Text(stringResource(R.string.owner_question), Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TonalButton(R.string.owner_yes, { answer(true) }, Modifier.weight(1f))
        TonalButton(R.string.owner_no, { answer(false) }, Modifier.weight(1f))
    }
}

@Composable
private fun OwnerChecklist(onPassword: () -> Unit) {
    val unseen = stringResource(R.string.unseen)
    RowPanel(Modifier.testTag("owner-checklist")) {
        DetailRow(R.drawable.ic_router, Tone.INFO, stringResource(R.string.unseen_admin), unseen,
            stringResource(R.string.unseen_admin_detail))
        DetailRow(R.drawable.ic_shield, Tone.INFO, stringResource(R.string.unseen_update), unseen,
            stringResource(R.string.unseen_update_detail))
        LinkRow(R.drawable.ic_key, stringResource(R.string.unseen_password), null, onPassword)
    }
}

private class Tip(val icon: Int, val title: Int, val line: Int?, val detail: Int?)

private fun tips(check: HomeCheck): List<Tip> = buildList {
    if (check.issues.any { it in setOf(HomeIssue.OPEN, HomeIssue.OPEN_TWIN, HomeIssue.WEP, HomeIssue.OLD_ENCRYPTION) }) {
        add(Tip(R.drawable.ic_bank, R.string.guest_bank, null, R.string.guest_bank_detail))
        add(Tip(R.drawable.ic_question, R.string.guest_name, R.string.guest_name_line, null))
    }
    add(Tip(R.drawable.ic_alert, R.string.guest_install, R.string.guest_install_line, R.string.guest_install_detail))
    add(Tip(R.drawable.ic_exit, R.string.guest_forget, R.string.guest_forget_line, null))
    add(Tip(R.drawable.ic_lock, R.string.guest_https, null, R.string.guest_https_detail))
    add(Tip(R.drawable.ic_key, R.string.guest_accounts, null, R.string.guest_accounts_detail))
}

@Composable
private fun GuestGuide(check: HomeCheck) {
    var all by rememberSaveable { mutableStateOf(false) }
    val tips = remember(check) { tips(check) }
    RowPanel(Modifier.testTag("guest-guide")) {
        (if (all) tips else tips.take(3)).forEach { tip ->
            key(tip.title) {
                DetailRow(tip.icon, Tone.INFO, stringResource(tip.title), tip.line?.let { stringResource(it) },
                    tip.detail?.let { stringResource(it) })
            }
        }
        if (!all) TextButton({ all = true }, Modifier.padding(horizontal = 8.dp)) {
            Text(stringResource(R.string.guest_more))
        }
    }
}
