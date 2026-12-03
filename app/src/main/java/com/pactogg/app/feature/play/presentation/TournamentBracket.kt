package com.pactogg.app.feature.play.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pactogg.app.feature.play.domain.PlayMatch
import com.pactogg.app.feature.play.domain.TournamentDetail
import com.pactogg.app.ui.theme.PactoBorder
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoMuted
import com.pactogg.app.ui.theme.PactoOrange
import com.pactogg.app.ui.theme.PactoRaised
import com.pactogg.app.ui.theme.PactoSurface
import com.pactogg.app.ui.theme.PactoText
import com.pactogg.app.ui.theme.PactoViolet

/** Cuadro con columnas por ronda y líneas que unen cada partida con la siguiente. */
@Composable
internal fun TournamentBracket(tournament: TournamentDetail, onOpen: (PlayMatch) -> Unit) {
    val rounds = BracketGeometry.rounds(tournament)
    val height = BracketGeometry.slot() * BracketGeometry.firstRound(tournament)
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        Row(horizontalArrangement = Arrangement.spacedBy(BracketGeometry.Branch)) {
            for (round in 1..rounds) {
                Text(roundName(round, rounds), color = if (round == rounds) PactoOrange else PactoCyan,
                    style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(BracketGeometry.CardWidth))
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.size(BracketGeometry.width(rounds), height)) {
            BracketBranches(tournament, rounds)
            tournament.matches.forEach { match ->
                val top = BracketGeometry.slot() * BracketGeometry.centerSlots(match.round, match.position) -
                    BracketGeometry.CardHeight / 2
                Box(Modifier.offset(BracketGeometry.columnX(match.round), top)) {
                    BracketCard(tournament, match, match.round == rounds) { onOpen(match) }
                }
            }
        }
    }
}

/** Las ramitas: de cada partida sale una línea a la derecha que se une con su pareja y entra a la siguiente. */
@Composable
private fun BracketBranches(tournament: TournamentDetail, rounds: Int) {
    Canvas(Modifier.fillMaxSize()) {
        val slot = BracketGeometry.slot().toPx()
        val card = BracketGeometry.CardWidth.toPx()
        val branch = BracketGeometry.Branch.toPx()
        val stroke = 2.dp.toPx()
        tournament.matches.filter { it.round < rounds }.forEach { match ->
            val startX = BracketGeometry.columnX(match.round).toPx() + card
            val startY = slot * BracketGeometry.centerSlots(match.round, match.position)
            val endY = slot * BracketGeometry.centerSlots(match.round + 1, match.position / 2)
            val midX = startX + branch / 2
            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(midX, startY)
                lineTo(midX, endY)
                lineTo(startX + branch, endY)
            }
            val color = if (match.winner != null) PactoCyan else PactoBorder
            drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (match.winner != null) drawCircle(PactoCyan, stroke * 1.6f, Offset(startX, startY))
        }
    }
}

@Composable
private fun BracketCard(tournament: TournamentDetail, match: PlayMatch, isFinal: Boolean, onClick: () -> Unit) {
    val accent = matchAccent(match.status, isFinal)
    Surface(shape = RoundedCornerShape(10.dp), color = PactoSurface, border = BorderStroke(1.dp, accent),
        modifier = Modifier.size(BracketGeometry.CardWidth, BracketGeometry.CardHeight).clickable(onClick = onClick)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (isFinal) "FINAL" else "PARTIDA ${match.position + 1}", color = PactoMuted,
                    style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                Text(matchLabel(match.status), color = accent, style = MaterialTheme.typography.labelSmall)
            }
            BracketTeam(tournament, match.p1, match.p1Score, match)
            if (match.status == "bye") {
                Text("Pasa directo", color = PactoMuted, style = MaterialTheme.typography.bodySmall)
            } else {
                BracketTeam(tournament, match.p2, match.p2Score, match)
            }
        }
    }
}

@Composable
private fun BracketTeam(tournament: TournamentDetail, groupId: String?, score: Int?, match: PlayMatch) {
    val won = groupId != null && groupId == match.winner
    val faded = groupId == null || (match.winner != null && !won)
    val highlight = if (won) Modifier.background(PactoRaised, RoundedCornerShape(6.dp)) else Modifier
    Row(Modifier.fillMaxWidth().then(highlight), verticalAlignment = Alignment.CenterVertically) {
        Text(tournament.groupName(groupId), maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (faded) PactoMuted else PactoText,
            fontWeight = if (won) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(start = 4.dp))
        Text(score?.toString() ?: if (won) "✓" else "", color = if (won) PactoOrange else PactoMuted,
            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 4.dp))
    }
}

private fun matchAccent(status: String, isFinal: Boolean): Color = when (status) {
    "reported", "disputed" -> PactoOrange
    "confirmed", "bye" -> if (isFinal) PactoOrange else PactoViolet
    "cancelled" -> PactoBorder
    else -> if (isFinal) PactoOrange else PactoBorder
}

private fun matchLabel(status: String): String = when (status) {
    "pending" -> "Por jugar"
    "reported" -> "Por confirmar"
    "disputed" -> "En disputa"
    "confirmed" -> "Terminada"
    "bye" -> "Libre"
    "cancelled" -> "Cancelada"
    else -> status
}

internal fun roundName(round: Int, rounds: Int): String = when (rounds - round) {
    0 -> "Final"
    1 -> "Semifinales"
    2 -> "Cuartos de final"
    3 -> "Octavos de final"
    else -> "Ronda $round"
}
