package com.pactogg.app.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.max

private val Scrim = Color(0xE60B0E16)
private val Halo = Color.White.copy(alpha = 0.16f)
private val Muted = Color.White.copy(alpha = 0.7f)
private const val MoveMillis = 450

/**
 * PL-15: onboarding tipo "coach mark" encima de la app real. Oscurece la pantalla, abre un círculo de luz
 * sobre el botón del paso (se mueve animado de un botón al siguiente) y explica con texto al lado.
 * Tocar en cualquier parte avanza; "Saltar" arriba a la derecha lo cierra; Atrás del sistema regresa un paso.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TutorialOverlay(model: TutorialViewModel) {
    val pager by model.pager.collectAsStateWithLifecycle()
    val step = TutorialSteps.all[pager.index]
    BackHandler { if (pager.isFirst) model.finish() else model.back() }
    LaunchedEffect(step.target) { step.target?.let { TourTargets.requesters.getValue(it).bringIntoView() } }
    var origin by remember { mutableStateOf(Offset.Zero) }
    var width by remember { mutableFloatStateOf(0f) }
    var height by remember { mutableFloatStateOf(0f) }
    val extra = with(LocalDensity.current) { 14.dp.toPx() }
    val target = step.target?.let(TourTargets::visible)?.translate(-origin)
    val center by animateOffsetAsState(target?.center ?: Offset(width / 2, height / 2), tween(MoveMillis),
        label = "center")
    val radius by animateFloatAsState(target?.let { max(it.width, it.height) / 2 + extra } ?: 0f, tween(MoveMillis),
        label = "radius")
    val breath by rememberInfiniteTransition(label = "tour").animateFloat(0f, 1f,
        infiniteRepeatable(tween(durationMillis = 1100), RepeatMode.Reverse), label = "breath")
    Box(Modifier.fillMaxSize().testTag("tutorial")
        .onGloballyPositioned {
            origin = it.positionInRoot(); width = it.size.width.toFloat(); height = it.size.height.toFloat()
        }
        .pointerInput(pager.index) { detectTapGestures { if (pager.isLast) model.finish() else model.next() } }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Scrim)
            if (radius > 1f) {
                drawCircle(Halo, radius + 10.dp.toPx() + 8.dp.toPx() * breath, center)
                drawCircle(Color.Black, radius, center, blendMode = BlendMode.Clear)
            }
        }
        TextButton(onClick = model::finish, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
            Text("SALTAR", color = Color.White, fontWeight = FontWeight.Bold)
        }
        StepText(pager, target?.let { Rect(center, radius) }, width, height)
    }
}

/** Título y explicación en blanco, debajo del círculo si está arriba y encima si está abajo; sin botón, al centro. */
@Composable
private fun BoxScope.StepText(pager: TutorialPager, circle: Rect?, width: Float, height: Float) {
    val density = LocalDensity.current
    val gap = 22.dp
    val place = when {
        circle == null -> Modifier.align(Alignment.Center)
        circle.center.y < height / 2 ->
            Modifier.align(Alignment.TopCenter).padding(top = with(density) { circle.bottom.toDp() } + gap)
        else -> Modifier.align(Alignment.BottomCenter)
            .padding(bottom = with(density) { (height - circle.top).toDp() } + gap)
    }
    val align = when {
        circle == null -> TextAlign.Center
        circle.center.x < width / 3 -> TextAlign.Start
        circle.center.x > width * 2 / 3 -> TextAlign.End
        else -> TextAlign.Center
    }
    AnimatedContent(pager.index, place.fillMaxWidth().padding(horizontal = 28.dp),
        transitionSpec = { fadeIn(tween(MoveMillis)) togetherWith fadeOut(tween(MoveMillis / 2)) },
        label = "texto") { index ->
        val shown = TutorialSteps.all[index]
        val last = index == pager.total - 1
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(shown.title, Modifier.fillMaxWidth(), color = Color.White, textAlign = align,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(shown.body, Modifier.fillMaxWidth(), color = Color.White, textAlign = align,
                style = MaterialTheme.typography.bodyLarge)
            if (circle == null && shown.target != null) Text("Dónde está: ${shown.where}", Modifier.fillMaxWidth(),
                color = Muted, textAlign = align, style = MaterialTheme.typography.bodySmall)
            Text("${if (last) "Toca para empezar" else "Toca para continuar"} · ${index + 1} de ${pager.total}",
                Modifier.fillMaxWidth(), color = Muted, textAlign = align, style = MaterialTheme.typography.labelMedium)
        }
    }
}
