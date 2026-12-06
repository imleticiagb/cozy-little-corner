package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.diariojaque.core.data.PetState
import com.diariojaque.core.theme.components.SketchIllustration
import com.diariojaque.core.theme.illustration.PetAnchors

/**
 * Ilustração do bichinho com as roupas vestidas. Sem arte final para este bichinho, mostra só
 * o nome no cartão (nada de arte provisória, Princípio XII).
 */
@Composable
fun PetIllustration(pet: PetState, modifier: Modifier = Modifier) {
    val art = PetAnchors.forPet(pet.def.id) ?: return
    Box(modifier, contentAlignment = Alignment.Center) {
        SketchIllustration(art.drawable, contentDescription = "${pet.name}, ${pet.def.creature}", modifier = Modifier.fillMaxSize())
    }
}
