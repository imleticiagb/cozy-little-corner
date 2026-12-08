package com.diariojaque.domain.pixel

/** Escala única da cena (FR-104 a FR-106, constituição "Tela do bichinho"). */
object SceneScale {
    const val ROOM_WIDTH_PX = 144
    const val ROOM_HEIGHT_PX = 256
    const val MIN = 2

    /** Maior inteiro em que o quarto cabe em [availableWidthDp], nunca abaixo de [MIN]. */
    fun fit(availableWidthDp: Int): Int = maxOf(MIN, availableWidthDp / ROOM_WIDTH_PX)
}
