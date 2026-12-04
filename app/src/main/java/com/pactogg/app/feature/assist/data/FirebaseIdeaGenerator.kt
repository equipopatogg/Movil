package com.pactogg.app.feature.assist.data

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.pactogg.app.BuildConfig
import com.pactogg.app.feature.assist.domain.AiIdea
import com.pactogg.app.feature.assist.domain.AssistUnavailable
import com.pactogg.app.feature.assist.domain.ChallengeIdeaGenerator
import com.pactogg.app.feature.assist.domain.IdeaPrompt
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.withTimeoutOrNull

/**
 * PL-14 (IA generativa): Gemini desde la app con Firebase AI Logic (Gemini Developer API, plan sin costo).
 * No hay llave en el código: Firebase usa la configuración pública de `google-services.json`.
 * Sin esa configuración (por ejemplo en CI) la función queda como "no disponible".
 */
class FirebaseIdeaGenerator @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ChallengeIdeaGenerator {
    override suspend fun ideas(game: String): List<AiIdea> {
        if (FirebaseApp.getApps(context).isEmpty()) throw AssistUnavailable("Firebase no configurado")
        val text = geminiResponse {
            // Gemini 3 "piensa" antes de contestar: con 20 s a veces se cortaba y quedaba la respuesta vacía.
            val response = withTimeoutOrNull(TimeoutMillis) {
                Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(BuildConfig.GEMINI_MODEL, generationConfig = jsonIdeas)
                    .generateContent(IdeaPrompt.build(game))
            } ?: throw AssistUnavailable("Gemini tardó más de ${TimeoutMillis / 1000} s en responder")
            response.text ?: throw AssistUnavailable("Gemini no devolvió texto (fin: " +
                "${response.candidates.firstOrNull()?.finishReason}, bloqueo: ${response.promptFeedback?.blockReason})")
        }
        return IdeaPrompt.parse(text.orEmpty()).ifEmpty {
            // Lo que contestó el modelo (solo texto sobre el juego) para ver en pantalla y en Logcat por qué no sirvió.
            val sample = text?.replace(Regex("\\s+"), " ")?.take(SampleChars)
            Log.w(LogTag, "Gemini sin ideas válidas: ${sample ?: "respuesta vacía"}")
            throw AssistUnavailable("Sin ideas válidas (respuesta: ${sample ?: "vacía"})")
        }
    }

    internal companion object {
        private const val TimeoutMillis = 60_000L
        private const val SampleChars = 160
        private const val LogTag = "PactoGG-IA"

        /** Pide JSON con esquema fijo: el modelo ya no puede envolverlo en texto ni cambiar las llaves. */
        private val jsonIdeas = generationConfig {
            responseMimeType = "application/json"
            responseSchema = Schema.array(
                Schema.obj(mapOf("titulo" to Schema.string(), "reto" to Schema.string())),
            )
        }

        internal suspend fun geminiResponse(call: suspend () -> String?): String? = try {
            call()
        } catch (error: FirebaseAIException) {
            Log.w(LogTag, "Gemini respondió con error", error)
            throw AssistUnavailable("Gemini respondió con error", error)
        } catch (error: IOException) {
            throw AssistUnavailable("Sin conexión con Gemini", error)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: IllegalStateException) {
            throw AssistUnavailable("Firebase AI Logic no está listo", error)
        }
    }
}
