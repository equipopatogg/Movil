package com.pactogg.app.feature.manage

import com.pactogg.app.core.session.changePassword
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.PushPreferences
import com.pactogg.app.testing.IntegrationChecks
import com.pactogg.app.testing.shared.Access
import com.pactogg.app.testing.shared.ApiTestFixture
import com.pactogg.app.testing.shared.ContractId
import com.pactogg.app.testing.shared.GroupId
import com.pactogg.app.testing.shared.OtherId
import com.pactogg.app.testing.shared.UserId
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.RecordedRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** PL-16: contrato de red de las operaciones de gestión contra un servidor simulado. */
@Category(IntegrationChecks::class)
class ManageApiTest {
    @Test fun PL_16_readsMembershipAndPrivateGroupLists() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            fun reply(data: String) = f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(data)))
            reply("""{"role":"member","points_balance":12}""")
            assertEquals("member", f.manage.myMembership(GroupId).role)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/members/me")
            reply("""[{"action":"joined"}]""")
            assertEquals("joined", f.manage.audit(GroupId).single().action)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/audit")
            reply("""[{"game":"Halo"}]""")
            assertEquals("Halo", f.manage.groupTournaments(GroupId).single().game)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/tournaments")
            reply("""{"items":[{"position":3}]}""")
            assertEquals(3, f.manage.pointsRanking(GroupId).single().position)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/points/ranking")
            // Forma real del servidor: la lista directa en "data".
            reply("""[{"position":1,"user_id":"$OtherId","nickname":"Rival","points_balance":90}]""")
            assertEquals("Rival", f.manage.pointsRanking(GroupId).single().nickname)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/points/ranking")
        }
    }

    @Test fun PL_16_leaderReadsOwnerAndPassesLeadership() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            fun reply(data: String) = f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(data)))
            reply("""{"name":"Escuadra","invite_code":"ABC123","owner_id":"$GroupId","settings":{"jurors":3}}""")
            assertEquals(GroupId, f.manage.groupInfo(GroupId).ownerId)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId")
            reply("""{"name":"Escuadra","invite_code":"ABC123","owner_id":"$OtherId","settings":{"jurors":3}}""")
            assertEquals(OtherId, f.manage.transferOwner(GroupId, OtherId).ownerId)
            val request = f.server.takeRequest()
            request.route("POST", "/api/v1/groups/$GroupId/owner")
            assertEquals("""{"user_id":"$OtherId"}""", request.body.readUtf8())
        }
    }

    @Test fun PL_16_publicProfileAndAchievementsMapTheSelectedMember() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("""{"nickname":"Rival"}""")))
            assertEquals("Rival", f.manage.publicProfile(OtherId).nickname)
            f.server.takeRequest().route("GET", "/api/v1/users/$OtherId")
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("""[{"name":"Finalista"}]""")))
            assertEquals("Finalista", f.manage.achievements(OtherId).single().name)
            f.server.takeRequest().route("GET", "/api/v1/users/$OtherId/achievements")
        }
    }

    @Test fun PL_16_leaveDeleteAndTournamentWritesUseDistinctResources() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            repeat(3) { f.server.enqueue(ApiTestFixture.json("", 204)) }
            f.manage.leaveGroup(GroupId)
            f.server.takeRequest().route("DELETE", "/api/v1/groups/$GroupId/members/me")
            f.manage.deleteGroup(GroupId)
            f.server.takeRequest().route("DELETE", "/api/v1/groups/$GroupId")
            f.play.leaveTournament(OtherId, GroupId)
            f.server.takeRequest().route("DELETE", "/api/v1/tournaments/$OtherId/join")
            repeat(2) { f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("{}"))) }
            f.manage.updateTournament(OtherId, "Halo", 8)
            val patch = f.server.takeRequest()
            patch.route("PATCH", "/api/v1/tournaments/$OtherId")
            assertTrue(patch.body.readUtf8().contains("\"max_groups\":8"))
            f.manage.cancelTournament(OtherId)
            f.server.takeRequest().route("POST", "/api/v1/tournaments/$OtherId/cancel")
        }
    }

    @Test fun PL_16_replacementBodiesAndSaveFameAreDistinct() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            repeat(3) { f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("{}"))) }
            f.manage.replaceEvidenceLink(ContractId, OtherId, "https://example.org/result")
            val link = f.server.takeRequest()
            link.route("PUT", "/api/v1/contracts/$ContractId/evidence/$OtherId")
            assertTrue(link.body.readUtf8().contains("\"type\":\"link\""))
            f.manage.replaceEvidencePhoto(ContractId, OtherId, byteArrayOf(1, 2), "image/jpeg")
            val photo = f.server.takeRequest()
            photo.route("PUT", "/api/v1/contracts/$ContractId/evidence/$OtherId")
            assertTrue(photo.getHeader("Content-Type").orEmpty().startsWith("multipart/form-data"))
            f.manage.saveInFame(OtherId)
            f.server.takeRequest().route("POST", "/api/v1/evidence/$OtherId/save-fame")
        }
    }

    private fun RecordedRequest.route(method: String, path: String) {
        assertEquals(method, this.method)
        assertEquals(path, this.path?.substringBefore('?'))
        assertEquals("Bearer $Access", getHeader("Authorization"))
    }

    @Test fun PL_16_adminDeletesAFinishedContract() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json("", 204))
            f.manage.deleteContract(ContractId)
            f.server.takeRequest().route("POST", "/api/v1/contracts/$ContractId/delete")
        }
    }

    @Test fun PL_16_destructiveConfirmationsWriteOnceToShownResource() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            val actions: List<suspend () -> Unit> = listOf({ f.manage.adminCancelContract(ContractId, "a petición") },
                { f.manage.deleteEvidence(OtherId) }, { f.manage.removeContent(GroupId, "evidence", OtherId) })
            actions.forEachIndexed { index, write ->
                fun open() = com.pactogg.app.feature.manage.presentation.ConfirmedWrite { runBlocking { write() } }
                open().also { it.dismiss(); it.confirm() }
                val pending = open()
                assertEquals(index, f.server.requestCount)
                f.server.enqueue(if (index == 0) ApiTestFixture.json(ApiTestFixture.envelope("{}"))
                    else ApiTestFixture.json("", 204))
                pending.confirm(); pending.confirm()
                assertEquals(index + 1, f.server.requestCount)
                val request = f.server.takeRequest()
                when (index) {
                    0 -> request.route("POST", "/api/v1/contracts/$ContractId/cancel")
                    1 -> request.route("DELETE", "/api/v1/evidence/$OtherId")
                    else -> request.route("DELETE", "/api/v1/groups/$GroupId/content/evidence/$OtherId")
                }
            }
        }
    }

    @Test fun PL_16_consentSendsOnlyTheDisplayedVersion() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("{}")))
            f.manage.acceptConsent("2026-10-01")
            val request = f.server.takeRequest()
            request.route("POST", "/api/v1/users/me/consent")
            assertEquals("{\"version\":\"2026-10-01\"}", request.body.readUtf8())
        }
    }

    @Test fun PL_16_changePasswordStoresTheNewSession() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.sessionJson))
            f.sessions.changePassword("frase actual larga", "otra frase nueva y larga")
            val request = f.server.takeRequest()
            request.route("POST", "/api/v1/users/me/password")
            val body = request.body.readUtf8()
            assertTrue(body.contains("\"current_password\"") && body.contains("\"new_password\""))
            assertEquals("new-synthetic-access", f.store.saved?.accessToken)
        }
    }

    @Test fun PL_16_pushPreferencesReadAndPatchEveryType() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            val prefs = """{"retos":true,"votos":false,"torneos":true,"compromisos":true}"""
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(prefs)))
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(prefs.replace("\"torneos\":true",
                "\"torneos\":false"))))
            val read = f.manage.pushPreferences()
            assertFalse(read.votos)
            val saved = f.manage.updatePushPreferences(PushPreferences(true, false, false, true))
            assertFalse(saved.torneos)
            f.server.takeRequest().route("GET", "/api/v1/devices/me/preferences")
            val patch = f.server.takeRequest()
            patch.route("PATCH", "/api/v1/devices/me/preferences")
            assertTrue(patch.body.readUtf8().contains("\"torneos\":false"))
        }
    }

    @Test fun PL_16_groupAdminRoutesUseTheGroupAndMember() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            val group = """{"id":"$GroupId","name":"Escuadra","invite_code":"NUEVO1","invite_active":false,""" +
                """"settings":{"jurors":5}}"""
            repeat(3) { f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(group))) }
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(
                """{"user_id":"$OtherId","nickname":"Rival","role":"admin","points_balance":40}""")))
            f.server.enqueue(ApiTestFixture.json("", 204))
            val info = f.manage.updateGroup(GroupId, "Escuadra", 5)
            assertEquals(5, info.jurors)
            assertEquals("NUEVO1", f.manage.regenerateCode(GroupId).inviteCode)
            assertFalse(f.manage.setCodeActive(GroupId, false).inviteActive)
            assertEquals("admin", f.manage.setRole(GroupId, OtherId, "admin").role)
            f.manage.removeMember(GroupId, OtherId)
            f.server.takeRequest().route("PATCH", "/api/v1/groups/$GroupId")
            f.server.takeRequest().route("POST", "/api/v1/groups/$GroupId/invite-code/regenerate")
            f.server.takeRequest().route("PATCH", "/api/v1/groups/$GroupId/invite-code")
            f.server.takeRequest().route("PATCH", "/api/v1/groups/$GroupId/members/$OtherId")
            f.server.takeRequest().route("DELETE", "/api/v1/groups/$GroupId/members/$OtherId")
        }
    }

    @Test fun PL_16_pointsAndCommitmentDetailsMapServerFields() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            val move = """{"id":"$OtherId","type":"bond_lock","amount":-25,"balance_after":75,""" +
                """"ref_type":"contract","created_at":"2026-11-30T00:00:00Z"}"""
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(
                """{"group_id":"$GroupId","balance":75,"movements":[$move]}""")))
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(move)))
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("""{"id":"$OtherId","description":"Tacos",""" +
                """"game":"Halo","status":"pending","debtor":{"nickname":"Ana"},"creditor":{"nickname":"Beto"}}""")))
            val points = f.manage.myPoints(GroupId)
            assertEquals(75, points.balance); assertEquals(-25, points.movements.single().amount)
            assertEquals(75, f.manage.movement(OtherId).balanceAfter)
            assertEquals("Ana", f.manage.commitment(OtherId).debtor)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/points/me")
            f.server.takeRequest().route("GET", "/api/v1/points/movements/$OtherId")
            f.server.takeRequest().route("GET", "/api/v1/commitments/$OtherId")
        }
    }

    @Test fun PL_16_contractEditSendsVersionAndCancelUsesQuery() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(ApiTestFixture.contractJson())))
            f.server.enqueue(ApiTestFixture.json("", 204))
            f.manage.updateContract(ContractId, 7, ContractEdit("Halo", "Ganar dos", "Tacos al pastor", 25))
            f.manage.cancelContract(ContractId, 7)
            val patch = f.server.takeRequest()
            patch.route("PATCH", "/api/v1/contracts/$ContractId")
            assertTrue(patch.body.readUtf8().contains("\"version\":7"))
            val cancel = f.server.takeRequest()
            cancel.route("DELETE", "/api/v1/contracts/$ContractId")
            assertEquals("7", cancel.requestUrl?.queryParameter("version"))
        }
    }

    @Test fun PL_16_repeatContractUsesTheNestedGroupRoute() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(ApiTestFixture.contractJson()), 201))
            val id = f.manage.repeatContract(GroupId, ContractEdit("Halo", "Ganar dos", "Tacos al pastor", 25),
                "2099-11-10T00:00:00Z")
            assertEquals(ContractId, id)
            val request = f.server.takeRequest()
            request.route("POST", "/api/v1/groups/$GroupId/contracts")
            assertTrue(request.body.readUtf8().contains("\"source\":\"manual\""))
        }
    }

    @Test fun PL_16_tournamentInviteAndBracket() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope(
                """{"invited":["$GroupId"],"skipped":[{"group_id":"$UserId","reason":"not_member"}],"code":"ABCD12"}""")))
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("""{"size":4,"rounds":2,"matches":[""" +
                """{"round":1,"position":1,"p1_group_id":"$GroupId","p2_group_id":null,"status":"pending"}]}""")))
            val result = f.manage.inviteGroups(OtherId, listOf(GroupId, UserId))
            assertEquals(1, result.invited); assertEquals(1, result.skipped)
            assertEquals(GroupId, f.manage.bracket(OtherId).single().first)
            f.server.takeRequest().route("POST", "/api/v1/tournaments/$OtherId/invite")
            f.server.takeRequest().route("GET", "/api/v1/tournaments/$OtherId/bracket")
        }
    }

    @Test fun PL_16_moderationRoutes() = runBlocking {
        ApiTestFixture().use { f ->
            f.prepare()
            f.server.enqueue(ApiTestFixture.json("""{"data":[{"id":"$OtherId","target_type":"evidence",""" +
                """"target_id":"$ContractId","reason":"inappropriate","status":"open"}],"meta":{"has_more":false}}"""))
            f.server.enqueue(ApiTestFixture.json(ApiTestFixture.envelope("""{"id":"$OtherId","status":"dismissed"}""")))
            f.server.enqueue(ApiTestFixture.json("", 204))
            assertEquals("evidence", f.manage.reports(GroupId).single().targetType)
            f.manage.resolveReport(OtherId, "dismiss")
            f.manage.removeContent(GroupId, "evidence", ContractId)
            f.server.takeRequest().route("GET", "/api/v1/groups/$GroupId/reports")
            f.server.takeRequest().route("POST", "/api/v1/reports/$OtherId/resolve")
            f.server.takeRequest().route("DELETE", "/api/v1/groups/$GroupId/content/evidence/$ContractId")
        }
    }
}
