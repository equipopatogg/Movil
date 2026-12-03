package com.pactogg.app.feature.play.presentation

import com.pactogg.app.feature.connected.domain.InputRules
import com.pactogg.app.feature.connected.presentation.ConnectedRoute
import com.pactogg.app.feature.connected.presentation.ConnectedViewModel
import com.pactogg.app.feature.play.domain.NewTournament
import com.pactogg.app.feature.play.domain.TeamSizes
import com.pactogg.app.feature.play.domain.TournamentSizes
import java.util.UUID
import kotlinx.coroutines.flow.update

/** Crear e inscribirse eligiendo el equipo (PL-04 RF1 y RF2, backend 010-R5b: una persona, un equipo). */

fun ConnectedViewModel.tournamentForm(value: TournamentForm) {
    if (state.value.busy) return
    updatePlay { play ->
        val size = value.teamSize.toIntOrNull()
        val chosen = if (size != null) play.team.chosen.take(size) else play.team.chosen
        play.copy(form = value, team = play.team.copy(chosen = chosen))
    }
}

/** Carga los miembros del grupo para elegir el equipo; si ya están cargados no vuelve a pedirlos. */
fun ConnectedViewModel.loadTeam(groupId: String) {
    val team = state.value.play.team
    if (team.groupId == groupId && team.members.isNotEmpty()) return
    updatePlay { it.copy(team = TeamPicker(groupId)) }
    perform {
        val page = socials.members(groupId, "", null)
        updatePlay { play ->
            if (play.team.groupId == groupId) play.copy(team = play.team.copy(members = page.items)) else play
        }
    }
}

/** Marca o desmarca a alguien. Con uno contra uno cambia la selección; si ya está completo, no agrega más. */
fun ConnectedViewModel.togglePlayer(userId: String, limit: Int?) {
    if (state.value.busy) return
    updatePlay { play ->
        val chosen = play.team.chosen
        val next = when {
            userId in chosen -> chosen - userId
            limit == 1 -> listOf(userId)
            limit != null && chosen.size >= limit -> chosen
            else -> chosen + userId
        }
        play.copy(team = play.team.copy(chosen = next))
    }
}

fun ConnectedViewModel.createTournament() {
    val group = state.value.group ?: return
    val (draft, problem) = tournamentDraft(state.value.play.form, state.value.play.team, group.id)
    if (draft == null) {
        mutable.update { it.copy(error = problem) }
        return
    }
    perform {
        val created = play.createTournament(group.id, draft)
        mutable.update { it.copy(route = ConnectedRoute.TOURNAMENT_PLAY, tournamentsLoaded = false,
            notice = "Torneo creado. Comparte el código ${created.code.orEmpty()} con los otros grupos.",
            play = it.play.copy(tournament = created, form = TournamentForm(), team = TeamPicker())) }
    }
}

/** Torneo listo para enviar, o el motivo por el que todavía no se puede crear. */
internal fun tournamentDraft(form: TournamentForm, team: TeamPicker, groupId: String): Pair<NewTournament?, String?> {
    val date = InputRules.localDeadline(form.date.trim())
    val max = form.maxGroups.toIntOrNull()
    val entry = form.entryPoints.toIntOrNull()
    val size = form.teamSize.toIntOrNull()?.takeIf { it in TeamSizes }
    val ready = date != null && form.game.isNotBlank() && max != null && max in TournamentSizes &&
        entry != null && entry in 0..500
    return when {
        !ready || size == null -> null to "Escribe el juego, elige 4, 8 o 16 grupos, jugadores por equipo de 1 " +
            "a 20, inscripción de 0 a 500 y la fecha en el calendario."
        team.groupId != groupId || team.chosen.size != size -> null to teamMessage(size)
        else -> NewTournament(form.game, max ?: 0, entry ?: 0, date.orEmpty(), size, team.chosen) to null
    }
}

fun ConnectedViewModel.tournamentCode(value: String) {
    if (!state.value.busy) {
        updatePlay { it.copy(joinCode = value.trim().take(40), joinKey = null, joinPreview = null) }
    }
}

/** Busca el torneo por código para ver juego, jugadores por equipo e inscripción antes de elegir. */
fun ConnectedViewModel.previewTournament() {
    val code = state.value.play.joinCode.trim()
    if (code.length != 6) {
        mutable.update { it.copy(error = "El código del torneo tiene 6 letras y números.") }
        return
    }
    perform {
        val preview = play.tournament(code)
        updatePlay { it.copy(joinPreview = preview) }
    }
}

/** Grupo con el que te inscribes; cambia de grupo y carga sus miembros. */
fun ConnectedViewModel.chooseJoinGroup(groupId: String) {
    if (state.value.busy) return
    updatePlay { it.copy(joinGroupId = groupId, joinKey = null) }
    loadTeam(groupId)
}

fun ConnectedViewModel.joinTournament() {
    val current = state.value.play
    val preview = current.joinPreview
    val groupId = current.joinGroupId
    if (preview == null || groupId == null) {
        mutable.update { it.copy(error = "Busca el torneo con su código y elige con qué grupo te inscribes.") }
        return
    }
    val size = preview.teamSize
    val chosen = current.team.chosen.takeIf { current.team.groupId == groupId }.orEmpty()
    if (size != null && chosen.size != size) {
        mutable.update { it.copy(error = teamMessage(size)) }
        return
    }
    val key = current.joinKey ?: UUID.randomUUID().toString()
    updatePlay { it.copy(joinKey = key) }
    perform {
        val joined = play.joinTournament(current.joinCode, groupId, key, chosen)
        mutable.update { it.copy(route = ConnectedRoute.TOURNAMENT_PLAY, tournamentsLoaded = false,
            notice = "Tu grupo quedó inscrito.", play = it.play.copy(tournament = joined, joinCode = "",
                joinKey = null, joinPreview = null, joinGroupId = null, team = TeamPicker())) }
    }
}

internal fun teamMessage(size: Int): String =
    if (size == 1) "Es uno contra uno: elige 1 jugador de tu grupo."
    else "Elige exactamente $size jugadores de tu grupo."
