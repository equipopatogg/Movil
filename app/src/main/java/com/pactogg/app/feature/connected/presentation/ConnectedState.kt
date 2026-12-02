package com.pactogg.app.feature.connected.presentation

import com.pactogg.app.feature.play.presentation.PlayState
import com.pactogg.app.feature.auth.domain.Account
import com.pactogg.app.feature.auth.presentation.AccessState
import com.pactogg.app.feature.connected.domain.Challenge
import com.pactogg.app.feature.connected.domain.ChallengeDraft
import com.pactogg.app.feature.connected.domain.Evidence
import com.pactogg.app.feature.connected.domain.Group
import com.pactogg.app.feature.connected.domain.Tournament

enum class ConnectedRoute {
    HOME, GROUPS, MEMBERS, BOARD, CREATE, CONTRACT, EVIDENCE, TOURNAMENTS, PROFILE,
    // Specs PL-01, PL-02, PL-03, PL-04 y PL-05 (2026-11-14).
    JURY, VOTE, NOTIFICATIONS, STANDINGS, TOURNAMENT_NEW, TOURNAMENT_PLAY, MATCH, VOICE,
    // Spec PL-06: Explorar abre el catálogo local de ideas.
    EXPLORE,
    // Spec PL-16: gestión de cuenta, grupo, reto y torneo con los endpoints que faltaban.
    MANAGE,
}

data class FailureDiagnostic(val status: Int, val code: String, val requestId: String?)

data class ConnectedState(
    val social: SocialState = SocialState(),
    val restoring: Boolean = true,
    val account: Account? = null,
    val access: AccessState = AccessState(),
    val route: ConnectedRoute = ConnectedRoute.HOME,
    val busy: Boolean = false,
    val error: String? = null,
    val diagnostic: FailureDiagnostic? = null,
    val notice: String? = null,
    val groupName: String = "",
    val group: Group? = null,
    val draft: ChallengeDraft = ChallengeDraft(),
    val deadlineLocal: String = "",
    val reviewing: Boolean = false,
    val contract: Challenge? = null,
    val contractStateStale: Boolean = false,
    val link: String = "",
    val evidence: Evidence? = null,
    val evidenceItems: List<Evidence> = emptyList(),
    val evidenceLoaded: Boolean = false,
    val evidenceUnavailable: Boolean = false,
    val evidenceBlockedId: String? = null,
    val selectedPhoto: com.pactogg.app.feature.connected.data.PreparedPhoto? = null,
    val tournaments: List<Tournament> = emptyList(),
    val tournamentsLoaded: Boolean = false,
    val status: String? = null,
    val gameFilter: String = "",
    val nextCursor: String? = null,
    val hasMore: Boolean = false,
    val selectedTournament: Tournament? = null,
    val play: PlayState = PlayState(),
    /** Qué abre la pantalla de gestión (nombre de `ManageSection`). */
    val manageSection: String = "ACCOUNT",
)
