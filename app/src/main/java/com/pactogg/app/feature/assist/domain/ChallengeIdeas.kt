package com.pactogg.app.feature.assist.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Idea de reto generada por IA. Se copia al borrador; la persona la edita y el backend la modera al crear. */
data class AiIdea(val title: String, val condition: String)

/** Generador de ideas con IA generativa (PL-14). Lanza [AssistUnavailable] si el servicio no está listo. */
interface ChallengeIdeaGenerator {
    suspend fun ideas(game: String): List<AiIdea>
}

class AssistUnavailable(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Prompt y lectura de la respuesta del modelo, separados del SDK para probarlos sin red.
 * Al modelo solo se manda el nombre del juego (sin apodos, correos, grupo ni ubicación).
 */
object IdeaPrompt {
    const val MaxGame = 40
    const val MaxTitle = 60
    const val MaxCondition = 280
    const val MaxIdeas = 3
    private val AllowedGame = Regex("[\\p{L}\\p{N} :'&.+-]+")
    private val Money = Regex("(?i)(\\b(?:mxn|usd|eur(?:os?)?|pesos?|d[oó]lar(?:es)?|dinero|apuesta)\\b|[$€£¥])")
    private val Lenient = Json { ignoreUnknownKeys = true; isLenient = true }
    private val TitleKeys = listOf("titulo", "título", "title", "nombre")
    private val ChallengeKeys = listOf("reto", "condicion", "condición", "condition", "descripcion", "descripción")

    /** Nombre de juego limpio o null si trae caracteres que podrían usarse para cambiar las instrucciones. */
    fun cleanGame(raw: String): String? {
        val game = raw.trim().replace(Regex(" {2,}"), " ")
        return game.takeIf { it.length in 1..MaxGame && AllowedGame.matches(it) }
    }

    fun build(game: String): String = """
        Eres el asistente de PactoGG, una app de retos entre amigos gamers. Responde solo en español de México.
        Propón exactamente $MaxIdeas retos distintos para el videojuego "$game".
        Reglas: cada reto debe ser posible, medible y fácil de comprobar con una captura o un video;
        sin dinero, apuestas ni premios reales; sin contenido ofensivo, sexual, violento fuera del juego ni peligroso.
        Devuelve solo un arreglo JSON, sin texto extra, con esta forma:
        [{"titulo":"máximo $MaxTitle caracteres","reto":"qué hay que conseguir, máximo $MaxCondition caracteres"}]
    """.trimIndent()

    /**
     * Acepta lo que el modelo suele devolver: el arreglo pedido, el arreglo dentro de un objeto ({"retos":[...]}),
     * con texto o bloque ``` alrededor y llaves con o sin acento.
     */
    fun parse(text: String): List<AiIdea> {
        val rows = candidates(text).firstNotNullOfOrNull { body ->
            runCatching { Lenient.parseToJsonElement(body) }.getOrNull()?.let(::rowsOf)?.takeIf { it.isNotEmpty() }
        }.orEmpty()
        return rows.asSequence()
            .map { AiIdea(it.first.trim().take(MaxTitle), shorten(it.second.trim())) }
            .filter { it.title.isNotEmpty() && it.condition.length in 1..MaxCondition }
            .filterNot { Money.containsMatchIn(it.title) || Money.containsMatchIn(it.condition) }
            .distinctBy { it.condition.lowercase() }
            .take(MaxIdeas)
            .toList()
    }

    /** Un reto largo se recorta en la última palabra completa en lugar de descartarlo. */
    private fun shorten(text: String): String =
        if (text.length <= MaxCondition) text
        else text.take(MaxCondition - 1).substringBeforeLast(' ').trimEnd(',', ';', ' ') + "…"

    private fun candidates(text: String): List<String> {
        val start = text.indexOf('[')
        val end = text.lastIndexOf(']')
        val objectStart = text.indexOf('{')
        val objectEnd = text.lastIndexOf('}')
        return listOfNotNull(
            text.trim(),
            if (start in 0 until end) text.substring(start, end + 1) else null,
            if (objectStart in 0 until objectEnd) text.substring(objectStart, objectEnd + 1) else null,
        )
    }

    private fun rowsOf(element: JsonElement): List<Pair<String, String>> = when (element) {
        is JsonArray -> element.mapNotNull { (it as? JsonObject)?.let(::rowOf) }
        is JsonObject -> rowOf(element)?.let(::listOf)
            ?: element.values.firstNotNullOfOrNull { value -> (value as? JsonArray)?.let(::rowsOf) }.orEmpty()
        else -> emptyList()
    }

    private fun rowOf(item: JsonObject): Pair<String, String>? {
        val title = TitleKeys.firstNotNullOfOrNull { (item[it] as? JsonPrimitive)?.content }
        val challenge = ChallengeKeys.firstNotNullOfOrNull { (item[it] as? JsonPrimitive)?.content }
        return if (title != null && challenge != null) title to challenge else null
    }
}
