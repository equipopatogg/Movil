package com.pactogg.app.feature.manage.data

import com.pactogg.app.core.network.ApiFailure
import com.pactogg.app.core.network.checked
import com.pactogg.app.core.network.failure
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.feature.manage.domain.Achievement
import com.pactogg.app.feature.manage.domain.AuditRow
import com.pactogg.app.feature.manage.domain.BracketMatch
import com.pactogg.app.feature.manage.domain.CommitmentDetail
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.GroupSettingsInfo
import com.pactogg.app.feature.manage.domain.GroupTournament
import com.pactogg.app.feature.manage.domain.InviteResult
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.feature.manage.domain.MemberRow
import com.pactogg.app.feature.manage.domain.Membership
import com.pactogg.app.feature.manage.domain.MyPoints
import com.pactogg.app.feature.manage.domain.PointsMovement
import com.pactogg.app.feature.manage.domain.PointsRankRow
import com.pactogg.app.feature.manage.domain.PublicProfile
import com.pactogg.app.feature.manage.domain.PushPreferences
import com.pactogg.app.feature.manage.domain.ReportRow
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlinx.serialization.json.add
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

private const val MaxPhotoBytes = 5 * 1024 * 1024
private val PhotoTypes = setOf("image/jpeg", "image/png", "image/webp")

/**
 * Spec PL-16: operaciones de gestión. Cada identificador se valida en el teléfono antes de salir a la red
 * (nada de rutas armadas con texto libre) y cada escritura usa la sesión sin reintentos automáticos.
 */
@Suppress("TooManyFunctions")
class ApiManageRepository(private val api: ManageApi, private val sessions: SessionManager) {

    private fun id(value: String): String = value.also { require(it.matches(ManageRules.IdPattern)) }

    private fun Response<*>.noContent() {
        if (code() != 204) throw failure()
    }

    private suspend fun read(call: suspend (String) -> Response<ManageEnvelope>): JsonElement =
        sessions.authorized(readOnly = true, call).checked(200).data

    private suspend fun write(expected: Int = 200, call: suspend (String) -> Response<ManageEnvelope>): JsonElement =
        sessions.authorized(call = call).checked(expected).data

    // ------------------------------------------------------------ Cuenta

    suspend fun publicProfile(userId: String): PublicProfile = read { api.publicProfile(it, id(userId)) }.obj().let {
        val stats = it.child("stats")
        PublicProfile(it.text("id"), it.text("nickname"), stats.number("completed"), stats.number("cheated"),
            stats.number("streak"), stats.number("trophies"), stats.number("word_index"))
    }

    suspend fun achievements(userId: String): List<Achievement> =
        read { api.achievements(it, id(userId)) }.rows().map {
            Achievement(it.text("name"), it.text("description"), it.text("earned_at"))
        }

    suspend fun acceptConsent(version: String) {
        require(version.length in 1..20)
        write { api.consent(it, buildJsonObject { put("version", version) }) }
    }

    suspend fun pushPreferences(): PushPreferences = read { api.pushPreferences(it) }.obj().preferences()

    suspend fun updatePushPreferences(value: PushPreferences): PushPreferences =
        write { api.updatePushPreferences(it, buildJsonObject {
            put("retos", value.retos); put("votos", value.votos)
            put("torneos", value.torneos); put("compromisos", value.compromisos)
        }) }.obj().preferences()

    // ------------------------------------------------------------ Grupo

    suspend fun updateGroup(groupId: String, name: String, jurors: Int): GroupSettingsInfo {
        require(ManageRules.groupName(name) && jurors in 1..7)
        return write { api.updateGroup(it, id(groupId), buildJsonObject {
            put("name", name.trim())
            putJsonObject("settings") { put("jurors", jurors) }
        }) }.obj().groupInfo()
    }

    suspend fun deleteGroup(groupId: String) = sessions.authorized { api.deleteGroup(it, id(groupId)) }.noContent()

    suspend fun regenerateCode(groupId: String): GroupSettingsInfo =
        write { api.regenerateCode(it, id(groupId)) }.obj().groupInfo()

    suspend fun setCodeActive(groupId: String, active: Boolean): GroupSettingsInfo =
        write { api.setCodeActive(it, id(groupId), buildJsonObject { put("active", active) }) }.obj().groupInfo()

    suspend fun myMembership(groupId: String): Membership = read { api.myMembership(it, id(groupId)) }.obj().let {
        Membership(it.text("role"), it.number("points_balance"))
    }

    suspend fun leaveGroup(groupId: String) = sessions.authorized { api.leaveGroup(it, id(groupId)) }.noContent()

    suspend fun setRole(groupId: String, userId: String, role: String): MemberRow {
        require(role in ManageRules.Roles)
        return write { api.setRole(it, id(groupId), id(userId), buildJsonObject { put("role", role) }) }.obj()
            .let { MemberRow(it.text("user_id"), it.text("nickname"), it.text("role"), it.number("points_balance")) }
    }

    suspend fun removeMember(groupId: String, userId: String) =
        sessions.authorized { api.removeMember(it, id(groupId), id(userId)) }.noContent()

    suspend fun audit(groupId: String): List<AuditRow> = read { api.audit(it, id(groupId)) }.rows().map {
        AuditRow(it.text("id"), it.text("action"), it.optional("actor_nickname") ?: "Sistema",
            it.text("entity_type"), it.text("created_at"))
    }

    suspend fun groupTournaments(groupId: String): List<GroupTournament> =
        read { api.groupTournaments(it, id(groupId)) }.rows().map {
            GroupTournament(it.text("id"), it.text("game"), it.text("status"), it.text("scheduled_at"))
        }

    // ------------------------------------------------------------ Moderación

    suspend fun reports(groupId: String): List<ReportRow> = read { api.reports(it, id(groupId)) }.rows().map {
        ReportRow(it.text("id"), it.text("target_type"), it.text("target_id"), it.text("reason"),
            it.optional("details"), it.text("status"))
    }

    suspend fun resolveReport(reportId: String, action: String) {
        require(action in ManageRules.ReportActions)
        write { api.resolveReport(it, id(reportId), buildJsonObject { put("action", action) }) }
    }

    suspend fun removeContent(groupId: String, type: String, contentId: String) {
        require(type in ManageRules.ContentTypes)
        sessions.authorized { api.removeContent(it, id(groupId), type, id(contentId)) }.noContent()
    }

    // ------------------------------------------------------------ Puntos y compromisos

    suspend fun myPoints(groupId: String): MyPoints = read { api.myPoints(it, id(groupId)) }.obj().let { body ->
        MyPoints(body.number("balance"), body.array("movements").map { it.movement() })
    }

    suspend fun pointsRanking(groupId: String): List<PointsRankRow> =
        read { api.pointsRanking(it, id(groupId)) }.obj().array("items").map {
            PointsRankRow(it.number("position"), it.text("user_id"), it.text("nickname"), it.number("points_balance"))
        }

    suspend fun movement(movementId: String): PointsMovement =
        read { api.movement(it, id(movementId)) }.obj().movement()

    suspend fun commitment(commitmentId: String): CommitmentDetail =
        read { api.commitment(it, id(commitmentId)) }.obj().let {
            CommitmentDetail(it.text("id"), it.text("description"), it.text("game"), it.text("status"),
                it.child("debtor").text("nickname"), it.child("creditor").text("nickname"))
        }

    // ------------------------------------------------------------ Retos

    /** CON-01 por la ruta anidada del grupo: repite un reto terminado con el mismo juego, condición y premio. */
    suspend fun repeatContract(groupId: String, edit: ContractEdit, deadlineIso: String): String {
        require(ManageRules.contract(edit) && deadlineIso.matches(Regex("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z")))
        val gid = id(groupId)
        return write(201) { api.repeatContract(it, gid, buildJsonObject {
            put("group_id", gid); put("game", edit.game.trim()); put("condition", edit.condition.trim())
            put("reward", edit.reward.trim()); put("deadline", deadlineIso); put("bond_required", edit.bond)
            put("target_type", "group"); put("source", "manual")
        }) }.obj().text("id")
    }

    /** CON-04: editar un reto que nadie ha aceptado; la versión evita pisar cambios de otra persona. */
    suspend fun updateContract(contractId: String, version: Int, edit: ContractEdit) {
        require(version >= 1 && ManageRules.contract(edit))
        write { api.updateContract(it, id(contractId), buildJsonObject {
            put("version", version); put("game", edit.game.trim()); put("condition", edit.condition.trim())
            put("reward", edit.reward.trim()); put("bond_required", edit.bond)
        }) }
    }

    /** CON-05: el creador cancela su reto mientras nadie lo acepta. */
    suspend fun cancelContract(contractId: String, version: Int) {
        require(version >= 1)
        sessions.authorized { api.cancelContract(it, id(contractId), version) }.noContent()
    }

    /** CON-09: un administrador cancela con motivo; las fianzas regresan. */
    suspend fun adminCancelContract(contractId: String, reason: String) {
        require(ManageRules.reason(reason))
        write { api.adminCancelContract(it, id(contractId), buildJsonObject { put("reason", reason.trim()) }) }
    }

    // ------------------------------------------------------------ Evidencias

    suspend fun replaceEvidenceLink(contractId: String, evidenceId: String, url: String) {
        require(url.startsWith("https://") && url.length in 8..2048)
        write { api.replaceEvidenceLink(it, id(contractId), id(evidenceId), buildJsonObject {
            put("type", "link"); put("url", url)
        }) }
    }

    suspend fun replaceEvidencePhoto(contractId: String, evidenceId: String, bytes: ByteArray, mimeType: String) {
        require(bytes.size in 1..MaxPhotoBytes && mimeType in PhotoTypes)
        val extension = when (mimeType) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
        val file = MultipartBody.Part.createFormData("file", "evidencia.$extension",
            bytes.toRequestBody(mimeType.toMediaType()))
        write { api.replaceEvidencePhoto(it, id(contractId), id(evidenceId),
            "photo".toRequestBody("text/plain".toMediaType()), file) }
    }

    suspend fun deleteEvidence(evidenceId: String) =
        sessions.authorized { api.deleteEvidence(it, id(evidenceId)) }.noContent()

    suspend fun saveInFame(evidenceId: String) {
        write { api.saveInFame(it, id(evidenceId)) }
    }

    // ------------------------------------------------------------ Torneos

    suspend fun updateTournament(tournamentId: String, game: String, maxGroups: Int) {
        require(ManageRules.game(game) && maxGroups in ManageRules.TournamentSizes)
        write { api.updateTournament(it, id(tournamentId), buildJsonObject {
            put("game", game.trim()); put("max_groups", maxGroups)
        }) }
    }

    suspend fun cancelTournament(tournamentId: String) {
        write { api.cancelTournament(it, id(tournamentId)) }
    }

    suspend fun inviteGroups(tournamentId: String, groupIds: List<String>): InviteResult {
        require(groupIds.size in 1..16)
        val clean = groupIds.map { id(it) }.distinct()
        return write { api.inviteGroups(it, id(tournamentId), buildJsonObject {
            putJsonArray("group_ids") { clean.forEach { gid -> add(gid) } }
        }) }.obj().let {
            InviteResult((it["invited"] as? JsonArray)?.size ?: 0, it.array("skipped").size, it.text("code"))
        }
    }

    suspend fun bracket(tournamentId: String): List<BracketMatch> =
        read { api.bracket(it, id(tournamentId)) }.obj().array("matches").map {
            BracketMatch(it.number("round"), it.number("position"), it.optional("p1_group_id"),
                it.optional("p2_group_id"), it.nullableNumber("p1_score"), it.nullableNumber("p2_score"),
                it.text("status"))
        }
}

// ---------------------------------------------------------------- Lectura tolerante del JSON

private fun invalid(): Nothing = throw ApiFailure(0, "INVALID_RESPONSE")

internal fun JsonElement.obj(): JsonObject = this as? JsonObject ?: invalid()

internal fun JsonElement.rows(): List<JsonObject> =
    (this as? JsonArray)?.map { it as? JsonObject ?: invalid() } ?: invalid()

internal fun JsonObject.child(key: String): JsonObject = this[key] as? JsonObject ?: JsonObject(emptyMap())

internal fun JsonObject.array(key: String): List<JsonObject> =
    (this[key] as? JsonArray)?.map { it as? JsonObject ?: invalid() } ?: emptyList()

internal fun JsonObject.optional(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

internal fun JsonObject.text(key: String): String = optional(key).orEmpty()

internal fun JsonObject.nullableNumber(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull

internal fun JsonObject.number(key: String): Int = nullableNumber(key) ?: 0

private fun JsonObject.flag(key: String): Boolean = (this[key] as? JsonPrimitive)?.booleanOrNull ?: true

private fun JsonObject.preferences() = PushPreferences(flag("retos"), flag("votos"), flag("torneos"),
    flag("compromisos"))

private fun JsonObject.groupInfo() = GroupSettingsInfo(text("name"), text("invite_code"),
    (this["invite_active"] as? JsonPrimitive)?.booleanOrNull ?: true, child("settings").number("jurors"))

private fun JsonObject.movement() = PointsMovement(text("id"), text("type"), number("amount"),
    number("balance_after"), text("ref_type"), text("created_at"))
