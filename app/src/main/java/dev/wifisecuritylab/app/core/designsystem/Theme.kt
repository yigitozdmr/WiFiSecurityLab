package dev.wifisecuritylab.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF49DBED),
    onPrimary = Color(0xFF06232D),
    secondary = Color(0xFFA5AEFF),
    secondaryContainer = Color(0xFF163B49),
    onSecondaryContainer = Color(0xFF72ECFF),
    tertiary = Color(0xFFFFBF75),
    background = Color(0xFF090E17),
    surface = Color(0xFF111A28),
    surfaceContainer = Color(0xFF111A28),
    surfaceVariant = Color(0xFF202E42),
    onSurface = Color(0xFFF1F5F9),
    onBackground = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFFABBBD0),
)

internal val LightColors = lightColorScheme(
    primary = Color(0xFF006879),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF4A55B8),
    secondaryContainer = Color(0xFFD3EFF6),
    onSecondaryContainer = Color(0xFF06404C),
    tertiary = Color(0xFF8A5000),
    background = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFDCE4EE),
    onSurface = Color(0xFF111A28),
    onBackground = Color(0xFF111A28),
    onSurfaceVariant = Color(0xFF4A5A70),
)

/** Follows the system setting. Keep the window colours in values and values-night in step. */
@Composable
fun LabTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun Notice(title: Int, body: Int) {
    Panel {
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(body), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LoadingPanel() {
    Panel { LinearProgressIndicator(Modifier.fillMaxWidth()) }
}

@Composable
fun ErrorPanel(retry: () -> Unit) {
    Panel {
        Text(stringResource(R.string.load_error), color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = retry) { Text(stringResource(R.string.retry)) }
    }
}
