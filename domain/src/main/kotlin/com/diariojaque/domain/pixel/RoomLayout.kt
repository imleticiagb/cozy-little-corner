package com.diariojaque.domain.pixel

/** Onde um item do quarto pode ficar. */
enum class RoomArea { FLOOR, WALL }

/**
 * Pontos fixos dos quartos de dia e de noite (144 × 256 px, mesma planta). Itens e bichinhos
 * são ancorados pelo centro da base.
 */
object RoomLayout {
    val floor = ArtRect(8, 140, 128, 108)
    val wall = ArtRect(8, 16, 128, 108)
    val bed = ArtPoint(36, 170)
    val bowl = ArtPoint(104, 226)
    /** Onde o bichinho para para comer, ao lado da tigela. */
    val bowlApproach = ArtPoint(90, 228)
    val toy = ArtPoint(92, 206)
    /** Ponto de descanso padrão no meio do chão. */
    val home = ArtPoint(84, 200)

    fun rect(area: RoomArea): ArtRect = if (area == RoomArea.FLOOR) floor else wall
}
