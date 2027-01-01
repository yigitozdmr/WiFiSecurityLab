package dev.wifisecuritylab.app.domain.home

enum class FixStep { MODEL, ROUTER_PAGE, PHONE, SECURITY, TWIN, WPS, SAVE }

private val encryption = setOf(HomeIssue.OPEN, HomeIssue.WEP, HomeIssue.OLD_ENCRYPTION, HomeIssue.NO_WPA3)

/** One step per kind of issue. A phone hotspot has no router page or router menus. */
fun fixSteps(issues: List<HomeIssue>, phone: Boolean): List<FixStep> = buildList {
    add(FixStep.MODEL)
    if (phone) {
        add(FixStep.PHONE)
    } else {
        add(FixStep.ROUTER_PAGE)
        if (issues.any { it in encryption }) add(FixStep.SECURITY)
        if (HomeIssue.OPEN_TWIN in issues) add(FixStep.TWIN)
        if (HomeIssue.WPS in issues) add(FixStep.WPS)
    }
    add(FixStep.SAVE)
}
