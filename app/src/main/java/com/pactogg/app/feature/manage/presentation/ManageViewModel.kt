package com.pactogg.app.feature.manage.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pactogg.app.core.network.ApiFailure
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.core.session.changePassword
import com.pactogg.app.feature.connected.presentation.userMessage
import com.pactogg.app.feature.manage.data.ApiManageRepository
import com.pactogg.app.feature.manage.domain.Achievement
import com.pactogg.app.feature.manage.domain.AuditRow
import com.pactogg.app.feature.manage.domain.BracketMatch
import com.pactogg.app.feature.manage.domain.CommitmentDetail
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.GroupSettingsInfo
import com.pactogg.app.feature.manage.domain.GroupTournament
import com.pactogg.app.feature.manage.domain.Membership
import com.pactogg.app.feature.manage.domain.MyPoints
import com.pactogg.app.feature.manage.domain.PointsMovement
import com.pactogg.app.feature.manage.domain.PointsRankRow
import com.pactogg.app.feature.manage.domain.PublicProfile
import com.pactogg.app.feature.manage.domain.PushPreferences
import com.pactogg.app.feature.manage.domain.ReportRow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Qué se administra: cuenta, grupo, reto o torneo (spec PL-16). */
enum class ManageSection { ACCOUNT, GROUP, CONTRACT, TOURNAMENT }

data class ManageState(
    val loadedGroupId: String? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val notice: String? = null,
    /** MEM-07: el servidor dijo que eres el líder; hay que elegir a quién dejarle el grupo antes de salir. */
    val chooseHeir: Boolean = false,
    // Cuenta
    val prefs: PushPreferences? = null,
    val profile: PublicProfile? = null,
    val achievements: List<Achievement> = emptyList(),
    // Grupo
    val membership: Membership? = null,
    val groupInfo: GroupSettingsInfo? = null,
    val points: MyPoints? = null,
    val movement: PointsMovement? = null,
    val pointsRanking: List<PointsRankRow> = emptyList(),
    val audit: List<AuditRow> = emptyList(),
    val reports: List<ReportRow> = emptyList(),
    val tournaments: List<GroupTournament> = emptyList(),
    val commitment: CommitmentDetail? = null,
    // Torneo
    val bracket: List<BracketMatch> = emptyList(),
    /** Señal para la pantalla: el grupo, el reto o el torneo ya no existe y hay que regresar. */
    val closed: Boolean = false,
)

@HiltViewModel
@Suppress("TooManyFunctions")
class ManageViewModel @Inject constructor(
    private val repo: ApiManageRepository,
    private val sessions: SessionManager,
) : ViewModel() {
    private val mutable = MutableStateFlow(ManageState())
    val state = mutable.asStateFlow()

    private suspend fun <T> optional(fallback: T, block: suspend () -> T): T = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        fallback
    }

    private fun perform(success: String? = null, block: suspend () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy = true, error = null, notice = null) }
        viewModelScope.launch {
            try {
                runCatching { block() }
                    .onSuccess { if (success != null) mutable.update { it.copy(notice = success) } }
                    .onFailure { error ->
                        if (error is CancellationException) throw error
                        mutable.update { it.copy(error = (error as? Exception)?.userMessage()
                            ?: "No se pudo completar la operación.") }
                    }
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }

    fun dismissMessages() = mutable.update { it.copy(error = null, notice = null) }

    /** La pantalla ya regresó después de borrar o cancelar; la siguiente gestión empieza limpia. */
    fun consumeClosed() = mutable.update { ManageState() }

    // ------------------------------------------------------------ Cuenta

    fun loadAccount(userId: String?) = perform {
        val prefs = repo.pushPreferences()
        val profile = userId?.let { repo.publicProfile(it) }
        val achievements = userId?.let { repo.achievements(it) }.orEmpty()
        mutable.update { it.copy(prefs = prefs, profile = profile, achievements = achievements) }
    }

    fun togglePreference(change: (PushPreferences) -> PushPreferences) {
        val current = mutable.value.prefs ?: return
        perform("Avisos actualizados.") {
            val saved = repo.updatePushPreferences(change(current))
            mutable.update { it.copy(prefs = saved) }
        }
    }

    fun changePassword(current: String, next: String) =
        perform("Contraseña cambiada. Las otras sesiones se cerraron.") { sessions.changePassword(current, next) }

    fun acceptConsent(version: String) = perform("Aviso de privacidad aceptado.") { repo.acceptConsent(version) }

    fun viewMember(userId: String) = perform {
        val profile = repo.publicProfile(userId)
        val achievements = repo.achievements(userId)
        mutable.update { it.copy(profile = profile, achievements = achievements) }
    }

    // ------------------------------------------------------------ Grupo

    fun loadGroup(groupId: String) = perform {
        val membership = repo.myMembership(groupId)
        val points = repo.myPoints(groupId)
        // Lo demás es complementario: si una lista falla, la pantalla igual carga (membresía, liderazgo y salir).
        val ranking = optional(emptyList()) { repo.pointsRanking(groupId) }
        val tournaments = optional(emptyList()) { repo.groupTournaments(groupId) }
        val admin = membership.role == "admin"
        val audit = if (admin) optional(emptyList()) { repo.audit(groupId) } else emptyList()
        val reports = if (admin) optional(emptyList()) { repo.reports(groupId) } else emptyList()
        // MEM-07: quién es el creador, para ofrecerle pasar el liderazgo.
        val info = if (admin) optional(null) { repo.groupInfo(groupId) } else null
        mutable.update { it.copy(loadedGroupId = groupId, membership = membership, points = points, groupInfo = info,
            pointsRanking = ranking,
            tournaments = tournaments, audit = audit, reports = reports) }
    }

    fun renameGroup(groupId: String, name: String, jurors: Int) = perform("Grupo actualizado.") {
        val info = repo.updateGroup(groupId, name, jurors)
        mutable.update { it.copy(groupInfo = info) }
    }

    fun regenerateCode(groupId: String) = perform("Código nuevo listo. El anterior ya no sirve.") {
        val info = repo.regenerateCode(groupId)
        mutable.update { it.copy(groupInfo = info) }
    }

    fun setCodeActive(groupId: String, active: Boolean) =
        perform(if (active) "Código activado." else "Código pausado: nadie nuevo puede entrar.") {
            val info = repo.setCodeActive(groupId, active)
            mutable.update { it.copy(groupInfo = info) }
        }

    fun setRole(groupId: String, userId: String, role: String) = perform("Rol actualizado.") {
        repo.setRole(groupId, userId, role)
    }

    fun removeMember(groupId: String, userId: String) = perform("Miembro fuera del grupo. Sus fianzas regresaron.") {
        repo.removeMember(groupId, userId)
    }

    fun transferOwner(groupId: String, userId: String) = perform("Le pasaste el liderazgo del grupo.") {
        val info = repo.transferOwner(groupId, userId)
        mutable.update { it.copy(groupInfo = info) }
    }

    /** MEM-07: el creador elige quién se queda de líder y sale en el mismo paso. */
    fun leaveAsOwner(groupId: String, heirId: String) = perform("Le pasaste el liderazgo y saliste del grupo.") {
        repo.transferOwner(groupId, heirId)
        repo.leaveGroup(groupId)
        mutable.update { it.copy(closed = true) }
    }

    fun leaveGroup(groupId: String) = perform {
        try {
            repo.leaveGroup(groupId)
        } catch (failure: ApiFailure) {
            // Si no sabíamos que eres el líder, se abre el selector en lugar de mostrar un error.
            if (failure.code != "OWNER_CANNOT_LEAVE") throw failure
            mutable.update { it.copy(chooseHeir = true) }
            return@perform
        }
        mutable.update { it.copy(closed = true, notice = "Saliste del grupo.") }
    }

    fun dismissHeir() = mutable.update { it.copy(chooseHeir = false) }

    fun deleteGroup(groupId: String) = perform("Grupo eliminado.") {
        repo.deleteGroup(groupId)
        mutable.update { it.copy(closed = true) }
    }

    fun resolveReport(groupId: String, reportId: String, action: String) = perform("Reporte resuelto.") {
        repo.resolveReport(reportId, action)
        val reports = repo.reports(groupId)
        mutable.update { it.copy(reports = reports) }
    }

    fun removeContent(groupId: String, type: String, contentId: String) = perform("Contenido quitado.") {
        repo.removeContent(groupId, type, contentId)
        val reports = repo.reports(groupId)
        mutable.update { it.copy(reports = reports) }
    }

    fun openMovement(movementId: String) = perform {
        val movement = repo.movement(movementId)
        mutable.update { it.copy(movement = movement) }
    }

    fun openCommitment(commitmentId: String) = perform {
        val commitment = repo.commitment(commitmentId)
        mutable.update { it.copy(commitment = commitment) }
    }

    // ------------------------------------------------------------ Retos y evidencias

    fun editContract(contractId: String, version: Int, edit: ContractEdit) = perform("Reto actualizado.") {
        repo.updateContract(contractId, version, edit)
    }

    fun cancelContract(contractId: String, version: Int) = perform("Reto cancelado.") {
        repo.cancelContract(contractId, version)
        mutable.update { it.copy(closed = true) }
    }

    fun adminCancel(contractId: String, reason: String) = perform("Reto cancelado. Las fianzas regresaron.") {
        repo.adminCancelContract(contractId, reason)
        mutable.update { it.copy(closed = true) }
    }

    fun adminDelete(contractId: String) = perform("Reto eliminado del historial.") {
        repo.deleteContract(contractId)
        mutable.update { it.copy(closed = true) }
    }

    fun repeatContract(groupId: String, edit: ContractEdit, deadlineIso: String) =
        perform("Reto publicado otra vez en el tablero.") { repo.repeatContract(groupId, edit, deadlineIso) }

    fun replaceLink(contractId: String, evidenceId: String, url: String) = perform("Evidencia reemplazada.") {
        repo.replaceEvidenceLink(contractId, evidenceId, url)
    }

    fun replacePhoto(contractId: String, evidenceId: String, bytes: ByteArray, mime: String) =
        perform("Foto reemplazada.") { repo.replaceEvidencePhoto(contractId, evidenceId, bytes, mime) }

    fun deleteEvidence(evidenceId: String) = perform("Evidencia borrada.") { repo.deleteEvidence(evidenceId) }

    fun saveInFame(evidenceId: String) = perform("Guardada en el Muro de la Fama.") { repo.saveInFame(evidenceId) }

    // ------------------------------------------------------------ Torneos

    fun loadBracket(tournamentId: String) = perform {
        val bracket = repo.bracket(tournamentId)
        mutable.update { it.copy(bracket = bracket) }
    }

    fun editTournament(tournamentId: String, game: String, maxGroups: Int) = perform("Torneo actualizado.") {
        repo.updateTournament(tournamentId, game, maxGroups)
    }

    fun cancelTournament(tournamentId: String) = perform("Torneo cancelado. Las inscripciones regresaron.") {
        repo.cancelTournament(tournamentId)
        mutable.update { it.copy(closed = true) }
    }

    fun invite(tournamentId: String, groupIds: List<String>) = perform {
        val result = repo.inviteGroups(tournamentId, groupIds)
        mutable.update { it.copy(notice = "Invitados: ${result.invited}. Sin invitar: ${result.skipped}. " +
            "Código: ${result.code}") }
    }
}
