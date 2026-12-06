package com.diariojaque.feature.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.diariojaque.DiarioJaqueApp
import com.diariojaque.R
import com.diariojaque.core.data.RewardOutcome
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.di.AppContainer
import com.diariojaque.domain.gamification.DenyReason
import com.diariojaque.domain.gamification.RewardDecision
import com.diariojaque.domain.gamification.UnlockCatalog
import com.diariojaque.domain.time.DateFormats
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Contêiner de dependências a partir do composable (DI manual, research.md §R15). */
@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as DiarioJaqueApp).container

/** ViewModel criado com o contêiner do app. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val container = appContainer()
    return viewModel(key = key, factory = viewModelFactory { initializer { create(container) } })
}

/**
 * Mensagem gentil sobre XP (Princípio XI): sem culpa nem pressão. `null` quando não há nada a
 * dizer.
 */
fun rewardMessage(outcome: RewardOutcome?, zone: ZoneId = ZoneId.systemDefault()): String? {
    outcome ?: return null
    val unlocked = outcome.newPets.firstOrNull()?.let { UnlockCatalog.pet(it).defaultName }
    return when (val d = outcome.decision) {
        is RewardDecision.Grant ->
            if (unlocked != null) "+${d.amount} XP · $unlocked chegou para morar na Casinha" else "+${d.amount} XP"
        is RewardDecision.Denied -> when (d.reason) {
            DenyReason.COOLDOWN -> d.nextAvailableAt?.let {
                "Registrado. A próxima recompensa deste cuidado vem às ${it.atZone(zone).toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))}."
            } ?: "Registrado."
            DenyReason.DAILY_LIMIT -> "Registrado. As recompensas deste tipo já foram todas hoje."
            DenyReason.NOT_TODAY, DenyReason.ALREADY_GRANTED -> null
        }
    }
}

/** Linha discreta com a mensagem de recompensa; some sozinha depois de alguns segundos. */
@Composable
fun RewardNote(message: String?, onShown: () -> Unit, modifier: Modifier = Modifier) {
    if (message == null) return
    LaunchedEffect(message) {
        delay(REWARD_NOTE_MS)
        onShown()
    }
    SketchText(
        message,
        style = SketchTheme.typography.note20,
        color = SketchTheme.palette.textSecondary,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

const val REWARD_NOTE_MS = 4_000L
const val UNDO_VISIBLE_MS = 6_000L

/** Navegação entre dias: anterior, data por extenso, próximo e "Hoje". */
@Composable
fun DayNavigator(
    date: LocalDate,
    today: LocalDate,
    onChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    allowFuture: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SketchIconButton(R.drawable.ic_back, contentDescription = "Dia anterior", onClick = { onChange(date.minusDays(1)) })
        SketchText(
            if (date == today) "Hoje, ${DateFormats.dayMonth(date)}" else DateFormats.dayMonth(date),
            style = SketchTheme.typography.label13,
            modifier = Modifier.weight(1f),
        )
        if (date != today) QuietTextButton("Hoje", onClick = { onChange(today) })
        SketchIconButton(
            R.drawable.ic_forward,
            contentDescription = "Próximo dia",
            enabled = allowFuture || date.isBefore(today),
            onClick = { onChange(date.plusDays(1)) },
        )
    }
}
