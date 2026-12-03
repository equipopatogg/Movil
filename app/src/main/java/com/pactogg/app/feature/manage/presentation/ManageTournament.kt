package com.pactogg.app.feature.manage.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.EmptyState
import com.pactogg.app.core.designsystem.InfoRow
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakeField
import com.pactogg.app.core.designsystem.Segmented
import com.pactogg.app.core.designsystem.statusLabel
import com.pactogg.app.feature.connected.presentation.ActionConfirmation
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.feature.play.domain.TournamentDetail
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoOrange

/** Torneo: bracket completo para todos; editar, invitar grupos y cancelar para quien lo organiza. */
@Composable
internal fun TournamentSection(state: ConnectedState, ui: ManageState, manage: ManageViewModel) {
    val tournament = state.play.tournament
    if (tournament == null) {
        EmptyState("Abre un torneo", "Elige un torneo de la lista para gestionarlo.")
        return
    }
    LaunchedEffect(tournament.id) { manage.loadBracket(tournament.id) }
    MakeCard {
        Kicker("Bracket completo", PactoCyan)
        if (ui.bracket.isEmpty()) {
            Text("El bracket se arma al iniciar el torneo.", style = MaterialTheme.typography.bodySmall)
        }
        ui.bracket.sortedWith(compareBy({ it.round }, { it.position })).forEach { match ->
            val score = if (match.firstScore != null && match.secondScore != null) {
                "${match.firstScore}-${match.secondScore}"
            } else statusLabel(match.status)
            InfoRow("R${match.round} · ${tournament.groupName(match.first)} vs ${tournament.groupName(match.second)}",
                score)
        }
    }
    if (tournament.organizerId == state.account?.id && tournament.status in setOf("open", "in_progress")) {
        OrganizerCard(state, tournament, ui, manage)
    }
}

@Composable
private fun OrganizerCard(state: ConnectedState, tournament: TournamentDetail, ui: ManageState,
    manage: ManageViewModel) {
    var game by rememberSaveable(tournament.id) { mutableStateOf(tournament.game) }
    var size by rememberSaveable(tournament.id) { mutableStateOf(tournament.maxGroups.toString()) }
    var cancel by rememberSaveable { mutableStateOf(false) }
    var invited by remember { mutableStateOf(listOf<String>()) }
    if (cancel) ActionConfirmation("¿Cancelar el torneo?", "Las inscripciones en puntos regresan a cada grupo.",
        "Cancelar torneo", !ui.busy, onConfirm = { manage.cancelTournament(tournament.id); cancel = false },
        onDismiss = { cancel = false })
    if (tournament.status == "open") MakeCard {
        Kicker("Organizador", PactoCyan)
        MakeField("Juego", game, { game = it.take(60) })
        Segmented(ManageRules.TournamentSizes.map { it.toString() }, size) { size = it }
        MakeButton("Guardar cambios", enabled = !ui.busy && ManageRules.game(game) &&
            (size.toIntOrNull() ?: 0) >= tournament.groups.size) {
            manage.editTournament(tournament.id, game, size.toInt())
        }
        val candidates = state.social.groups.items.filter { group -> tournament.groups.none { it.groupId == group.id } }
        if (candidates.isNotEmpty()) {
            Kicker("Invitar a tus otros grupos")
            candidates.forEach { group ->
                ToggleRow(group.name, group.id in invited, !ui.busy) { on ->
                    invited = if (on) invited + group.id else invited - group.id
                }
            }
            MakeButton("Enviar invitación", ButtonKind.Ghost, enabled = !ui.busy && invited.isNotEmpty()) {
                manage.invite(tournament.id, invited)
                invited = emptyList()
            }
        }
    }
    MakeCard(accent = PactoOrange) {
        MakeButton("Cancelar torneo", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { cancel = true }
    }
}
