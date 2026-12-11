package dev.kholid.deviceinfo.ui.benchmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.data.system.computeTotalBenchmarkScore
import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.model.BenchmarkProgress
import dev.kholid.deviceinfo.domain.model.BenchmarkRequest
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class BenchmarkUiState(
    val running: Boolean = false,
    val selectedCategories: Set<BenchmarkCategory> = setOf(BenchmarkCategory.CPU, BenchmarkCategory.MEMORY),
    val progress: BenchmarkProgress? = null,
    val totalScore: Int? = null,
    val cancelled: Boolean = false,
    val error: String? = null,
)

class BenchmarkViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BenchmarkUiState())
    val uiState: StateFlow<BenchmarkUiState> = _uiState.asStateFlow()
    private var runJob: Job? = null

    fun toggleCategory(category: BenchmarkCategory) {
        if (_uiState.value.running) return
        val current = _uiState.value.selectedCategories
        val updated = if (category in current) {
            if (current.size > 1) current - category else current
        } else {
            current + category
        }
        _uiState.value = _uiState.value.copy(selectedCategories = updated)
    }

    fun startBenchmark(request: BenchmarkRequest = BenchmarkRequest(categories = _uiState.value.selectedCategories)) {
        runJob?.cancel()
        _uiState.value = _uiState.value.copy(
            running = true,
            progress = null,
            totalScore = null,
            cancelled = false,
            error = null,
        )
        runJob = viewModelScope.launch {
            repository.runBenchmark(request)
                .catch { err ->
                    _uiState.value = _uiState.value.copy(
                        running = false,
                        error = err.message ?: err.javaClass.simpleName,
                    )
                }
                .collect { prog ->
                    _uiState.value = _uiState.value.copy(
                        running = !prog.completed && !prog.cancelled && prog.error == null,
                        progress = prog,
                        totalScore = if (prog.completed) computeTotalBenchmarkScore(prog.interimScores) else null,
                        cancelled = prog.cancelled,
                        error = prog.error,
                    )
                }
        }
    }

    fun cancelBenchmark() {
        runJob?.cancel()
        runJob = null
        _uiState.value = _uiState.value.copy(running = false, cancelled = true)
    }

    override fun onCleared() {
        cancelBenchmark()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { BenchmarkViewModel(repository) }
        }
    }
}
