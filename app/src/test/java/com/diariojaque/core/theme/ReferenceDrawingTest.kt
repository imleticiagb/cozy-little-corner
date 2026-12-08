package com.diariojaque.core.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.ReferenceDrawing
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** FR-130 e US4 cenário 7: os desenhos são decorativos, sem nó para o leitor de tela. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ReferenceDrawingTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun drawingsHaveNoAccessibilityNode() {
        compose.setContent {
            SketchbookTheme(reducedMotion = true) {
                Column(Modifier.testTag("desenhos")) {
                    Reference.entries.forEach { ReferenceDrawing(it, Modifier.size(64.dp)) }
                }
            }
        }
        val node = compose.onNodeWithTag("desenhos", useUnmergedTree = true).fetchSemanticsNode()
        // Cada desenho vira um nó vazio (semântica limpa): sem descrição, sem texto, sem foco.
        node.children.forEach { child ->
            val c = child.config
            assertTrue("desenho com descrição: $c", c.getOrNull(SemanticsProperties.ContentDescription) == null)
            assertTrue("desenho com texto: $c", c.getOrNull(SemanticsProperties.Text) == null)
            assertTrue("desenho focável: $c", !c.isMergingSemanticsOfDescendants && c.getOrNull(SemanticsProperties.Focused) == null)
        }
    }
}
