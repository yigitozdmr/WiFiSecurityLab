package dev.wifisecuritylab.app.domain.wifi

import dev.wifisecuritylab.app.domain.analysis.AnalysisReport

enum class Protocol { WPA3, WPA2, MIXED, WPA, WEP, OWE, OWE_TRANSITION, ENTERPRISE, OPEN, UNKNOWN }

enum class LegacyOption { WPA, TKIP }

fun legacyOptions(capabilities: String): Set<LegacyOption> = buildSet {
    val caps = capabilities.uppercase()
    if ("[WPA-" in caps) add(LegacyOption.WPA)
    if ("TKIP" in caps) add(LegacyOption.TKIP)
}

fun advertisesWps(capabilities: String) = "[WPS" in capabilities.uppercase()

enum class Band { LOW, FIVE, SIX, OTHER }

enum class Signal(val bars: Int) {
    STRONG(4), GOOD(3), FAIR(2), WEAK(1)
}

data class AccessPoint(
    val name: String,
    val protocol: Protocol,
    val frequency: Int,
    val dbm: Int,
    val bssid: String? = null,
    val seenAtMs: Long? = null,
    val widthMHz: Int? = null,
    val legacy: Set<LegacyOption> = emptySet(),
    val wps: Boolean = false,
) {
    val band = when (frequency) {
        in 2400..2500 -> Band.LOW
        in 4900..5895 -> Band.FIVE
        in 5935..7125 -> Band.SIX
        else -> Band.OTHER
    }
    val channel = channelOf(frequency)
    val signal = when {
        dbm >= -50 -> Signal.STRONG
        dbm >= -65 -> Signal.GOOD
        dbm >= -75 -> Signal.FAIR
        else -> Signal.WEAK
    }
}

fun channelOf(mhz: Int): Int? = when {
    mhz == 2484 -> 14
    mhz in 2412..2472 && (mhz - 2407) % 5 == 0 -> (mhz - 2407) / 5
    mhz == 5935 -> 2
    mhz % 5 != 0 -> null
    mhz in 4910..4980 -> (mhz - 4000) / 5
    mhz in 5005..5895 -> (mhz - 5000) / 5
    mhz in 5955..7115 -> (mhz - 5950) / 5
    else -> null
}

fun classify(capabilities: String, sae: Boolean = false, psk: Boolean = false,
             owe: Boolean = false, enterprise: Boolean = false, open: Boolean = false,
             wep: Boolean = false): Protocol {
    val caps = capabilities.uppercase()
    val modern = sae || "SAE" in caps
    return when {
        "WAPI" in caps || "DPP" in caps -> Protocol.UNKNOWN
        "OWE_TRANSITION" in caps || (owe && open) -> Protocol.OWE_TRANSITION
        wep || "WEP" in caps -> Protocol.WEP
        enterprise || "EAP" in caps -> Protocol.ENTERPRISE
        modern && (psk || "PSK" in caps) -> Protocol.MIXED
        modern -> Protocol.WPA3
        owe || "OWE" in caps -> Protocol.OWE
        ("WPA2" in caps || "RSN" in caps) && ("PSK" in caps || psk) -> Protocol.WPA2
        "WPA-" in caps -> Protocol.WPA
        psk || "RSN" in caps || "PSK" in caps || "WPA" in caps -> Protocol.UNKNOWN
        open || caps.replace("[WPS]", "") == "[ESS]" -> Protocol.OPEN
        else -> Protocol.UNKNOWN
    }
}

/** The network in use, as far as the latest scan can confirm it. */
sealed interface Connection {
    data object None : Connection
    data object Unverified : Connection
    data class Known(val point: AccessPoint, val gateway: String? = null) : Connection
}

private const val NO_BSSID = "00:00:00:00:00:00"

fun connectionOf(bssid: String?, points: List<AccessPoint>, gateway: String? = null): Connection {
    if (bssid == null || bssid == NO_BSSID) return Connection.None
    val point = points.firstOrNull { it.bssid.equals(bssid, ignoreCase = true) }
    return point?.let { Connection.Known(it, gateway) } ?: Connection.Unverified
}

/** Formats Android's little-endian address. Only private addresses can belong to a home router. */
fun privateGateway(address: Int): String? {
    val parts = List(4) { address ushr (it * 8) and 0xff }
    val private = parts[0] == 10 || (parts[0] == 172 && parts[1] in 16..31) ||
        (parts[0] == 192 && parts[1] == 168)
    return if (private) parts.joinToString(".") else null
}

data class Overview(
    val networks: List<AccessPoint> = emptyList(),
    val connection: Connection = Connection.None,
) {
    val analysis by lazy { AnalysisReport(networks) }
    val counts = networks.groupingBy { it.protocol }.eachCount()
    val signals = networks.groupingBy { it.signal }.eachCount()
    val strongest = networks.maxByOrNull { it.dbm }
    val channels = networks.filter { it.channel != null }
        .groupingBy { it.band to it.channel!! }.eachCount()
        .entries.sortedByDescending { it.value }
}

enum class ScanStatus {
    IDLE, SCANNING, FRESH, EMPTY, STALE, DENIED, LOCATION_OFF, WIFI_OFF,
    UNSUPPORTED, LIMITED, REJECTED, TIMEOUT, INTERRUPTED, ERROR
}

data class ScanState(
    val status: ScanStatus = ScanStatus.IDLE,
    val overview: Overview = Overview(),
    val demo: Boolean = false,
    val refreshedAtMs: Long? = null,
    val retryAtElapsedMs: Long? = null,
) {
    fun failure(reason: ScanStatus, retryAt: Long? = null) = when (reason) {
        ScanStatus.DENIED -> ScanState(reason)
        else -> copy(status = reason, retryAtElapsedMs = retryAt)
    }
}

class ScanQuota {
    private val requests = ArrayDeque<Long>()

    fun acquire(now: Long): Long? {
        while (requests.isNotEmpty() && requests.first() + 120_000 <= now) requests.removeFirst()
        if (requests.size >= 4) return requests.first() + 120_000
        requests.addLast(now)
        return null
    }
}
