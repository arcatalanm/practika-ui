package com.example.practika.ui.forms
import com.example.practika.ui.components.*
import com.example.practika.ui.viewmodel.*

import com.example.practika.core.validation.requireForUser
import com.example.practika.data.repository.*
import com.example.practika.data.model.*

fun ReviewsViewModel.review(answer: GradedAnswer) = showForm(FormSpec("Revisar respuesta",listOf(FormField("puntajeObtenido","Puntaje obtenido","decimal")),mapOf("puntajeObtenido" to answer.puntajeObtenido?.toString().orEmpty())) { values ->
    val score=values["puntajeObtenido"]?.toDoubleOrNull();requireForUser(score!=null&&score>=0) { "Ingresa un puntaje válido." }
    api.patch("api/v1/grading/respuestas/${answer.idRespuesta}/revision",body=json("puntajeObtenido" to score,"estadoRevision" to "REVISADA"))
})
