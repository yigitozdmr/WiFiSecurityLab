package dev.wifisecuritylab.app.domain.home

import dev.wifisecuritylab.app.domain.wifi.AccessPoint
import dev.wifisecuritylab.app.domain.wifi.Protocol

/** Listed in the order in which they should be fixed. */
enum class HomeIssue(val urgent: Boolean) {
    OPEN(true), OPEN_TWIN(true), WEP(true), OLD_ENCRYPTION(true), WPS(true), NO_WPA3(false)
}

enum class Verdict { ACTION, UNCLEAR, IMPROVE, GOOD }

data class HomeCheck(val network: AccessPoint, val broadcasts: Int, val issues: List<HomeIssue>) {
    val urgent = issues.count { it.urgent }
    val verdict = when {
        urgent > 0 -> Verdict.ACTION
        network.protocol !in passwordProtected -> Verdict.UNCLEAR
        issues.isNotEmpty() -> Verdict.IMPROVE
        else -> Verdict.GOOD
    }
}

private val passwordProtected = setOf(Protocol.WEP, Protocol.WPA, Protocol.WPA2, Protocol.MIXED, Protocol.WPA3)
private val closed = passwordProtected + Protocol.ENTERPRISE

// Routers often broadcast one name on several bands. A weak band affects the whole network.
fun checkHome(network: AccessPoint, nearby: List<AccessPoint>): HomeCheck {
    val group = listOf(network) + nearby.filter {
        it !== network && network.name.isNotBlank() && it.name == network.name
    }
    val protocols = group.map { it.protocol }.toSet()
    val found = buildSet {
        if (network.protocol == Protocol.OPEN) add(HomeIssue.OPEN)
        if (Protocol.OPEN in protocols && protocols.any { it in closed }) add(HomeIssue.OPEN_TWIN)
        if (Protocol.WEP in protocols) add(HomeIssue.WEP)
        if (Protocol.WPA in protocols || group.any { it.legacy.isNotEmpty() }) add(HomeIssue.OLD_ENCRYPTION)
        if (group.any { it.wps }) add(HomeIssue.WPS)
        if (Protocol.WPA2 in protocols && HomeIssue.OLD_ENCRYPTION !in this) add(HomeIssue.NO_WPA3)
    }
    return HomeCheck(network, group.size, found.sorted())
}
