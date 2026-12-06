package com.diariojaque.feature.media

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.diariojaque.R
import com.diariojaque.core.data.CoverChange
import com.diariojaque.core.data.MediaInput
import com.diariojaque.core.data.MediaRepository
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.MoonRating
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.VignetteImage
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaFilter
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.common.appViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MediaForm(
    val title: String = "",
    val category: MediaCategory = MediaCategory.SERIES,
    val status: WatchStatus = WatchStatus.WANT_TO_WATCH,
    val season: String = "",
    val episode: String = "",
    val notes: String = "",
    val rating: Int? = null,
    val favorite: Boolean = false,
    val cover: CoverChange = CoverChange.Keep,
    val coverPreview: Any? = null,
    val linkText: String = "",
    val error: String? = null,
    val loaded: Boolean = true,
    val done: Boolean = false,
)

class MediaEditViewModel(private val repository: MediaRepository, private val id: Long?) : ViewModel() {
    private val _form = MutableStateFlow(MediaForm(loaded = id == null))
    val form: StateFlow<MediaForm> = _form.asStateFlow()
    val isNew get() = id == null

    init {
        if (id != null) viewModelScope.launch {
            val item = repository.item(id)
            _form.update {
                if (item == null) it.copy(done = true) else it.copy(
                    title = item.title, category = item.category, status = item.status,
                    season = item.season?.toString().orEmpty(), episode = item.episode?.toString().orEmpty(),
                    notes = item.notes.orEmpty(), rating = item.rating, favorite = item.favorite,
                    coverPreview = item.coverModel, linkText = item.coverUrl.orEmpty(), loaded = true,
                )
            }
        }
    }

    fun update(change: (MediaForm) -> MediaForm) = _form.update { change(it).copy(error = null) }

    fun pickGallery(uri: Uri) = update { it.copy(cover = CoverChange.Gallery(uri), coverPreview = uri, linkText = "") }

    fun useLink() = _form.update {
        if (MediaFilter.isValidCoverUrl(it.linkText)) {
            it.copy(cover = CoverChange.Link(it.linkText.trim()), coverPreview = it.linkText.trim(), error = null)
        } else {
            it.copy(error = "Use um link que comece com http:// ou https://.")
        }
    }

    fun removeCover() = update { it.copy(cover = CoverChange.Remove, coverPreview = null, linkText = "") }

    fun save() {
        val f = _form.value
        val input = MediaInput(
            id = id, title = f.title, category = f.category, status = f.status,
            season = f.season.toIntOrNull(), episode = f.episode.toIntOrNull(), notes = f.notes,
            rating = f.rating, favorite = f.favorite, cover = f.cover,
        )
        viewModelScope.launch {
            val result = repository.save(input)
            _form.update { form -> result.fold({ form.copy(done = true) }, { form.copy(error = it.message) }) }
        }
    }
}

/** Cadastro de obra: categoria, título, capa (galeria ou link), status, temporada, episódio, notas (FR-033–FR-038). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaEditScreen(
    id: Long?,
    onDone: () -> Unit,
    viewModel: MediaEditViewModel = appViewModel(key = "media-edit-$id") { MediaEditViewModel(it.media, id) },
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    LaunchedEffect(form.done) { if (form.done) onDone() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(viewModel::pickGallery) }
    val spacing = SketchTheme.spacing
    SketchScreen(
        title = if (viewModel.isNew) "Nova obra" else "Editar obra",
        onBack = onDone,
        footer = { IrregularMossButton("Salvar", onClick = viewModel::save, enabled = form.loaded) },
    ) {
        if (!form.loaded) return@SketchScreen
        if (form.error != null) item { SketchText(form.error.orEmpty(), color = SketchTheme.palette.accentText) }
        item { SectionTitle("Categoria") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                MediaCategory.entries.forEach { c -> FilterTag(c.label, form.category == c, onClick = { viewModel.update { it.copy(category = c) } }) }
            }
        }
        item {
            SketchTextField(form.title, { t -> viewModel.update { it.copy(title = t) } }, label = "Título", maxLength = MediaFilter.MAX_TITLE_LENGTH)
        }
        item { SectionTitle("Capa") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.x2)) {
                VignetteImage(form.coverPreview, "Capa escolhida", Modifier.size(SketchTheme.sizes.coverWidth, SketchTheme.sizes.coverHeight))
                FlowRow(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.half)) {
                    QuietTextButton("Escolher da galeria", onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    })
                    if (form.coverPreview != null) QuietTextButton("Remover capa", onClick = viewModel::removeCover)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(spacing.x1)) {
                Box(Modifier.weight(1f)) {
                    SketchTextField(form.linkText, { t -> viewModel.update { it.copy(linkText = t) } }, label = "Ou um link da imagem", keyboardType = KeyboardType.Uri)
                }
                QuietTextButton("Usar link", onClick = viewModel::useLink)
            }
        }
        item { SectionTitle("Status") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                WatchStatus.entries.forEach { s -> FilterTag(s.label, form.status == s, onClick = { viewModel.update { it.copy(status = s) } }) }
            }
        }
        if (form.category != MediaCategory.MOVIE) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.x2)) {
                    Box(Modifier.weight(1f)) {
                        SketchTextField(form.season, { t -> viewModel.update { it.copy(season = t.filter(Char::isDigit)) } }, label = "Temporada", maxLength = 3, keyboardType = KeyboardType.Number)
                    }
                    Box(Modifier.weight(1f)) {
                        SketchTextField(form.episode, { t -> viewModel.update { it.copy(episode = t.filter(Char::isDigit)) } }, label = "Episódio", maxLength = 4, keyboardType = KeyboardType.Number)
                    }
                }
            }
        }
        item { SectionTitle("Avaliação") }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoonRating(form.rating, { r -> viewModel.update { it.copy(rating = r) } }, Modifier.weight(1f))
                FavoriteToggle(form.favorite, form.title.ifBlank { "obra" }) { viewModel.update { it.copy(favorite = !it.favorite) } }
            }
        }
        item {
            SketchTextField(
                form.notes, { t -> viewModel.update { it.copy(notes = t) } }, label = "Observações",
                singleLine = false, maxLength = MediaFilter.MAX_NOTES_LENGTH,
            )
        }
    }
}
