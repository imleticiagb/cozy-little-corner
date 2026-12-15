package com.diariojaque.feature.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import android.net.Uri
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.VignetteImage

/**
 * Escolha de capa compartilhada por obras e álbuns (FR-034, FR-035a; spec 003 FR-222): galeria
 * (Photo Picker, sem permissão) ou link http/https, com prévia em vinheta.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoverEditor(
    preview: Any?,
    linkText: String,
    onLinkChange: (String) -> Unit,
    onUseLink: () -> Unit,
    onPickGallery: (Uri) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SketchTheme.spacing
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(onPickGallery) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.x2)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.x2)) {
            VignetteImage(preview, "Capa escolhida", Modifier.size(SketchTheme.sizes.coverWidth, SketchTheme.sizes.coverHeight))
            FlowRow(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.half)) {
                QuietTextButton("Escolher da galeria", onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                })
                if (preview != null) QuietTextButton("Remover capa", onClick = onRemove)
            }
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(spacing.x1)) {
            Box(Modifier.weight(1f)) {
                SketchTextField(linkText, onLinkChange, label = "Ou um link da imagem", keyboardType = KeyboardType.Uri)
            }
            QuietTextButton("Usar link", onClick = onUseLink)
        }
    }
}
