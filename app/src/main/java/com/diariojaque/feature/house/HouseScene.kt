package com.diariojaque.feature.house

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.diariojaque.core.data.PetState
import com.diariojaque.core.data.PlacedRoomItem
import com.diariojaque.core.theme.LocalReducedMotion
import com.diariojaque.core.theme.components.PixelLayer
import com.diariojaque.core.theme.components.PixelScene
import com.diariojaque.core.theme.illustration.PixelArt
import com.diariojaque.core.time.LocalDayPhase
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.ArtRect
import com.diariojaque.domain.pixel.Camera
import com.diariojaque.domain.pixel.ClipKind
import com.diariojaque.domain.pixel.ClipResolver
import com.diariojaque.domain.pixel.PetActivity
import com.diariojaque.domain.pixel.PetChoreographer
import com.diariojaque.domain.pixel.PixelAtlas
import com.diariojaque.domain.pixel.Prop
import com.diariojaque.domain.pixel.Resolved
import com.diariojaque.domain.pixel.RoomArea
import com.diariojaque.domain.pixel.RoomBounds
import com.diariojaque.domain.pixel.RoomLayout
import com.diariojaque.domain.pixel.SceneScale
import com.diariojaque.domain.pixel.SpriteSheet
import com.diariojaque.domain.pixel.Step
import com.diariojaque.domain.time.DayPhase
import kotlin.math.abs
import kotlin.math.sign
import kotlin.random.Random
import kotlinx.coroutines.delay

/** 8 quadros por segundo, em degrau (constituição, tabela de movimento). */
const val FRAME_MILLIS = 125L
private const val WALK_PX_PER_FRAME = 3
private const val STILL_FRAMES = 6

/** Estado do bichinho dentro da cena: posição, quadro atual, objeto em cena. */
@Stable
class PetSceneState(start: ArtPoint) {
    var position by mutableStateOf(start)
    var resolved by mutableStateOf<Resolved>(Resolved.Still(0, 0))
    var frame by mutableIntStateOf(0)
    var flipX by mutableStateOf(false)
    var prop by mutableStateOf<Prop?>(null)
    /** Reação já tocada até o fim, para não repetir ao voltar do segundo plano. */
    var finishedReaction by mutableStateOf<Long?>(null)
    var holding by mutableStateOf<Resolved?>(null)

    fun show(resolved: Resolved, frame: Int = 0) {
        this.resolved = resolved
        this.frame = frame
    }
}

/**
 * Quarto em pixel art com os itens colocados e o bichinho (FR-100 a FR-117). Com [viewport]
 * (largura × altura em pixels da arte), mostra só a janela da câmera que acompanha o bichinho. Toca a [reaction]
 * pedida passo a passo a 8 qps; parado, alterna variações a cada 6–12 s. O laço só roda com a
 * tela visível (FR-115); com redução de movimento mostra um quadro parado (FR-116).
 */
@Composable
fun HouseScene(
    pet: PetState?,
    items: List<PlacedRoomItem>,
    scale: Int,
    modifier: Modifier = Modifier,
    phase: DayPhase = LocalDayPhase.current,
    reaction: Reaction? = null,
    activity: PetActivity = PetActivity.IDLE,
    onReactionFinished: (Long) -> Unit = {},
    onMoveItem: ((String, Float, Float) -> Unit)? = null,
    viewport: Pair<Int, Int>? = null,
) {
    val sheet = pet?.def?.sheet
    val state = remember(pet?.def?.id) { PetSceneState(RoomLayout.home) }
    val reducedMotion = LocalReducedMotion.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    if (sheet != null) {
        LaunchedEffect(sheet, reaction?.id, reducedMotion, activity) {
            if (reducedMotion) {
                val sleeping = activity == PetActivity.SLEEPING
                state.prop = null
                state.position = if (sleeping) RoomLayout.bed else RoomLayout.home
                state.show(PetChoreographer.stillFrame(sheet, activity))
                reaction?.let { if (state.finishedReaction != it.id) { state.finishedReaction = it.id; onReactionFinished(it.id) } }
                return@LaunchedEffect
            }
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (reaction != null && state.finishedReaction != reaction.id) {
                    state.holding = null
                    reaction.triggers.forEach { trigger ->
                        PetChoreographer.plan(sheet, trigger, state.position).forEach { step -> run(step, sheet, state) }
                    }
                    state.prop = null
                    state.finishedReaction = reaction.id
                    onReactionFinished(reaction.id)
                }
                state.holding?.let { holding ->
                    loopForever(holding, state)
                }
                idleLoop(sheet, state)
            }
        }
    }

    // Camadas sem o quarto; o quarto de dia ou de noite entra na troca abaixo (FR-102, FR-103).
    val layers = buildList {
        val placed = items.filter { it.placed }.mapNotNull { item ->
            val def = RoomCatalog.item(item.itemId) ?: return@mapNotNull null
            Triple(item, def, placedPoint(def.area, item.x!!, item.y!!))
        }
        // Tapete sempre no chão, embaixo de tudo; o resto por profundidade (base mais baixa na frente).
        val (flat, standing) = placed.partition { it.first.itemId == FLAT_ITEM }
        flat.forEach { add(PixelLayer.Item(PixelAtlas.item(it.first.itemId), it.third)) }
        val things = standing.map { (item, _, at) -> at.y to PixelLayer.Item(PixelAtlas.item(item.itemId), at) as PixelLayer }.toMutableList()
        state.prop?.let { prop ->
            val at = if (prop == Prop.BOWL) RoomLayout.bowl else RoomLayout.toy
            things += at.y to PixelLayer.Item(PixelAtlas.props.getValue(prop), at)
        }
        if (sheet != null) {
            val (row, frame) = when (val r = state.resolved) {
                is Resolved.Clip -> r.clip.row to state.frame.coerceIn(0, r.clip.frames - 1)
                is Resolved.Still -> r.row to r.frame
            }
            things += state.position.y to PixelLayer.Pet(sheet, row, frame, state.position, state.flipX)
        }
        things.sortedBy { it.first }.forEach { add(it.second) }
    }
    val description = pet?.let { "${it.name} está ${activity.label}" }
    val density = LocalDensity.current.density
    val unit = kotlin.math.round(scale * density)
    // Câmera (FR-105): janela do quarto que acompanha o bichinho.
    val crop = viewport?.let { Camera.follow(state.position, it.first, it.second) }
    Box(modifier) {
        // Esmaece 300 ms entre dia e noite; com redução de movimento, troca de uma vez.
        Crossfade(targetState = phase, animationSpec = if (reducedMotion) snap() else tween(DAY_NIGHT_FADE_MS), label = "dia-noite") { p ->
            val room = PixelLayer.Room(if (p == DayPhase.DAY) PixelArt.ROOM_DAY else PixelArt.ROOM_NIGHT)
            if (crop == null) {
                PixelScene(scale = scale, layers = listOf(room) + layers, description = description)
            } else {
                PixelScene(scale = scale, layers = listOf(room) + layers, description = description, crop = crop)
            }
        }
        if (onMoveItem != null && viewport == null) {
            items.filter { it.placed }.forEach { item ->
                val def = RoomCatalog.item(item.itemId) ?: return@forEach
                val ref = PixelAtlas.item(item.itemId)
                val at = placedPoint(def.area, item.x!!, item.y!!)
                DragHandle(
                    rect = ArtRect(at.x - ref.displayWidth / 2, at.y - ref.displayHeight, ref.displayWidth, ref.displayHeight),
                    unitPx = unit,
                    onDrop = { dxArt, dyArt ->
                        val (x, y) = RoomBounds.clamp(
                            def.area,
                            (at.x + dxArt) / SceneScale.ROOM_WIDTH_PX.toFloat(),
                            (at.y + dyArt) / SceneScale.ROOM_HEIGHT_PX.toFloat(),
                        )
                        onMoveItem(item.itemId, x, y)
                    },
                    key = item,
                )
            }
        }
    }
}

/** Onde o item aparece: sempre dentro da sua área (chão ou parede). */
private fun placedPoint(area: RoomArea, x: Float, y: Float): ArtPoint =
    RoomBounds.clamp(area, x, y).let { (cx, cy) -> RoomBounds.toArtPoint(cx, cy) }

private const val FLAT_ITEM = "room_xp_rug"
private const val DAY_NIGHT_FADE_MS = 300

@Composable
private fun DragHandle(rect: ArtRect, unitPx: Float, onDrop: (Float, Float) -> Unit, key: Any) {
    val density = LocalDensity.current
    with(density) {
        Box(
            Modifier
                .offset { IntOffset((rect.x * unitPx).toInt(), (rect.y * unitPx).toInt()) }
                .size((rect.width * unitPx).toDp(), (rect.height * unitPx).toDp())
                .pointerInput(key) {
                    var dx = 0f
                    var dy = 0f
                    detectDragGestures(
                        onDragStart = { dx = 0f; dy = 0f },
                        onDragEnd = { onDrop(dx / unitPx, dy / unitPx) },
                    ) { change, drag ->
                        change.consume()
                        dx += drag.x
                        dy += drag.y
                    }
                },
        )
    }
}

private suspend fun run(step: Step, sheet: SpriteSheet, state: PetSceneState) {
    when (step) {
        is Step.ShowProp -> state.prop = step.prop
        Step.HideProp -> state.prop = null
        is Step.WalkTo -> walk(step.point, sheet, state)
        is Step.Play -> repeat(step.loops) { playOnce(step.resolved, state) }
        is Step.Hold -> state.holding = step.resolved
    }
}

private suspend fun playOnce(resolved: Resolved, state: PetSceneState) {
    when (resolved) {
        is Resolved.Clip -> for (f in 0 until resolved.clip.frames) {
            state.show(resolved, f)
            delay(FRAME_MILLIS)
        }
        is Resolved.Still -> {
            state.show(resolved)
            delay(FRAME_MILLIS * STILL_FRAMES)
        }
    }
}

private suspend fun walk(target: ArtPoint, sheet: SpriteSheet, state: PetSceneState) {
    val walkClip = sheet.clip(ClipKind.WALK)
    if (walkClip == null) {
        state.position = target
        return
    }
    val walking = Resolved.Clip(walkClip)
    var f = 0
    while (state.position != target) {
        val p = state.position
        val dx = target.x - p.x
        val dy = target.y - p.y
        if (dx != 0) state.flipX = dx < 0
        state.position = ArtPoint(
            p.x + (sign(dx.toFloat()) * minOf(abs(dx), WALK_PX_PER_FRAME)).toInt(),
            p.y + (sign(dy.toFloat()) * minOf(abs(dy), WALK_PX_PER_FRAME)).toInt(),
        )
        state.show(walking, f % walkClip.frames)
        f++
        delay(FRAME_MILLIS)
    }
}

private suspend fun loopForever(resolved: Resolved, state: PetSceneState): Nothing {
    while (true) playOnce(resolved, state)
}

private suspend fun idleLoop(sheet: SpriteSheet, state: PetSceneState): Nothing {
    val random = Random.Default
    val resting = ClipResolver.resting(sheet)
    while (true) {
        var waited = 0L
        val wait = PetChoreographer.nextIdleDelayMillis(random)
        while (waited < wait) {
            playOnce(resting, state)
            waited += if (resting is Resolved.Clip) FRAME_MILLIS * resting.clip.frames else FRAME_MILLIS * STILL_FRAMES
        }
        PetChoreographer.idleVariation(sheet, state.position, random).forEach { run(it, sheet, state) }
    }
}
