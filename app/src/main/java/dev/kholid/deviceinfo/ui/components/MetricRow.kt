package dev.kholid.deviceinfo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.Metric

@Composable
fun MetricRow(
    label: String,
    metric: Metric<String>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(0.42f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(modifier = Modifier.weight(0.58f)) {
            Text(
                text = metric.value ?: statusText(metric.status),
                style = MaterialTheme.typography.bodyLarge,
                color = if (metric.value == null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun statusText(status: DataStatus): String = when (status) {
    DataStatus.Available -> ""
    DataStatus.Unavailable -> stringResource(R.string.status_unavailable)
    DataStatus.PermissionRequired -> stringResource(R.string.status_permission_required)
    DataStatus.PrivilegeRequired -> stringResource(R.string.status_privilege_required)
    is DataStatus.Error -> status.message
}
