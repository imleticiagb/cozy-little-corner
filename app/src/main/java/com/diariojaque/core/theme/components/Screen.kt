package com.diariojaque.core.theme.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.diariojaque.R
import com.diariojaque.core.theme.LocalPaperPalette
import com.diariojaque.core.theme.ScreenMood
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.withMood
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Estrutura comum das telas: fundo de papel, cabeçalho com título em Cormorant, voltar
 * opcional, ações à direita e conteúdo em lista com margens de 24 dp. Entrada com fade,
 * subida de 8 dp e desfoque (API 31+), tudo desligado com redução de movimento. [headerArt]
 * põe um desenho de referência com borda esfumada no topo da lista.
 */
@Composable
fun SketchScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    pinned: @Composable (() -> Unit)? = null,
    footer: @Composable (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    /** Desenho de referência no topo da lista (FR-130); rola junto com o conteúdo. */
    headerArt: Reference? = null,
    /** Tons da tela; por padrão, os do desenho do topo. */
    mood: ScreenMood? = headerArt?.mood,
    content: LazyListScope.() -> Unit,
) {
    val palette = SketchTheme.palette
    CompositionLocalProvider(LocalPaperPalette provides remember(palette, mood) { palette.withMood(mood) }) {
        ScreenBody(title, modifier, subtitle, onBack, actions, pinned, footer, listState, headerArt, mood, content)
    }
}

@Composable
private fun ScreenBody(
    title: String,
    modifier: Modifier,
    subtitle: String?,
    onBack: (() -> Unit)?,
    actions: @Composable () -> Unit,
    pinned: @Composable (() -> Unit)?,
    footer: @Composable (() -> Unit)?,
    listState: LazyListState,
    headerArt: Reference?,
    mood: ScreenMood?,
    content: LazyListScope.() -> Unit,
) {
    val spacing = SketchTheme.spacing
    PaperSurface(modifier.fillMaxSize()) {
        // Névoa com as cores do desenho da tela (ou do quarto), atrás de tudo.
        BlurredBackdrop(headerArt ?: mood?.reference)
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .screenEnter(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (onBack != null) spacing.x1 else spacing.screenHorizontal, end = spacing.x1, top = spacing.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) SketchIconButton(R.drawable.ic_back, contentDescription = "Voltar", onClick = onBack)
                Column(Modifier.weight(1f)) {
                    SketchText(
                        title,
                        style = if (onBack == null) SketchTheme.typography.display31 else SketchTheme.typography.title25,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (subtitle != null) {
                        SketchText(subtitle, style = SketchTheme.typography.body16, color = SketchTheme.palette.textSecondary)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { actions() }
            }
            if (pinned != null) {
                Box(Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.x2)) { pinned() }
            }
            val visibleItems by remember(listState) {
                derivedStateOf { listState.layoutInfo.visibleItemsInfo.count { it.size > 1 } }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .semantics { visibleListItems = visibleItems },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal,
                    top = spacing.x2,
                    bottom = spacing.sectionMax,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.x2),
            ) {
                if (headerArt != null) {
                    item(key = "header-art") {
                        // Redondo e esfumado, como na tela de entrada, centralizado.
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            ReferenceDrawing(headerArt, Modifier.size(SketchTheme.sizes.headerArt))
                        }
                    }
                }
                content()
            }
            if (footer != null) {
                // Botão do rodapé sempre na largura toda: o mesmo tamanho em todas as telas.
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = spacing.screenHorizontal, vertical = spacing.x1),
                    propagateMinConstraints = true,
                ) { footer() }
            }
        }
    }
}

/** Quantos itens de conteúdo a lista mostra antes da rolagem (verificado contra SC-009). */
val VisibleListItems = SemanticsPropertyKey<Int>("VisibleListItems")
var SemanticsPropertyReceiver.visibleListItems by VisibleListItems

/** Espaço entre seções (32–48 dp). */
fun LazyListScope.sectionGap() {
    item { SectionGap() }
}

@Composable
fun SectionGap() {
    Spacer(Modifier.height(SketchTheme.spacing.sectionMin))
}

/** Título de seção em Cormorant 25 sp. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    SketchText(text, style = SketchTheme.typography.title25, modifier = modifier.semantics { heading() })
}

/** Entrada de tela: 450 ms ease-out, fade + subida de 8 dp + desfoque (Sistema de Design). */
@Composable
fun Modifier.screenEnter(): Modifier {
    val motion = SketchTheme.motion
    val rise = with(LocalDensity.current) { SketchTheme.sizes.riseOffset.toPx() }
    val blur = SketchTheme.sizes.blurRadius
    val progress = remember { Animatable(if (motion.reduced) 1f else 0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, motion.screenEnter()) }
    val p = progress.value
    return this
        .then(if (motion.useEnterBlur && p < 1f) Modifier.blur(blur * (1f - p)) else Modifier)
        .graphicsLayer {
            alpha = p
            translationY = if (motion.useEnterRise) rise * (1f - p) else 0f
        }
}
