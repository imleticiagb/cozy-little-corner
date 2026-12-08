package com.diariojaque.domain.pixel

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SpriteSheetsTest {

    @Test
    fun everyClipFitsItsPackagedSheet() {
        SpriteSheets.all.forEach { sheet ->
            val size = PixelSheetSizes.byResource.getValue(sheet.resource)
            sheet.clips.forEach { clip ->
                val last = sheet.frameRect(clip.row, clip.frames - 1)
                assertTrue(last.right <= size.width && last.bottom <= size.height, "${sheet.resource} $clip")
            }
        }
    }

    @Test
    fun catHasTheTenElthenRows() {
        assertEquals(listOf(4, 4, 4, 4, 8, 8, 4, 6, 7, 8), SpriteSheets.cat.clips.map { it.frames })
        assertEquals((0..9).toList(), SpriteSheets.cat.clips.map { it.row })
    }

    @Test
    fun thirteenSheets() {
        assertEquals(13, SpriteSheets.all.size)
        assertEquals(13, SpriteSheets.all.map { it.resource }.toSet().size)
    }
}
