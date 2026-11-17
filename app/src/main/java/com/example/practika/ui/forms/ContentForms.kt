package com.example.practika.ui.forms
import com.example.practika.ui.components.*
import com.example.practika.ui.viewmodel.*

import com.example.practika.core.validation.requireForUser
import com.example.practika.data.repository.*
import com.example.practika.data.model.*

fun ContentViewModel.editUnit(unit: UnitInfo? = null, subject: Subject? = null) = action {
    val subjects=if(subject==null) api.list(collectionPath("asignaturas")).filter { it.flag("activo") } else emptyList()
    val objectives=api.list(collectionPath("objetivos"),subject?.let { mapOf("idAsignatura" to it.id.toString()) }.orEmpty())
    val fields=buildList {
        add(FormField("titulo","Título de la unidad"));add(FormField("descripcion","Descripción","multiline",false))
        if(subject==null) add(FormField("idAsignatura","Asignatura","select",choices=subjects.options { it.text("nombre") }))
        add(FormField("idObjetivo","Objetivo de aprendizaje","select",choices=objectives.options { "${it.text("codigo")} · ${it.text("descripcion")}" }+Choice("nuevo","Crear un nuevo OA")))
        add(FormField("objetivoCodigo","Código OA (ej. OA-MAT-1)",visibleWhenKey="idObjetivo",visibleWhenValues=setOf("nuevo")))
        add(FormField("objetivoDescripcion","Objetivo de aprendizaje","multiline",visibleWhenKey="idObjetivo",visibleWhenValues=setOf("nuevo")))
    }
    val initial=mapOf("titulo" to unit?.titulo.orEmpty(),"descripcion" to unit?.descripcion.orEmpty(),"idAsignatura" to (subject?.id ?: unit?.idAsignatura)?.toString().orEmpty(),"idObjetivo" to (unit?.idObjetivo?.toString() ?: "nuevo"))
    var createdObjective: Pair<String,Int>?=null
    showForm(FormSpec(if(unit==null) "Crear unidad" else "Editar unidad",fields,initial) { values ->
        val subjectId=subject?.id ?: values.requiredInt("idAsignatura")
        val objectiveId=if(values["idObjetivo"]=="nuevo") {
            val description=values.getValue("objetivoDescripcion").trim()
            val code=values.getValue("objetivoCodigo").trim().uppercase()
            val key="$subjectId:$code:$description"
            createdObjective?.takeIf { it.first==key }?.second ?: api.createObjective(json("idAsignatura" to subjectId,"descripcion" to description,"codigo" to code)).number("id").also { createdObjective=key to it }
        } else {
            val id=values.requiredInt("idObjetivo")
            val selected=objectives.first { it.number("id")==id }
            requireForUser((selected.objectValue("asignatura")?.number("id") ?: selected.number("idAsignatura"))==subjectId) { "El objetivo debe pertenecer a la asignatura seleccionada." }
            id
        }
        val body=json("titulo" to values["titulo"],"descripcion" to values["descripcion"],"idAsignatura" to subjectId,"idObjetivo" to objectiveId)
        if(unit==null) {
            val created=api.createUnit("api/v1/content/unidades",body)
            val owner=subject ?: Subject(subjectId,subjects.first {it.number("id")==subjectId}.text("nombre"))
            open(com.example.practika.ui.navigation.Screen.SubjectDetail(owner))
        } else api.update("api/v1/content/unidades/${unit.id}",body)
    })
}

fun ContentViewModel.editEvaluation(unit: UnitInfo, test: Boolean = false, existing: Evaluation? = null) {
    val selectedType = if(test) "PRUEBA" else "ACTIVIDAD"
    val fields = buildList {
        add(FormField("titulo","Título"))
        add(FormField("cantidadIntentos","Intentos permitidos (1 a 20)","number"))
        add(FormField("fechaAplicacion","Fecha y hora de la prueba","datetime", visibleWhenKey="tipoEvaluacion",visibleWhenValues=setOf("PRUEBA")))
    }
    showForm(FormSpec(if(existing==null) (if(test) "Nueva prueba" else "Nueva actividad") else "Editar datos",fields,mapOf(
        "tipoEvaluacion" to selectedType,"titulo" to existing?.titulo.orEmpty(),
        "cantidadIntentos" to (existing?.cantidadIntentos ?: 3).toString(),
        "fechaAplicacion" to (existing?.fechaAplicacion ?: java.time.LocalDateTime.now().withSecond(0).withNano(0).toString())),
        submitLabel=if(existing==null) "Crear y preparar preguntas" else "Guardar cambios") { values ->
        val attempts=values.requiredInt("cantidadIntentos")
        requireForUser(attempts in 1..20) { "Permite entre 1 y 20 intentos." }
        val type=values.getValue("tipoEvaluacion")
        val body=json("titulo" to values["titulo"],"cantidadIntentos" to attempts,"estadoActivo" to (existing?.estadoActivo ?: true))
        if(type=="PRUEBA") {
            val date=runCatching { java.time.LocalDateTime.parse(values["fechaAplicacion"]) }.getOrNull()
            requireForUser(date!=null) { "Selecciona la fecha y hora de la prueba." }
            body.addProperty("fechaAplicacion",date.toString())
        }
        if(existing==null) {
            body.addProperty("tipo",type)
            val created=api.createEvaluation("api/v1/content/unidades/${unit.id}/evaluaciones",body)
            open(com.example.practika.ui.navigation.Screen.EvaluationDetail(created.asEvaluation(),type=="PRUEBA",unit.titulo,1,unit.id))
        } else {
            if(existing.idEvaluacion==null) body.addProperty("idUnidad",unit.id)
            api.update(existing.authoringPath(test),body)
        }
    })
}
