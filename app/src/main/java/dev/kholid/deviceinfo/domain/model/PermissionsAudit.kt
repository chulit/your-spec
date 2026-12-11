package dev.kholid.deviceinfo.domain.model

enum class PermissionCategory {
    LOCATION,
    CAMERA_MIC,
    STORAGE,
    PHONE_CONTACTS,
    NETWORK,
    OTHER,
}

data class GrantedPermission(
    val name: String,
    val category: PermissionCategory,
    val granted: Boolean,
)

data class AppPermissions(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val permissions: List<GrantedPermission>,
)
