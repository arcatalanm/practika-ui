package com.example.practika.ui.forms
import com.example.practika.ui.components.*
import com.example.practika.ui.viewmodel.*

import com.example.practika.core.validation.requireForUser
import com.example.practika.data.repository.*
import com.example.practika.data.model.*
import com.google.gson.JsonObject
import com.example.practika.core.validation.ChileanRun

internal fun List<JsonObject>.options(label: (JsonObject)->String) = map { Choice(it.text("id"),label(it)) }
internal fun Map<String,String>.requiredInt(key: String) = get(key)?.toIntOrNull() ?: error("Selecciona un valor válido para $key.")
internal fun JsonObject.values() = entrySet().filter { it.value.isJsonPrimitive }.associate { it.key to it.value.asString }

fun ManagementViewModel.editEntity(kind: String, existing: JsonObject? = null) = action {
    val base=collectionPath(kind);val initial=existing?.values().orEmpty().toMutableMap()
    val fields = when(kind) {
        "asignaturas" -> listOf(FormField("nombre","Nombre de la asignatura"))
        "objetivos" -> {
            initial["idAsignatura"]=existing?.objectValue("asignatura")?.text("id") ?: initial["idAsignatura"].orEmpty()
            listOf(FormField("codigo","Código OA (ej. OA-MAT-1)"),FormField("idAsignatura","Asignatura","select",choices=api.list(collectionPath("asignaturas")).options { it.text("nombre") }),FormField("descripcion","Objetivo de aprendizaje","multiline"))
        }
        "secciones" -> {
            val levels=api.list("api/v1/auth/catalogos/niveles-educativos")
            if(existing!=null) initial["nivelEducativo"]=levels.firstOrNull { it.text("nombre")==existing.text("nivelEducativo") }?.text("codigo").orEmpty()
            listOf(FormField("nivelEducativo","Nivel educativo","select",choices=levels.map { Choice(it.text("codigo"),it.text("nombre")) }))
        }
        "usuarios" -> {
            initial["idSeccion"]=existing?.objectValue("seccion")?.text("id").orEmpty()
            buildList {
                if(existing==null) add(FormField("run","RUN","run"))
                addAll(listOf(FormField("nombre1","Primer nombre"),FormField("nombre2","Segundo nombre",required=false),FormField("appaterno","Apellido paterno"),FormField("apmaterno","Apellido materno"),FormField("email","Correo","email",false)))
                if(existing==null) add(FormField("password","Contraseña inicial (mínimo 8 caracteres)","password"))
                add(FormField("rol","Rol","select",choices=api.list("api/v1/auth/catalogos/roles").map { Choice(it.text("codigo"),it.text("nombre")) }))
                add(FormField("idSeccion","Sección del profesor o estudiante","select",false,listOf(Choice("","Sin sección"))+api.list(collectionPath("secciones")).options { it.text("nivelEducativo") },visibleWhenKey="rol",visibleWhenValues=setOf("PROFESOR","ESTUDIANTE")))
            }
        }
        else -> error("Formulario desconocido")
    }
    if(kind=="usuarios" && existing==null) initial["rol"]="ESTUDIANTE"
    val title=if(kind=="usuarios") { if(existing==null)"Crear usuario" else "Editar usuario" } else if(existing==null) "Crear ${collectionTitle(kind).lowercase()}" else "Editar ${collectionTitle(kind).lowercase()}"
    showForm(FormSpec(title,fields,initial) { values ->
        val body=JsonObject()
        fields.filter { it.visible(values) }.forEach { field ->
            val value=values[field.key].orEmpty().trim()
            when {
                field.type=="run" -> {
                    val run=ChileanRun.parse(value)
                    body.addProperty(field.key,run.number);body.addProperty("dv",run.digit.toString())
                }
                field.key.startsWith("id") || field.type=="number" -> if(value.isBlank()&&!field.required) body.add(field.key,com.google.gson.JsonNull.INSTANCE) else body.addProperty(field.key,values.requiredInt(field.key))
                else -> body.addProperty(field.key,value)
            }
        }
        if(existing==null) api.create(base,body) else {
            api.update("$base/${existing.text(if(kind=="usuarios") "run" else "id")}",body)
        }
    })
}

fun ManagementViewModel.resetPassword(user: JsonObject) = showForm(FormSpec("Cambiar contraseña de ${user.text("nombreCompleto")}",listOf(FormField("password","Nueva contraseña (mínimo 8 caracteres)","password"))) {
    requireForUser(it["password"].orEmpty().length>=8) { "La contraseña debe tener al menos 8 caracteres." }
    api.update("api/v1/auth/usuarios/${user.number("run")}/password",json("password" to it["password"]))
})

fun ManagementViewModel.assignSection(user: JsonObject) = action {
    val sections=api.list(collectionPath("secciones"))
    showForm(FormSpec("Sección de ${user.text("nombreCompleto")}",listOf(
        FormField("idSeccion","Sección","select",false,listOf(Choice("","Sin sección"))+sections.options { it.text("nivelEducativo") })
    ),mapOf("idSeccion" to user.objectValue("seccion")?.text("id").orEmpty())) { values ->
        api.update("api/v1/auth/usuarios/${user.text("run")}/seccion",json("idSeccion" to values["idSeccion"]?.toIntOrNull()))
    })
}

fun collectionTitle(kind: String) = when(kind) { "usuarios"->"Personas";"secciones"->"Secciones escolares";"asignaturas"->"Asignaturas";"objetivos"->"Objetivos de aprendizaje";else->kind }
