package com.diariojaque.domain.pixel

import com.diariojaque.domain.gamification.RoomCatalog
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PixelAtlasTest {

    private fun assertInside(ref: AtlasRef) {
        val size = PixelSheetSizes.byResource[ref.resource]
        requireNotNull(size) { "Folha não empacotada: ${ref.resource}" }
        val r = ref.rect
        assertTrue(r.x >= 0 && r.y >= 0 && r.width > 0 && r.height > 0, "$ref")
        assertTrue(r.right <= size.width && r.bottom <= size.height, "$ref fora de $size")
    }

    @Test
    fun everyRoomItemHasACutInsideItsSheet() {
        assertEquals(RoomCatalog.items.map { it.id }.toSet(), PixelAtlas.items.keys)
        PixelAtlas.items.values.forEach(::assertInside)
    }

    @Test
    fun propsAreInsideTheToffeeSheet() {
        assertEquals(Prop.entries.toSet(), PixelAtlas.props.keys)
        PixelAtlas.props.values.forEach(::assertInside)
    }
}
