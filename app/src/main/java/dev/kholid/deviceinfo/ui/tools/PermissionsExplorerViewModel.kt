package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.data.system.filterAppPermissions
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.PermissionCategory
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PermissionsExplorerViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val includeSystem = MutableStateFlow(false)
    private val selectedCategory = MutableStateFlow<PermissionCategory?>(null)
    private val _uiState = MutableStateFlow<PermissionsExplorerUiState>(PermissionsExplorerUiState.Loading)
    val uiState: StateFlow<PermissionsExplorerUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun toggleIncludeSystem() {
        includeSystem.value = !includeSystem.value
    }

    fun selectCategory(category: PermissionCategory?) {
        selectedCategory.value = category
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            combine(
                repository.permissionsAudit(),
                includeSystem,
                selectedCategory,
            ) { apps, showSys, category ->
                val filtered = filterAppPermissions(apps, showSys, category)
                PermissionsExplorerUiState.Content(
                    apps = filtered,
                    includeSystem = showSys,
                    selectedCategory = category,
                )
            }
                .catch { error ->
                    _uiState.value = PermissionsExplorerUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { state ->
                    _uiState.value = state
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
            initializer { PermissionsExplorerViewModel(repository) }
        }
    }
}
