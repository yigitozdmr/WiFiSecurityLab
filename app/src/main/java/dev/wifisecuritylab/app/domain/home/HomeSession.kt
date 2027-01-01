package dev.wifisecuritylab.app.domain.home

import dev.wifisecuritylab.app.domain.wifi.AccessPoint
import dev.wifisecuritylab.app.domain.wifi.Connection
import dev.wifisecuritylab.app.domain.wifi.Overview

/** Results for one connected network. Kept in memory and replaced when the phone joins another network. */
data class HomeSession(
    val check: HomeCheck? = null,
    val owned: Boolean? = null,
    val checks: Int = 0,
    private val seen: Set<HomeIssue> = emptySet(),
    private val widest: Int = 0,
) {
    // A band that is missing from this scan may still have the problem.
    val incomplete = check != null && check.broadcasts < widest
    val fixed = if (check == null || incomplete) emptyList() else (seen - check.issues.toSet()).sorted()
    val unchanged = checks > 1 && !incomplete && fixed.isEmpty() && !check?.issues.isNullOrEmpty()

    fun after(overview: Overview): HomeSession {
        // Changing router settings often drops the connection. Keep the last result until it returns.
        val known = overview.connection as? Connection.Known ?: return this
        val next = checkHome(known.point, overview.networks)
        val base = if (check != null && check.network.isSameNetwork(next.network)) this else HomeSession()
        return base.copy(check = next, checks = base.checks + 1,
            seen = base.seen + next.issues, widest = maxOf(base.widest, next.broadcasts))
    }
}

private fun AccessPoint.isSameNetwork(other: AccessPoint) =
    (name.isNotBlank() && name == other.name) || (bssid != null && bssid.equals(other.bssid, ignoreCase = true))
