package com.example.practika.core.validation

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/** Mensaje local aprobado para mostrarse en la interfaz; nunca usar textos del servidor. */
class UserMessageException(message: String) : IllegalArgumentException(message)

@OptIn(ExperimentalContracts::class)
inline fun requireForUser(value: Boolean, message: () -> String) {
    contract { returns() implies value }
    if (!value) throw UserMessageException(message())
}
