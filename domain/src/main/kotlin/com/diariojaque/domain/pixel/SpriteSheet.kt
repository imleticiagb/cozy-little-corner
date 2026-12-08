package com.diariojaque.domain.pixel

/** Ponto em pixels da arte (origem no canto superior esquerdo do quarto ou da folha). */
data class ArtPoint(val x: Int, val y: Int)

/** Retângulo em pixels da arte. */
data class ArtRect(val x: Int, val y: Int, val width: Int, val height: Int) {
    val right: Int get() = x + width
    val bottom: Int get() = y + height
}

/**
 * Tipos de animação que uma folha pode ter. `SCARED` e `CRY` existem só para descrever as
 * folhas como elas são; nunca são escolhidos (FR-112, constituição Princípio XI).
 */
enum class ClipKind { IDLE, IDLE_ALT, GROOM, WALK, SLEEP, PAW, JUMP, HAPPY, SCARED, CRY;
    val isSad: Boolean get() = this == SCARED || this == CRY
}

/** Uma linha da folha: [frames] quadros da esquerda para a direita. */
data class SpriteClip(val kind: ClipKind, val row: Int, val frames: Int)

/**
 * Folha de sprites de um bichinho. [resource] é o nome do recurso em `res/drawable-nodpi`;
 * os quadros ficam numa grade de [frameWidth] × [frameHeight].
 */
data class SpriteSheet(
    val resource: String,
    val frameWidth: Int,
    val frameHeight: Int,
    val clips: List<SpriteClip>,
    /**
     * Fator de tamanho na cena, para que os bichinhos fiquem proporcionais entre si e aos
     * móveis (o gato cinza, com 12 px de altura visível, vale 1). Folhas desenhadas em outra
     * escala são reduzidas; cada pixel da folha continua um bloco duro, só que menor.
     */
    val displayScale: Float = 1f,
) {
    /** Altura do quadro na cena, em pixels da arte do quarto. */
    val displayHeight: Int get() = kotlin.math.round(frameHeight * displayScale).toInt()

    fun clip(kind: ClipKind): SpriteClip? = clips.firstOrNull { it.kind == kind }
    fun has(kind: ClipKind): Boolean = clip(kind) != null

    /** Recorte do quadro [frame] da linha [row]. */
    fun frameRect(row: Int, frame: Int): ArtRect =
        ArtRect(frame * frameWidth, row * frameHeight, frameWidth, frameHeight)
}
