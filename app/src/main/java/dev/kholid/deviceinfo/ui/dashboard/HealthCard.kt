package dev.kholid.deviceinfo.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.HealthArea
import dev.kholid.deviceinfo.domain.model.HealthComponent
import dev.kholid.deviceinfo.domain.model.HealthSummary
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.BlockBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.statusText

@Composable
fun HealthCard(
    health: HealthSummary,
    modifier: Modifier = Modifier,
) {
    SectionCard(
        title = stringResource(R.string.health_title),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BigValue(text = health.overall.value?.toString() ?: "—")
            Text(
                text = stringResource(R.string.health_overall),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            health.components.forEach { HealthRow(it) }
        }
    }
}

@Composable
private fun HealthRow(component: HealthComponent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(component.area.labelRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        val score = component.score.value
        if (score != null) {
            BlockBar(percent = score.toFloat(), blocks = 10, showPercent = false)
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Text(
                text = statusText(component.score.status),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun HealthArea.labelRes(): Int = when (this) {
    HealthArea.BATTERY -> R.string.health_battery
    HealthArea.THERMAL -> R.string.health_thermal
    HealthArea.STORAGE -> R.string.health_storage
    HealthArea.MEMORY -> R.string.health_memory
}
