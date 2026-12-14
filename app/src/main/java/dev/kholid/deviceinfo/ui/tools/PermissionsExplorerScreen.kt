package dev.kholid.deviceinfo.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.PermissionCategory
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox

@Composable
fun PermissionsExplorerRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: PermissionsExplorerViewModel = viewModel(
        factory = PermissionsExplorerViewModel.factory(repository),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    PermissionsExplorerScreen(
        state = state,
        onToggleSystem = viewModel::toggleIncludeSystem,
        onSelectCategory = viewModel::selectCategory,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun PermissionsExplorerScreen(
    state: PermissionsExplorerUiState,
    onToggleSystem: () -> Unit,
    onSelectCategory: (PermissionCategory?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.tool_permissions_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            PermissionsExplorerUiState.Loading -> LoadingStateBox(contentModifier)
            is PermissionsExplorerUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is PermissionsExplorerUiState.Content -> PermissionsContent(
                apps = state.apps,
                includeSystem = state.includeSystem,
                selectedCategory = state.selectedCategory,
                onToggleSystem = onToggleSystem,
                onSelectCategory = onSelectCategory,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun PermissionsContent(
    apps: List<AppPermissions>,
    includeSystem: Boolean,
    selectedCategory: PermissionCategory?,
    onToggleSystem: () -> Unit,
    onSelectCategory: (PermissionCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BigValue(text = apps.size.toString())
                    Text(
                        text = stringResource(R.string.permissions_include_system),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Switch(checked = includeSystem, onCheckedChange = { onToggleSystem() })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text(stringResource(R.string.permissions_cat_all)) },
                )
                PermissionCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.name) },
                    )
                }
            }
        }

        if (apps.isEmpty()) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.permissions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppPermissionsCard(app = app)
                }
            }
        }
    }
}

/** Baris aplikasi: avatar inisial, nama, package, lalu izin centang/silang. */
@Composable
private fun AppPermissionsCard(app: AppPermissions) {
    SectionCard(title = null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.appName.firstOrNull()?.uppercase() ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SpecChip(label = "${app.permissions.size} izin")
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            app.permissions.take(6).forEach { perm ->
                val statusLabel = if (perm.granted) {
                    stringResource(R.string.permissions_granted)
                } else {
                    stringResource(R.string.permissions_denied)
                }
                CheckRow(
                    label = "${perm.name.substringAfterLast('.')} ($statusLabel)",
                    supported = perm.granted,
                )
            }
            if (app.permissions.size > 6) {
                Text(
                    text = "+${app.permissions.size - 6} izin lainnya",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
