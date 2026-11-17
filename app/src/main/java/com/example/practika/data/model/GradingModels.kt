package com.example.practika.data.model

import androidx.annotation.Keep

@Keep data class Answer(val idPregunta: Int, val textoDesarrollo: String? = null, val idsOpciones: List<Int> = emptyList()) {
    fun complete(question: Question) = if (question.opciones.isEmpty()) !textoDesarrollo.isNullOrBlank() else idsOpciones.isNotEmpty()
}
@Keep data class GradedAnswer(val idPregunta: Int, val textoDesarrollo: String? = null, val idsOpciones: List<Int> = emptyList(),
    val idRespuesta: Int = 0, val puntajeObtenido: Double? = null, val estadoRevision: String = "PENDIENTE") {
    fun toAnswer() = Answer(idPregunta,textoDesarrollo,idsOpciones)
}
@Keep data class SubmissionRequest(val runEstudiante: Int, val idActividad: Int?, val idPrueba: Int?, val numeroIntento: Int, val respuestas: List<Answer>,val idEvaluacionAsignada: Int)
@Keep data class Submission(val id: Int = 0, val runEstudiante: Int = 0, val idActividad: Int? = null, val idPrueba: Int? = null,
    val numeroIntento: Int = 0, val estado: String = "EN_REVISION", val permiteReintento: Boolean = false,
    val puntajeTotal: Double? = null, val respuestas: List<GradedAnswer> = emptyList(),
    val idEvaluacionAsignada: Int? = null,val idCursoPortal: Int? = null,val idPeriodoAcademico: Int? = null,
    val tituloEvaluacion: String = "",val version: Int? = null,val preguntas: List<Question> = emptyList())
@Keep data class SubmissionState(val intentosUsados: Int = 0, val maxIntentos: Int = 1,
    val hayRespuestasAnteriores: Boolean = false, val puedeReintentar: Boolean = false, val ultimaEntrega: Submission? = null)
