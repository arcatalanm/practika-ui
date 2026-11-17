package com.example.practika.ui.viewmodel

import kotlinx.coroutines.flow.update

open class ManagementViewModel(context: ScreenContext) : ScreenViewModel(context) {
    suspend fun load(kind: String) {
        val query = when (kind) {
            "usuarios" -> mapOf("incluirInactivos" to "true")
            "secciones" -> mapOf("incluirInactivas" to "true")
            else -> emptyMap()
        }
        val values = api.list(collectionPath(kind), query)
        mutable.update { it.copy(collection = values) }
    }
}

class PeopleViewModel(context: ScreenContext) : ManagementViewModel(context)

fun collectionPath(kind: String) = when(kind) {
    "usuarios" -> "api/v1/auth/usuarios"; "secciones" -> "api/v1/auth/secciones"
    "cursos" -> "api/v1/content/cursos-portal"; "asignaturas" -> "api/v1/academic/asignaturas"
    "objetivos" -> "api/v1/academic/objetivos"; else -> error("Sección desconocida")
}
