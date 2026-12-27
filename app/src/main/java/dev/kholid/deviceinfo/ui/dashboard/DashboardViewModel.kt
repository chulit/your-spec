package dev.kholid.deviceinfo.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.data.local.DashboardSnapshot
import dev.kholid.deviceinfo.data.local.DashboardSnapshotCache
import dev.kholid.deviceinfo.data.local.emptyDashboardSnapshot
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: DeviceRepository,
    private val snapshotCache: DashboardSnapshotCache? = null,
) : ViewModel() {

    // Tanpa layar loading: mulai dari snapshot cache terakhir, atau
    // kerangka kosong ("—") bila belum pernah ada. Data segar
    // menggantikannya begitu emisi pertama datang.
    private val _uiState = MutableStateFlow<DashboardUiState>(
        (snapshotCache?.load() ?: emptyDashboardSnapshot()).let {
            DashboardUiState.Content(identity = it.identity, live = it.live)
        },
    )
    private var lastSavedAt = 0L
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var started = false

    fun start() {
        if (started) return
        started = true
        load()
    }

    fun stop() {
        started = false
        loadJob?.cancel()
        loadJob = null
    }

    fun refresh() {
        if (started) load()
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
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
                        val now = System.currentTimeMillis()
                        if (now - lastSavedAt >= 5_000L) {
                            lastSavedAt = now
                            snapshotCache?.save(
                                DashboardSnapshot(identity = identity, live = live),
                            )
                        }
                        DashboardUiState.Content(identity = identity, live = live)
                    }
                }
        }
    }

    companion object {
        fun factory(
            repository: DeviceRepository,
            snapshotCache: DashboardSnapshotCache? = null,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardViewModel(repository, snapshotCache) }
        }
    }
}
