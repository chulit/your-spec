package dev.kholid.deviceinfo.ui.tools

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.PermissionCategory
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.permissions_include_system),
                style = MaterialTheme.typography.bodyMedium,
            )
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

        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.permissions_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${app.packageName} · ${app.permissions.size} izin",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            app.permissions.take(6).forEach { perm ->
                                val statusLabel = if (perm.granted) {
                                    stringResource(R.string.permissions_granted)
                                } else {
                                    stringResource(R.string.permissions_denied)
                                }
                                Text(
                                    text = "• ${perm.name.substringAfterLast('.')} ($statusLabel)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (perm.granted) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
