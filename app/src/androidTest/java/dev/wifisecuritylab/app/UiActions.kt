package dev.wifisecuritylab.app

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.performScrollTo

/** Scrolls to the node. Actions in the fixed area have nothing to scroll and must be visible as they are. */
fun SemanticsNodeInteraction.reveal(): SemanticsNodeInteraction {
    if (hasAnyAncestor(hasScrollAction()).matches(fetchSemanticsNode())) performScrollTo()
    return this
}
