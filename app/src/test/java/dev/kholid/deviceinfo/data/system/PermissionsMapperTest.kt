package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.GrantedPermission
import dev.kholid.deviceinfo.domain.model.PermissionCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionsMapperTest {
    @Test
    fun categorizesAndFiltersSystemAppsAndCategories() {
        assertEquals(PermissionCategory.LOCATION, categorizePermission("android.permission.ACCESS_FINE_LOCATION"))
        assertEquals(PermissionCategory.CAMERA_MIC, categorizePermission("android.permission.CAMERA"))
        assertEquals(PermissionCategory.NETWORK, categorizePermission("android.permission.INTERNET"))

        val userApp = AppPermissions(
            packageName = "dev.kholid.app",
            appName = "User App",
            isSystemApp = false,
            permissions = listOf(
                GrantedPermission("android.permission.CAMERA", PermissionCategory.CAMERA_MIC, true),
                GrantedPermission("android.permission.INTERNET", PermissionCategory.NETWORK, true),
            ),
        )
        val systemApp = AppPermissions(
            packageName = "com.android.system",
            appName = "System App",
            isSystemApp = true,
            permissions = listOf(
                GrantedPermission("android.permission.ACCESS_FINE_LOCATION", PermissionCategory.LOCATION, true),
            ),
        )

        val userOnly = filterAppPermissions(listOf(userApp, systemApp), includeSystem = false, category = null)
        assertEquals(1, userOnly.size)
        assertEquals("dev.kholid.app", userOnly[0].packageName)

        val locationOnly = filterAppPermissions(
            listOf(userApp, systemApp),
            includeSystem = true,
            category = PermissionCategory.LOCATION,
        )
        assertEquals(1, locationOnly.size)
        assertEquals("com.android.system", locationOnly[0].packageName)
    }
}
