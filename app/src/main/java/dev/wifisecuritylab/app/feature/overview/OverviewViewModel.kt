package dev.wifisecuritylab.app.feature.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.wifisecuritylab.app.data.wifi.Scanner
import dev.wifisecuritylab.app.domain.history.*
import dev.wifisecuritylab.app.domain.home.HomeSession
import dev.wifisecuritylab.app.domain.wifi.*
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DemoCatalog @Inject constructor() {
    private val home = AccessPoint("Lab • Mira", Protocol.WPA2, 2412, -73,
        legacy = setOf(LegacyOption.TKIP), wps = true)

    val overview = Overview(
        listOf(
            AccessPoint("Lab • Atlas", Protocol.WPA3, 5180, -42),
            AccessPoint("Lab • Orion", Protocol.WPA2, 2437, -55),
            AccessPoint("Lab • Vega", Protocol.WPA3, 5220, -61),
            AccessPoint("Lab • Nova", Protocol.OPEN, 2462, -68),
            home,
            AccessPoint("Lab • Lyra", Protocol.WPA3, 5240, -79),
            AccessPoint("Lab • Lale", Protocol.MIXED, 2462, -80),
            AccessPoint("Lab • Ay", Protocol.UNKNOWN, 5200, -83),
        ),
        Connection.Known(home)
    )
}

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val samples: DemoCatalog,
    private val scanner: Scanner,
    private val store: ScanHistory,
) : ViewModel() {
    private val _historyError = MutableStateFlow(false)
    val historyError = _historyError.asStateFlow()
    val history = store.history.catch { _historyError.value = true }

    private fun updateHistory(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                _historyError.value = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _historyError.value = true
            }
        }
    }

    fun setHistory(enabled: Boolean) = updateHistory { store.setEnabled(enabled) }
    fun deleteScan(id: Long) = updateHistory { store.delete(id) }
    fun clearHistory() = updateHistory { store.clear() }

    private val _state = MutableStateFlow(ScanState())
    val state = _state.asStateFlow()
    private val _home = MutableStateFlow(HomeSession())
    val home = _home.asStateFlow()
    private var scanJob: Job? = null

    /** Null asks the question again. */
    fun answerOwnership(owned: Boolean?) {
        _home.value = _home.value.copy(owned = owned)
    }

    fun showExamples(enabled: Boolean) {
        scanJob?.cancel()
        _home.value = if (enabled) HomeSession().after(samples.overview) else HomeSession()
        _state.value = if (enabled) ScanState(overview = samples.overview, demo = true) else ScanState()
    }

    fun scan() {
        val previous = state.value
        if (previous.demo || previous.status == ScanStatus.SCANNING) return
        _state.value = previous.copy(status = ScanStatus.SCANNING, retryAtElapsedMs = null)
        scanJob = viewModelScope.launch {
            val result = scanner.scan(previous)
            if (result.status == ScanStatus.DENIED) _home.value = HomeSession()
            if (result.status == ScanStatus.FRESH) _home.value = _home.value.after(result.overview)
            _state.value = result
            result.summaryOrNull()?.let { summary -> updateHistory { store.record(summary) } }
        }
    }

    fun permissionLost() {
        if (state.value.demo) return
        scanJob?.cancel()
        _home.value = HomeSession()
        _state.value = ScanState(ScanStatus.DENIED)
    }

    fun interruptScan() {
        if (state.value.status == ScanStatus.SCANNING) {
            scanJob?.cancel()
            _state.value = state.value.failure(ScanStatus.INTERRUPTED)
        }
    }
}
