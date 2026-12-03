package com.pactogg.app.feature.play.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.InfoRow
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakeField
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.connected.presentation.ConnectedViewModel
import com.pactogg.app.feature.connected.presentation.loadGroups
import com.pactogg.app.feature.manage.presentation.ToggleRow
import com.pactogg.app.ui.theme.PactoCyan

/** Lista para marcar quiénes juegan por el grupo; con límite muestra cuántos van (010-R5b). */
@Composable
internal fun TeamChecklist(team: TeamPicker, limit: Int?, enabled: Boolean, onToggle: (String) -> Unit) {
    val title = when (limit) {
        null -> "¿Quiénes juegan?"
        1 -> "¿Quién juega? (uno contra uno)"
        else -> "¿Quiénes juegan? ${team.chosen.size}/$limit"
    }
    Kicker(title, PactoCyan)
    if (team.members.isEmpty()) {
        Text("Cargando miembros del grupo…", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    team.members.forEach { member ->
        ToggleRow("@${member.nickname}", member.id in team.chosen, enabled) { onToggle(member.id) }
    }
    Text("Una persona solo puede jugar con un equipo por torneo.", style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Unirse con código: buscar el torneo, elegir el grupo con el que te inscribes y su equipo (PL-04 RF2). */
@Composable
internal fun JoinTournamentCard(state: ConnectedState, model: ConnectedViewModel) {
    val play = state.play
    val preview = play.joinPreview
    LaunchedEffect(Unit) { if (!state.social.groups.loaded) model.loadGroups() }
    MakeCard {
        Text("Unirme con código", style = MaterialTheme.typography.titleMedium)
        Text("Pídele el código al organizador. Se cobra la inscripción en puntos del grupo que inscribas.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        MakeField("Código del torneo", play.joinCode, { model.tournamentCode(it) })
        if (preview == null) {
            MakeButton("Buscar torneo", ButtonKind.Secondary, enabled = !state.busy) { model.previewTournament() }
            return@MakeCard
        }
        InfoRow("Juego", preview.game)
        InfoRow("Jugadores por equipo", preview.teamSize?.toString() ?: "Libre")
        InfoRow("Inscripción", "${preview.entryPoints} pts por grupo")
        InfoRow("Grupos", "${preview.participants.size}/${preview.maxGroups}")
        val admins = state.social.groups.items.filter { it.role == "admin" && it.id !in preview.participants }
        Kicker("¿Con qué grupo te inscribes?", PactoCyan)
        if (admins.isEmpty()) {
            Text("Necesitas ser administrador de un grupo que aún no esté inscrito.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        admins.forEach { group ->
            ToggleRow(group.name, group.id == play.joinGroupId, !state.busy) { model.chooseJoinGroup(group.id) }
        }
        if (play.joinGroupId != null && play.team.groupId == play.joinGroupId) {
            TeamChecklist(play.team, preview.teamSize, !state.busy) { model.togglePlayer(it, preview.teamSize) }
        }
        MakeButton("Inscribir a mi grupo", ButtonKind.Secondary, enabled = !state.busy && play.joinGroupId != null) {
            model.joinTournament()
        }
    }
}
