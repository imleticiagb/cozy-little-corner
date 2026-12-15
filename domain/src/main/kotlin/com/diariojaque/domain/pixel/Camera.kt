package com.diariojaque.domain.pixel

/**
 * Câmera da Casinha (FR-105, FR-106): a telinha mostra uma janela do quarto ampliada
 * [SCALE]× que acompanha o bichinho, sempre dentro dos limites do quarto.
 */
object Camera {
    const val SCALE = 4
    /** Proporção da janela: 3 de largura para 4 de altura (telinha em retrato). */
    private const val HEIGHT_NUM = 4
    private const val HEIGHT_DEN = 3

    /** Tamanho da janela, em pixels da arte, para a largura útil [availableWidthDp]. */
    fun viewport(availableWidthDp: Int): Pair<Int, Int> {
        val width = (availableWidthDp / SCALE).coerceIn(MIN_WIDTH, SceneScale.ROOM_WIDTH_PX)
        val height = (width * HEIGHT_NUM / HEIGHT_DEN).coerceAtMost(SceneScale.ROOM_HEIGHT_PX)
        return width to height
    }

    /**
     * Janela de [width] × [height] que acompanha o bichinho ancorado em [pet] (centro da base):
     * centrada na horizontal e com o bichinho perto do pé da janela, para aparecer também o pé
     * da parede com os quadros e prateleiras. Empurrada para dentro do quarto na borda.
     */
    fun follow(pet: ArtPoint, width: Int, height: Int, petHeight: Int = 15): ArtRect {
        val cx = pet.x
        val x = (cx - width / 2).coerceIn(0, SceneScale.ROOM_WIDTH_PX - width)
        val below = maxOf(petHeight / 2, height * PET_FROM_BOTTOM_PCT / 100)
        val y = (pet.y + below - height).coerceIn(0, SceneScale.ROOM_HEIGHT_PX - height)
        return ArtRect(x, y, width, height)
    }

    /** Quanto da janela fica abaixo da base do bichinho, em porcentagem da altura. */
    private const val PET_FROM_BOTTOM_PCT = 15

    /** Janela mínima: largura de dois quadros de 32 px. */
    const val MIN_WIDTH = 64
}
