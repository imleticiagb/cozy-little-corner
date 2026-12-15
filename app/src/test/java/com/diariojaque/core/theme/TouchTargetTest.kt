package com.diariojaque.core.theme

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp")
class TouchTargetTest {

    @get:Rule
    val compose = createComposeRule()

    /** Todo elemento clicável do design system tem alvo ≥ 48 × 48 dp (Princípio VI). */
    @Test
    fun everyClickableIsAtLeast48dp() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { ComponentGallery() } }
        assertTargets(minimum = 10)
    }

    /** Spec 003 T028: campo de busca, resultados, consentimento e histórico. */
    @Test
    fun onlineComponentsAreAtLeast48dp() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { OnlineComponentGallery() } }
        assertTargets(minimum = 5)
    }

    private fun assertTargets(minimum: Int) {
        val clickables = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick), useUnmergedTree = true)
        val count = clickables.fetchSemanticsNodes().size
        check(count >= minimum) { "esperava os componentes interativos da galeria, achou $count" }
        for (i in 0 until count) {
            val node = clickables[i].fetchSemanticsNode()
            val bounds = node.boundsInRoot
            with(compose.density) {
                val w = bounds.width.toDp()
                val h = bounds.height.toDp()
                assertTrue("alvo de ${w} × ${h}: ${node.config}", w >= 48.dp && h >= 48.dp)
            }
        }
    }
}
