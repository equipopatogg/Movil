@file:Suppress("TooManyFunctions")

package com.pactogg.app.feature.manage.data

import com.pactogg.app.core.network.ApiFailure
import com.pactogg.app.feature.manage.domain.GroupSettingsInfo
import com.pactogg.app.feature.manage.domain.PointsMovement
import com.pactogg.app.feature.manage.domain.PushPreferences
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

// ---------------------------------------------------------------- Lectura tolerante del JSON

private fun invalid(): Nothing = throw ApiFailure(0, "INVALID_RESPONSE")

internal fun JsonElement.obj(): JsonObject = this as? JsonObject ?: invalid()

internal fun JsonElement.rows(): List<JsonObject> =
    (this as? JsonArray)?.map { it as? JsonObject ?: invalid() } ?: invalid()

internal fun JsonObject.child(key: String): JsonObject = this[key] as? JsonObject ?: JsonObject(emptyMap())

internal fun JsonObject.array(key: String): List<JsonObject> =
    (this[key] as? JsonArray)?.map { it as? JsonObject ?: invalid() } ?: emptyList()

internal fun JsonObject.optional(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

internal fun JsonObject.text(key: String): String = optional(key).orEmpty()

internal fun JsonObject.nullableNumber(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull

internal fun JsonObject.number(key: String): Int = nullableNumber(key) ?: 0

private fun JsonObject.flag(key: String): Boolean = (this[key] as? JsonPrimitive)?.booleanOrNull ?: true

internal fun JsonObject.preferences() = PushPreferences(flag("retos"), flag("votos"), flag("torneos"),
    flag("compromisos"))

internal fun JsonObject.groupInfo() = GroupSettingsInfo(text("name"), text("invite_code"),
    (this["invite_active"] as? JsonPrimitive)?.booleanOrNull ?: true, child("settings").number("jurors"),
    text("owner_id"))

internal fun JsonObject.movement() = PointsMovement(text("id"), text("type"), number("amount"),
    number("balance_after"), text("ref_type"), text("created_at"))
