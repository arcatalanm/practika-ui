package com.example.practika.ui.viewmodel

import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class CourseRosterViewModel(context: ScreenContext) : ScreenViewModel(context) {
    suspend fun loadSubject(subject: Subject) = coroutineScope {
        val courses=api.courses().filter {it.idAsignatura==subject.id && it.activo}
        val people=courses.map {course->async {api.courseRoster(course.id)}}.awaitAll().flatten().distinctBy {it.run}
        mutable.update {it.copy(course=null,participants=people)}
    }
    suspend fun load(id: Int) {
        val participants = api.courseRoster(id)
        mutable.update { it.copy(participants = participants) }
    }

}
