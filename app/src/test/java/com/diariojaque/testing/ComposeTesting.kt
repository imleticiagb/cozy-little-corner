package com.diariojaque.testing

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule

/**
 * Espera em tempo real. No Robolectric, `waitUntil` mede o tempo pelo relógio virtual do
 * Compose e desiste antes de o Room ou o DataStore terminarem em outras threads.
 */
fun ComposeContentTestRule.awaitCondition(timeoutMs: Long = 5_000, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (true) {
        waitForIdle()
        if (condition()) return
        check(System.currentTimeMillis() < deadline) { "Condição não satisfeita em $timeoutMs ms" }
        Thread.sleep(20)
    }
}

fun ComposeContentTestRule.waitForText(text: String, substring: Boolean = false, timeoutMs: Long = 5_000) {
    awaitCondition(timeoutMs) { countText(text, substring) > 0 }
}

fun SemanticsNodeInteractionsProvider.countText(text: String, substring: Boolean = false): Int =
    onAllNodes(hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().size
