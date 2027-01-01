package dev.wifisecuritylab.app.feature.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.*
import dev.wifisecuritylab.app.domain.home.*

/** Either a menu path, split at ">", or a sentence when no official guide names the menu. */
private class Menu(@get:StringRes val path: Int? = null, @get:StringRes val note: Int? = null)

// Menu names come from the official guides listed in docs/DECISIONS.md.
private enum class Router(@get:StringRes val label: Int, val security: Menu, val wps: Menu = Menu(note = R.string.path_wps_other)) {
    TP_LINK(R.string.router_tplink, Menu(R.string.path_tplink, R.string.path_tplink_note), Menu(R.string.path_wps_tplink)),
    VESTEL(R.string.router_vestel, Menu(R.string.path_vestel)),
    HUAWEI(R.string.router_huawei, Menu(R.string.path_huawei, R.string.path_huawei_note)),
    KEENETIC(R.string.router_keenetic, Menu(R.string.path_keenetic)),
    PHONE(R.string.router_phone, Menu()),
    OTHER(R.string.router_other, Menu(note = R.string.path_other)),
}

/** [recheck] is null for examples, which cannot be scanned again. */
@Composable
fun FixFlow(issues: List<HomeIssue>, gateway: String?, recheck: (() -> Unit)?, close: () -> Unit) {
    var router by rememberSaveable { mutableStateOf(Router.OTHER) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    val steps = fixSteps(issues, phone = router == Router.PHONE)
    val step = steps[index.coerceIn(steps.indices)]
    val next = { index++; Unit }
    BackHandler(enabled = index > 0) { index-- }
    Column(Modifier.fillMaxSize().testTag("router-guide"), horizontalAlignment = Alignment.CenterHorizontally) {
        BackBar(stringResource(R.string.fix_title), { if (index > 0) index-- else close() },
            Modifier.widthIn(max = FocusWidth)) { if (recheck == null) Badge(R.string.demo) }
        StepProgress(index + 1, steps.size)
        key(step) {
            val button: (@Composable ColumnScope.() -> Unit)? = when (step) {
                // Choosing a model is the action of this step.
                FixStep.MODEL -> null
                FixStep.SAVE -> ({
                    PrimaryButton(if (recheck == null) R.string.fix_done else R.string.home_recheck, {
                        recheck?.invoke()
                        close()
                    })
                })
                else -> ({ PrimaryButton(R.string.fix_next, next) })
            }
            FocusPage(Modifier.weight(1f), button, centered = true) {
                when (step) {
                    FixStep.MODEL -> ModelStep { router = it; next() }
                    FixStep.ROUTER_PAGE -> RouterPageStep(gateway)
                    FixStep.PHONE -> PhoneStep()
                    FixStep.SECURITY -> SecurityStep(issues, router.security)
                    FixStep.TWIN -> StepText(R.string.fix_twin, R.string.fix_twin_line)
                    FixStep.WPS -> {
                        StepText(R.string.fix_wps, R.string.fix_wps_line)
                        MenuPath(router.wps)
                    }
                    FixStep.SAVE -> StepText(R.string.fix_save,
                        if (router == Router.PHONE) R.string.fix_save_phone else R.string.fix_save_line)
                }
            }
        }
    }
}

@Composable
private fun StepProgress(current: Int, total: Int) {
    Column(Modifier.widthIn(max = FocusWidth).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { i ->
                val color = if (i < current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                Box(Modifier.weight(1f).height(6.dp).background(color, CircleShape))
            }
        }
        Text(stringResource(R.string.fix_step, current, total), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StepText(@StringRes title: Int, @StringRes line: Int) {
    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold)
    Text(stringResource(line), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun ModelStep(choose: (Router) -> Unit) {
    StepText(R.string.fix_model, R.string.fix_model_line)
    RowPanel {
        Router.entries.forEach { option ->
            val icon = when (option) {
                Router.PHONE -> R.drawable.ic_wifi
                Router.OTHER -> R.drawable.ic_question
                else -> R.drawable.ic_router
            }
            LinkRow(icon, stringResource(option.label), null, { choose(option) }, Modifier.testTag("router-$option"))
        }
    }
}

@Composable
private fun RouterPageStep(gateway: String?) {
    val context = LocalContext.current
    var failed by remember { mutableStateOf(false) }
    StepText(R.string.fix_page, R.string.fix_page_login)
    Panel {
        if (gateway == null) {
            Text(stringResource(R.string.fix_page_label), style = MaterialTheme.typography.titleMedium)
        } else {
            Text(gateway, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            TonalButton(R.string.fix_page_open, {
                failed = !context.open(Intent(Intent.ACTION_VIEW, Uri.parse("http://$gateway")))
            }, Modifier.fillMaxWidth())
            if (failed) Text(stringResource(R.string.fix_page_failed), color = LocalStatusColors.current.warn)
        }
    }
}

@Composable
private fun SecurityStep(issues: List<HomeIssue>, menu: Menu) {
    StepText(R.string.fix_security, when {
        HomeIssue.OPEN in issues -> R.string.fix_security_open
        HomeIssue.WEP in issues || HomeIssue.OLD_ENCRYPTION in issues -> R.string.fix_security_line
        else -> R.string.fix_security_wpa3
    })
    MenuPath(menu, R.string.fix_security_old.takeIf { HomeIssue.OLD_ENCRYPTION in issues })
}

@Composable
private fun PhoneStep() {
    Text(stringResource(R.string.fix_phone), Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    RowPanel {
        DetailRow(R.drawable.ic_settings, Tone.INFO, stringResource(R.string.fix_phone_open), null, null)
        DetailRow(R.drawable.ic_lock, Tone.INFO, stringResource(R.string.fix_phone_type),
            stringResource(R.string.fix_phone_type_line), null)
        DetailRow(R.drawable.ic_key, Tone.INFO, stringResource(R.string.fix_phone_password), null, null)
    }
}

/** One menu name of the path. The number shows the order in which the menus are opened. */
@Composable
private fun MenuRow(number: Int, name: String) {
    val badge = with(LocalDensity.current) { 28.sp.toDp() }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(badge).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center) {
            Text(number.toString(), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Text(name, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun MenuPath(menu: Menu, @StringRes caution: Int? = null) {
    var lost by rememberSaveable { mutableStateOf(false) }
    Panel {
        menu.path?.let { path ->
            val parts = stringResource(path).split(" > ")
            Text(stringResource(R.string.path_menu), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(Modifier.testTag("menu-path").clearAndSetSemantics { contentDescription = parts.joinToString(", ") },
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                parts.forEachIndexed { i, part -> MenuRow(i + 1, part) }
            }
        }
        menu.note?.let { Text(stringResource(it)) }
        caution?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    TextButton({ lost = !lost }) { Text(stringResource(R.string.fix_lost)) }
    if (lost) Text(stringResource(R.string.fix_lost_line))
}
