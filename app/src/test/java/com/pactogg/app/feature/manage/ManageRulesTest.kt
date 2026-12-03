package com.pactogg.app.feature.manage

import com.pactogg.app.feature.manage.presentation.ManageState
import com.pactogg.app.feature.manage.presentation.visibleGroup
import com.pactogg.app.feature.manage.domain.Membership

import com.pactogg.app.feature.connected.presentation.ConnectedRoute
import com.pactogg.app.feature.manage.domain.ContractEdit
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.feature.manage.presentation.ManageSection
import com.pactogg.app.feature.manage.presentation.manageReturn
import com.pactogg.app.feature.manage.presentation.weekFromNow
import com.pactogg.app.testing.UnitChecks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** PL-16: reglas locales de la gestión, iguales a las de la API. */
@Category(UnitChecks::class)
class ManageRulesTest {
    @Test fun consentVersionOutsideContractNeverReachesNetwork() = kotlinx.coroutines.runBlocking {
        com.pactogg.app.testing.shared.ApiTestFixture().use { f ->
            for (version in listOf("", "x".repeat(21))) {
                assertTrue(runCatching { f.manage.acceptConsent(version) }.exceptionOrNull() is IllegalArgumentException)
            }
            assertEquals(0, f.server.requestCount)
        }
    }
    @Test fun PL_16_oldAdminCannotPopulateFailedOrMemberGroup() {
        val admin = ManageState(loadedGroupId = "A", membership = Membership("admin", 90))
        val member = ManageState(loadedGroupId = "B", membership = Membership("member", 12))
        assertTrue(admin.visibleGroup("A").membership?.role == "admin")
        assertTrue(admin.copy(error = "sin red").visibleGroup("B").membership == null)
        assertTrue(member.visibleGroup("B").membership == Membership("member", 12))
        assertTrue(admin.visibleGroup("B") == ManageState())
    }
    private val edit = ContractEdit("Halo", "Ganar dos partidas", "Tacos al pastor", 25)

    @Test fun PL_16_contractEditFollowsTheApiLimits() {
        assertTrue(ManageRules.contract(edit))
        assertFalse(ManageRules.contract(edit.copy(game = " ")))
        assertFalse(ManageRules.contract(edit.copy(condition = "x".repeat(281))))
        assertFalse(ManageRules.contract(edit.copy(reward = "ab")))
        assertFalse(ManageRules.contract(edit.copy(bond = -1)))
    }

    @Test fun PL_16_groupNameReasonAndPasswordLengths() {
        assertTrue(ManageRules.groupName("Escuadra"))
        assertFalse(ManageRules.groupName(" x "))
        assertFalse(ManageRules.groupName("x".repeat(41)))
        assertTrue(ManageRules.reason("Rompió las reglas"))
        assertFalse(ManageRules.reason("no"))
        assertTrue(ManageRules.password("frase larga de doce"))
        assertFalse(ManageRules.password("corta"))
    }

    @Test fun PL_16_onlyKnownValuesAreAccepted() {
        assertEquals(setOf("admin", "member"), ManageRules.Roles)
        assertEquals(setOf("dismiss", "remove_content"), ManageRules.ReportActions)
        assertEquals(setOf(4, 8, 16), ManageRules.TournamentSizes)
        assertTrue("a".repeat(24).matches(ManageRules.IdPattern))
        assertFalse("../../admin".matches(ManageRules.IdPattern))
    }

    @Test fun PL_16_repeatedContractDeadlineIsOneWeekInUtc() {
        assertEquals("1970-01-08T00:00:00Z", weekFromNow(0))
    }

    @Test fun PL_16_backReturnsToWhatWasManaged() {
        assertEquals(ConnectedRoute.PROFILE, manageReturn(ManageSection.ACCOUNT.name))
        assertEquals(ConnectedRoute.MEMBERS, manageReturn(ManageSection.GROUP.name))
        assertEquals(ConnectedRoute.CONTRACT, manageReturn(ManageSection.CONTRACT.name))
        assertEquals(ConnectedRoute.TOURNAMENT_PLAY, manageReturn(ManageSection.TOURNAMENT.name))
        assertEquals(ConnectedRoute.PROFILE, manageReturn("desconocido"))
    }
}
