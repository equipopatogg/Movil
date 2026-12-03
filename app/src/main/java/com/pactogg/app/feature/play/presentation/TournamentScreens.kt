package com.pactogg.app.feature.play.presentation

import com.pactogg.app.feature.manage.presentation.ManageSection
import com.pactogg.app.feature.manage.presentation.openManage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pactogg.app.R
import com.pactogg.app.core.designsystem.LinkCard
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.DateTimeField
import com.pactogg.app.core.designsystem.EmptyState
import com.pactogg.app.core.designsystem.GameMark
import com.pactogg.app.core.designsystem.InfoRow
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakeField
import com.pactogg.app.core.designsystem.MakePage
import com.pactogg.app.core.designsystem.Pill
import com.pactogg.app.core.designsystem.SafetyNote
import com.pactogg.app.core.designsystem.Segmented
import com.pactogg.app.core.designsystem.Tone
import com.pactogg.app.core.designsystem.localDate
import com.pactogg.app.core.designsystem.statusLabel
import com.pactogg.app.core.designsystem.statusTone
import com.pactogg.app.feature.connected.presentation.ActionConfirmation
import com.pactogg.app.feature.connected.presentation.ConnectedRoute
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.connected.presentation.ConnectedViewModel
import com.pactogg.app.feature.connected.presentation.back
import com.pactogg.app.feature.connected.presentation.chooseGroupThen
import com.pactogg.app.feature.play.domain.PlayMatch
import com.pactogg.app.feature.play.domain.TournamentDetail
import com.pactogg.app.feature.play.domain.TeamSizes
import com.pactogg.app.feature.play.domain.TournamentSizes
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoOrange

/** Nuevo torneo o inscribirse con código (maqueta `torneo/nuevo`, spec PL-04 RF1 y RF2). */
@Composable
internal fun TournamentNewScreen(state: ConnectedState, model: ConnectedViewModel) {
    val play = state.play
    MakePage("Nuevo torneo", "Compite con otros squads", onBack = { model.back() }) {
        val group = state.group
        if (group == null) {
            EmptyState("Elige tu grupo primero.", "El torneo se crea o se juega a nombre de un grupo.",
                R.drawable.ic_pacto_users)
            MakeButton("Ir a grupos", enabled = !state.busy) { model.chooseGroupThen(ConnectedRoute.TOURNAMENT_NEW) }
            return@MakePage
        }
        JoinTournamentCard(state, model)
        Kicker("Tu grupo · ${group.name}", PactoCyan)
        MakeCard(accent = PactoOrange) {
            Text("Organizar un torneo", style = MaterialTheme.typography.titleMedium)
            if (group.role != "admin") {
                Text("Solo el administrador del grupo puede organizar torneos.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LaunchedEffect(group.id) { model.loadTeam(group.id) }
                TournamentFormFields(play.form) { model.tournamentForm(it) }
                val size = play.form.teamSize.toIntOrNull()?.takeIf { it in TeamSizes }
                if (play.team.groupId == group.id) {
                    TeamChecklist(play.team, size, !state.busy) { model.togglePlayer(it, size) }
                }
                MakeButton("Crear torneo", enabled = !state.busy) { model.createTournament() }
            }
        }
        SafetyNote("El grupo que organiza también juega. Si no te eliges en el equipo, puedes arbitrar sus partidas. " +
            "Los puntos son virtuales y solo valen dentro de PactoGG.")
    }
}

@Composable
private fun TournamentFormFields(form: TournamentForm, onChange: (TournamentForm) -> Unit) {
    MakeField("Juego", form.game, { onChange(form.copy(game = it.take(40))) })
    Kicker("Formato: eliminación directa")
    Kicker("Grupos en el cuadro")
    Segmented(TournamentSizes.map(Int::toString), form.maxGroups) { onChange(form.copy(maxGroups = it)) }
    MakeField("Jugadores por equipo (1 = uno contra uno)", form.teamSize, {
        onChange(form.copy(teamSize = it.filter(Char::isDigit).take(2)))
    }, number = true, hint = "Ej.: 1 para Mortal Kombat, 5 para Valorant")
    MakeField("Inscripción en puntos (0 a 500)", form.entryPoints, {
        onChange(form.copy(entryPoints = it.filter(Char::isDigit).take(3)))
    }, number = true)
    DateTimeField("Fecha y hora", form.date, hint = "Toca para elegir en el calendario y el reloj.") {
        onChange(form.copy(date = it))
    }
}

/** Detalle para jugar: grupos, bolsa, iniciar/salir y cuadro (maqueta `torneo/bracket`, PL-04 RF3). */
@Composable
internal fun TournamentPlayScreen(state: ConnectedState, model: ConnectedViewModel) {
    val tournament = state.play.tournament
    var leaving by rememberSaveable { mutableStateOf(false) }
    MakePage("Torneo", tournament?.let { "${it.game} · eliminación directa" }, onBack = { model.back() }) {
        if (tournament == null) {
            EmptyState("No hay torneo abierto.", "Ábrelo desde la lista de torneos.", R.drawable.ic_pacto_trophy)
            return@MakePage
        }
        val organizer = tournament.organizerId == state.account?.id
        val mine = state.group?.id?.let { id -> tournament.groups.any { it.groupId == id } } == true
        TournamentHeader(tournament, organizer)
        TournamentGroups(tournament)
        TournamentActions(state, model, tournament, organizer, mine) { leaving = true }
        Bracket(tournament) { if (!state.busy) model.openMatch(it.id) }
        LinkCard("Gestionar torneo", "Bracket, editar, invitar grupos o cancelar", R.drawable.ic_pacto_trophy) {
            model.openManage(ManageSection.TOURNAMENT)
        }
        SafetyNote("Cada resultado lo confirma el grupo rival antes de avanzar de ronda.")
        MakeButton("Actualizar", ButtonKind.Ghost, enabled = !state.busy) { model.openTournament(tournament.id) }
    }
    if (leaving) ActionConfirmation("¿Salir del torneo?", "Tu grupo deja su lugar y se devuelve la inscripción.",
        "Salir", !state.busy, { leaving = false; model.leaveTournament() }, { leaving = false })
}

@Composable
private fun TournamentGroups(tournament: TournamentDetail) {
    Kicker("Grupos inscritos (${tournament.groups.size}/${tournament.maxGroups})")
    tournament.groups.forEach { group ->
        MakeCard {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(group.name.ifBlank { "Grupo" }, style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f))
                if (group.playerCount > 0) {
                    Text("${group.playerCount} jug.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (group.playing) Pill("Juegas", Tone.Cyan)
                if (group.isOrganizer) Pill("Organiza", Tone.Orange)
                if (group.groupId == tournament.winner) Pill("Campeón", Tone.Violet)
            }
        }
    }
}

@Composable
private fun TournamentActions(state: ConnectedState, model: ConnectedViewModel, tournament: TournamentDetail,
    organizer: Boolean, mine: Boolean, onLeave: () -> Unit) {
    if (organizer && tournament.status == "open") {
        MakeButton("Iniciar torneo", enabled = !state.busy && tournament.participants.size >= 2) {
            model.startTournament()
        }
        Text("Se necesitan al menos 2 grupos inscritos, contando el tuyo.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val leavable = mine && state.group?.id != tournament.groupId && state.group?.role == "admin"
    if (!organizer && leavable && tournament.status == "open") {
        MakeButton("Salir del torneo", ButtonKind.Ghost, enabled = !state.busy, onClick = onLeave)
    }
}

@Composable
private fun TournamentHeader(tournament: TournamentDetail, organizer: Boolean) {
    MakeCard(accent = PactoOrange) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GameMark(tournament.game, Tone.Orange)
            Column(Modifier.weight(1f)) {
                Text(tournament.game, style = MaterialTheme.typography.titleLarge)
                Text(localDate(tournament.scheduledAt), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Pill(statusLabel(tournament.status), statusTone(tournament.status))
        }
        InfoRow("Jugadores por equipo", tournament.teamSize?.toString() ?: "Libre")
        InfoRow("Inscripción", "${tournament.entryPoints} pts por grupo")
        InfoRow("Bolsa", "${tournament.prizePool} pts")
        if (organizer && tournament.code != null) InfoRow("Código para invitar", tournament.code)
        tournament.cancelReason?.let { InfoRow("Cancelado", cancelReasonLabel(it)) }
    }
}

@Composable
private fun Bracket(tournament: TournamentDetail, onOpen: (PlayMatch) -> Unit) {
    if (tournament.matches.isEmpty()) {
        EmptyState("Aún no hay cuadro.", "Aparece cuando el organizador inicia el torneo.", R.drawable.ic_pacto_trophy)
        return
    }
    Kicker("Cuadro del torneo · toca una partida", PactoCyan)
    TournamentBracket(tournament, onOpen)
}

private fun cancelReasonLabel(reason: String): String = when (reason) {
    "by_organizer" -> "Lo canceló el organizador. Se devolvieron las inscripciones."
    "not_enough_groups" -> "Quedaron menos de 2 grupos. Se devolvieron las inscripciones."
    else -> reason
}
