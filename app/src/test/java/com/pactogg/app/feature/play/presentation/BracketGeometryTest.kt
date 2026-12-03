package com.pactogg.app.feature.play.presentation

import com.pactogg.app.feature.play.domain.PlayMatch
import com.pactogg.app.feature.play.domain.TournamentDetail
import com.pactogg.app.testing.UnitChecks
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.experimental.categories.Category

/** MAT-01 (PL-04 RF3): el cuadro dibuja cada partida a la mitad de las dos que la alimentan. */
@Category(UnitChecks::class)
class BracketGeometryTest {
    private fun match(round: Int, position: Int) = PlayMatch("m$round$position", "t", round, position, null, null,
        null, null, null, "pending", null, null, null, null, null)

    private fun tournament(size: Int, rounds: Int = 0): TournamentDetail {
        val matches = generateSequence(size / 2) { it / 2 }.takeWhile { it >= 1 }
            .flatMapIndexed { index, count -> (0 until count).map { match(index + 1, it) } }.toList()
        return TournamentDetail("t", "g", "o", "Valorant", "single_elimination", size, 0, 0, "", emptyList(),
            emptyList(), "in_progress", null, null, null, rounds, matches)
    }

    @Test fun MAT_01_eachMatchSitsBetweenItsTwoFeeders() {
        for (round in 1..3) {
            for (position in 0 until (8 shr round)) {
                val first = BracketGeometry.centerSlots(round, position * 2)
                val second = BracketGeometry.centerSlots(round, position * 2 + 1)
                assertEquals((first + second) / 2, BracketGeometry.centerSlots(round + 1, position), 0.0001f)
            }
        }
    }

    @Test fun MAT_01_roundsAndFirstRoundComeFromTheMatches() {
        val sixteen = tournament(16)
        assertEquals(4, BracketGeometry.rounds(sixteen))
        assertEquals(8, BracketGeometry.firstRound(sixteen))
        assertEquals(2, BracketGeometry.rounds(tournament(4, rounds = 2)))
        assertEquals(1, BracketGeometry.firstRound(tournament(2)))
    }

    @Test fun MAT_01_roundNamesCountFromTheFinal() {
        assertEquals("Final", roundName(4, 4))
        assertEquals("Semifinales", roundName(3, 4))
        assertEquals("Cuartos de final", roundName(2, 4))
        assertEquals("Octavos de final", roundName(1, 4))
        assertEquals("Final", roundName(1, 1))
    }
}
