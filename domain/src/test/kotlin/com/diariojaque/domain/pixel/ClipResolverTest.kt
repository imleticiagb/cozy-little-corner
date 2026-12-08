package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ClipResolverTest {
    private fun kind(r: Resolved) = (r as Resolved.Clip).clip.kind

    @Test
    fun contractTable() {
        assertEquals(Resolved.Clip(SpriteClip(ClipKind.GROOM, 2, 4)), ClipResolver.resolve(SpriteSheets.cat, ClipKind.GROOM))
        assertEquals(ClipKind.HAPPY, kind(ClipResolver.resolve(SpriteSheets.hamster, ClipKind.GROOM)))
        assertEquals(ClipKind.IDLE, kind(ClipResolver.resolve(SpriteSheets.toffeeCat, ClipKind.HAPPY)))
        assertEquals(Resolved.Still(0, 0), ClipResolver.resolve(SpriteSheets.toffeeGolden, ClipKind.SLEEP))
    }

    @Test
    fun sadClipsAreNeverRequested() {
        assertThrows<IllegalArgumentException> { ClipResolver.resolve(SpriteSheets.cat, ClipKind.SCARED) }
        assertThrows<IllegalArgumentException> { ClipResolver.resolve(SpriteSheets.toffeeCat, ClipKind.CRY) }
    }

    @Test
    fun neverResolvesToASadRow() {
        SpriteSheets.all.forEach { sheet ->
            ClipKind.entries.filterNot { it.isSad }.forEach { wanted ->
                val r = ClipResolver.resolve(sheet, wanted)
                if (r is Resolved.Clip) assertEquals(false, r.clip.kind.isSad)
                else assertEquals(false, sheet.clips.first { it.row == (r as Resolved.Still).row }.kind.isSad)
            }
        }
    }
}
