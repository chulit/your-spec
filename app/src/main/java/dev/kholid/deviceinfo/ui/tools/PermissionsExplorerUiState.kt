package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.PermissionCategory

sealed interface PermissionsExplorerUiState {
    data object Loading : PermissionsExplorerUiState

    data class Content(
        val apps: List<AppPermissions>,
        val includeSystem: Boolean,
        val selectedCategory: PermissionCategory?,
    ) : PermissionsExplorerUiState

    data class Unavailable(val status: DataStatus) : PermissionsExplorerUiState
}
