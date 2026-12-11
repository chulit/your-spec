package dev.kholid.deviceinfo.domain.model

sealed interface DataStatus {
    data object Available : DataStatus
    data object Unavailable : DataStatus
    data object PermissionRequired : DataStatus
    data object PrivilegeRequired : DataStatus
    data class Error(val message: String) : DataStatus
}
