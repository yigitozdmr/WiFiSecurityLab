package dev.wifisecuritylab.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.LabColors
import dev.wifisecuritylab.app.core.designsystem.Notice
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.home.*
import dev.wifisecuritylab.app.domain.wifi.Connection
import dev.wifisecuritylab.app.domain.wifi.Overview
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

@Composable
fun MyNetwork(data: Overview) {
    when (val connection = data.connection) {
        Connection.None -> Notice(R.string.home_none, R.string.home_none_tip)
        Connection.Unverified -> Notice(R.string.home_unverified, R.string.home_unverified_tip)
        is Connection.Known -> {
            val check = remember(data) { checkHome(connection.point, data.networks) }
            Result(check)
        }
    }
}

@Composable
private fun Result(check: HomeCheck) {
    val network = check.network
    Panel(Modifier.testTag("home-${check.verdict}")) {
        Text(network.name.ifBlank { stringResource(R.string.hidden) }, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.home_protection, stringResource(network.protocol.title)),
            color = LabColors.onSurfaceVariant)
        val (headline, color) = when (check.verdict) {
            Verdict.ACTION -> stringResource(R.string.home_action, check.urgent) to LabColors.tertiary
            Verdict.UNCLEAR -> stringResource(R.string.home_unclear) to LabColors.onSurface
            Verdict.IMPROVE -> stringResource(R.string.home_improve) to LabColors.secondary
            Verdict.GOOD -> stringResource(R.string.home_good) to LabColors.primary
        }
        Text(headline, style = MaterialTheme.typography.headlineSmall, color = color)
        if (check.verdict == Verdict.UNCLEAR) {
            Text(stringResource(network.protocol.explanation))
            Text(stringResource(network.protocol.advice))
        }
        check.issues.forEach { Issue(it) }
        HorizontalDivider(color = LabColors.surfaceVariant)
        if (check.broadcasts > 1) {
            Text(stringResource(R.string.home_group, check.broadcasts), color = LabColors.onSurfaceVariant)
        }
        Text(stringResource(R.string.home_limits), color = LabColors.onSurfaceVariant)
    }
}

@Composable
private fun Issue(issue: HomeIssue) {
    HorizontalDivider(color = LabColors.surfaceVariant)
    Column(Modifier.semantics(mergeDescendants = true) {}.testTag("issue-$issue"),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(issue.title), style = MaterialTheme.typography.titleMedium,
            color = if (issue.urgent) LabColors.tertiary else LabColors.secondary)
        Text(stringResource(issue.reason))
        Text(stringResource(R.string.home_fix, stringResource(issue.fix)), color = LabColors.primary)
    }
}
