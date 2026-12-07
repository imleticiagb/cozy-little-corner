package com.diariojaque.accessibility

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.core.theme.components.VisibleListItems
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.typicalDayScreens
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Auditoria de acessibilidade em todas as telas (T146, Princípio VI, SC-008, SC-009):
 * alvos ≥ 48 × 48 dp, todo controle com nome para o TalkBack, estados anunciados em texto
 * (nada só por cor) e no máximo 7 itens de conteúdo antes da rolagem.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AccessibilityAuditTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    @Test
    fun lightTheme() = audit(ThemeMode.LIGHT)

    @Test
    fun darkTheme() = audit(ThemeMode.DARK)

    private fun audit(mode: ThemeMode) {
        val screens = env.typicalDayScreens()
        var current by mutableIntStateOf(0)
        compose.setContent { SketchbookTheme(mode, reducedMotion = true) { key(current) { screens[current].content() } } }
        val problems = mutableListOf<String>()
        screens.forEachIndexed { index, screen ->
            current = index
            compose.awaitCondition(10_000, screen.ready)
            problems += auditScreen(screen.name)
        }
        assertTrue("Problemas de acessibilidade:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    private fun auditScreen(name: String): List<String> {
        val problems = mutableListOf<String>()
        val clickables = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick), useUnmergedTree = true)
            .fetchSemanticsNodes()
        clickables.forEach { node ->
            // Tamanho real do elemento (boundsInRoot vem recortado pela borda da lista).
            val size = node.size
            if (size.width == 0 || size.height == 0) return@forEach
            with(compose.density) {
                if (size.width.toDp() < 48.dp || size.height.toDp() < 48.dp) {
                    problems += "$name: alvo ${size.width.toDp()} × ${size.height.toDp()} em ${label(node)}"
                }
            }
            if (label(node).isBlank()) problems += "$name: controle sem nome para o leitor de tela (${node.config})"
        }
        // Estados de seleção ou marcação precisam ser anunciados (nada só por cor).
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState), useUnmergedTree = true)
            .fetchSemanticsNodes().forEach { node ->
                if (label(node).isBlank()) problems += "$name: estado sem texto em ${node.config}"
            }
        // No máximo 7 itens de conteúdo visíveis antes da rolagem (itens vazios não contam).
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(VisibleListItems), useUnmergedTree = true).fetchSemanticsNodes().forEach { list ->
            val visible = list.config[VisibleListItems]
            if (visible > 7) problems += "$name: $visible itens antes da rolagem"
        }
        return problems
    }

    private fun label(node: SemanticsNode): String {
        fun own(n: SemanticsNode) = listOfNotNull(
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" "),
            n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text },
            n.config.getOrNull(SemanticsProperties.StateDescription),
            n.config.getOrNull(SemanticsActions.OnClick)?.label,
        ).joinToString(" ")
        fun all(n: SemanticsNode): String = (listOf(own(n)) + n.children.map { all(it) }).joinToString(" ")
        return all(node).trim()
    }
}
