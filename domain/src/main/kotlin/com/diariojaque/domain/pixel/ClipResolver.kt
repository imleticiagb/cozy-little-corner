package com.diariojaque.domain.pixel

/** O que mostrar: uma animação da folha ou um único quadro parado. */
sealed interface Resolved {
    data class Clip(val clip: SpriteClip) : Resolved
    data class Still(val row: Int, val frame: Int) : Resolved
}

/**
 * Escolhe a animação de uma folha (FR-119b): a pedida, senão feliz, senão parado, senão o
 * primeiro quadro de uma linha que não seja triste. Nunca devolve animação triste (FR-112).
 */
object ClipResolver {
    fun resolve(sheet: SpriteSheet, wanted: ClipKind): Resolved {
        require(!wanted.isSad) { "Animação triste nunca é pedida: $wanted" }
        val clip = sheet.clip(wanted) ?: sheet.clip(ClipKind.HAPPY) ?: sheet.clip(ClipKind.IDLE)
        return clip?.let { Resolved.Clip(it) } ?: still(sheet)
    }

    /** Parado: a animação de parado, senão um quadro parado (sem passar por feliz). */
    fun resting(sheet: SpriteSheet): Resolved =
        sheet.clip(ClipKind.IDLE)?.let { Resolved.Clip(it) } ?: still(sheet)

    /** Primeiro quadro da primeira linha que não seja triste. */
    fun still(sheet: SpriteSheet): Resolved.Still {
        val row = sheet.clips.firstOrNull { !it.kind.isSad }?.row ?: 0
        return Resolved.Still(row, 0)
    }
}
