package com.pactogg.app.feature.assist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pactogg.app.feature.assist.domain.AiIdea
import com.pactogg.app.feature.assist.domain.AssistUnavailable
import com.pactogg.app.feature.assist.domain.ChallengeIdeaGenerator
import com.pactogg.app.feature.assist.domain.IdeaPrompt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiIdeasState(
    val game: String = "",
    val ideas: List<AiIdea> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val used: Int = 0,
    /** Motivo técnico corto cuando la IA falla (sin datos de la cuenta), para saber qué configurar. */
    val detail: String? = null,
)

/** "Ideas con IA" de Explorar (PL-14). Máximo [MaxPerSession] consultas por sesión para cuidar la cuota gratis. */
@HiltViewModel
class AiIdeasViewModel @Inject constructor(private val generator: ChallengeIdeaGenerator) : ViewModel() {
    private val mutable = MutableStateFlow(AiIdeasState())
    val state = mutable.asStateFlow()

    private var request: kotlinx.coroutines.Job? = null
    private var generation = 0L

    fun leave() {
        generation++
        request?.cancel()
        mutable.value = AiIdeasState(used = mutable.value.used)
    }

    fun game(value: String) {
        val next = value.take(IdeaPrompt.MaxGame)
        if (next == mutable.value.game) return
        generation++
        request?.cancel()
        mutable.update { it.copy(game = next, ideas = emptyList(), loading = false, error = null, detail = null) }
    }

    fun generate() {
        val current = mutable.value
        if (current.loading) return
        val game = IdeaPrompt.cleanGame(current.game)
        when {
            game == null -> mutable.update { it.copy(error = InvalidGame) }
            current.used >= MaxPerSession -> mutable.update { it.copy(error = TooMany) }
            else -> {
                mutable.update { it.copy(loading = true, error = null, detail = null, ideas = emptyList(),
                    used = it.used + 1) }
                val ticket = generation
                request = viewModelScope.launch {
                    val result = try {
                        Result.success(generator.ideas(game))
                    } catch (error: AssistUnavailable) {
                        Result.failure(error)
                    }
                    if (ticket != generation) return@launch
                    mutable.update {
                        it.copy(loading = false, ideas = result.getOrDefault(emptyList()),
                            error = if (result.isFailure) Unavailable else null,
                            detail = result.exceptionOrNull()?.let(::reason))
                    }
                }
            }
        }
    }

    companion object {
        /** Motivo y causa del SDK (p. ej. "API no habilitada" o "API key not valid"), recortado. */
        internal fun reason(error: Throwable): String {
            val cause = error.cause?.let { "${it::class.simpleName}: ${it.message.orEmpty()}" }
            return listOfNotNull(error.message, cause).joinToString(" · ").take(MaxReason)
        }

        private const val MaxReason = 220
        const val MaxPerSession = 5
        const val InvalidGame = "Escribe solo el nombre del juego (letras y números)."
        const val TooMany = "Ya pediste varias ideas. Usa una o vuelve más tarde."
        const val Unavailable = "La IA no está disponible ahora. Usa las ideas de abajo."
    }
}
