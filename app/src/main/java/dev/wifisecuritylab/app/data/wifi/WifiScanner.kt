package dev.wifisecuritylab.app.data.wifi

import android.Manifest
import android.annotation.SuppressLint
import android.content.*
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.wifisecuritylab.app.domain.wifi.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

interface Scanner {
    suspend fun scan(previous: ScanState): ScanState
}

@Singleton
class WifiScanner @Inject constructor(@param:ApplicationContext private val context: Context) : Scanner {
    private val quota = ScanQuota()

    override suspend fun scan(previous: ScanState): ScanState {
        return try {
            val wifi = context.getSystemService(WifiManager::class.java)
            val location = context.getSystemService(LocationManager::class.java)
            when {
                wifi == null || !context.packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI) ->
                    previous.failure(ScanStatus.UNSUPPORTED)
                context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ->
                    previous.failure(ScanStatus.DENIED)
                !wifi.isWifiEnabled -> previous.failure(ScanStatus.WIFI_OFF)
                Build.VERSION.SDK_INT >= 28 && location?.isLocationEnabled != true ->
                    previous.failure(ScanStatus.LOCATION_OFF)
                else -> request(wifi, previous)
            }
        } catch (_: SecurityException) {
            previous.failure(ScanStatus.DENIED)
        } catch (_: IllegalStateException) {
            previous.failure(ScanStatus.ERROR)
        }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private suspend fun request(wifi: WifiManager, previous: ScanState): ScanState {
        val started = SystemClock.elapsedRealtime()
        if (Build.VERSION.SDK_INT >= 28) {
            quota.acquire(started)?.let { return previous.failure(ScanStatus.LIMITED, it) }
        }
        val updates = Channel<Boolean>(Channel.CONFLATED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                    updates.trySend(intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false))
                }
            }
        }
        ContextCompat.registerReceiver(context, receiver,
            IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
        try {
            if (!wifi.startScan()) return previous.failure(ScanStatus.REJECTED)
            val updated = withTimeoutOrNull(20_000) { updates.receive() }
                ?: return previous.failure(ScanStatus.TIMEOUT)
            if (!updated) return previous.failure(ScanStatus.REJECTED)
            return withContext(Dispatchers.IO) {
                // System broadcasts can refer to another app's scan. Check each observation's clock.
                val results = wifi.scanResults
                val elapsed = SystemClock.elapsedRealtime()
                val now = System.currentTimeMillis()
                val fresh = results.filter { it.timestamp / 1000 in started..elapsed }
                if (fresh.isEmpty() && results.isNotEmpty()) return@withContext previous.failure(ScanStatus.STALE)
                val points = fresh.map { it.toPoint(now - elapsed) }.sortedByDescending { it.dbm }
                // Existing scan permissions also cover the BSSID of the current connection.
                val connection = connectionOf(wifi.connectionInfo?.bssid, points,
                    wifi.dhcpInfo?.let { privateGateway(it.gateway) })
                ScanState(if (points.isEmpty()) ScanStatus.EMPTY else ScanStatus.FRESH,
                    Overview(points, connection), refreshedAtMs = now)
            }
        } finally {
            context.unregisterReceiver(receiver)
            updates.close()
        }
    }
}

private fun ScanResult.protocol(): Protocol {
    if (Build.VERSION.SDK_INT < 33) return classify(capabilities.orEmpty())
    val types = securityTypes.toSet()
    return classify(capabilities.orEmpty(),
        sae = WifiInfo.SECURITY_TYPE_SAE in types,
        psk = WifiInfo.SECURITY_TYPE_PSK in types,
        owe = WifiInfo.SECURITY_TYPE_OWE in types,
        enterprise = types.any { it == WifiInfo.SECURITY_TYPE_EAP ||
            it == WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE ||
            it == WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT },
        open = WifiInfo.SECURITY_TYPE_OPEN in types,
        wep = WifiInfo.SECURITY_TYPE_WEP in types)
}

@Suppress("DEPRECATION")
private fun ScanResult.toPoint(bootEpoch: Long): AccessPoint {
    val width = when (channelWidth) {
        ScanResult.CHANNEL_WIDTH_20MHZ -> 20
        ScanResult.CHANNEL_WIDTH_40MHZ -> 40
        ScanResult.CHANNEL_WIDTH_80MHZ -> 80
        ScanResult.CHANNEL_WIDTH_160MHZ -> 160
        ScanResult.CHANNEL_WIDTH_320MHZ -> 320
        else -> null
    }
    val unknown = if (Build.VERSION.SDK_INT >= 30) WifiManager.UNKNOWN_SSID else "<unknown ssid>"
    return AccessPoint(SSID.orEmpty().takeUnless { it == unknown }.orEmpty(),
        protocol(), frequency, level, BSSID, bootEpoch + timestamp / 1000, width,
        legacyOptions(capabilities.orEmpty()), advertisesWps(capabilities.orEmpty()))
}
