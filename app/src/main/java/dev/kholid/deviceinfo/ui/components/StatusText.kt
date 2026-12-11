package dev.kholid.deviceinfo.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.DataStatus

@Composable
fun statusText(status: DataStatus): String = when (status) {
    DataStatus.Available -> ""
    DataStatus.Unavailable -> stringResource(R.string.status_unavailable)
    DataStatus.PermissionRequired -> stringResource(R.string.status_permission_required)
    DataStatus.PrivilegeRequired -> stringResource(R.string.status_privilege_required)
    is DataStatus.Error -> status.message
}
