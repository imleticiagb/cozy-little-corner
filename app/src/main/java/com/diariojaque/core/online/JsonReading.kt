package com.diariojaque.core.online

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** Leitura tolerante de JSON dos serviços de música: campos ausentes viram `null`. */
internal fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject

internal fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

internal fun JsonObject.list(key: String): List<JsonObject> = when (val v: JsonElement? = this[key]) {
    is JsonArray -> v.mapNotNull { it as? JsonObject }
    is JsonObject -> listOf(v)
    else -> emptyList()
}

/** Identificação pedida pelo MusicBrainz; sem dados pessoais (ADR 0013). */
internal const val USER_AGENT = "cozy-little-corner/1.0 ( personal Android app, not distributed )"
