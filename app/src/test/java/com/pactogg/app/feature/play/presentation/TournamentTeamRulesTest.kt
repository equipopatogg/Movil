package com.pactogg.app.feature.play.presentation

import com.pactogg.app.feature.connected.domain.Member
import com.pactogg.app.testing.UnitChecks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.experimental.categories.Category

/** PL-04 con 010-R5b: el torneo pide jugadores por equipo y exactamente ese número de elegidos. */
@Category(UnitChecks::class)
class TournamentTeamRulesTest {
    private val group = "222222222222222222222222"
    private val members = listOf(Member("a", "ana", "", "admin", 100, ""), Member("b", "beto", "", "member", 100, ""))
    private val form = TournamentForm(game = "Mortal Kombat", maxGroups = "4", entryPoints = "0",
        date = "2099-11-10 18:00", teamSize = "1")

    @Test fun PL_04_oneVersusOneNeedsExactlyOnePlayer() {
        val none = tournamentDraft(form, TeamPicker(group, members), group)
        assertNull(none.first); assertEquals("Es uno contra uno: elige 1 jugador de tu grupo.", none.second)

        val two = tournamentDraft(form, TeamPicker(group, members, listOf("a", "b")), group)
        assertNull(two.first)

        val one = tournamentDraft(form, TeamPicker(group, members, listOf("b")), group)
        assertNotNull(one.first); assertEquals(1, one.first?.teamSize); assertEquals(listOf("b"), one.first?.players)
    }

    @Test fun PL_04_teamSizeIsRequiredBetween1And20() {
        assertNull(tournamentDraft(form.copy(teamSize = ""), TeamPicker(group, members, listOf("a")), group).first)
        assertNull(tournamentDraft(form.copy(teamSize = "21"), TeamPicker(group, members, listOf("a")), group).first)
        assertNull(tournamentDraft(form.copy(teamSize = "0"), TeamPicker(group, members), group).first)
    }

    @Test fun PL_04_teamFromAnotherGroupIsNotAccepted() {
        val draft = tournamentDraft(form, TeamPicker("333333333333333333333333", members, listOf("a")), group)
        assertNull(draft.first)
    }

    @Test fun PL_04_teamMessagesSayHowManyToPick() {
        assertEquals("Elige exactamente 5 jugadores de tu grupo.", teamMessage(5))
    }
}
