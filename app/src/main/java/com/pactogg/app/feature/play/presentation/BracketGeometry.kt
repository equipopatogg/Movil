package com.pactogg.app.feature.play.presentation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pactogg.app.feature.play.domain.TournamentDetail

/**
 * Geometría del cuadro de eliminación directa (PL-04 RF3). Cada partida de la ronda r queda centrada entre las dos
 * partidas de la ronda r-1 que la alimentan, así las "ramitas" se unen justo a la mitad.
 */
internal object BracketGeometry {
    val CardWidth = 176.dp
    val CardHeight = 88.dp
    val Gap = 14.dp
    val Branch = 32.dp

    /** Rondas del cuadro: la mayor ronda presente, o las que diga el servidor si son más. */
    fun rounds(tournament: TournamentDetail): Int =
        maxOf(tournament.rounds, tournament.matches.maxOfOrNull { it.round } ?: 0)

    /** Partidas de la primera ronda (la mitad del tamaño del cuadro). */
    fun firstRound(tournament: TournamentDetail): Int =
        maxOf(1, tournament.matches.count { it.round == 1 })

    /** Centro vertical de una partida, en múltiplos del alto de una ranura de la primera ronda. */
    fun centerSlots(round: Int, position: Int): Float = (1 shl (round - 1)) * (position + 0.5f)

    fun slot(): Dp = CardHeight + Gap

    fun columnX(round: Int): Dp = (CardWidth + Branch) * (round - 1)

    fun width(rounds: Int): Dp = CardWidth * rounds + Branch * (rounds - 1)
}
