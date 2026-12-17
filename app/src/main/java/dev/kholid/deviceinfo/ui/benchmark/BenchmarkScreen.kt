package dev.kholid.deviceinfo.ui.benchmark

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip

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
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.benchmark_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )

        SectionCard(
            title = stringResource(R.string.benchmark_categories_title),
            trailing = {
                SpecChip(label = "${state.selectedCategories.size}/${BenchmarkCategory.entries.size}")
            },
        ) {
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
        }

        SectionCard(title = stringResource(R.string.benchmark_labs_title)) {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(onClick = onStart, enabled = !state.running) {
                    Text(stringResource(R.string.benchmark_start))
                }
                if (state.running) {
                    OutlinedButton(onClick = onCancel) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }

        state.error?.let { err ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                )
            }
        }

        if (state.cancelled) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.benchmark_cancelled),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        state.progress?.let { prog ->
            SectionCard(
                title = stringResource(R.string.benchmark_phase, prog.phase.label),
                trailing = {
                    SpecChip(label = "${(prog.progress.coerceIn(0f, 1f) * 100).toInt()}%")
                },
            ) {
                PercentBar(percent = prog.progress.coerceIn(0f, 1f) * 100f)
                if (prog.interimScores.isNotEmpty()) {
                    LabelValueGrid(
                        items = prog.interimScores.entries.map { (cat, score) ->
                            cat.label to score.toString()
                        },
                    )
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
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.benchmark_total_score),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        BigValue(text = animatedScore.toString())
                    }
                }
                if (prog.timeline.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.benchmark_timeline_points, prog.timeline.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MonoBox(
                        text = prog.timeline.takeLast(4).joinToString(separator = "\n") { pt ->
                            val tempStr = pt.temperatureC?.let { "%.1f°C".format(it) } ?: "—"
                            val batStr = pt.batteryLevel?.let { "$it%" } ?: "—"
                            "${pt.elapsedMs}ms · Suhu $tempStr · Baterai $batStr"
                        },
                    )
                }
            }
        }

        if (state.compareIds.size == 2) {
            val first = state.history.firstOrNull { it.id == state.compareIds[0] }
            val second = state.history.firstOrNull { it.id == state.compareIds[1] }
            if (first != null && second != null) {
                val delta = second.totalScore - first.totalScore
                SectionCard(
                    title = stringResource(R.string.benchmark_compare_title),
                    trailing = {
                        SpecChip(label = "Delta: ${if (delta >= 0) "+$delta" else "$delta"}")
                    },
                ) {
                    LabelValueGrid(
                        items = listOf(
                            "Run #${first.id}" to first.totalScore.toString(),
                            "Run #${second.id}" to second.totalScore.toString(),
                        ),
                    )
                    Text(
                        text = "#${first.id} (${first.totalScore}) vs #${second.id} (${second.totalScore}) · Delta: ${if (delta >= 0) "+$delta" else "$delta"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.benchmark_history_title),
            trailing = { SpecChip(label = state.history.size.toString()) },
        ) {
            if (state.history.isEmpty()) {
                Text(
                    text = stringResource(R.string.benchmark_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.history.forEach { run ->
                        val selectedForCompare = run.id in state.compareIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    if (selectedForCompare) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                )
                                .clickable { onToggleCompare(run.id) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Run #${run.id} · Skor ${run.totalScore}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                val maxTemp = run.maxTempC?.let { " · Maks %.1f°C".format(it) }.orEmpty()
                                Text(
                                    text = "Durasi ${run.durationMs}ms$maxTemp",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (selectedForCompare) {
                                SpecChip(label = "Dipilih")
                            }
                        }
                    }
                }
            }
        }
    }
}
