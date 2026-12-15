package com.diariojaque.feature.media

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.data.MediaItem
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.SketchDropdown
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.MoonRating
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilCircleReveal
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.SketchIcon
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.UndoBar
import com.diariojaque.core.theme.components.VignetteImage
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.WatchStatus
import com.diariojaque.feature.common.UNDO_VISIBLE_MS
import com.diariojaque.feature.common.appViewModel
import kotlinx.coroutines.delay

/** Catálogo: busca, filtros, capas com vinheta, luas e favorito (US7). */
@Composable
fun MediaScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: MediaViewModel = appViewModel { MediaViewModel(it.media) },
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val undo by viewModel.undo.collectAsStateWithLifecycle()
    LaunchedEffect(undo) {
        if (undo != null) {
            delay(UNDO_VISIBLE_MS)
            viewModel.undoExpired()
        }
    }
    val spacing = SketchTheme.spacing
    SketchScreen(
        title = "Séries",
        headerArt = Reference.Coral,
        footer = {
            if (undo != null) UndoBar("Obra excluída", onUndo = viewModel::undoDelete)
            else IrregularMossButton("Adicionar obra", onClick = onAdd, leadingIcon = R.drawable.ic_plus)
        },
    ) {
        item { SketchTextField(value = query.text, onValueChange = viewModel::setText, label = "Buscar por título") }
        item {
            val options = MediaCategory.entries.map(MediaFilter::Category) +
                WatchStatus.entries.map(MediaFilter::Status) + MediaFilter.Favorites
            val active = query.categories.size + query.statuses.size + (if (query.onlyFavorites) 1 else 0)
            SketchDropdown(
                text = if (active == 0) "Filtros" else "Filtros ($active)",
                label = "Filtros",
                options = options,
                labelOf = MediaFilter::label,
                selected = { f ->
                    when (f) {
                        is MediaFilter.Category -> f.value in query.categories
                        is MediaFilter.Status -> f.value in query.statuses
                        MediaFilter.Favorites -> query.onlyFavorites
                    }
                },
                onSelect = { f ->
                    when (f) {
                        is MediaFilter.Category -> viewModel.toggleCategory(f.value)
                        is MediaFilter.Status -> viewModel.toggleStatus(f.value)
                        MediaFilter.Favorites -> viewModel.toggleOnlyFavorites()
                    }
                },
                keepOpen = true,
            )
        }
        if (!query.isEmpty) item { QuietTextButton("Limpar filtros", onClick = viewModel::clearFilters) }
        val list = items ?: return@SketchScreen
        if (list.isEmpty()) {
            item {
                NightEmptyState(
                    if (query.isEmpty) "Nenhuma história guardada ainda." else "Nada encontrado com esses filtros.",
                )
            }
        }
        items(list, key = { it.id }) { item ->
            MediaCard(
                item = item,
                onOpen = { onEdit(item.id) },
                onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                onRate = { viewModel.setRating(item.id, it) },
                onDelete = { viewModel.delete(item.id) },
            )
        }
    }
}

@Composable
private fun MediaCard(
    item: MediaItem,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRate: (Int?) -> Unit,
    onDelete: () -> Unit,
) {
    val sizes = SketchTheme.sizes
    PencilStrokeCard(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Editar ${item.title}", onClick = onOpen),
        seed = item.id.toInt(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            Row(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                VignetteImage(
                    model = item.coverModel,
                    contentDescription = "Capa de ${item.title}",
                    modifier = Modifier.size(sizes.coverWidth, sizes.coverHeight),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                    SketchText(item.title, style = SketchTheme.typography.title25)
                    SketchText(
                        "${item.category.label} · ${item.status.label}",
                        style = SketchTheme.typography.label13,
                        color = SketchTheme.palette.textSecondary,
                    )
                    progressText(item)?.let { SketchText(it, color = SketchTheme.palette.textSecondary) }
                }
                FavoriteToggle(item.favorite, item.title, onToggleFavorite)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoonRating(value = item.rating, onValueChange = onRate, modifier = Modifier.weight(1f))
                QuietTextButton("Excluir", onClick = onDelete)
            }
        }
    }
}

/** Favorito: traço circular em coral ao marcar (uma vez); o estado fica na forma do coração. */
@Composable
fun FavoriteToggle(favorite: Boolean, title: String, onToggle: () -> Unit) {
    val palette = SketchTheme.palette
    PencilCircleReveal(
        active = favorite,
        modifier = Modifier
            .size(SketchTheme.sizes.touchTarget)
            .toggleable(value = favorite, role = Role.Switch, onValueChange = { onToggle() })
            .semantics {
                contentDescription = "Favorito: $title"
                stateDescription = if (favorite) "favorita" else "não favorita"
            },
    ) {
        SketchIcon(
            if (favorite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
            contentDescription = null,
            tint = palette.iconPrimary,
        )
    }
}

/** Uma opção do menu de filtros: tipo, status ou só favoritas. */
private sealed interface MediaFilter {
    val label: String

    data class Category(val value: MediaCategory) : MediaFilter {
        override val label get() = value.label
    }

    data class Status(val value: WatchStatus) : MediaFilter {
        override val label get() = value.label
    }

    data object Favorites : MediaFilter {
        override val label = "Apenas favoritos"
    }
}

private fun progressText(item: MediaItem): String? = when {
    item.category == MediaCategory.MOVIE -> null
    item.season != null && item.episode != null -> "Temporada ${item.season}, episódio ${item.episode}"
    item.season != null -> "Temporada ${item.season}"
    item.episode != null -> "Episódio ${item.episode}"
    else -> null
}
