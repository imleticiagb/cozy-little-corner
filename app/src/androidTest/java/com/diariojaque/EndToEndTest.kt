package com.diariojaque

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.ScheduleInput
import com.diariojaque.domain.medication.DaysMask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalTime

/**
 * Fluxo ponta a ponta no app real (T144): registrar água, marcar dose, criar nota e cuidar do
 * bichinho; o XP total é a soma esperada (10 + 15 + 15 + 10).
 */
@RunWith(AndroidJUnit4::class)
class EndToEndTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val container get() = (compose.activity.application as DiarioJaqueApp).container

    private fun waitText(text: String, substring: Boolean = false) =
        compose.waitUntil(10_000) { compose.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }

    private fun tab(label: String) = compose.onNode(hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    @Test
    fun dayOfSelfCare() {
        waitText("Musgo")
        runBlocking {
            val today = container.time.todayDate()
            container.medications.create("Vitamina D", ScheduleInput(DaysMask.EVERY_DAY, listOf(LocalTime.of(23, 59)), today, null))
        }

        // Água pelo atalho da Início.
        compose.onNodeWithText("+200 ml de água").performClick()
        waitText("200 ml de 2000 ml (10%)")

        // Dose pelo resumo: 2 toques.
        compose.onNodeWithText("0 de 1 doses").performClick()
        waitText("Vitamina D — pendente")
        compose.onNodeWithText("Vitamina D — pendente").performClick()
        waitText("Vitamina D — tomada")
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        // Nota pelo atalho "Escrever no diário".
        waitText("Escrever no diário")
        compose.onNodeWithText("Escrever no diário").performClick()
        waitText("Nova nota")
        compose.onNode(hasContentDescription("Título")).performTextInput("Um dia quieto")
        compose.onNodeWithText("Salvar").performClick()
        waitText("Musgo")

        // Cuidado na Casinha.
        tab("Casinha").performClick()
        waitText("Casinha")
        // Em telas baixas o botão fica abaixo da dobra e a lista só monta o que está visível.
        compose.waitUntil(10_000) { compose.onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Alimentar"))
        compose.onNodeWithText("Alimentar").performClick()
        waitText("+10 XP")

        compose.waitUntil(10_000) { runBlocking { container.selfCare.progress.first().totalXp } == 50 }
        assertEquals(50, runBlocking { container.selfCare.progress.first().totalXp })
    }
}
