package dev.wifisecuritylab.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Notice
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.home.*
import dev.wifisecuritylab.app.domain.wifi.Connection
import dev.wifisecuritylab.app.domain.wifi.ScanState
import dev.wifisecuritylab.app.feature.overview.advice
import dev.wifisecuritylab.app.feature.overview.explanation
import dev.wifisecuritylab.app.feature.overview.title

private val HomeIssue.title get() = when (this) {
    HomeIssue.OPEN -> R.string.issue_open
    HomeIssue.OPEN_TWIN -> R.string.issue_twin
    HomeIssue.WEP -> R.string.issue_wep
    HomeIssue.OLD_ENCRYPTION -> R.string.issue_old
    HomeIssue.WPS -> R.string.issue_wps
    HomeIssue.NO_WPA3 -> R.string.issue_wpa3
}

private val HomeIssue.reason get() = when (this) {
    HomeIssue.OPEN -> R.string.reason_open
    HomeIssue.OPEN_TWIN -> R.string.reason_twin
    HomeIssue.WEP -> R.string.reason_wep
    HomeIssue.OLD_ENCRYPTION -> R.string.reason_old
    HomeIssue.WPS -> R.string.reason_wps
    HomeIssue.NO_WPA3 -> R.string.reason_wpa3
}

private val HomeIssue.fix get() = when (this) {
    HomeIssue.OPEN -> R.string.fix_open
    HomeIssue.OPEN_TWIN -> R.string.fix_twin
    HomeIssue.WEP -> R.string.fix_wep
    HomeIssue.OLD_ENCRYPTION -> R.string.fix_old
    HomeIssue.WPS -> R.string.fix_wps
    HomeIssue.NO_WPA3 -> R.string.fix_wpa3
}

private val HomeIssue.shortName get() = when (this) {
    HomeIssue.OPEN -> R.string.short_open
    HomeIssue.OPEN_TWIN -> R.string.short_twin
    HomeIssue.WEP -> R.string.short_wep
    HomeIssue.OLD_ENCRYPTION -> R.string.short_old
    HomeIssue.WPS -> R.string.short_wps
    HomeIssue.NO_WPA3 -> R.string.short_wpa3
}

@Composable
fun MyNetwork(
    state: ScanState,
    session: HomeSession,
    answer: (Boolean) -> Unit,
    recheck: () -> Unit,
    onPassword: () -> Unit,
) {
    when (val connection = state.overview.connection) {
        Connection.None -> Notice(R.string.home_none, R.string.home_none_tip)
        Connection.Unverified -> Notice(R.string.home_unverified, R.string.home_unverified_tip)
        is Connection.Known -> {
            val check = session.check ?: return
            Result(check, session, answer)
            when (session.owned) {
                true -> {
                    if (check.issues.isNotEmpty()) {
                        RouterGuide(check, connection.gateway, state.status, recheck.takeUnless { state.demo })
                    }
                    OwnerChecklist(onPassword)
                }
                false -> GuestGuide(check)
                null -> Unit
            }
        }
    }
}

@Composable
private fun Result(check: HomeCheck, session: HomeSession, answer: (Boolean) -> Unit) {
    val network = check.network
    Panel(Modifier.testTag("home-${check.verdict}")) {
        Text(network.name.ifBlank { stringResource(R.string.hidden) }, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.home_protection, stringResource(network.protocol.title)),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        val (headline, color) = when (check.verdict) {
            Verdict.ACTION -> stringResource(R.string.home_action, check.urgent) to MaterialTheme.colorScheme.tertiary
            Verdict.UNCLEAR -> stringResource(R.string.home_unclear) to MaterialTheme.colorScheme.onSurface
            Verdict.IMPROVE -> stringResource(R.string.home_improve) to MaterialTheme.colorScheme.secondary
            Verdict.GOOD -> stringResource(R.string.home_good) to MaterialTheme.colorScheme.primary
        }
        Text(headline, style = MaterialTheme.typography.headlineSmall, color = color)
        Progress(session)
        if (check.verdict == Verdict.UNCLEAR) {
            Text(stringResource(network.protocol.explanation))
            Text(stringResource(network.protocol.advice))
        }
        check.issues.forEach { Issue(it, showFix = session.owned == true) }
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        Ownership(session.owned, answer)
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        if (check.broadcasts > 1) {
            Text(stringResource(R.string.home_group, check.broadcasts), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(stringResource(R.string.home_limits), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Progress(session: HomeSession) {
    val message = when {
        session.incomplete -> stringResource(R.string.home_incomplete)
        session.fixed.isNotEmpty() -> {
            val names = session.fixed.map { stringResource(it.shortName) }
            stringResource(R.string.home_fixed, names.joinToString(", "))
        }
        session.unchanged && session.owned == true -> stringResource(R.string.home_unchanged)
        else -> return
    }
    Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = if (session.fixed.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Ownership(owned: Boolean?, answer: (Boolean) -> Unit) {
    Text(stringResource(R.string.owner_question), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(R.string.owner_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(owned == true, { answer(true) }, { Text(stringResource(R.string.owner_yes)) })
        FilterChip(owned == false, { answer(false) }, { Text(stringResource(R.string.owner_no)) })
    }
}

@Composable
private fun Issue(issue: HomeIssue, showFix: Boolean) {
    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
    Column(Modifier.semantics(mergeDescendants = true) {}.testTag("issue-$issue"),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(issue.title), style = MaterialTheme.typography.titleMedium,
            color = if (issue.urgent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary)
        Text(stringResource(issue.reason))
        if (showFix) Text(stringResource(R.string.home_fix, stringResource(issue.fix)), color = MaterialTheme.colorScheme.primary)
    }
}
