package com.altcraft.kmp.core

import kotlinx.serialization.json.*

/**
 * Small JSON bridge used to exchange untyped payloads with the native SDKs.
 *
 * Kotlin maps and lists are converted to JSON elements recursively. Decoding
 * returns Kotlin primitives, maps and lists so callers can inspect arbitrary
 * native responses without defining a serializer for every endpoint.
 */
object JsonCodec {
    /** Encodes any supported Kotlin value to a JSON string. */
    fun encode(value: Any?): String =
        Json.encodeToString(JsonElement.serializer(), value.toJsonElement())

    /** Encodes a nullable map, returning `null` for a `null` map. */
    fun encodeMap(value: Map<String, Any?>?): String? =
        value?.let(::encode)

    /**
     * Decodes a JSON object into Kotlin values.
     *
     * Returns `null` for blank input, invalid JSON or JSON whose root is not an
     * object. This keeps native error payloads from crashing the KMP layer.
     */
    fun decodeObjectOrNull(json: String?): Map<String, Any?>? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            Json.parseToJsonElement(json).toKotlin() as? Map<String, Any?>
        }.getOrNull()
    }
}

/** Recursively converts Kotlin values into serializable JSON elements. */
private fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is String -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    is Map<*, *> -> buildJsonObject {
        for ((key, value) in this@toJsonElement) {
            put(key.toString(), value.toJsonElement())
        }
    }
    is Iterable<*> -> buildJsonArray {
        for (value in this@toJsonElement) add(value.toJsonElement())
    }
    is Array<*> -> buildJsonArray {
        for (value in this@toJsonElement) add(value.toJsonElement())
    }
    else -> JsonPrimitive(toString())
}

/**
 * Converts JSON back to Kotlin values while preserving numbers as [Long] or
 * [Double] when possible.
 */
private fun JsonElement.toKotlin(): Any? = when (this) {
    is JsonNull -> null
    is JsonPrimitive -> when {
        isString -> content
        booleanOrNull != null -> booleanOrNull
        longOrNull != null -> longOrNull
        doubleOrNull != null -> doubleOrNull
        else -> content
    }
    is JsonObject -> entries.associate { (key, value) -> key to value.toKotlin() }
    is JsonArray -> map { it.toKotlin() }
}
