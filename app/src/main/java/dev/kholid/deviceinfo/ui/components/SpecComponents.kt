package dev.kholid.deviceinfo.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Panel terminal bersama: isian datar nyaris sewarna latar, bingkai
 * garis tipis 1dp, sudut kotak. Nama lama dipertahankan agar semua
 * pemanggil tidak perlu berubah.
 */
@Composable
fun Modifier.glassSurface(
    shape: RoundedCornerShape = RoundedCornerShape(2.dp),
): Modifier {
    val scheme = MaterialTheme.colorScheme
    return this
        .clip(shape)
        .background(scheme.surfaceContainerLow)
        .border(1.dp, scheme.outlineVariant, shape)
}

/** Animasi masuk halus: fade + naik sedikit, bisa ditunda untuk stagger. */
@Composable
fun Modifier.enterFade(delayMillis: Int = 0): Modifier {
    val reducedMotion = rememberReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion, delayMillis) {
        if (!visible) {
            if (delayMillis > 0) delay(delayMillis.toLong())
            visible = true
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "enterFade",
    )
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 18f
    }
}

/** Panel seksi terminal dengan judul "┌─" hijau fosfor. */
@Composable
fun SectionCard(
    title: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    enterDelayMillis: Int = 0,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .enterFade(enterDelayMillis)
            .glassSurface(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (title != null || trailing != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (title != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "┌─",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    trailing?.invoke()
                }
            }
            content()
        }
    }
}

/** Pasangan label uppercase kecil di atas nilai monospace. */
@Composable
fun LabelValue(
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value ?: "—",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
            ),
            color = if (value == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                valueColor
            },
        )
    }
}

/** Grid dua kolom label-nilai; item ganjil terakhir menempati setengah lebar. */
@Composable
fun LabelValueGrid(
    items: List<Pair<String, String?>>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                row.forEach { (label, value) ->
                    LabelValue(label = label, value = value, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** Chip terminal kotak: isian aksen transparan + border aksen. */
@Composable
fun SpecChip(
    label: String,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(primary.copy(alpha = 0.12f))
            .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = primary,
            maxLines = 1,
        )
    }
}

/** Baris dukungan fitur: [✓] fosfor, [✗] redup, [?] belum diketahui. */
@Composable
fun CheckRow(
    label: String,
    supported: Boolean?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = when (supported) {
                true -> "[✓]"
                false -> "[✗]"
                null -> "[?]"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
            ),
            color = if (supported == true) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (supported == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

/** Kotak inset monospace berborder untuk fingerprint, kernel, IPv6, dsb. */
@Composable
fun MonoBox(
    text: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(2.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = text ?: "—",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
            ),
            color = if (text == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

/** Ring persen neon dengan angka monospace di tengah. */
@Composable
fun PercentRing(
    percent: Float?,
    modifier: Modifier = Modifier,
) {
    MetricRing(progress = percent?.div(100f), modifier = modifier, size = 76.dp, strokeWidth = 8.dp) {
        Text(
            text = percent?.let { "${it.toInt()}%" } ?: "—",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Bar blok terminal: ▓ terisi, ░ kosong, plus persen di ujung. */
@Composable
fun PercentBar(
    percent: Float?,
    modifier: Modifier = Modifier,
) {
    BlockBar(percent = percent, modifier = modifier)
}

/** Bar blok monospace ala htop, dipakai dashboard dan layar detail. */
@Composable
fun BlockBar(
    percent: Float?,
    modifier: Modifier = Modifier,
    blocks: Int = 20,
    showPercent: Boolean = true,
) {
    val fraction = ((percent ?: 0f) / 100f).coerceIn(0f, 1f)
    val filled = (fraction * blocks).toInt().coerceIn(0, blocks)
    val bar = "▓".repeat(filled) + "░".repeat(blocks - filled)
    Text(
        text = if (showPercent) {
            bar + " " + (percent?.let { "${it.toInt()}%" } ?: "—")
        } else {
            bar
        },
        style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontFeatureSettings = "tnum",
        ),
        color = if (percent == null) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.primary
        },
        modifier = modifier,
        maxLines = 1,
    )
}

/** Angka besar terang monospace, mis. level baterai atau beban CPU. */
@Composable
fun BigValue(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            letterSpacing = (-1).sp,
        ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Tile pintasan terminal: panel kotak, ikon fosfor, label monospace. */
@Composable
fun ShortcutTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "shortcutScale",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .glassSurface(RoundedCornerShape(2.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Grafik area neon dari sampel persen nyata selama layar terbuka.
 * Kurang dari dua sampel berarti tidak ada yang digambar.
 */
@Composable
fun AreaChart(
    samples: List<Float>,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.fillMaxWidth().height(56.dp)) {
        if (samples.size < 2) return@Canvas
        val maxValue = 100f
        val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
        val points = samples.mapIndexed { index, value ->
            Offset(
                x = index * stepX,
                y = size.height - (value.coerceIn(0f, maxValue) / maxValue) * size.height,
            )
        }
        val fillPath = Path().apply {
            moveTo(0f, size.height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.14f), lineColor.copy(alpha = 0.14f)),
            ),
        )
        val linePath = Path().apply {
            points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 1.6f, cap = StrokeCap.Square),
        )
    }
}

/**
 * Grafik area beban CPU untuk latar panel dashboard, meniru kartu CPU
 * DevCheck: gelombang fosfor mengisi bagian bawah panel dan bergeser
 * mengikuti sampel beban nyata. Skala vertikal menyesuaikan puncak
 * sampel (minimum 30%) supaya gelombang tetap terbaca saat beban
 * rendah. Kurang dari dua sampel berarti tidak ada yang digambar.
 */
@Composable
fun CpuLoadChart(
    samples: List<Float>,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        if (samples.size < 2) return@Canvas
        val peak = samples.maxOrNull() ?: 0f
        val maxValue = (peak * 1.25f).coerceIn(30f, 100f)
        val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
        val points = samples.mapIndexed { index, value ->
            Offset(
                x = index * stepX,
                y = size.height -
                    (value.coerceIn(0f, maxValue) / maxValue) * size.height,
            )
        }
        // Kurva halus lewat titik tengah antar sampel.
        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val midX = (previous.x + current.x) / 2f
                val midY = (previous.y + current.y) / 2f
                quadraticTo(previous.x, previous.y, midX, midY)
            }
            lineTo(points.last().x, points.last().y)
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.32f),
                    lineColor.copy(alpha = 0.18f),
                ),
            ),
        )
        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = 0.85f),
            style = Stroke(width = 2f, cap = StrokeCap.Round),
        )
    }
}
