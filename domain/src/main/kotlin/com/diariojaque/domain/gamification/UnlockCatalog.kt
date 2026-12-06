package com.diariojaque.domain.gamification

/** Posição de uma roupa no bichinho. */
enum class Slot { HEAD, NECK, BODY }

data class PetDef(val id: Int, val defaultName: String, val creature: String, val xpRequired: Int)
data class WardrobeDef(val id: String, val name: String, val slot: Slot, val level: Int)
data class DecorDef(val id: String, val name: String, val xpRequired: Int)

data class Unlocks(val pets: List<Int>, val wardrobe: List<String>, val decor: List<String>) {
    val isEmpty: Boolean get() = pets.isEmpty() && wardrobe.isEmpty() && decor.isEmpty()
}

/** Catálogo estático de data-model.md §8 (RF28–RF30). */
object UnlockCatalog {
    const val XP_PER_PET = 150
    const val XP_PER_DECOR = 200

    val pets: List<PetDef> = listOf(
        PetDef(1, "Musgo", "raposinha de orelhas pontudas", 0),
        PetDef(2, "Lume", "cervinho com galhadas", 150),
        PetDef(3, "Nanquim", "coelho com coroa de flores", 300),
        PetDef(4, "Orvalho", "coruja de olhos fechados", 450),
        PetDef(5, "Bruma", "gato da névoa, de perfil", 600),
        PetDef(6, "Cardo", "ouriço de capa de folhas", 750),
        PetDef(7, "Lírio", "lebre de orelhas longas", 900),
        PetDef(8, "Sereno", "pequeno dragão de musgo", 1050),
        PetDef(9, "Ninho", "passarinho de penas eriçadas", 1200),
        PetDef(10, "Aurora", "cervo-lunar adormecido", 1350),
    )

    val wardrobe: List<WardrobeDef> = listOf(
        WardrobeDef("wardrobe_flower_crown", "Coroa de flores", Slot.HEAD, 1),
        WardrobeDef("wardrobe_knit_scarf", "Cachecol de tricô", Slot.NECK, 1),
        WardrobeDef("wardrobe_moss_sweater", "Suéter de musgo", Slot.BODY, 2),
        WardrobeDef("wardrobe_wool_hat", "Gorro de lã", Slot.HEAD, 3),
        WardrobeDef("wardrobe_blush_bow", "Laço de fita blush", Slot.NECK, 4),
        WardrobeDef("wardrobe_mist_cape", "Capa de névoa", Slot.BODY, 5),
        WardrobeDef("wardrobe_leaf_sprig", "Raminho de folhas", Slot.HEAD, 6),
        WardrobeDef("wardrobe_dotted_scarf", "Lenço de bolinhas", Slot.NECK, 7),
        WardrobeDef("wardrobe_patch_vest", "Colete de retalhos", Slot.BODY, 8),
        WardrobeDef("wardrobe_moon_crown", "Coroa de lua", Slot.HEAD, 9),
        WardrobeDef("wardrobe_silver_bell", "Sininho de prata", Slot.NECK, 10),
        WardrobeDef("wardrobe_feather_mantle", "Manto de penas", Slot.BODY, 11),
    )

    val decor: List<DecorDef> = listOf(
        DecorDef("decor_moon_lamp", "Luminária de lua", 0),
        DecorDef("decor_notebook_stack", "Pilha de cadernos", 0),
        DecorDef("decor_plant_pot", "Vaso de plantas", 0),
        DecorDef("decor_woven_rug", "Tapete tecido", 0),
        DecorDef("decor_patch_cushion", "Almofada de retalhos", 200),
        DecorDef("decor_jar_shelf", "Estante de potes", 400),
        DecorDef("decor_drawing_line", "Varal de desenhos", 600),
        DecorDef("decor_steaming_cup", "Xícara fumegante", 800),
        DecorDef("decor_leaf_mobile", "Móbile de folhas", 1000),
        DecorDef("decor_rain_window", "Janela com chuva", 1200),
        DecorDef("decor_yarn_basket", "Cesto de lã", 1400),
        DecorDef("decor_paper_lantern", "Lanterna de papel", 1600),
    )

    fun pet(id: Int): PetDef = pets.first { it.id == id }

    fun wardrobeItem(id: String): WardrobeDef? = wardrobe.firstOrNull { it.id == id }

    fun decorItem(id: String): DecorDef? = decor.firstOrNull { it.id == id }

    fun petsUnlockedAt(totalXp: Int): Set<Int> = pets.filter { it.xpRequired <= totalXp }.map { it.id }.toSet()

    fun wardrobeUnlockedAt(level: Int): Set<String> = wardrobe.filter { it.level <= level }.map { it.id }.toSet()

    fun decorUnlockedAt(totalXp: Int): Set<String> = decor.filter { it.xpRequired <= totalXp }.map { it.id }.toSet()

    /** O que cruzou um limiar entre [beforeXp] e [afterXp]. */
    fun newUnlocks(beforeXp: Int, afterXp: Int): Unlocks {
        val beforeLevel = LevelCalculator.level(beforeXp)
        val afterLevel = LevelCalculator.level(afterXp)
        return Unlocks(
            pets = (petsUnlockedAt(afterXp) - petsUnlockedAt(beforeXp)).sorted(),
            wardrobe = (wardrobeUnlockedAt(afterLevel) - wardrobeUnlockedAt(beforeLevel)).toList(),
            decor = (decorUnlockedAt(afterXp) - decorUnlockedAt(beforeXp)).toList(),
        )
    }
}
