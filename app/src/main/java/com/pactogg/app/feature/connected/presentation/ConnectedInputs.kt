package com.pactogg.app.feature.connected.presentation

import com.pactogg.app.feature.connected.domain.ChallengeDraft
import com.pactogg.app.feature.connected.domain.InputRules
import com.pactogg.app.feature.connected.domain.Tournament
import kotlinx.coroutines.flow.update

fun ConnectedViewModel.groupName(value: String) {
    if (!mutable.value.busy) mutable.update { it.copy(groupName = value) }
}

fun ConnectedViewModel.draft(value: ChallengeDraft) {
    if (!mutable.value.busy) mutable.update { it.copy(draft = value, reviewing = false, error = null) }
}

fun ConnectedViewModel.deadline(value: String) {
    if (!mutable.value.busy) mutable.update { it.copy(deadlineLocal = value, reviewing = false,
        draft = it.draft.copy(deadline = InputRules.localDeadline(value).orEmpty()), error = null) }
}

fun ConnectedViewModel.link(value: String) {
    if (!mutable.value.busy) mutable.update { it.copy(link = value, error = null) }
}

fun ConnectedViewModel.filter(status: String?, game: String) {
    if (mutable.value.busy) return
    queryVersion++
    mutable.update { it.copy(status = status, gameFilter = game.take(60), tournaments = emptyList(),
        tournamentsLoaded = false, nextCursor = null, hasMore = false, selectedTournament = null) }
}

fun ConnectedViewModel.tournament(value: Tournament?) {
    mutable.update { it.copy(selectedTournament = value, error = null, diagnostic = null, notice = null) }
}


fun ConnectedViewModel.review() {
    if (mutable.value.busy) return
    // La fecha que se ve en pantalla manda: al cambiar de grupo o usar una idea el borrador podía quedarse sin ella.
    if (mutable.value.deadlineLocal.isNotBlank()) mutable.update {
        it.copy(draft = it.draft.copy(deadline = InputRules.localDeadline(it.deadlineLocal.trim()).orEmpty()))
    }
    val current = mutable.value
    val problem = if (current.group == null) "Elige un grupo primero."
        else InputRules.challengeProblem(current.group, current.draft, System.currentTimeMillis())
    if (problem != null) {
        mutable.update { it.copy(error = problem) }
    } else if (current.draft.targetId == null && !current.draft.openToGroup) {
        // Antes, sin elegir rival el reto salía para todo el grupo sin que la persona lo notara.
        mutable.update { it.copy(error = "Elige a tu rival o marca \"Abrir a todo el grupo\".") }
    } else mutable.update { it.copy(reviewing = true, error = null) }
}
