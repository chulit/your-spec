package dev.kholid.deviceinfo.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.HealthSummary
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun refresh() {
        load()
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                combine(
                    repository.deviceIdentity(),
                    repository.liveMetrics(),
                ) { identity, live -> identity to live }
                    .catch { error ->
                        _uiState.value = DashboardUiState.Unavailable(
                            DataStatus.Error(error.message ?: error.javaClass.simpleName),
                        )
                    }
                    .collect { (identity, live) ->
                        _uiState.value = if (identity.isEmpty) {
                            DashboardUiState.Unavailable(identity.status)
                        } else {
                            DashboardUiState.Content(
                                identity = identity,
                                live = live,
                                health = HealthSummary.from(live),
                            )
                        }
                    }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        }
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardViewModel(repository) }
        }
    }
}
