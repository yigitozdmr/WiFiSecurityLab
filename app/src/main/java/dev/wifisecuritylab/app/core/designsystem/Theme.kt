package dev.wifisecuritylab.app.core.designsystem

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R

val LabColors = darkColorScheme(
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
        Text(stringResource(body), color = LabColors.onSurfaceVariant)
    }
}

@Composable
fun LoadingPanel() {
    Panel { LinearProgressIndicator(Modifier.fillMaxWidth()) }
}

@Composable
fun ErrorPanel(retry: () -> Unit) {
    Panel {
        Text(stringResource(R.string.load_error), color = LabColors.error)
        OutlinedButton(onClick = retry) { Text(stringResource(R.string.retry)) }
    }
}
