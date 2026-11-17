package com.example.practika.data.model

import androidx.annotation.Keep
@Keep data class Subject(val id: Int = 0, val nombre: String = "", val activo: Boolean = true)

@Keep data class Course(val id: Int = 0, val idSeccion: Int = 0, val seccion: String = "", val idAsignatura: Int = 0,
    val asignatura: String = "", val idPeriodoAcademico: Int? = null, val periodo: String = "", val nombre: String = "",
    val descripcion: String? = null, val activo: Boolean = true)
@Keep data class UnitInfo(val id: Int = 0, val titulo: String = "", val descripcion: String? = null,
    val idAsignatura: Int = 0, val idObjetivo: Int = 0, val imgUnidad: String? = null)
@Keep data class UnitDetail(val unidad: UnitInfo = UnitInfo(),
    val actividades: List<Evaluation> = emptyList(), val pruebas: List<Evaluation> = emptyList(),val idCursoPortal: Int? = null)
@Keep data class Material(val id: Int = 0, val tipo: String = "", val titulo: String? = null,
    val contenidoUrl: String? = null, val contenidoTexto: String? = null, val activo: Boolean = true)
@Keep data class Evaluation(val id: Int = 0, val titulo: String = "", val estadoActivo: Boolean = true,
    val cantidadIntentos: Int = 1, val fechaAplicacion: String? = null, val preguntas: List<Question> = emptyList(),
    val idEvaluacionAsignada: Int? = null,val version: Int? = null,val idEvaluacion: Int? = null) {
    fun authoringPath(test: Boolean) = idEvaluacion?.let { "api/v1/content/autoria/evaluaciones/$it" }
        ?: "api/v1/content/${if(test) "pruebas" else "actividades"}/$id"
}
@Keep data class PublishedEvaluation(val idEvaluacionAsignada: Int = 0,val idCursoPortal: Int = 0,val idPeriodoAcademico: Int? = null,
    val idSeccion: Int = 0,val version: Int = 1,val idActividad: Int? = null,val idPrueba: Int? = null,
    val titulo: String = "",val cantidadIntentos: Int = 1,val fechaAplicacion: String? = null,val activa: Boolean = true,
    val preguntas: List<Question> = emptyList(),val materiales: List<Material> = emptyList()) {
    fun asEvaluation()=Evaluation(idActividad ?: idPrueba ?: 0,titulo,activa,cantidadIntentos,fechaAplicacion,preguntas,idEvaluacionAsignada,version)
}
@Keep data class Question(val id: Int = 0, val texto: String = "", val tipo: String = "", val puntajeMaximo: Double = 1.0,
    val opciones: List<Option> = emptyList(), val materiales: List<Material> = emptyList())
@Keep data class Option(val id: Int = 0, val texto: String = "", val esCorrecta: Boolean? = null)

@Keep data class AuthoringEvaluation(val idEvaluacion: Int = 0, val id: Int = 0, val tipo: String = "ACTIVIDAD",
    val idUnidad: Int = 0, val titulo: String = "", val fechaAplicacion: String? = null,
    val estadoActivo: Boolean = true, val cantidadIntentos: Int = 1) {
    fun asEvaluation(questions: List<Question> = emptyList()) = Evaluation(id,titulo,estadoActivo,
        cantidadIntentos,fechaAplicacion,questions,idEvaluacion=idEvaluacion)
}
@Keep data class AuthoringDetail(val evaluacion: AuthoringEvaluation = AuthoringEvaluation(),
    val preguntas: List<Question> = emptyList(), val materiales: List<Material> = emptyList())
