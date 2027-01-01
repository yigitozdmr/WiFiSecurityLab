package dev.wifisecuritylab.app.core.designsystem

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.wifisecuritylab.app.R

private val CardShape = RoundedCornerShape(22.dp)
internal val FocusWidth = 560.dp

enum class Tone { INFO, GOOD, WARN, NEUTRAL }

private val Tone.strong: Color @Composable @ReadOnlyComposable get() = when (this) {
    Tone.INFO -> MaterialTheme.colorScheme.primary
    Tone.GOOD -> LocalStatusColors.current.good
    Tone.WARN -> LocalStatusColors.current.warn
    Tone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
}

private val Tone.pale: Color @Composable @ReadOnlyComposable get() = when (this) {
    Tone.INFO -> MaterialTheme.colorScheme.secondaryContainer
    Tone.GOOD -> LocalStatusColors.current.goodContainer
    Tone.WARN -> LocalStatusColors.current.warnContainer
    Tone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = CardShape) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** A card of rows that handle their own touch area. */
@Composable
fun RowPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = CardShape) {
        Column(Modifier.padding(vertical = 6.dp), content = content)
    }
}

/** The single result of a screen: an icon, a headline and at most one short line. */
@Composable
fun Hero(@DrawableRes icon: Int, tone: Tone, title: String, line: String?, busy: Boolean = false, compact: Boolean = false) {
    val ring = if (compact) 96.dp else 148.dp
    val disc = if (tone == Tone.WARN) LocalStatusColors.current.warnDisc else tone.strong
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(ring).background(tone.pale, CircleShape), contentAlignment = Alignment.Center) {
            if (busy) CircularProgressIndicator(Modifier.fillMaxSize(), strokeWidth = 6.dp)
            Box(Modifier.size(ring * 0.78f).background(disc, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), null, Modifier.size(ring * 0.38f), tint = MaterialTheme.colorScheme.surface)
            }
        }
        Text(title, Modifier.padding(top = 8.dp).semantics {
            heading()
            liveRegion = LiveRegionMode.Polite
        }, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center)
        line?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PrimaryButton(@StringRes text: Int, onClick: () -> Unit, enabled: Boolean = true) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("primary"), enabled,
        shape = RoundedCornerShape(18.dp)) {
        Text(stringResource(text), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
fun TonalButton(@StringRes text: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick, modifier.heightIn(min = 52.dp), shape = RoundedCornerShape(18.dp)) {
        Text(stringResource(text), textAlign = TextAlign.Center)
    }
}

@Composable
private fun RowBody(@DrawableRes icon: Int, tone: Tone, title: String, line: String?, @DrawableRes end: Int?) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(42.dp).background(tone.pale, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), null, Modifier.size(22.dp), tint = tone.strong)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            line?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        end?.let { Icon(painterResource(it), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Shows [detail] only after a tap. Without a detail the row is plain text. */
@Composable
fun DetailRow(@DrawableRes icon: Int, tone: Tone, title: String, line: String?, detail: String?,
              modifier: Modifier = Modifier) {
    var open by rememberSaveable(title) { mutableStateOf(false) }
    val label = stringResource(if (open) R.string.detail_close else R.string.detail_open_row)
    val action = if (detail == null) Modifier.semantics(mergeDescendants = true) {}
        else Modifier.clickable(onClickLabel = label, role = Role.Button) { open = !open }
    Column(modifier.fillMaxWidth().then(action).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RowBody(icon, tone, title, line, when {
            detail == null -> null
            open -> R.drawable.ic_up
            else -> R.drawable.ic_down
        })
        if (open && detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun LinkRow(@DrawableRes icon: Int, title: String, line: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 18.dp, vertical = 10.dp)) {
        RowBody(icon, Tone.INFO, title, line, R.drawable.ic_forward)
    }
}

@Composable
fun BackBar(title: String, back: () -> Unit, modifier: Modifier = Modifier, end: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp, end = 20.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back, modifier = Modifier.testTag("back")) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
        }
        Text(title, Modifier.weight(1f).padding(start = 4.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        end()
    }
}

@Composable
fun Badge(@StringRes text: Int) {
    Text(stringResource(text), Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer)
        .padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSecondaryContainer)
}

/**
 * One question or result per screen. [bottom] holds the actions. It stays fixed above the menu while the content scrolls
 * behind it. With large fonts or in very low windows it scrolls along, because it would cover the content.
 */
@Composable
fun FocusPage(modifier: Modifier = Modifier, bottom: (@Composable ColumnScope.() -> Unit)? = null,
              centered: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val fixed = LocalDensity.current.fontScale <= 1.3f && maxHeight >= 360.dp
        // Actions stay low on phones and near the content in wide or very tall windows.
        val page = Modifier.fillMaxWidth().heightIn(min = minOf(maxHeight, if (maxWidth < 520.dp) 760.dp else 560.dp))
        val scroll = rememberScrollState()
        if (fixed) {
            Column(page, verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                if (centered) Spacer(Modifier)
                Column(Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(scroll),
                    horizontalAlignment = Alignment.CenterHorizontally) { PageContent(content) }
                bottom?.let { PageActions(it) }
            }
        } else {
            Column(Modifier.verticalScroll(scroll).then(page), verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (centered) Spacer(Modifier)
                PageContent(content)
                bottom?.let { PageActions(it) }
            }
        }
    }
}

@Composable
private fun PageContent(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = FocusWidth).fillMaxWidth().padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

@Composable
private fun PageActions(actions: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = FocusWidth).fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).testTag("actions"),
        verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally, content = actions)
}

@Composable
fun LoadingPanel() {
    Panel { LinearProgressIndicator(Modifier.fillMaxWidth()) }
}
