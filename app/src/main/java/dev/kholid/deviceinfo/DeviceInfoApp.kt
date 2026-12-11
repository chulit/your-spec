package dev.kholid.deviceinfo

import android.app.Application
import android.content.Context
import dev.kholid.deviceinfo.data.local.AppPreferencesStore
import dev.kholid.deviceinfo.data.local.SharedPrefsAppPreferencesStore
import dev.kholid.deviceinfo.data.repository.AndroidDeviceRepository
import dev.kholid.deviceinfo.data.update.AppUpdater
import dev.kholid.deviceinfo.data.update.GitHubAppUpdater
import dev.kholid.deviceinfo.domain.repository.DeviceRepository

class DeviceInfoApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}

class AppContainer(context: Context) {
    val preferencesStore: AppPreferencesStore = SharedPrefsAppPreferencesStore(context)
    val deviceRepository: DeviceRepository = AndroidDeviceRepository(context)
    val appUpdater: AppUpdater = GitHubAppUpdater(context)
}
