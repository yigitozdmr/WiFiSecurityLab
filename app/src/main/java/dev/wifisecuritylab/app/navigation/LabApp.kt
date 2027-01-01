package dev.wifisecuritylab.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.wifisecuritylab.app.feature.report.ReportAction
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.feature.overview.*
import dev.wifisecuritylab.app.feature.history.HistoryScreen
import dev.wifisecuritylab.app.feature.home.MyNetwork
import dev.wifisecuritylab.app.feature.password.PasswordLab
import dev.wifisecuritylab.app.feature.education.EducationLab
import dev.wifisecuritylab.app.domain.wifi.ScanStatus

private enum class Page(@get:StringRes val label: Int, @get:DrawableRes val icon: Int) {
    Home(R.string.home, R.drawable.ic_home),
    Networks(R.string.networks, R.drawable.ic_wifi),
    Analysis(R.string.analysis, R.drawable.ic_shield),
    Password(R.string.password, R.drawable.ic_key),
    Education(R.string.education, R.drawable.ic_book),
    History(R.string.history, R.drawable.ic_history),
    Settings(R.string.settings, R.drawable.ic_settings)
}

private val primaryPages = Page.entries.filterNot { it == Page.History || it == Page.Settings }

@Composable
fun LabApp(model: OverviewViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle(initialValue = null)
    val historyError by model.historyError.collectAsStateWithLifecycle()
    val home by model.home.collectAsStateWithLifecycle()
    val overview = state.overview
    val startScan = rememberScanAction(model)
    LabTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
                val rail = maxWidth >= 600.dp
                val expanded = maxWidth >= 840.dp
                val nav = rememberNavController()
                val entry by nav.currentBackStackEntryAsState()
                val current = entry?.destination?.route ?: Page.Home.name
                val navigate: (Page) -> Unit = { page ->
                    if (current != page.name) nav.navigate(page.name) {
                        popUpTo(Page.Home.name)
                        launchSingleTop = true
                    }
                }
                Row {
                    if (rail) SideBar(current, navigate)
                    Column(Modifier.weight(1f)) {
                        Header(state.demo, { navigate(Page.History) }, { navigate(Page.Settings) })
                        NavHost(nav, Page.Home.name, Modifier.weight(1f)) {
                            Page.entries.forEach { page ->
                                composable(page.name) {
                                    Column(
                                        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                                            .padding(horizontal = if (rail) 28.dp else 18.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        val title = when (page) {
                                            Page.Home -> R.string.my_network
                                            Page.Password -> R.string.password_title
                                            Page.Education -> R.string.education_title
                                            else -> page.label
                                        }
                                        Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold)
                                        if (page == Page.Home) {
                                            ScanControls(state, startScan, model::showExamples,
                                                R.string.home_intro, R.string.check_network)
                                            if (state.demo || state.refreshedAtMs != null) {
                                                MyNetwork(state, home, model::answerOwnership, startScan,
                                                    onPassword = { navigate(Page.Password) })
                                            }
                                        } else if (page == Page.Networks || page == Page.Analysis) {
                                            ScanControls(state, startScan, model::showExamples)
                                        }
                                        when (page) {
                                            Page.Password -> PasswordLab(expanded)
                                            Page.Education -> EducationLab(expanded)
                                            Page.Settings -> {
                                                Settings(state.demo, model::showExamples)
                                                OutlinedButton(onClick = { navigate(Page.History) }) {
                                                    Text(stringResource(R.string.history))
                                                }
                                            }
                                            Page.History -> HistoryScreen(history, historyError,
                                                state.status == ScanStatus.SCANNING,
                                                model::setHistory, model::deleteScan, model::clearHistory)
                                            else -> if (overview.networks.isNotEmpty()) when (page) {
                                                Page.Home -> {
                                                    Text(stringResource(R.string.nearby), Modifier.semantics { heading() },
                                                        style = MaterialTheme.typography.titleLarge)
                                                    ReportAction(state)
                                                    Dashboard(overview, expanded,
                                                        onNetworks = { navigate(Page.Networks) },
                                                        onAnalysis = { navigate(Page.Analysis) })
                                                }
                                                Page.Networks -> NetworkExplorer(overview)
                                                Page.Analysis -> Analysis(overview)
                                                else -> Unit
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (!rail) BottomBar(current, navigate)
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(demo: Boolean, openHistory: () -> Unit, openSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        // The logo is drawn for a dark background, like the launcher icon.
        Image(painterResource(R.drawable.ic_lab), null,
            Modifier.size(56.dp).background(colorResource(R.color.navy), RoundedCornerShape(16.dp)))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold)
            Text(stringResource(if (demo) R.string.demo else R.string.offline),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = openHistory, modifier = Modifier.testTag("history")) {
            Icon(painterResource(R.drawable.ic_history), stringResource(R.string.history))
        }
        IconButton(onClick = openSettings, modifier = Modifier.testTag("settings")) {
            Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
        }
    }
}

@Composable
private fun SideBar(current: String, navigate: (Page) -> Unit) {
    Column(Modifier.fillMaxHeight().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState())
        .padding(vertical = 12.dp).testTag("rail"), horizontalAlignment = Alignment.CenterHorizontally) {
        primaryPages.forEach { page ->
            NavigationRailItem(current == page.name, { navigate(page) },
                modifier = Modifier.testTag("nav-${page.name}"),
                icon = { Icon(painterResource(page.icon), null) },
                label = { Text(stringResource(page.label)) })
        }
    }
}

@Composable
private fun BottomBar(current: String, navigate: (Page) -> Unit) {
    NavigationBar(windowInsets = WindowInsets(0), modifier = Modifier.testTag("bottom")) {
        primaryPages.forEach { page ->
            NavigationBarItem(current == page.name, { navigate(page) },
                modifier = Modifier.testTag("nav-${page.name}"),
                icon = { Icon(painterResource(page.icon), null) },
                label = { Text(stringResource(page.label)) })
        }
    }
}

@Composable
private fun Settings(enabled: Boolean, change: (Boolean) -> Unit) {
    Panel {
        Row(Modifier.fillMaxWidth().toggleable(enabled, role = Role.Switch, onValueChange = change),
            verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.samples), Modifier.weight(1f))
            Switch(enabled, onCheckedChange = null)
        }
        Text(stringResource(R.string.session), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(R.string.privacy))
    }
}
