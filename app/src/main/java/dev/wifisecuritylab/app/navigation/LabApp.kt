package dev.wifisecuritylab.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.domain.wifi.Connection
import dev.wifisecuritylab.app.domain.wifi.ScanStatus
import dev.wifisecuritylab.app.feature.education.EducationLab
import dev.wifisecuritylab.app.feature.history.HistoryScreen
import dev.wifisecuritylab.app.feature.home.FixFlow
import dev.wifisecuritylab.app.feature.home.HomeActions
import dev.wifisecuritylab.app.feature.home.HomeScreen
import dev.wifisecuritylab.app.feature.overview.*
import dev.wifisecuritylab.app.feature.password.PasswordLab

private enum class Page(@get:StringRes val label: Int, @get:DrawableRes val icon: Int, @get:StringRes val line: Int? = null) {
    Home(R.string.my_network, R.drawable.ic_shield),
    Networks(R.string.surroundings, R.drawable.ic_wifi),
    Tools(R.string.tools, R.drawable.ic_tools),
    Password(R.string.tool_password, R.drawable.ic_key, R.string.tool_password_line),
    Education(R.string.tool_education, R.drawable.ic_book, R.string.tool_education_line),
    History(R.string.history, R.drawable.ic_history, R.string.tool_history_line),
    Settings(R.string.settings, R.drawable.ic_settings, R.string.tool_settings_line),
    Fix(R.string.fix_title, R.drawable.ic_router),
}

private val primaryPages = listOf(Page.Home, Page.Networks, Page.Tools)
private val toolPages = listOf(Page.Password, Page.Education, Page.History, Page.Settings)

@Composable
fun LabApp(model: OverviewViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle(initialValue = null)
    val historyError by model.historyError.collectAsStateWithLifecycle()
    val home by model.home.collectAsStateWithLifecycle()
    val startScan = rememberScanAction(model)
    LabTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val insets = WindowInsets.safeDrawing
                val sides = insets.only(WindowInsetsSides.Horizontal).asPaddingValues()
                val direction = LocalLayoutDirection.current
                val width = maxWidth - sides.calculateStartPadding(direction) - sides.calculateEndPadding(direction)
                val rail = width >= 600.dp
                val expanded = width >= 840.dp
                val nav = rememberNavController()
                val entry by nav.currentBackStackEntryAsState()
                val current = Page.entries.firstOrNull { it.name == entry?.destination?.route } ?: Page.Home
                val navigate: (Page) -> Unit = { page ->
                    if (current != page) nav.navigate(page.name) {
                        if (page in primaryPages) popUpTo(Page.Home.name)
                        launchSingleTop = true
                    }
                }
                val back: () -> Unit = { nav.popBackStack(Page.Home.name, inclusive = false) }
                val bottomBar = !rail && current != Page.Fix
                // The menus fill the system bar area with their own colour. Only the content keeps clear of it.
                val content = insets.only(WindowInsetsSides.Top +
                    (if (rail) WindowInsetsSides.End else WindowInsetsSides.Horizontal))
                Row {
                    if (rail) SideBar(current, navigate)
                    Column(Modifier.weight(1f)) {
                        NavHost(nav, Page.Home.name, Modifier.weight(1f).windowInsetsPadding(
                            if (bottomBar) content else content.union(insets.only(WindowInsetsSides.Bottom)))) {
                            composable(Page.Home.name) {
                                HomeScreen(state, home, HomeActions(startScan, model::showExamples, model::answerOwnership,
                                    fix = { navigate(Page.Fix) }, password = { navigate(Page.Password) }))
                            }
                            composable(Page.Networks.name) {
                                Surroundings(state, startScan, model::showExamples, expanded)
                            }
                            composable(Page.Tools.name) { Tools(navigate) }
                            composable(Page.Fix.name) {
                                val check = home.check
                                if (check == null) {
                                    LaunchedEffect(Unit) { back() }
                                } else {
                                    FixFlow(check.issues, (state.overview.connection as? Connection.Known)?.gateway,
                                        startScan.takeUnless { state.demo }, back)
                                }
                            }
                            toolPages.forEach { page ->
                                composable(page.name) {
                                    val wide = page == Page.Password || page == Page.Education
                                    SubPage(page.label, if (wide) Dp.Unspecified else FocusWidth, { nav.popBackStack() }) {
                                        when (page) {
                                            Page.Password -> PasswordLab(expanded)
                                            Page.Education -> EducationLab(expanded)
                                            Page.History -> HistoryScreen(history, historyError,
                                                state.status == ScanStatus.SCANNING,
                                                model::setHistory, model::deleteScan, model::clearHistory)
                                            else -> Settings(state.demo, model::showExamples)
                                        }
                                    }
                                }
                            }
                        }
                        if (bottomBar) BottomBar(current, navigate)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubPage(@StringRes title: Int, width: Dp, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        BackBar(stringResource(title), back, Modifier.widthIn(max = width))
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = width).fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
        }
    }
}

@Composable
private fun Tools(navigate: (Page) -> Unit) {
    FocusPage {
        Text(stringResource(R.string.tools), Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        RowPanel {
            toolPages.forEach { page ->
                LinkRow(page.icon, stringResource(page.label), page.line?.let { stringResource(it) },
                    { navigate(page) }, Modifier.testTag("tool-${page.name}"))
            }
        }
    }
}

/** Sub-pages keep the tab selected that they were opened from in the menu. */
private fun Page.belongsTo(tab: Page) = this == tab || (tab == Page.Tools && this in toolPages) ||
    (tab == Page.Home && this == Page.Fix)

@Composable
private fun SideBar(current: Page, navigate: (Page) -> Unit) {
    Column(Modifier.fillMaxHeight().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState())
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
        .padding(vertical = 12.dp).testTag("rail"), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        primaryPages.forEach { page ->
            NavigationRailItem(current.belongsTo(page), { navigate(page) },
                modifier = Modifier.testTag("nav-${page.name}"),
                icon = { Icon(painterResource(page.icon), null) },
                label = { Text(stringResource(page.label)) })
        }
    }
}

@Composable
private fun BottomBar(current: Page, navigate: (Page) -> Unit) {
    NavigationBar(windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        modifier = Modifier.testTag("bottom")) {
        primaryPages.forEach { page ->
            NavigationBarItem(current.belongsTo(page), { navigate(page) },
                modifier = Modifier.testTag("nav-${page.name}"),
                icon = { Icon(painterResource(page.icon), null) },
                label = { Text(stringResource(page.label)) })
        }
    }
}

@Composable
private fun Settings(enabled: Boolean, change: (Boolean) -> Unit) {
    Panel {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("samples-toggle")
            .toggleable(enabled, role = Role.Switch, onValueChange = change),
            verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.samples), Modifier.weight(1f))
            Switch(enabled, onCheckedChange = null)
        }
        Text(stringResource(R.string.session), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Panel { Text(stringResource(R.string.privacy)) }
}
