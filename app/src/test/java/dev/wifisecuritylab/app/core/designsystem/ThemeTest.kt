package dev.wifisecuritylab.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    @Test fun textIsReadableInBothSchemes() {
        mapOf("light" to LightColors, "dark" to DarkColors).forEach { (name, scheme) ->
            val text = mapOf(
                "primary" to scheme.primary, "secondary" to scheme.secondary, "tertiary" to scheme.tertiary,
                "error" to scheme.error, "onSurface" to scheme.onSurface, "onSurfaceVariant" to scheme.onSurfaceVariant,
            )
            val pairs = text.flatMap { (role, color) ->
                listOf(Triple("$role/surface", color, scheme.surface), Triple("$role/background", color, scheme.background))
            } + listOf(
                Triple("onPrimary/primary", scheme.onPrimary, scheme.primary),
                Triple("onSecondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer),
            )
            pairs.forEach { (pair, front, back) ->
                val ratio = contrast(front, back)
                assertTrue("$name $pair $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test fun statusColoursAreReadableInBothSchemes() {
        listOf(LightColors to LightStatus, DarkColors to DarkStatus).forEach { (scheme, status) ->
            listOf(status.good, status.warn).forEach { color ->
                listOf(scheme.surface, scheme.background).forEach { assertTrue(contrast(color, it) >= 4.5f) }
            }
            // Icons need less contrast than text.
            assertTrue(contrast(status.good, status.goodContainer) >= 3f)
            assertTrue(contrast(status.warn, status.warnContainer) >= 3f)
            assertTrue(contrast(scheme.surface, status.good) >= 3f)
            assertTrue(contrast(scheme.surface, status.warnDisc) >= 3f)
        }
    }
}
