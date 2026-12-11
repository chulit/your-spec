package dev.kholid.deviceinfo

import android.app.Application
import dev.kholid.deviceinfo.data.repository.AndroidDeviceRepository
import dev.kholid.deviceinfo.domain.repository.DeviceRepository

class DeviceInfoApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}

class AppContainer {
    val deviceRepository: DeviceRepository = AndroidDeviceRepository()
}
