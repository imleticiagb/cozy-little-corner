package com.diariojaque.domain.sync

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class MergeRuleTest {
    private val old = Instant.parse("2026-12-01T10:00:00Z")
    private val new = Instant.parse("2026-12-02T10:00:00Z")

    @Test
    fun followsTheTable() {
        assertEquals(MergeAction.APPLY_REMOTE, MergeRule.decide(null, Version(old, false)))
        assertEquals(MergeAction.NOTHING, MergeRule.decide(null, Version(old, true)))
        assertEquals(MergeAction.UPLOAD_LOCAL, MergeRule.decide(Version(old, false), null))
        assertEquals(MergeAction.APPLY_REMOTE, MergeRule.decide(Version(old, false), Version(new, false)))
        assertEquals(MergeAction.UPLOAD_LOCAL, MergeRule.decide(Version(new, false), Version(old, false)))
        assertEquals(MergeAction.NOTHING, MergeRule.decide(Version(old, false), Version(old, false)))
        // Apagado no aparelho, mas a nuvem tem uma versão mais nova: volta.
        assertEquals(MergeAction.APPLY_REMOTE, MergeRule.decide(Version(old, true), Version(new, false)))
        // Apagado no aparelho depois da versão da nuvem: o apagado sobe.
        assertEquals(MergeAction.UPLOAD_LOCAL, MergeRule.decide(Version(new, true), Version(old, false)))
    }
}
