package com.example.practika.ui.viewmodel

import com.example.practika.core.validation.requireForUser
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

import com.example.practika.ui.navigation.Screen
import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class UnitContentViewModel(context: ScreenContext) : ContentViewModel(context) {
    suspend fun load(screen: Screen.UnitContent) {
        val unit = api.unit(screen.id, screen.idCursoPortal)
        require(unit.unidad.idAsignatura == screen.subject.id)
        val objectives=api.list("api/v1/academic/objetivos",mapOf("idAsignatura" to screen.subject.id.toString()))
            .associate { it.number("id") to "${it.text("codigo")} · ${it.text("descripcion")}" }
        val selected = if(state.value.user?.rol=="PROFESOR" && screen.idCursoPortal!=null)
            api.list("api/v1/content/secciones/asignaturas/${screen.idCursoPortal}/seleccion").map { it.number("idEvaluacion") }.toSet() else emptySet()
        mutable.update { it.copy(contentUnit = unit, selectedEvaluationIds=selected,objectiveLabels=objectives) }
    }

    fun selectEvaluation(courseId: Int, evaluation: Evaluation, selected: Boolean) = action {
        val id=evaluation.idEvaluacion ?: error("Actualiza el catálogo antes de seleccionar esta evaluación.")
        val path="api/v1/content/secciones/asignaturas/$courseId/evaluaciones/$id/seleccionar"
        if(selected) api.create(path,com.google.gson.JsonObject()) else api.delete(path)
        context.refresh()
        mutable.update { it.copy(message=if(selected) "Evaluación disponible para la sección." else "Evaluación retirada. Las entregas anteriores se conservan.") }
    }
    fun uploadUnitImage(unitId: Int, uri: android.net.Uri) = action {
        requireForUser(state.value.user?.rol == "UTP") { "Solo UTP puede cambiar la imagen de la unidad." }
        val bytes = com.example.practika.core.media.ProfilePhoto.jpeg(context.application, uri) // JPEG de hasta 1024 px
        api.uploadUnitImage(unitId, MultipartBody.Part.createFormData("imagen", "unidad.jpg", bytes.toRequestBody("image/jpeg".toMediaType())))
        com.example.practika.core.media.ProfilePhoto.clearCache(context.application)
        context.refresh()
        mutable.update { it.copy(message = "Imagen de la unidad actualizada.") }
    }

}
