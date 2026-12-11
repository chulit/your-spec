package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.PermissionCategory

fun categorizePermission(permissionName: String): PermissionCategory = when {
    permissionName.contains("LOCATION") -> PermissionCategory.LOCATION
    permissionName.contains("CAMERA") || permissionName.contains("RECORD_AUDIO") ->
        PermissionCategory.CAMERA_MIC
    permissionName.contains("STORAGE") || permissionName.contains("READ_MEDIA") ->
        PermissionCategory.STORAGE
    permissionName.contains("PHONE") || permissionName.contains("CONTACTS") ||
        permissionName.contains("CALL") || permissionName.contains("SMS") ->
        PermissionCategory.PHONE_CONTACTS
    permissionName.contains("INTERNET") || permissionName.contains("NETWORK") ||
        permissionName.contains("WIFI") || permissionName.contains("BLUETOOTH") ->
        PermissionCategory.NETWORK
    else -> PermissionCategory.OTHER
}

fun filterAppPermissions(
    apps: List<AppPermissions>,
    includeSystem: Boolean,
    category: PermissionCategory?,
): List<AppPermissions> = apps
    .filter { includeSystem || !it.isSystemApp }
    .mapNotNull { app ->
        val filteredPerms = if (category == null) {
            app.permissions
        } else {
            app.permissions.filter { it.category == category }
        }
        if (filteredPerms.isEmpty()) null else app.copy(permissions = filteredPerms)
    }
