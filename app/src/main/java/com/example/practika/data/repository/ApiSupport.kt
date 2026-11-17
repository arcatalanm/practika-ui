package com.example.practika.data.repository

import com.example.practika.core.diagnostics.TechnicalLog
import com.google.gson.JsonObject
import retrofit2.HttpException
import com.example.practika.core.validation.UserMessageException

fun JsonObject.text(key: String, fallback: String = ""): String = get(key)?.takeUnless { it.isJsonNull }?.let { if (it.isJsonPrimitive) it.asString else fallback } ?: fallback
fun JsonObject.number(key: String): Int = text(key).toIntOrNull() ?: 0
fun JsonObject.objectValue(key: String): JsonObject? = get(key)?.takeIf { it.isJsonObject }?.asJsonObject
fun JsonObject.flag(key: String, default: Boolean = true): Boolean = get(key)?.takeUnless { it.isJsonNull }?.asBoolean ?: default
fun json(vararg values: Pair<String,Any?>): JsonObject = JsonObject().apply { values.forEach { (key,value) ->
    when(value) { null -> add(key,com.google.gson.JsonNull.INSTANCE); is Number -> addProperty(key,value); is Boolean -> addProperty(key,value); else -> addProperty(key,value.toString()) }
} }
private const val GENERIC_MESSAGE = "Algo salió mal. Por favor, inténtalo más tarde."

fun Throwable.userMessage(): String {
    TechnicalLog.failure("Error mostrado al usuario", this)
    return when (this) {
        is UserMessageException -> message ?: GENERIC_MESSAGE
        is HttpException -> when (code()) {
            401 -> "La sesión terminó. Inicia sesión otra vez."
            403 -> "Tu cuenta no tiene permiso para esta acción."
            429 -> "Hiciste demasiadas solicitudes seguidas. Espera un momento e inténtalo otra vez."
            else -> GENERIC_MESSAGE
        }
        else -> GENERIC_MESSAGE
    }
}
