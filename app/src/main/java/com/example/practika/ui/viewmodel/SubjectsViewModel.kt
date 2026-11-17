package com.example.practika.ui.viewmodel

import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class SubjectsViewModel(context: ScreenContext) : ContentViewModel(context) {
    suspend fun load() {
        val subjects = api.subjects().filter { it.activo }.sortedBy { it.nombre }
        mutable.update { it.copy(subjects = subjects) }
    }
    suspend fun loadUnits(subject: Subject) = coroutineScope {
        val units = api.subjectUnits(subject.id)
        val objectives=api.list("api/v1/academic/objetivos",mapOf("idAsignatura" to subject.id.toString()))
            .associate { it.number("id") to "${it.text("codigo")} · ${it.text("descripcion")}" }
        val courses=api.courses().filter {it.idAsignatura==subject.id && it.activo}
        val participants=courses.map {course->async {api.courseRoster(course.id)}}.awaitAll().flatten().distinctBy {it.run}
        mutable.update { it.copy(units = units, objectiveLabels=objectives,participants=participants) }
    }

}
