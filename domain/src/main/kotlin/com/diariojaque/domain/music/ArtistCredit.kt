package com.diariojaque.domain.music

/**
 * O primeiro artista de uma música com participações (FR-230a): "Dua Lipa e DaBaby" conta só
 * para "Dua Lipa". Os players juntam os nomes com vírgula, "e", "&", "x" ou "feat.".
 */
object ArtistCredit {
    private val separator = Regex(
        """\s*,\s*|\s*;\s*|\s+/\s+|\s+(?:e|&|x|com|with|feat\.?|ft\.?|featuring|part\.?)\s+|\s*\(\s*(?:feat\.?|ft\.?)\s+""",
        RegexOption.IGNORE_CASE,
    )

    fun primary(artist: String): String {
        val trimmed = artist.trim()
        val first = trimmed.split(separator, limit = 2).first().trim()
        return first.ifEmpty { trimmed }
    }
}
