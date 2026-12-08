package com.pactogg.app.feature.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

/** PL-15: botones reales de la app que el recorrido resalta, en el orden en que se explican. */
enum class TourTarget { GROUP, NEW_PACT, VOICE, RANKING, BOARD, JURY, BELL, PROFILE, EXPLORE, TOURNAMENTS, GROUPS }

/**
 * Dónde quedó dibujado cada botón marcado con [tourTarget] y cómo llevarlo a la vista si está más abajo.
 * Solo guarda posiciones en pantalla; nada de la cuenta ni del grupo.
 */
@OptIn(ExperimentalFoundationApi::class)
object TourTargets {
    internal val bounds = mutableStateMapOf<TourTarget, Rect>()
    internal val requesters = TourTarget.entries.associateWith { BringIntoViewRequester() }

    /** Posición visible del botón, o null si no está en pantalla (por ejemplo, el tablero sin grupo). */
    fun visible(target: TourTarget): Rect? = bounds[target]?.takeIf { it.width >= 1f && it.height >= 1f }
}

/** Marca un botón para que el tutorial pueda señalarlo con la flecha. */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.tourTarget(target: TourTarget): Modifier =
    bringIntoViewRequester(TourTargets.requesters.getValue(target))
        .onGloballyPositioned { TourTargets.bounds[target] = it.boundsInRoot() }
