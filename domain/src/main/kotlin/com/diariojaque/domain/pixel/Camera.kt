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
     * Janela de [width] × [height] centrada no bichinho ancorado em [pet] (centro da base),
     * empurrada para dentro do quarto quando chega à borda.
     */
    fun follow(pet: ArtPoint, width: Int, height: Int, petHeight: Int = 15): ArtRect {
        val cx = pet.x
        val cy = pet.y - petHeight / 2
        val x = (cx - width / 2).coerceIn(0, SceneScale.ROOM_WIDTH_PX - width)
        val y = (cy - height / 2).coerceIn(0, SceneScale.ROOM_HEIGHT_PX - height)
        return ArtRect(x, y, width, height)
    }

    /** Janela mínima: largura de dois quadros de 32 px. */
    const val MIN_WIDTH = 64
}
