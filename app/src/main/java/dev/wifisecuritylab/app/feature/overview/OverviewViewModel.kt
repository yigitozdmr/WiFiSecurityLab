package dev.wifisecuritylab.app.feature.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.wifisecuritylab.app.data.wifi.Scanner
import dev.wifisecuritylab.app.domain.wifi.*
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DemoCatalog @Inject constructor() {
    val overview = Overview(
        listOf(
            AccessPoint("Lab • Atlas", Protocol.WPA3, 5180, -42),
            AccessPoint("Lab • Orion", Protocol.WPA2, 2437, -55),
            AccessPoint("Lab • Vega", Protocol.WPA3, 5220, -61),
            AccessPoint("Lab • Nova", Protocol.OPEN, 2462, -68),
            AccessPoint("Lab • Mira", Protocol.WPA2, 2412, -73, legacy = setOf(LegacyOption.TKIP)),
            AccessPoint("Lab • Lyra", Protocol.WPA3, 5240, -79),
            AccessPoint("Lab • Lale", Protocol.MIXED, 2462, -80),
            AccessPoint("Lab • Ay", Protocol.UNKNOWN, 5200, -83),
        )
    )
}

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val samples: DemoCatalog,
    private val scanner: Scanner,
) : ViewModel() {
    private val _state = MutableStateFlow(ScanState())
    val state = _state.asStateFlow()
    private var scanJob: Job? = null

    fun showExamples(enabled: Boolean) {
        scanJob?.cancel()
        _state.value = if (enabled) ScanState(overview = samples.overview, demo = true) else ScanState()
    }

    fun scan() {
        val previous = state.value
        if (previous.demo || previous.status == ScanStatus.SCANNING) return
        _state.value = previous.copy(status = ScanStatus.SCANNING, retryAtElapsedMs = null)
        scanJob = viewModelScope.launch { _state.value = scanner.scan(previous) }
    }

    fun permissionLost() {
        if (state.value.demo) return
        scanJob?.cancel()
        _state.value = ScanState(ScanStatus.DENIED)
    }

    fun interruptScan() {
        if (state.value.status == ScanStatus.SCANNING) {
            scanJob?.cancel()
            _state.value = state.value.failure(ScanStatus.INTERRUPTED)
        }
    }
}
