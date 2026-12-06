package com.diariojaque.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.QuietTextButton

/** Atalhos da tela inicial (FR-006). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickActions(onAddWater: () -> Unit, onWrite: () -> Unit, onVisitHouse: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
        verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
    ) {
        IrregularMossButton("+200 ml de água", onClick = onAddWater, leadingIcon = R.drawable.ic_water)
        QuietTextButton("Escrever no diário", onClick = onWrite, leadingIcon = R.drawable.ic_edit)
        QuietTextButton("Visitar a Casinha", onClick = onVisitHouse, leadingIcon = R.drawable.ic_house)
    }
}
