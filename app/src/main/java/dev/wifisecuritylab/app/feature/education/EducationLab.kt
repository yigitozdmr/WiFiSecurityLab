package dev.wifisecuritylab.app.feature.education

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.wifisecuritylab.app.R
import dev.wifisecuritylab.app.core.designsystem.Panel
import dev.wifisecuritylab.app.domain.education.*

private data class Choice(@get:StringRes val label: Int, @get:StringRes val result: Int)
private data class Story(@get:StringRes val title: Int, @get:StringRes val event: Int, val choices: List<Choice>)

private val stories = mapOf(
    Exercise.RATE_LIMIT to Story(R.string.limit_title, R.string.limit_event, listOf(
        Choice(R.string.limit_a, R.string.limit_a_result),
        Choice(R.string.limit_b, R.string.limit_b_result)
    )),
    Exercise.COMMON_PASSWORD to Story(R.string.common_title, R.string.common_event, listOf(
        Choice(R.string.common_a, R.string.common_a_result),
        Choice(R.string.common_b, R.string.common_b_result)
    )),
    Exercise.WIFI_MODE to Story(R.string.mode_title, R.string.mode_event, listOf(
        Choice(R.string.mode_a, R.string.mode_a_result),
        Choice(R.string.mode_b, R.string.mode_b_result)
    ))
)

private val practiceSaver = listSaver<Practice, Int>(
    save = { practice -> Exercise.entries.map { practice[it]?.option ?: -1 } },
    restore = { options ->
        Exercise.entries.fold(Practice()) { practice, exercise ->
            val option = options.getOrNull(exercise.ordinal)
            if (option == 0 || option == 1) practice.choose(exercise, option) else practice
        }
    }
)

@Composable
fun EducationLab(expanded: Boolean) {
    var practice by rememberSaveable(stateSaver = practiceSaver) { mutableStateOf(Practice()) }
    var current by rememberSaveable { mutableStateOf(Exercise.RATE_LIMIT) }
    val story = stories.getValue(current)
    val decision = practice[current]
    Text(stringResource(R.string.lab_scope), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(stringResource(R.string.lab_progress, practice.resolved, Exercise.entries.size))
    LinearProgressIndicator(
        progress = { practice.resolved.toFloat() / Exercise.entries.size },
        modifier = Modifier.fillMaxWidth(),
        drawStopIndicator = {},
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Exercise.entries.forEach { exercise ->
            FilterChip(selected = exercise == current, onClick = { current = exercise },
                label = { Text(stringResource(stories.getValue(exercise).title)) })
        }
    }
    val question: @Composable () -> Unit = {
        Panel {
            Text(stringResource(story.event), style = MaterialTheme.typography.bodyLarge)
            story.choices.forEachIndexed { index, choice ->
                val selected = index == decision?.option
                OutlinedButton(
                    onClick = { practice = practice.choose(current, index) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) { Text(stringResource(choice.label)) }
            }
        }
    }
    val result: @Composable () -> Unit = {
        Panel(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            if (decision == null) {
                Text(stringResource(R.string.lab_hint))
            } else {
                Comparison(story, decision)
                val next = practice.nextAfter(current)
                if (practice.complete) Text(stringResource(R.string.lab_complete), color = MaterialTheme.colorScheme.primary)
                if (next != null && next != current) {
                    Button(onClick = { current = next }) { Text(stringResource(R.string.lab_next)) }
                }
                TextButton(onClick = {
                    practice = Practice()
                    current = Exercise.RATE_LIMIT
                }) { Text(stringResource(R.string.lab_reset)) }
            }
        }
    }
    if (expanded) {
        Row(Modifier.testTag("education-wide"), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f)) { question() }
            Column(Modifier.weight(1f)) { result() }
        }
    } else {
        question()
        result()
    }
}

@Composable
private fun Comparison(story: Story, decision: Decision) {
    Text(stringResource(if (decision.recommended) R.string.lab_ok else R.string.lab_review),
        style = MaterialTheme.typography.titleLarge,
        color = if (decision.recommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
    val selected = story.choices[decision.option]
    Text(stringResource(selected.label), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(selected.result))
    HorizontalDivider()
    Text(stringResource(R.string.lab_other), color = MaterialTheme.colorScheme.onSurfaceVariant)
    val other = story.choices[1 - decision.option]
    Text(stringResource(other.label), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(other.result))
}
