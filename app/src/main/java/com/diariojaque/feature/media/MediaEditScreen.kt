package com.diariojaque.feature.media

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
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
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.online.OnlineServices
import com.diariojaque.core.online.WorkSearchResult
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.ConsentCard
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.MoonRating
import com.diariojaque.core.theme.components.OnlineSearchField
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SearchResultRow
import com.diariojaque.core.theme.components.SketchDropdown
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.VignetteImage
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaFilter
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.common.OnlineSearchController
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
    /** Sinopse (spec 003 FR-213). */
    val synopsis: String = "",
    /** Resultado do TMDB escolhido, para avisar repetidos. */
    val tmdbRef: String? = null,
    /** Obra já guardada com o mesmo resultado do TMDB: pede confirmação antes de salvar. */
    val duplicateOf: Long? = null,
    val error: String? = null,
    val loaded: Boolean = true,
    val done: Boolean = false,
)

class MediaEditViewModel(
    private val repository: MediaRepository,
    private val id: Long?,
    online: OnlineServices? = null,
    settings: SettingsRepository? = null,
) : ViewModel() {
    private val _form = MutableStateFlow(MediaForm(loaded = id == null))
    val form: StateFlow<MediaForm> = _form.asStateFlow()
    val isNew get() = id == null

    /** Busca no TMDB (spec 003 US1); só existe com o contêiner do app (nos testes, injetada). */
    val search: OnlineSearchController<WorkSearchResult>? = if (online != null && settings != null) {
        OnlineSearchController(
            scope = viewModelScope,
            hasKey = online.hasKey(OnlineService.TMDB),
            isEnabled = { online.isEnabled(OnlineService.TMDB) },
            enable = { settings.setOnline(OnlineService.TMDB, true) },
            search = online::searchWorks,
        )
    } else {
        null
    }

    /**
     * Escolher um resultado preenche título, categoria, capa e sinopse (só os que existem) e
     * mantém status, temporada, episódio, luas, favorito e notas da pessoa (FR-211).
     */
    fun choose(result: WorkSearchResult) {
        update { f ->
            f.copy(
                title = result.title,
                category = result.category,
                cover = result.posterUrl?.let { CoverChange.Link(it) } ?: f.cover,
                coverPreview = result.posterUrl ?: f.coverPreview,
                linkText = result.posterUrl ?: f.linkText,
                synopsis = result.overview ?: f.synopsis,
                tmdbRef = result.ref,
            )
        }
        search?.clearResults()
    }

    /** Volta para a busca para trocar a obra escolhida. */
    fun chooseAnother() = _form.update { MediaForm(status = it.status, rating = it.rating, favorite = it.favorite, notes = it.notes) }

    fun dismissDuplicate() = _form.update { it.copy(duplicateOf = null) }

    init {
        if (id != null) viewModelScope.launch {
            val item = repository.item(id)
            _form.update {
                if (item == null) it.copy(done = true) else it.copy(
                    title = item.title, category = item.category, status = item.status,
                    season = item.season?.toString().orEmpty(), episode = item.episode?.toString().orEmpty(),
                    notes = item.notes.orEmpty(), rating = item.rating, favorite = item.favorite,
                    coverPreview = item.coverModel, linkText = item.coverUrl.orEmpty(), loaded = true,
                    synopsis = item.synopsis.orEmpty(), tmdbRef = item.tmdbRef,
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

    /** Salva; com [force] guarda mesmo havendo outra obra do mesmo resultado do TMDB. */
    fun save(force: Boolean = false) {
        val f = _form.value
        val input = MediaInput(
            id = id, title = f.title, category = f.category, status = f.status,
            season = f.season.toIntOrNull(), episode = f.episode.toIntOrNull(), notes = f.notes,
            rating = f.rating, favorite = f.favorite, cover = f.cover,
            synopsis = f.synopsis, tmdbRef = f.tmdbRef,
        )
        viewModelScope.launch {
            if (!force && f.tmdbRef != null) {
                val existing = repository.findByTmdbRef(f.tmdbRef)
                if (existing != null && existing.id != id) {
                    _form.update { it.copy(duplicateOf = existing.id) }
                    return@launch
                }
            }
            val result = repository.save(input)
            _form.update { form -> result.fold({ form.copy(done = true) }, { form.copy(error = it.message) }) }
        }
    }
}

/**
 * Obra: para uma nova, só a busca (spec 003 US1); escolhido o resultado, título, tipo, ano e
 * sinopse aparecem como texto, sem campos para mexer. A pessoa ajusta status, temporada,
 * episódio, luas, favorito e observações.
 */
@Composable
fun MediaEditScreen(
    id: Long?,
    onDone: () -> Unit,
    viewModel: MediaEditViewModel = appViewModel(key = "media-edit-$id") { MediaEditViewModel(it.media, id, it.online, it.settings) },
    /** Abre a obra já guardada quando a busca trouxe um repetido. */
    onOpenExisting: (Long) -> Unit = {},
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val searchController = viewModel.search
    val searchUi = searchController?.ui?.collectAsStateWithLifecycle()?.value
    LaunchedEffect(form.done) { if (form.done) onDone() }
    val spacing = SketchTheme.spacing
    val chosen = form.title.isNotBlank()
    SketchScreen(
        mood = com.diariojaque.core.theme.ScreenMood.CORAL,
        title = if (viewModel.isNew) "Nova obra" else "Editar obra",
        onBack = onDone,
        footer = { if (chosen) IrregularMossButton("Salvar", onClick = viewModel::save, enabled = form.loaded) },
    ) {
        if (!form.loaded) return@SketchScreen
        if (form.error != null) item { SketchText(form.error.orEmpty(), color = SketchTheme.palette.accentText) }
        form.duplicateOf?.let { existing ->
            item {
                PencilStrokeCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                        SketchText("Essa obra já está na coleção.")
                        IrregularMossButton("Abrir a existente", onClick = { viewModel.dismissDuplicate(); onOpenExisting(existing) }, modifier = Modifier.fillMaxWidth())
                        QuietTextButton("Guardar mesmo assim", onClick = { viewModel.save(force = true) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        if (viewModel.isNew && searchController != null && searchUi != null && (!chosen || searchUi.results.isNotEmpty())) {
            // Campo, consentimento e resultados formam um bloco só (uma seção da tela).
            item(key = "online-search") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                    OnlineSearchField(
                        value = searchUi.query,
                        onValueChange = searchController::onQueryChange,
                        label = "Buscar",
                        status = searchUi.status,
                        onFocus = searchController::onFocus,
                    )
                    if (searchUi.needsConsent) {
                        ConsentCard(
                            title = "Buscar obras online?",
                            explanation = "O nome que você digitar será enviado ao TMDB (The Movie Database) para achar a obra. Nada mais sai do aparelho, e você pode desligar em Configurações.",
                            onAllow = searchController::allow,
                            onManualOnly = searchController::manualOnly,
                            manualLabel = "Agora não",
                        )
                    }
                    searchUi.results.forEach { result ->
                        key(result.ref) {
                            SearchResultRow(
                                coverModel = result.thumbUrl,
                                title = result.title,
                                supporting = listOfNotNull(result.year?.toString(), result.category.label).joinToString(" · "),
                                onClick = { viewModel.choose(result) },
                            )
                        }
                    }
                }
            }
        }
        if (!chosen) return@SketchScreen
        item(key = "details") { WorkDetails(form, onCategory = { c -> viewModel.update { it.copy(category = c) } }) }
        if (viewModel.isNew) item { QuietTextButton("Buscar outra obra", onClick = viewModel::chooseAnother) }
        item { SectionTitle("Status") }
        item {
            SketchDropdown(
                text = form.status.label,
                label = "Status",
                options = WatchStatus.entries,
                labelOf = { it.label },
                selected = { it == form.status },
                onSelect = { s -> viewModel.update { it.copy(status = s) } },
            )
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

/** Capa, título, tipo e sinopse como texto. O tipo fica num menu, porque anime e dorama nem sempre vêm certos. */
@Composable
private fun WorkDetails(form: MediaForm, onCategory: (MediaCategory) -> Unit) {
    val sizes = SketchTheme.sizes
    Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
        Row(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
            VignetteImage(
                model = form.coverPreview,
                contentDescription = "Capa de ${form.title}",
                modifier = Modifier.size(sizes.coverWidth, sizes.coverHeight),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                SketchText(form.title, style = SketchTheme.typography.title25)
                SketchDropdown(
                    text = form.category.label,
                    label = "Tipo",
                    options = MediaCategory.entries,
                    labelOf = { it.label },
                    selected = { it == form.category },
                    onSelect = onCategory,
                )
            }
        }
        if (form.synopsis.isNotBlank()) SketchText(form.synopsis, color = SketchTheme.palette.textSecondary)
    }
}
