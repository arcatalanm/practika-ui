package com.example.practika.ui.viewmodel

import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ReviewsViewModel(context: ScreenContext) : ScreenViewModel(context) {
    suspend fun load(courseId: Int? = null) = coroutineScope {
        val raw=api.submissions(courseId)
        val versions=raw.mapNotNull { it.idEvaluacionAsignada }.distinct().map { async { api.publishedEvaluation(it) } }.awaitAll().associateBy { it.idEvaluacionAsignada }
        val deliveries=raw.map { d->d.copy(preguntas=versions[d.idEvaluacionAsignada]?.preguntas ?: d.preguntas) }
        val courses=if(courseId == null) api.courses() else listOf(api.course(courseId))
        val students=async { courses.map { async { api.participants(it.id) } }.awaitAll().flatten() }
        val questions=deliveries.flatMap { it.preguntas }.associateBy { it.id }
        val titles=deliveries.map { delivery ->
            (delivery.idActividad?.let { "a:$it" } ?: "p:${delivery.idPrueba}") to delivery.tituloEvaluacion
        }.toMap()
        val names=students.await().associate { it.run to it.nombreCompleto }
        mutable.update { it.copy(deliveries=deliveries,courses=courses,reviewQuestions=questions,
            reviewStudents=names,reviewTitles=titles) }
    }
    fun allowRetry(submission: Submission) = action {
        api.create("api/v1/grading/entregas/${submission.id}/reintento", com.google.gson.JsonObject())
        context.refresh()
        mutable.update { it.copy(message="El estudiante ya puede realizar otro intento.") }
    }
}
