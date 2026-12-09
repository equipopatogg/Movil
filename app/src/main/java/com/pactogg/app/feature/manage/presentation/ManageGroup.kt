package com.pactogg.app.feature.manage.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.EmptyState
import com.pactogg.app.core.designsystem.InfoRow
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakeField
import com.pactogg.app.core.designsystem.localDate
import com.pactogg.app.core.designsystem.statusLabel
import com.pactogg.app.feature.connected.domain.Group
import com.pactogg.app.feature.connected.presentation.ActionConfirmation
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoOrange

/** Grupo: membresía, puntos, torneos y compromisos para todos; administración y moderación para admins. */
@Composable
internal fun GroupSection(state: ConnectedState, loaded: ManageState, manage: ManageViewModel) {
    val group = state.group
    if (group == null) {
        EmptyState("Elige un grupo", "Abre un grupo desde Grupos para administrarlo.")
        return
    }
    LaunchedEffect(group.id) { manage.loadGroup(group.id) }
    val ui = loaded.visibleGroup(group.id)
    PointsCard(ui, manage)
    CommitmentsCard(state, ui, manage)
    if (ui.tournaments.isNotEmpty()) {
        MakeCard {
            Kicker("Torneos del grupo", PactoCyan)
            ui.tournaments.forEach { InfoRow(it.game, "${statusLabel(it.status)} · ${localDate(it.scheduledAt)}") }
        }
    }
    if (ui.membership?.role == "admin") {
        AdminCard(group, ui, manage)
        MembersCard(state, group, ui, manage)
        ReportsCard(group, ui, manage)
        AuditCard(ui)
    }
    LeaveCard(state, group, ui, manage)
}

internal fun ManageState.visibleGroup(id: String): ManageState =
    if (loadedGroupId == id) this else ManageState(busy = busy, error = error)

@Composable
private fun PointsCard(ui: ManageState, manage: ManageViewModel) {
    val membership = ui.membership ?: return
    MakeCard {
        Kicker("Tu lugar en el grupo", PactoCyan)
        InfoRow("Rol", statusLabel(membership.role))
        InfoRow("Puntos (virtuales)", (ui.points?.balance ?: membership.points).toString())
        ui.points?.movements?.take(8)?.forEach { move ->
            MakeCard(onClick = { manage.openMovement(move.id) }) {
                InfoRow(movementLabel(move.type), if (move.amount >= 0) "+${move.amount}" else move.amount.toString())
            }
        }
        ui.movement?.let {
            Text("Movimiento: ${movementLabel(it.type)} ${it.amount} · saldo ${it.balanceAfter} · " +
                localDate(it.createdAt), style = MaterialTheme.typography.bodySmall)
        }
        if (ui.pointsRanking.isNotEmpty()) {
            Kicker("Ranking por puntos")
            ui.pointsRanking.take(10).forEach { InfoRow("${it.position}. ${it.nickname}", it.points.toString()) }
        }
    }
}

private fun movementLabel(type: String): String = when (type) {
    "bond_lock" -> "Fianza apartada"
    "bond_release" -> "Fianza devuelta"
    "bond_forfeit" -> "Fianza perdida"
    "reward" -> "Premio"
    "tournament_entry" -> "Inscripción a torneo"
    "tournament_prize" -> "Premio de torneo"
    else -> "Ajuste"
}

@Composable
private fun CommitmentsCard(state: ConnectedState, ui: ManageState, manage: ManageViewModel) {
    val items = state.play.iOwe + state.play.owedToMe
    if (items.isEmpty()) return
    MakeCard {
        Kicker("Compromisos", PactoCyan)
        items.take(8).forEach { item ->
            MakeCard(onClick = { manage.openCommitment(item.id) }) {
                InfoRow(item.description.take(40), statusLabel(item.status))
            }
        }
        ui.commitment?.let {
            Text("${it.debtor} le debe a ${it.creditor}: ${it.description} (${it.game}) · ${statusLabel(it.status)}",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AdminCard(group: Group, ui: ManageState, manage: ManageViewModel) {
    var name by rememberSaveable(group.id) { mutableStateOf(group.name) }
    var jurors by rememberSaveable(group.id) { mutableStateOf("3") }
    val info = ui.groupInfo
    MakeCard {
        Kicker("Reglas del grupo", PactoCyan)
        MakeField("Nombre", name, { name = it.take(40) })
        MakeField("Jurados por reto (1 a 7)", jurors, { jurors = it.filter(Char::isDigit).take(1) }, number = true)
        MakeButton("Guardar cambios", enabled = !ui.busy && name.trim().length in 2..40 &&
            jurors.toIntOrNull() in 1..7) {
            manage.renameGroup(group.id, name, jurors.toInt())
        }
        InfoRow("Código de invitación", info?.inviteCode ?: group.inviteCode)
        ToggleRow("Código activo", info?.inviteActive ?: true, !ui.busy) { manage.setCodeActive(group.id, it) }
        MakeButton("Generar código nuevo", ButtonKind.Ghost, enabled = !ui.busy) { manage.regenerateCode(group.id) }
    }
}

@Composable
private fun MembersCard(state: ConnectedState, group: Group, ui: ManageState, manage: ManageViewModel) {
    var expel by rememberSaveable { mutableStateOf<String?>(null) }
    var lead by rememberSaveable { mutableStateOf<String?>(null) }
    expel?.let { target ->
        ActionConfirmation("¿Sacar a esta persona del grupo?",
            "Se cancelan sus retos abiertos y las fianzas regresan. Puede volver con el código.", "Sacar",
            !ui.busy, onConfirm = { manage.removeMember(group.id, target); expel = null }, onDismiss = { expel = null })
    }
    val members = state.social.members.items.filter { it.id != state.account?.id }
    lead?.let { target ->
        val name = members.firstOrNull { it.id == target }?.nickname.orEmpty()
        ActionConfirmation("¿Pasarle el liderazgo a $name?",
            "Queda como líder del grupo: puede eliminarlo y pasar el liderazgo. Tú sigues como administrador.",
            "Pasar liderazgo", !ui.busy, onConfirm = { manage.transferOwner(group.id, target); lead = null },
            onDismiss = { lead = null })
    }
    val owner = isOwner(state, ui)
    if (members.isEmpty()) return
    MakeCard {
        Kicker("Miembros", PactoCyan)
        members.forEach { member ->
            MakeCard {
                InfoRow(member.nickname, statusLabel(member.role))
                MakeButton("Ver perfil y logros", ButtonKind.Ghost, enabled = !ui.busy) { manage.viewMember(member.id) }
                val promote = member.role != "admin"
                MakeButton(if (promote) "Hacer administrador" else "Quitar administrador", ButtonKind.Ghost,
                    enabled = !ui.busy) { manage.setRole(group.id, member.id, if (promote) "admin" else "member") }
                if (owner) MakeButton("Pasar liderazgo", ButtonKind.Ghost, enabled = !ui.busy) { lead = member.id }
                MakeButton("Sacar del grupo", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { expel = member.id }
            }
        }
        ui.profile?.let { ProfileCard(it, ui) }
    }
}

@Composable
private fun ReportsCard(group: Group, ui: ManageState, manage: ManageViewModel) {
    MakeCard {
        Kicker("Reportes abiertos", PactoCyan)
        if (ui.reports.isEmpty()) Text("Sin reportes pendientes.", style = MaterialTheme.typography.bodySmall)
        ui.reports.forEach { report ->
            MakeCard {
                InfoRow(report.targetType, report.reason)
                report.details?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                MakeButton("Descartar", ButtonKind.Ghost, enabled = !ui.busy) {
                    manage.resolveReport(group.id, report.id, "dismiss")
                }
                if (report.targetType == "evidence" || report.targetType == "comment") {
                    var remove by rememberSaveable(group.id, report.id) { mutableStateOf(false) }
                    MakeButton("Quitar contenido", ButtonKind.Ghost, enabled = !ui.busy) { remove = true }
                    if (remove) ConfirmWriteDialog(report.targetId, "¿Quitar contenido?", "No se puede deshacer.",
                        "Quitar", !ui.busy, { remove = false }) {
                        manage.removeContent(group.id, report.targetType, report.targetId)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditCard(ui: ManageState) {
    if (ui.audit.isEmpty()) return
    MakeCard {
        Kicker("Historial del grupo (no se puede borrar)", PactoCyan)
        ui.audit.take(15).forEach { InfoRow("${it.actor}: ${it.action}", localDate(it.createdAt)) }
    }
}

@Composable
private fun LeaveCard(state: ConnectedState, group: Group, ui: ManageState, manage: ManageViewModel) {
    var confirm by rememberSaveable { mutableStateOf<String?>(null) }
    val ownerLeaving = confirm == "leave" && isOwner(state, ui)
    if (ui.chooseHeir || ownerLeaving || confirm == "lead") {
        HeirDialog(state, group, ui, manage, leave = confirm != "lead") { confirm = null; manage.dismissHeir() }
    } else confirm?.let { action ->
        val deleting = action == "delete"
        ActionConfirmation(if (deleting) "¿Eliminar el grupo?" else "¿Salir del grupo?",
            if (deleting) "Solo el creador puede hacerlo. Se cierran los retos y las fianzas regresan."
            else "Tus retos abiertos se cancelan y tus fianzas regresan.",
            if (deleting) "Eliminar" else "Salir", !ui.busy,
            onConfirm = {
                if (deleting) manage.deleteGroup(group.id) else manage.leaveGroup(group.id)
                confirm = null
            }, onDismiss = { confirm = null })
    }
    MakeCard(accent = PactoOrange) {
        Kicker("Zona delicada", PactoOrange)
        // MEM-07: el líder (quien creó el grupo) puede dejarle el grupo a otra persona.
        if (isOwner(state, ui)) {
            MakeButton("Pasar liderazgo", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { confirm = "lead" }
        }
        MakeButton("Salir del grupo", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { confirm = "leave" }
        if (ui.membership?.role == "admin") {
            MakeButton("Eliminar grupo", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { confirm = "delete" }
        }
    }
}
