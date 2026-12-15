package com.diariojaque.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.data.HomeSummary
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchIcon
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.appViewModel
import com.diariojaque.feature.friends.FriendCard
import com.diariojaque.feature.friends.FriendsViewModel
import com.diariojaque.feature.friends.PendingRequestsNote

/** No máximo 7 itens de resumo antes da rolagem (FR-003, SC-009). */
const val HOME_MAX_ITEMS = 7
private const val HOME_MAX_REMINDERS = 3
const val SUMMARY_ITEM_TAG = "summary-item"

data class HomeActions(
    val openSettings: () -> Unit = {},
    val openMedications: () -> Unit = {},
    val openWater: () -> Unit = {},
    val openMeals: () -> Unit = {},
    val openRemindersToday: () -> Unit = {},
    val openHouse: () -> Unit = {},
    val write: () -> Unit = {},
    /** Spec 004: lista de amizades (pedidos) e a tela de uma amiga. */
    val openFriends: () -> Unit = {},
    val openFriend: (String) -> Unit = {},
)

/** Tela inicial: data por extenso, bichinho, atalhos e resumo do dia (US1). */
@Composable
fun HomeScreen(
    actions: HomeActions,
    viewModel: HomeViewModel = appViewModel { HomeViewModel(it.homeSummary, it.water, it.time) },
    /** Só lê as amizades; quem cria o perfil e pede o apelido é Configurações. */
    friendsViewModel: FriendsViewModel = appViewModel { FriendsViewModel(it.account, it.cloud, it.settings) },
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val relations by friendsViewModel.relations.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val s = summary
    SketchScreen(
        title = s?.let { DateFormats.longPtBr(it.date) } ?: "",
        actions = { SketchIconButton(R.drawable.ic_settings, contentDescription = "Configurações", onClick = actions.openSettings) },
    ) {
        if (s == null) return@SketchScreen
        item { PetSummaryCard(s.progress, onOpen = actions.openHouse) }
        // Amizades (spec 004 FR-312, FR-317): só aparecem com pedido ou amizade.
        if (relations.received.isNotEmpty()) {
            item(key = "friend-requests") { PendingRequestsNote(relations.received.size, onOpen = actions.openFriends) }
        }
        relations.friends.forEach { friend ->
            item(key = "friend-${friend.uid}") { FriendCard(friend, onOpen = { actions.openFriend(friend.uid) }) }
        }
        item { QuickActions(onAddWater = viewModel::addWater, onWrite = actions.write, onVisitHouse = actions.openHouse) }
        item { RewardNote(message, onShown = viewModel::messageShown) }
        item { SectionTitle("Hoje") }
        summaryItems(s, actions).forEach { entry -> item { entry() } }
    }
}

/** Monta os itens do resumo respeitando o limite de [HOME_MAX_ITEMS]. */
private fun summaryItems(s: HomeSummary, actions: HomeActions): List<@Composable () -> Unit> {
    val items = mutableListOf<@Composable () -> Unit>()
    items += {
        val detail = s.nextPending?.let { "Próxima: ${it.name} às ${DateFormats.time(it.time)}" }
        SummaryItem(
            icon = R.drawable.ic_pill,
            title = if (s.doses.isEmpty()) "Nenhuma dose para hoje" else "${s.dosesTaken} de ${s.doses.size} doses",
            detail = detail,
            onClick = actions.openMedications,
        )
    }
    items += {
        SummaryItem(
            icon = R.drawable.ic_water,
            title = "${s.water.totalMl} ml de ${s.water.goalMl} ml (${s.water.percent}%)",
            detail = "Água",
            onClick = actions.openWater,
        )
    }
    items += {
        SummaryItem(
            icon = R.drawable.ic_meal,
            title = when (s.mealCount) {
                0 -> "Nenhuma refeição registrada"
                1 -> "1 refeição"
                else -> "${s.mealCount} refeições"
            },
            detail = "Refeições",
            onClick = actions.openMeals,
        )
    }
    val reminderSlots = minOf(HOME_MAX_REMINDERS, HOME_MAX_ITEMS - items.size - 1)
    s.reminders.take(reminderSlots).forEach { reminder ->
        items += {
            SummaryItem(
                icon = R.drawable.ic_calendar,
                title = reminder.title,
                detail = reminder.time?.let { "Lembrete às ${DateFormats.time(it)}" } ?: "Lembrete",
                onClick = actions.openRemindersToday,
            )
        }
    }
    if (s.reminders.size > reminderSlots) {
        items += { QuietTextButton("Ver todos os ${s.reminders.size} lembretes de hoje", onClick = actions.openRemindersToday) }
    }
    return items.take(HOME_MAX_ITEMS)
}

@Composable
private fun SummaryItem(icon: Int, title: String, detail: String?, onClick: () -> Unit) {
    PencilStrokeCard(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Abrir", onClick = onClick)
            .semantics(mergeDescendants = true) { testTag = SUMMARY_ITEM_TAG },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
            SketchIcon(icon, contentDescription = null)
            Column(Modifier.weight(1f)) {
                SketchText(title)
                if (detail != null) SketchText(detail, style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
            }
        }
    }
}
