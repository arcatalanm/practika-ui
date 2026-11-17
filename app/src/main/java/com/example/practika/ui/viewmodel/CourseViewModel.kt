package com.example.practika.ui.viewmodel

import com.example.practika.ui.navigation.Screen
import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class CourseViewModel(context: ScreenContext) : ContentViewModel(context) {
    suspend fun load(screen: Screen.CourseDetail) = coroutineScope {
        val user = mutable.value.user ?: return@coroutineScope
        val c=api.course(screen.id)
        val units=async { if(user.rol=="PROFESOR") api.subjectUnits(c.idAsignatura) else api.units(screen.id) }
        val participants=async { api.courseRoster(screen.id) }
        val submissions=async { if(user.rol=="ESTUDIANTE") api.mySubmissions() else emptyList() }
        val loadedUnits=units.await()
        val loadedParticipants=participants.await()
        val submittedIds=submissions.await().mapNotNull { it.idEvaluacionAsignada }.toSet()
        mutable.update { it.copy(course=c,units=loadedUnits,participants=loadedParticipants,submittedEvaluationIds=submittedIds) }
    }
}
