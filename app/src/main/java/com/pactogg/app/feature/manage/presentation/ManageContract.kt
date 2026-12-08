package com.pactogg.app.feature.manage.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pactogg.app.core.designsystem.statusLabel
import com.pactogg.app.feature.connected.domain.Challenge
import com.pactogg.app.feature.connected.domain.Evidence
import com.pactogg.app.feature.connected.presentation.ActionConfirmation
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Closed = setOf("fulfilled", "cheating", "expired", "cancelled", "rejected")
private const val WeekMillis = 7L * 24 * 60 * 60 * 1000

/** Fecha límite de un reto repetido: una semana desde hoy, en UTC como la pide la API. */
internal fun weekFromNow(now: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(now + WeekMillis))

/** Reto: editar o cancelar antes de que lo acepten, cancelación de administrador, evidencias y repetir. */
@Composable
internal fun ContractSection(state: ConnectedState, ui: ManageState, manage: ManageViewModel) {
    val contract = state.contract
    if (contract == null) {
        EmptyState("Abre un reto", "Elige un reto del tablero para gestionarlo.")
        return
    }
    val mine = contract.challengerId == state.account?.id
    val version = contract.version
    if (mine && contract.status == "open" && version != null) EditCard(contract, version, ui, manage)
    if (state.group?.role == "admin" && contract.status in setOf("open", "in_progress")) {
        AdminCancelCard(contract, ui, manage)
    }
    state.evidenceItems.forEach { EvidenceCard(contract, it, ui, manage) }
    if (state.group?.role == "admin") AdminDeleteCard(contract, ui, manage)
    if (contract.status in Closed) {
        MakeCard {
            Kicker("Repetir reto", PactoCyan)
            Text("Se publica otra vez en el tablero del grupo con el mismo juego, condición y premio; " +
                "vence en una semana.", style = MaterialTheme.typography.bodySmall)
            MakeButton("Publicar de nuevo", enabled = !ui.busy) {
                manage.repeatContract(contract.groupId,
                    ContractEdit(contract.game, contract.condition, contract.reward, contract.bond), weekFromNow())
            }
        }
    }
}

@Composable
private fun EditCard(contract: Challenge, version: Int, ui: ManageState, manage: ManageViewModel) {
    var game by rememberSaveable(contract.id) { mutableStateOf(contract.game) }
    var condition by rememberSaveable(contract.id) { mutableStateOf(contract.condition) }
    var reward by rememberSaveable(contract.id) { mutableStateOf(contract.reward) }
    var bond by rememberSaveable(contract.id) { mutableStateOf(contract.bond.toString()) }
    var cancel by rememberSaveable { mutableStateOf(false) }
    if (cancel) ActionConfirmation("¿Cancelar tu reto?", "Nadie lo ha aceptado todavía; desaparece del tablero.",
        "Cancelar reto", !ui.busy, onConfirm = { manage.cancelContract(contract.id, version); cancel = false },
        onDismiss = { cancel = false })
    val edit = ContractEdit(game, condition, reward, bond.toIntOrNull() ?: -1)
    MakeCard {
        Kicker("Editar antes de que lo acepten", PactoCyan)
        MakeField("Juego", game, { game = it.take(60) })
        MakeField("Condición", condition, { condition = it.take(280) }, multiline = true)
        MakeField("Premio", reward, { reward = it.take(80) })
        MakeField("Fianza (puntos)", bond, { bond = it.filter(Char::isDigit).take(5) }, number = true)
        MakeButton("Guardar cambios", enabled = !ui.busy && ManageRules.contract(edit)) {
            manage.editContract(contract.id, version, edit)
        }
        MakeButton("Cancelar reto", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { cancel = true }
    }
}

@Composable
private fun AdminCancelCard(contract: Challenge, ui: ManageState, manage: ManageViewModel) {
    var reason by rememberSaveable(contract.id) { mutableStateOf("") }
    var cancel by rememberSaveable(contract.id) { mutableStateOf(false) }
    if (cancel) ConfirmWriteDialog(contract.id, "¿Cancelar este reto?", "Se devolverán las fianzas.",
        "Cancelar reto", !ui.busy, { cancel = false }) { manage.adminCancel(contract.id, reason) }
    MakeCard(accent = PactoOrange) {
        Kicker("Cancelar como administrador", PactoOrange)
        MakeField("Motivo (5 a 140)", reason, { reason = it.take(140) })
        MakeButton("Cancelar y devolver fianzas", ButtonKind.Ghost, enabled = !ui.busy && ManageRules.reason(reason),
            icon = null) { cancel = true }
    }
}

/** CON-10: el administrador quita del historial un reto en cualquier estado; si sigue activo se cancela antes. */
@Composable
private fun AdminDeleteCard(contract: Challenge, ui: ManageState, manage: ManageViewModel) {
    var delete by rememberSaveable(contract.id) { mutableStateOf(false) }
    val finished = contract.status in Closed
    if (delete) ConfirmWriteDialog(contract.id, "¿Eliminar este reto?",
        if (finished) "Desaparece del tablero, de la fama y de los tramposos. Los puntos y rachas no cambian. " +
            "No se puede deshacer."
        else "Se cancela, la fianza regresa y desaparece del tablero. La votación se detiene. No se puede deshacer.",
        "Eliminar", !ui.busy, { delete = false }) { manage.adminDelete(contract.id) }
    MakeCard(accent = PactoOrange) {
        Kicker("Eliminar como administrador", PactoOrange)
        Text(if (finished) "El reto ya terminó. Puedes quitarlo del historial del grupo."
            else "Puedes quitarlo aunque siga activo o en votación: se cancela y la fianza regresa.",
            style = MaterialTheme.typography.bodySmall)
        MakeButton("Eliminar reto", ButtonKind.Ghost, enabled = !ui.busy, icon = null) { delete = true }
    }
}

@Composable
private fun EvidenceCard(contract: Challenge, evidence: Evidence, ui: ManageState, manage: ManageViewModel) {
    var link by rememberSaveable(evidence.id) { mutableStateOf("") }
    var delete by rememberSaveable(evidence.id) { mutableStateOf(false) }
    if (delete) ConfirmWriteDialog(evidence.id, "¿Borrar esta evidencia?", "No se puede deshacer.", "Borrar",
        !ui.busy, { delete = false }) { manage.deleteEvidence(evidence.id) }
    MakeCard {
        Kicker(if (evidence.type == "photo") "Foto" else "Enlace", PactoCyan)
        InfoRow("Moderación", statusLabel(evidence.moderation))
        if (contract.status == "voting" || contract.status == "in_progress") {
            MakeField("Reemplazar por otro enlace (https)", link, { link = it.trim().take(2048) })
            MakeButton("Reemplazar", ButtonKind.Ghost, enabled = !ui.busy && link.startsWith("https://")) {
                manage.replaceLink(contract.id, evidence.id, link)
            }
            MakeButton("Borrar evidencia", ButtonKind.Ghost, enabled = !ui.busy, icon = null) {
                delete = true
            }
        }
        if (contract.status == "fulfilled" && evidence.type == "photo") {
            MakeButton("Guardar en el Muro de la Fama", ButtonKind.Ghost, enabled = !ui.busy) {
                manage.saveInFame(evidence.id)
            }
        }
    }
}
