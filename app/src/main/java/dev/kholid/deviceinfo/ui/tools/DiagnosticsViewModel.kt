package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.AppManifestInfo
import dev.kholid.deviceinfo.domain.model.ExportDocument
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LogEntry
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.model.LogcatFilter
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LogcatUiState(
    val loading: Boolean = false,
    val filter: LogcatFilter = LogcatFilter(),
    val entries: List<LogEntry> = emptyList(),
)

class LogcatViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LogcatUiState())
    val state: StateFlow<LogcatUiState> = _state.asStateFlow()

    fun setLevel(level: LogLevel) {
        _state.value = _state.value.copy(filter = _state.value.filter.copy(minLevel = level))
        refresh()
    }

    fun setTagQuery(query: String) {
        _state.value = _state.value.copy(filter = _state.value.filter.copy(tagQuery = query))
    }

    fun refresh() {
        val filter = _state.value.filter
        _state.value = _state.value.copy(loading = true)
        viewModelScope.launch {
            val entries = repository.readLogcat(filter)
            _state.value = _state.value.copy(loading = false, entries = entries)
        }
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { LogcatViewModel(repository) }
        }
    }
}

data class ManifestUiState(
    val loading: Boolean = true,
    val manifests: List<AppManifestInfo> = emptyList(),
    val selectedPackage: String? = null,
)

class ManifestExplorerViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ManifestUiState())
    val state: StateFlow<ManifestUiState> = _state.asStateFlow()
    private var job: Job? = null

    fun selectPackage(pkg: String?) {
        _state.value = _state.value.copy(selectedPackage = pkg)
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.inspectManifests().collect { list ->
                _state.value = ManifestUiState(
                    loading = false,
                    manifests = list,
                    selectedPackage = _state.value.selectedPackage ?: list.firstOrNull()?.packageName,
                )
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    override fun onCleared() {
        stop()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ManifestExplorerViewModel(repository) }
        }
    }
}

data class ExportUiState(
    val format: ExportFormat = ExportFormat.JSON,
    val document: ExportDocument? = null,
    val savedNotice: Boolean = false,
)

class ExportViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ExportUiState())
    val state: StateFlow<ExportUiState> = _state.asStateFlow()

    fun selectFormat(format: ExportFormat) {
        _state.value = _state.value.copy(format = format, savedNotice = false)
        generatePreview()
    }

    fun generatePreview() {
        val format = _state.value.format
        viewModelScope.launch {
            val doc = repository.exportSnapshot(format)
            _state.value = _state.value.copy(document = doc)
        }
    }

    fun markSaved() {
        _state.value = _state.value.copy(savedNotice = true)
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ExportViewModel(repository) }
        }
    }
}
