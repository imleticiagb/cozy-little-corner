package com.diariojaque.domain.meals

/** Exatamente as cinco categorias de refeição (FR-031). */
enum class MealType(val label: String) {
    BREAKFAST("Café da manhã"),
    LUNCH("Almoço"),
    SNACK("Lanche"),
    DINNER("Jantar"),
    SUPPER("Ceia"),
}

object MealRules {
    const val MAX_DESCRIPTION_LENGTH = 280
}
