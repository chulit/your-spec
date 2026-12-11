package dev.kholid.deviceinfo.data.local

import android.content.Context
import dev.kholid.deviceinfo.domain.model.OverlayMetric
import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT,
}

data class AppSettings(
    val dynamicColor: Boolean = true,
    val accentIndex: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val samplingIntervalMs: Long = 1_000L,
    val preferredPrivilege: PrivilegeMode? = null,
    val overlayMetrics: Set<OverlayMetric> = setOf(OverlayMetric.CPU, OverlayMetric.RAM, OverlayMetric.TEMP),
    val overlayX: Int = 24,
    val overlayY: Int = 120,
)

interface AppPreferencesStore {
    val settings: Flow<AppSettings>
    suspend fun update(transform: (AppSettings) -> AppSettings)
}

class InMemoryAppPreferencesStore(
    initial: AppSettings = AppSettings(),
) : AppPreferencesStore {
    private val _settings = MutableStateFlow(initial)
    override val settings: Flow<AppSettings> = _settings.asStateFlow()

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        _settings.value = transform(_settings.value)
    }
}

class SharedPrefsAppPreferencesStore(context: Context) : AppPreferencesStore {
    private val prefs = context.applicationContext.getSharedPreferences("deviceinfo_prefs", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    override val settings: Flow<AppSettings> = _settings.asStateFlow()

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        write(next)
    }

    private fun read(): AppSettings {
        val theme = runCatching {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        val tempUnit = runCatching {
            TemperatureUnit.valueOf(prefs.getString("temp_scale", TemperatureUnit.CELSIUS.name) ?: TemperatureUnit.CELSIUS.name)
        }.getOrDefault(TemperatureUnit.CELSIUS)
        val priv = prefs.getString("preferred_priv", null)?.let {
            runCatching { PrivilegeMode.valueOf(it) }.getOrNull()
        }
        val metrics = prefs.getString("overlay_metrics", null)
            ?.split(',')
            ?.mapNotNull { runCatching { OverlayMetric.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: setOf(OverlayMetric.CPU, OverlayMetric.RAM, OverlayMetric.TEMP)

        return AppSettings(
            dynamicColor = prefs.getBoolean("dynamic_color", true),
            accentIndex = prefs.getInt("accent_index", 0),
            themeMode = theme,
            temperatureUnit = tempUnit,
            samplingIntervalMs = prefs.getLong("sampling_interval_ms", 1_000L),
            preferredPrivilege = priv,
            overlayMetrics = metrics,
            overlayX = prefs.getInt("overlay_x", 24),
            overlayY = prefs.getInt("overlay_y", 120),
        )
    }

    private fun write(s: AppSettings) {
        prefs.edit()
            .putBoolean("dynamic_color", s.dynamicColor)
            .putInt("accent_index", s.accentIndex)
            .putString("theme_mode", s.themeMode.name)
            .putString("temp_scale", s.temperatureUnit.name)
            .putLong("sampling_interval_ms", s.samplingIntervalMs)
            .putString("preferred_priv", s.preferredPrivilege?.name)
            .putString("overlay_metrics", s.overlayMetrics.joinToString(",") { it.name })
            .putInt("overlay_x", s.overlayX)
            .putInt("overlay_y", s.overlayY)
            .apply()
    }
}
