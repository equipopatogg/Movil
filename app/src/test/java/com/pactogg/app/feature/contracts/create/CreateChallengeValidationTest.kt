package com.pactogg.app.feature.contracts.create

import com.pactogg.app.feature.connected.domain.ChallengeDraft
import com.pactogg.app.feature.connected.domain.InputRules
import com.pactogg.app.testing.UnitChecks
import com.pactogg.app.testing.shared.GroupFixture
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.experimental.categories.Category

/** CON-01: explicit operation cases; shared helpers only prepare test infrastructure/data. */
@Category(UnitChecks::class)
class CreateChallengeValidationTest {
    @Test fun CON_01_rejectsPastDeadlineAndMonetaryReward() = runBlocking {
        assertFalse(InputRules.challenge(GroupFixture, ChallengeDraft("Halo", "Win", "Choose game", "2000-01-01T00:00:00Z", 25), 1000L*1000*1000*1000))
        assertFalse(InputRules.challenge(GroupFixture, ChallengeDraft("Halo", "Win", "100 USD", "2099-11-10T23:59:00Z", 25), 1000))
    }

    @Test fun CON_01_saysExactlyWhatIsMissing() {
        val ok = ChallengeDraft("Halo", "Ganar 3 partidas", "Invita las pizzas", "2099-11-10T23:59:00Z", 25)
        assertNull(InputRules.challengeProblem(GroupFixture, ok, 1000))
        assertTrue(InputRules.challengeProblem(GroupFixture, ok.copy(reward = "no"), 1000)!!.contains("recompensa"))
        assertTrue(InputRules.challengeProblem(GroupFixture, ok.copy(bond = null), 1000)!!.contains("fianza"))
        assertTrue(InputRules.challengeProblem(GroupFixture, ok.copy(deadline = ""), 1000)!!.contains("fecha"))
        assertTrue(InputRules.challengeProblem(GroupFixture, ok.copy(deadline = "2000-01-01T00:00:00Z"),
            1000L * 1000 * 1000 * 1000)!!.contains("ya pasó"))
        assertTrue(InputRules.challengeProblem(GroupFixture, ok.copy(reward = "100 pesos"), 1000)!!.contains("dinero"))
    }
}
