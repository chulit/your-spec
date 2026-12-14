package dev.kholid.deviceinfo.ui.benchmark

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle

@Composable
fun BenchmarkRoute(
    repository: DeviceRepository,
    modifier: Modifier = Modifier,
) {
    val vm: BenchmarkViewModel = viewModel(factory = BenchmarkViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    BenchmarkScreen(
        state = state,
        onToggleCategory = vm::toggleCategory,
        onSetRepeat = vm::setRepeatCount,
        onSetCooldown = vm::setCooldownSeconds,
        onToggleCompare = vm::toggleCompareRun,
        onStart = { vm.startBenchmark() },
        onCancel = vm::cancelBenchmark,
        modifier = modifier,
    )
}

@Composable
fun BenchmarkScreen(
    state: BenchmarkUiState,
    onToggleCategory: (BenchmarkCategory) -> Unit,
    onSetRepeat: (Int) -> Unit,
    onSetCooldown: (Int) -> Unit,
    onToggleCompare: (Long) -> Unit,
    onStart: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.benchmark_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        SectionTitle(stringResource(R.string.benchmark_categories_title))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BenchmarkCategory.entries.forEach { cat ->
                FilterChip(
                    selected = cat in state.selectedCategories,
                    onClick = { onToggleCategory(cat) },
                    label = { Text(cat.label) },
                )
            }
        }

        SectionTitle(stringResource(R.string.benchmark_labs_title))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(1, 2, 3).forEach { rep ->
                FilterChip(
                    selected = state.repeatCount == rep,
                    onClick = { onSetRepeat(rep) },
                    label = { Text("${rep}x") },
                )
            }
            listOf(0, 5, 10).forEach { cd ->
                FilterChip(
                    selected = state.cooldownSeconds == cd,
                    onClick = { onSetCooldown(cd) },
                    label = { Text("${cd}s cooldown") },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStart, enabled = !state.running) {
                Text(stringResource(R.string.benchmark_start))
            }
            if (state.running) {
                OutlinedButton(onClick = onCancel) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }

        state.error?.let { err ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        if (state.cancelled) {
            Text(
                text = stringResource(R.string.benchmark_cancelled),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        state.progress?.let { prog ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.benchmark_phase, prog.phase.label),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    LinearProgressIndicator(
                        progress = { prog.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    prog.interimScores.forEach { (cat, score) ->
                        MetricRow(cat.label, Metric.available(score.toString()))
                    }
                    state.totalScore?.let { total ->
                        val haptic = LocalHapticFeedback.current
                        LaunchedEffect(total) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        val animatedScore by animateIntAsState(
                            targetValue = total,
                            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
                            label = "benchmarkTotalScore",
                        )
                        MetricRow(stringResource(R.string.benchmark_total_score), Metric.available(animatedScore.toString()))
                    }
                    if (prog.timeline.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.benchmark_timeline_points, prog.timeline.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        prog.timeline.takeLast(4).forEach { pt ->
                            val tempStr = pt.temperatureC?.let { "%.1f°C".format(it) } ?: "-"
                            val batStr = pt.batteryLevel?.let { "$it%" } ?: "-"
                            Text(
                                text = "${pt.elapsedMs}ms · Suhu $tempStr · Baterai $batStr",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        if (state.compareIds.size == 2) {
            val first = state.history.firstOrNull { it.id == state.compareIds[0] }
            val second = state.history.firstOrNull { it.id == state.compareIds[1] }
            if (first != null && second != null) {
                val delta = second.totalScore - first.totalScore
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.benchmark_compare_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "#${first.id} (${first.totalScore}) vs #${second.id} (${second.totalScore}) · Delta: ${if (delta >= 0) "+$delta" else "$delta"}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.benchmark_history_title))
        if (state.history.isEmpty()) {
            Text(
                text = stringResource(R.string.benchmark_history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            state.history.forEach { run ->
                val selectedForCompare = run.id in state.compareIds
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleCompare(run.id) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedForCompare) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Run #${run.id} · Skor ${run.totalScore}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        val maxTemp = run.maxTempC?.let { " · Maks %.1f°C".format(it) }.orEmpty()
                        Text(
                            text = "Durasi ${run.durationMs}ms$maxTemp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
