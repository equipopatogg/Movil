package com.pactogg.app.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.ui.theme.PactoCyan
import com.pactogg.app.ui.theme.PactoOrange

private val HolePadding = 6.dp
private val ArrowLength = 26.dp
private val CardGap = 34.dp

/**
 * PL-15: recorrido encima de la app real. Oscurece la pantalla, deja ver solo el botón del paso con un
 * borde que late, una flecha lo señala y la tarjeta explica para qué sirve. Mientras está abierto los
 * toques no llegan a la app.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TutorialOverlay(model: TutorialViewModel) {
    val pager by model.pager.collectAsStateWithLifecycle()
    val step = TutorialSteps.all[pager.index]
    BackHandler { if (pager.isFirst) model.finish() else model.back() }
    LaunchedEffect(step.target) { step.target?.let { TourTargets.requesters.getValue(it).bringIntoView() } }
    var origin by remember { mutableStateOf(Offset.Zero) }
    var height by remember { mutableFloatStateOf(0f) }
    val padding = with(LocalDensity.current) { HolePadding.toPx() }
    val hole = step.target?.let(TourTargets::visible)?.translate(-origin)?.inflate(padding)
    val below = hole != null && hole.center.y < height / 2
    val pulse by rememberInfiniteTransition(label = "tour").animateFloat(0f, 1f,
        infiniteRepeatable(tween(durationMillis = 900), RepeatMode.Reverse), label = "pulse")
    Box(Modifier.fillMaxSize().testTag("tutorial")
        .onGloballyPositioned { origin = it.positionInRoot(); height = it.size.height.toFloat() }
        .pointerInput(Unit) { detectTapGestures { } }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color.Black.copy(alpha = 0.8f))
            if (hole != null) spotlight(hole, pulse, below)
        }
        TourCard(step, pager, model, hole, below, height)
    }
}

/** Hueco transparente sobre el botón, borde naranja que late y flecha entre la tarjeta y el botón. */
private fun DrawScope.spotlight(hole: Rect, pulse: Float, below: Boolean) {
    val radius = CornerRadius(14.dp.toPx())
    drawRoundRect(Color.Black, hole.topLeft, hole.size, radius, blendMode = BlendMode.Clear)
    val grow = 4.dp.toPx() * pulse
    drawRoundRect(PactoOrange, hole.topLeft - Offset(grow, grow), Size(hole.width + grow * 2, hole.height + grow * 2),
        radius, style = Stroke(width = 3.dp.toPx()))
    val x = hole.center.x.coerceIn(24.dp.toPx(), size.width - 24.dp.toPx())
    val tip = if (below) hole.bottom + 8.dp.toPx() else hole.top - 8.dp.toPx()
    val tail = if (below) tip + ArrowLength.toPx() else tip - ArrowLength.toPx()
    drawLine(PactoOrange, Offset(x, tail), Offset(x, tip), strokeWidth = 4.dp.toPx())
    val head = 9.dp.toPx() * if (below) 1 else -1
    drawPath(Path().apply {
        moveTo(x, tip)
        lineTo(x - 9.dp.toPx(), tip + head)
        lineTo(x + 9.dp.toPx(), tip + head)
        close()
    }, PactoOrange)
}

/** La tarjeta va debajo del botón si está arriba en la pantalla y encima si está abajo; sin botón, al centro. */
@Composable
private fun BoxScope.TourCard(step: TutorialStep, pager: TutorialPager, model: TutorialViewModel, hole: Rect?,
    below: Boolean, height: Float) {
    val density = LocalDensity.current
    fun dp(px: Float): Dp = with(density) { px.toDp() }
    val place = when {
        hole == null -> Modifier.align(Alignment.Center)
        below -> Modifier.align(Alignment.TopCenter).padding(top = dp(hole.bottom) + CardGap)
        else -> Modifier.align(Alignment.BottomCenter).padding(bottom = dp(height - hole.top) + CardGap)
    }
    Box(place.padding(horizontal = 18.dp).widthIn(max = 460.dp).fillMaxWidth()) {
        MakeCard(accent = PactoOrange) {
            Kicker("Cómo usar PactoGG · ${pager.index + 1} de ${pager.total}", PactoCyan)
            Text(step.title, style = MaterialTheme.typography.titleLarge)
            Text(step.body, style = MaterialTheme.typography.bodyMedium)
            if (hole == null && step.target != null) Kicker("Dónde está: ${step.where}")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = model::finish) { Text("Saltar") }
                Box(Modifier.weight(1f))
                if (!pager.isFirst) TextButton(onClick = model::back) { Text("Atrás") }
            }
            MakeButton(if (pager.isLast) "¡Listo, a jugar!" else "Siguiente",
                onClick = if (pager.isLast) model::finish else model::next)
        }
    }
}
