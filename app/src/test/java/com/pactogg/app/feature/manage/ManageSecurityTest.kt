package com.pactogg.app.feature.manage

import com.pactogg.app.core.session.changePassword

import com.pactogg.app.core.network.ApiFailure
import com.pactogg.app.feature.manage.data.ApiManageRepository
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.PushPreferences
import com.pactogg.app.testing.SecurityChecks
import com.pactogg.app.testing.shared.Access
import com.pactogg.app.testing.shared.ApiTestFixture
import com.pactogg.app.testing.shared.ContractId
import com.pactogg.app.testing.shared.GroupId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * PL-16: cada operación de gestión sin sesión, con identificadores manipulados y con valores fuera de lo que
 * acepta la API. Nada de eso sale del teléfono.
 */
@Category(SecurityChecks::class)
class ManageSecurityTest {
    @Test fun PL_16_privateAccountActionsRequireSessionBeforeHttp() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare(signedIn = false)
            val actions: List<suspend () -> Unit> = listOf({ f.manage.pushPreferences() },
                { f.manage.acceptConsent("2026-10-01") },
                { f.sessions.changePassword("actual larga de prueba", "nueva larga de prueba") })
            for (action in actions) {
                val error = runCatching { action() }.exceptionOrNull() as ApiFailure
                assertEquals(401, error.status)
                assertEquals(0, f.server.requestCount)
            }
        }
    }
    private class Op(val name: String, val call: suspend ApiManageRepository.(String) -> Unit)

    private val edit = ContractEdit("Halo", "Ganar dos", "Tacos al pastor", 25)
    private val ops = listOf(
        Op("perfil público") { publicProfile(it) },
        Op("logros") { achievements(it) },
        Op("editar grupo") { updateGroup(it, "Escuadra", 3) },
        Op("eliminar grupo") { deleteGroup(it) },
        Op("código nuevo") { regenerateCode(it) },
        Op("pausar código") { setCodeActive(it, false) },
        Op("mi membresía") { myMembership(it) },
        Op("salir del grupo") { leaveGroup(it) },
        Op("cambiar rol") { setRole(GroupId, it, "admin") },
        Op("sacar miembro") { removeMember(GroupId, it) },
        Op("historial") { audit(it) },
        Op("torneos del grupo") { groupTournaments(it) },
        Op("reportes") { reports(it) },
        Op("resolver reporte") { resolveReport(it, "dismiss") },
        Op("quitar contenido") { removeContent(GroupId, "evidence", it) },
        Op("mis puntos") { myPoints(it) },
        Op("ranking de puntos") { pointsRanking(it) },
        Op("movimiento") { movement(it) },
        Op("compromiso") { commitment(it) },
        Op("repetir reto") { repeatContract(it, edit, "2099-11-10T00:00:00Z") },
        Op("editar reto") { updateContract(it, 7, edit) },
        Op("cancelar reto") { cancelContract(it, 7) },
        Op("cancelar como admin") { adminCancelContract(it, "Se rompieron las reglas") },
        Op("eliminar reto") { deleteContract(it) },
        Op("reemplazar enlace") { replaceEvidenceLink(ContractId, it, "https://youtu.be/abc") },
        Op("reemplazar foto") { replaceEvidencePhoto(ContractId, it, byteArrayOf(1, 2), "image/jpeg") },
        Op("borrar evidencia") { deleteEvidence(it) },
        Op("guardar en fama") { saveInFame(it) },
        Op("editar torneo") { updateTournament(it, "Halo", 8) },
        Op("cancelar torneo") { cancelTournament(it) },
        Op("invitar grupos") { inviteGroups(it, listOf(GroupId)) },
        Op("bracket") { bracket(it) },
    )

    @Test fun PL_16_SEC_everyOperationWithoutSessionFailsBeforeTheNetwork() = runBlocking {
        ops.forEach { op ->
            ApiTestFixture().use { f ->
                f.prepare(signedIn = false)
                val error = failure(op.name) { op.call(f.manage, ContractId) }
                assertTrue("${op.name}: pide sesión", error is ApiFailure && error.status == 401)
                assertEquals("${op.name}: no sale ninguna petición", 0, f.server.requestCount)
            }
        }
    }

    @Test fun PL_16_SEC_manipulatedIdentifiersNeverLeaveThePhone() = runBlocking {
        val attacks = listOf("../../admin", "$ContractId/../x", "{\"\$ne\":null}", "", "GGGGGGGGGGGGGGGGGGGGGGGG")
        ops.forEach { op ->
            attacks.forEach { bad ->
                ApiTestFixture().use { f ->
                    f.prepare()
                    val error = failure("${op.name} '$bad'") { op.call(f.manage, bad) }
                    assertTrue("${op.name} con '$bad'", error is IllegalArgumentException)
                    assertEquals("${op.name} con '$bad': no sale al servidor", 0, f.server.requestCount)
                }
            }
        }
    }

    @Test fun PL_16_SEC_valuesOutsideTheContractAreRejectedLocally() = runBlocking {
        val bad = listOf(
            case("rol inventado") { setRole(GroupId, ContractId, "owner") },
            case("acción de reporte") { resolveReport(ContractId, "delete_user") },
            case("tipo de contenido") { removeContent(GroupId, "user", ContractId) },
            case("jurados") { updateGroup(GroupId, "Escuadra", 9) },
            case("nombre corto") { updateGroup(GroupId, "x", 3) },
            case("motivo corto") { adminCancelContract(ContractId, "no") },
            case("enlace sin https") { replaceEvidenceLink(ContractId, GroupId, "http://youtu.be/abc") },
            case("foto vacía") { replaceEvidencePhoto(ContractId, GroupId, byteArrayOf(), "image/jpeg") },
            case("foto ejecutable") { replaceEvidencePhoto(ContractId, GroupId, byteArrayOf(1), "application/x-sh") },
            case("tamaño de torneo") { updateTournament(ContractId, "Halo", 5) },
            case("sin grupos") { inviteGroups(ContractId, emptyList()) },
            case("fecha libre") { repeatContract(GroupId, edit, "mañana") },
            case("premio corto") { updateContract(ContractId, 7, edit.copy(reward = "x")) },
            case("versión cero") { cancelContract(ContractId, 0) },
        )
        bad.forEach { (name, call) ->
            ApiTestFixture().use { f ->
                f.prepare()
                val error = failure(name) { f.manage.call() }
                assertTrue("$name: se rechaza en el teléfono", error is IllegalArgumentException)
                assertEquals("$name: no sale al servidor", 0, f.server.requestCount)
            }
        }
    }

    @Test fun PL_16_SEC_tokenTravelsOnlyInTheHeader() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(
                """{"retos":true,"votos":true,"torneos":true,"compromisos":true}""")))
            f.manage.updatePushPreferences(PushPreferences(true, true, true, true))
            val request = f.server.takeRequest()
            assertEquals("Bearer $Access", request.getHeader("Authorization"))
            assertFalse(request.path.orEmpty().contains(Access))
            assertFalse(request.body.readUtf8().contains(Access))
        }
    }

    private fun case(name: String, call: suspend ApiManageRepository.() -> Unit) = name to call

    private suspend fun failure(name: String, block: suspend () -> Unit): Throwable {
        try {
            block()
        } catch (expected: Throwable) {
            return expected
        }
        fail("$name: debía fallar")
        throw AssertionError()
    }
}
