package com.diariojaque.domain.pixel

/**
 * Posições dos itens, em frações 0..1 da largura e da altura do quarto (data-model.md
 * `UnlockedItemEntity.placed_x`/`placed_y`).
 */
object RoomBounds {
    private const val W = SceneScale.ROOM_WIDTH_PX.toFloat()
    private const val H = SceneScale.ROOM_HEIGHT_PX.toFloat()

    /** Leva a posição para o ponto válido mais próximo dentro de [area]. */
    fun clamp(area: RoomArea, x: Float, y: Float): Pair<Float, Float> {
        val r = RoomLayout.rect(area)
        val px = (x * W).coerceIn(r.x.toFloat(), r.right.toFloat())
        val py = (y * H).coerceIn(r.y.toFloat(), r.bottom.toFloat())
        return px / W to py / H
    }

    /** Converte a posição da cena quadrada da versão 1 para o chão do quarto (migração 1→2). */
    fun fromLegacySquare(x: Float, y: Float): Pair<Float, Float> {
        val floor = RoomLayout.floor
        return x.coerceIn(0f, 1f) to (floor.y + y.coerceIn(0f, 1f) * floor.height) / H
    }

    fun toArtPoint(x: Float, y: Float): ArtPoint = ArtPoint(Math.round(x * W), Math.round(y * H))
}
