package dev.wifisecuritylab.app.feature.overview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Protocol { WPA3, WPA2, OPEN }

data class SampleNetwork(val name: String, val protocol: Protocol, val channel: Int, val dbm: Int)

data class Overview(val networks: List<SampleNetwork> = emptyList()) {
    val counts = networks.groupingBy { it.protocol }.eachCount()
    val strongest = networks.maxByOrNull { it.dbm }
}

class DemoCatalog @Inject constructor() {
    val overview = Overview(
        listOf(
            SampleNetwork("Lab • Atlas", Protocol.WPA3, 36, -42),
            SampleNetwork("Lab • Orion", Protocol.WPA2, 6, -55),
            SampleNetwork("Lab • Vega", Protocol.WPA3, 44, -61),
            SampleNetwork("Lab • Nova", Protocol.OPEN, 11, -68),
            SampleNetwork("Lab • Mira", Protocol.WPA2, 1, -73),
            SampleNetwork("Lab • Lyra", Protocol.WPA3, 48, -79),
        )
    )
}

@HiltViewModel
class OverviewViewModel @Inject constructor(private val samples: DemoCatalog) : ViewModel() {
    private val _overview = MutableStateFlow(samples.overview)
    val overview = _overview.asStateFlow()

    fun showExamples(enabled: Boolean) {
        _overview.value = if (enabled) samples.overview else Overview()
    }
}
