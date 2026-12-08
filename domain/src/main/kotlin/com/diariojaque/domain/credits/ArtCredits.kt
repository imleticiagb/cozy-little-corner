package com.diariojaque.domain.credits

/** De onde veio uma arte (data-model.md §3 "Créditos"). */
enum class ArtOrigin { PACK, AI, UNKNOWN }

/** Uma linha dos créditos: obra, autor, endereço (só texto, nunca aberto) e origem. */
data class ArtCredit(val work: String, val author: String, val address: String?, val origin: ArtOrigin)

/** Créditos das artes do app (FR-140). */
object ArtCredits {
    val all: List<ArtCredit> = listOf(
        ArtCredit("2D Pixel Art Cat Sprites", "Elthen's Pixel Art Shop", "elthen.itch.io/2d-pixel-art-cat-sprites", ArtOrigin.PACK),
        ArtCredit("Pet Virtual Mobile Pixel Asset", "ToffeeCraft", "toffeecraft.itch.io/pet-virtual-mobile-pixel-asset", ArtOrigin.PACK),
        ArtCredit("Cozy Interior", "shubibubi", "shubibubi.itch.io/cozy-interior", ArtOrigin.PACK),
        ArtCredit("Cozy Houseplants", "Kelano Studio", "kelano-studio.itch.io/cozy-houseplants", ArtOrigin.PACK),
        ArtCredit("Quartos de dia e de noite", "gerados por IA a pedido da autora", null, ArtOrigin.AI),
        ArtCredit("8 bichinhos (hamster, ouriço, tartaruga, axolote, patinho, sapo, cobra e peixinho)", "gerados por IA a pedido da autora", null, ArtOrigin.AI),
        ArtCredit("Quatro desenhos de referência", "origem desconhecida", null, ArtOrigin.UNKNOWN),
    )
}
