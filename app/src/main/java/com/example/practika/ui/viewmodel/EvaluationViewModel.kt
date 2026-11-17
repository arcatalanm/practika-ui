package com.example.practika.ui.viewmodel

import com.example.practika.ui.navigation.Screen
import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import com.example.practika.core.validation.requireForUser
import com.example.practika.ui.state.QuestionEditorState
import com.example.practika.ui.state.EvaluationSetupState
import com.example.practika.ui.state.toEditorState
import com.example.practika.core.media.QuestionCapture
import com.example.practika.ui.forms.FormField
import com.example.practika.ui.forms.FormSpec
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class EvaluationViewModel(context: ScreenContext) : ContentViewModel(context) {
    private val drafts = mutableMapOf<String, Map<Int, Answer>>()
    fun clearDrafts() = drafts.clear()
    suspend fun load(screen: Screen.EvaluationDetail) = coroutineScope {
        val user = mutable.value.user ?: return@coroutineScope
        if (user.rol in listOf("UTP","PROFESOR") && screen.item.idEvaluacionAsignada == null && screen.item.idEvaluacion != null) {
            val detail = api.authoringEvaluation(screen.item.idEvaluacion)
            mutable.update { it.copy(screen=screen.copy(item=detail.evaluacion.asEvaluation(detail.preguntas)),
                submission=null, editing=false, draft=emptyMap()) }
            return@coroutineScope
        }
        val published=screen.item.idEvaluacionAsignada?.let { api.publishedEvaluation(it) }
        if(published!=null) {
            mutable.update { it.copy(screen=screen.copy(item=published.asEvaluation())) }
        } else if(screen.unitId>0) {
            val unit=api.unit(screen.unitId)
            val item=(if(screen.test)unit.pruebas else unit.actividades).firstOrNull { it.id==screen.item.id }
                ?: error("Esta actividad o prueba ya no está disponible en la unidad.")
            mutable.update { it.copy(screen=screen.copy(item=item)) }
        }
        if(user.rol=="ESTUDIANTE") {
            val evaluationId=requireNotNull(screen.item.idEvaluacionAsignada) { "Abre una evaluación publicada desde tu curso." }
            val status=api.submissionState(user.run,evaluationId)
            val key=draftKey(screen,status.intentosUsados+1)
            val hasDraft=drafts.containsKey(key)
            val editing=status.puedeReintentar && (status.ultimaEntrega==null || hasDraft)
            mutable.update { it.copy(submission=status,editing=editing,draft=if(editing) drafts[key].orEmpty() else status.ultimaEntrega?.respuestas?.associate { a->a.idPregunta to a.toAnswer() }.orEmpty()) }
        } else mutable.update { it.copy(submission=null,editing=false,draft=emptyMap()) }
    }
    private fun draftKey(screen: Screen.EvaluationDetail, attempt: Int) = "${mutable.value.user?.run}:evaluacion:${screen.item.idEvaluacionAsignada}:$attempt"
    fun answer(question: Question, text: String? = null, option: Int? = null) {
        val current=mutable.value;val screen=current.screen as? Screen.EvaluationDetail ?: return
        if(!current.editing || current.busy) return
        val old=current.draft[question.id] ?: Answer(question.id)
        val updated=if(option==null) old.copy(textoDesarrollo=text) else old.copy(idsOpciones=if(question.tipo=="SELECCION_MULTIPLE") {
            if(option in old.idsOpciones) old.idsOpciones-option else old.idsOpciones+option
        } else listOf(option))
        val draft=current.draft + (question.id to updated)
        drafts[draftKey(screen,(current.submission?.intentosUsados ?: 0)+1)]=draft
        mutable.update { it.copy(draft=draft) }
    }
    fun newAttempt() {
        val current=mutable.value; val screen=current.screen as? Screen.EvaluationDetail ?: return;val status=current.submission ?: return
        if(!status.puedeReintentar) return
        drafts[draftKey(screen,status.intentosUsados+1)]=emptyMap();mutable.update { it.copy(editing=true,draft=emptyMap()) }
    }
    fun submit() {
        if(mutable.value.busy) return
        action {
        val current=mutable.value; val screen=current.screen as? Screen.EvaluationDetail ?: return@action; val user=current.user ?: return@action
        val status=current.submission ?: return@action
        requireForUser(current.editing && screen.item.preguntas.isNotEmpty() && screen.item.preguntas.all { current.draft[it.id]?.complete(it)==true }) { "Completa todas las preguntas antes de enviar." }
        api.submit(SubmissionRequest(user.run,if(screen.test)null else screen.item.id,if(screen.test)screen.item.id else null,status.intentosUsados+1,screen.item.preguntas.map { current.draft.getValue(it.id) },requireNotNull(screen.item.idEvaluacionAsignada)))
        drafts.remove(draftKey(screen,status.intentosUsados+1))
        mutable.update { it.copy(submitSuccess = true,
            submittedEvaluationIds = it.submittedEvaluationIds + requireNotNull(screen.item.idEvaluacionAsignada)) }
        }
    }
    fun uploadQuestionFile(question: Int, uri: android.net.Uri, kind: String) = action {
        requireForUser(mutable.value.user?.rol=="UTP") { "Solo UTP puede subir recursos." }
        val file=com.example.practika.core.media.ResourceUpload.part(context.application,uri,kind)
        val uploaded=api.uploadQuestionFile(question,kind,file)
        mutable.update { it.copy(authoringPreview=uploaded, focusedQuestionId=question) }
        context.refresh()
        mutable.update { it.copy(message=if(kind=="IMAGEN") "Imagen guardada en la pregunta." else "Audio guardado en la pregunta.") }
    }

    fun focusQuestion(id: Int) { if (!state.value.busy && state.value.questionEditor==null) mutable.update { it.copy(focusedQuestionId=id) } }
    fun startQuestion(question: Question? = null) {
        if(state.value.busy || state.value.user?.rol!="UTP") return
        if(state.value.questionEditor!=null) return
        mutable.update { it.copy(questionEditor=question?.toEditorState() ?: QuestionEditorState(),focusedQuestionId=question?.id ?: it.focusedQuestionId,error=null) }
    }
    fun beginEvaluation() {
        if(state.value.evaluationSetup==null) mutable.update {it.copy(evaluationSetup=EvaluationSetupState(),questionEditor=QuestionEditorState())}
    }
    fun updateEvaluationSetup(update: (EvaluationSetupState)->EvaluationSetupState) {
        if(!state.value.busy) mutable.update {it.copy(evaluationSetup=it.evaluationSetup?.let(update))}
    }
    fun recordingAudio(recording: Boolean) {mutable.update {it.copy(recordingAudio=recording)}}
    fun stageQuestionFile(uri: android.net.Uri,kind: String) {
        val draft=state.value.questionEditor ?: return
        val old=if(kind=="IMAGEN") draft.imageUri else draft.audioUri
        if(old!=uri.toString()) QuestionCapture.remove(context.application,old)
        updateQuestion {it.copy(imageUri=if(kind=="IMAGEN")uri.toString() else it.imageUri,
            audioUri=if(kind=="AUDIO")uri.toString() else it.audioUri,
            removedMaterialIds=it.removedMaterialIds+it.existing?.materiales.orEmpty().filter {m->m.activo && m.tipo==kind}.map {m->m.id})}
    }
    fun removeQuestionMaterial(kind: String) {
        val draft=state.value.questionEditor ?: return
        QuestionCapture.remove(context.application,if(kind=="IMAGEN")draft.imageUri else if(kind=="AUDIO")draft.audioUri else null)
        updateQuestion {it.copy(imageUri=if(kind=="IMAGEN")null else it.imageUri,audioUri=if(kind=="AUDIO")null else it.audioUri,
            readingText=if(kind=="TEXTO")"" else it.readingText,readingTitle=if(kind=="TEXTO")"" else it.readingTitle,
            readingMaterialId=if(kind=="TEXTO")null else it.readingMaterialId,
            removedMaterialIds=it.removedMaterialIds+it.existing?.materiales.orEmpty().filter {m->m.activo && m.tipo==kind}.map {m->m.id})}
    }
    fun updateQuestion(update: (QuestionEditorState)->QuestionEditorState) {
        if(!state.value.busy) mutable.update { it.copy(questionEditor=it.questionEditor?.let(update)) }
    }
    fun cancelQuestion() { if(!state.value.busy && !state.value.recordingAudio) {
        state.value.questionEditor?.let {QuestionCapture.remove(context.application,it.imageUri);QuestionCapture.remove(context.application,it.audioUri)}
        mutable.update { it.copy(questionEditor=null,error=null) }
    } }
    fun addAnotherQuestion(screen: Screen.EvaluationDetail) {
        if(state.value.questionEditor!=null) saveQuestion(screen,addAnother=true) else startQuestion()
    }
    fun saveQuestion(screen: Screen.EvaluationDetail,addAnother: Boolean=false) = action {
        requireForUser(state.value.user?.rol=="UTP") { "Solo UTP prepara preguntas." }
        requireForUser(!state.value.recordingAudio) {"Detén la grabación antes de guardar la pregunta."}
        val draft=state.value.questionEditor ?: return@action
        requireForUser(draft.text.isNotBlank()) { "Escribe el enunciado de la pregunta." }
        val score=draft.score.replace(',','.').toDoubleOrNull()
        requireForUser(score!=null && score.isFinite() && score>0 && score<=999.99) { "Ingresa un puntaje entre 0,01 y 999,99." }
        val options=com.google.gson.JsonArray()
        if(draft.type!="DESARROLLO") {
            val texts=if(draft.type=="VERDADERO_FALSO") listOf("Verdadero","Falso") else draft.options
            val filled=texts.indices.filter { texts[it].isNotBlank() }
            val correct=draft.correct.intersect(filled.toSet())
            requireForUser(filled.size>=2) { "Escribe al menos dos alternativas." }
            requireForUser(correct.isNotEmpty() && (draft.type=="SELECCION_MULTIPLE" || correct.size==1)) { "Marca ${if(draft.type=="SELECCION_MULTIPLE") "las respuestas correctas" else "una respuesta correcta"}." }
            filled.forEach { i -> options.add(json("id" to draft.existing?.opciones?.getOrNull(i)?.id,"texto" to texts[i].trim(),"esCorrecta" to (i in correct))) }
        }
        var effective=screen
        if(state.value.screen is Screen.EvaluationDraft) {
            val setup=state.value.evaluationSetup ?: error("Vuelve a abrir la creación de actividad o prueba.")
            requireForUser(setup.title.isNotBlank()) {"Escribe el título de la actividad o prueba."}
            val attempts=setup.attempts.toIntOrNull()
            requireForUser(attempts!=null && attempts in 1..20) {"Permite entre 1 y 20 intentos."}
            val data=json("tipo" to if(setup.test)"PRUEBA" else "ACTIVIDAD","titulo" to setup.title.trim(),"cantidadIntentos" to attempts,"estadoActivo" to true)
            if(setup.test) {
                val date=runCatching {java.time.LocalDateTime.parse(setup.date)}.getOrNull()
                requireForUser(date!=null) {"Selecciona la fecha y hora de la prueba."}
                data.addProperty("fechaAplicacion",date.toString())
            }
            val created=api.createEvaluation("api/v1/content/unidades/${screen.unitId}/evaluaciones",data)
            effective=screen.copy(item=created.asEvaluation(),test=setup.test)
            mutable.update {it.copy(screen=effective,evaluationSetup=null)}
        }
        val body=json("texto" to draft.text.trim(),"tipo" to draft.type,"puntajeMaximo" to score)
        body.add("opciones",options)
        val path=if(effective.item.idEvaluacion!=null) "${effective.item.authoringPath(effective.test)}/preguntas" else "api/v1/content/preguntas"
        if(effective.item.idEvaluacion==null) body.addProperty(if(effective.test) "idPrueba" else "idActividad",effective.item.id)
        val id=if(draft.existing==null) api.createQuestion(path,body).number("id")
            else draft.existing.id.also { api.update("$path/$it",body) }
        // Remember the saved question before uploading: a failed attachment must never create a second question on retry.
        mutable.update {it.copy(questionEditor=draft.copy(existing=draft.existing ?: Question(id=id)),focusedQuestionId=id)}
        context.refresh()
        val saved=(state.value.screen as? Screen.EvaluationDetail)?.item?.preguntas?.firstOrNull {it.id==id}
        if(saved!=null) mutable.update {it.copy(questionEditor=it.questionEditor?.copy(existing=saved))}
        for(kind in listOf("IMAGEN","AUDIO")) {
            val pending=state.value.questionEditor ?: break
            val value=if(kind=="IMAGEN")pending.imageUri else pending.audioUri
            if(value!=null) {
                val uri=android.net.Uri.parse(value)
                val file=com.example.practika.core.media.ResourceUpload.part(context.application,uri,kind)
                val uploaded=api.uploadQuestionFile(id,kind,file)
                mutable.update {it.copy(questionEditor=it.questionEditor?.let {d->
                    val withMaterial=d.existing?.let {savedQuestion->savedQuestion.copy(materiales=savedQuestion.materiales+uploaded)}
                    if(kind=="IMAGEN")d.copy(imageUri=null,existing=withMaterial) else d.copy(audioUri=null,existing=withMaterial)
                })}
                QuestionCapture.remove(context.application,value)
            }
        }
        val pending=state.value.questionEditor ?: return@action
        if(pending.readingText.isNotBlank()) {
            val data=json("tipo" to "TEXTO","titulo" to pending.readingTitle,"contenidoTexto" to pending.readingText)
            val material=if(pending.readingMaterialId==null) api.createMaterial("api/v1/content/preguntas/$id/materiales",data)
                else api.updateMaterial("api/v1/content/materiales/${pending.readingMaterialId}",data)
            mutable.update {it.copy(questionEditor=it.questionEditor?.copy(readingMaterialId=material.id))}
        }
        for(materialId in pending.removedMaterialIds) {
            api.patch("api/v1/content/materiales/$materialId/estado",mapOf("activo" to "false"))
            mutable.update {it.copy(questionEditor=it.questionEditor?.let {d->d.copy(removedMaterialIds=d.removedMaterialIds-materialId)})}
        }
        mutable.update {it.copy(questionEditor=null)}
        context.refresh()
        mutable.update {it.copy(questionEditor=if(addAnother) QuestionEditorState() else null,message="Pregunta y material guardados.")}
    }
    fun previewMaterial(material: Material?) { mutable.update { it.copy(authoringPreview=material) } }
    fun editReading(question: Int, existing: Material? = null) {
        showForm(FormSpec(if(existing==null) "Agregar lectura a la pregunta" else "Editar lectura",listOf(
            FormField("titulo","Título de la lectura","text",false),
            FormField("contenidoTexto","Texto de lectura","multiline")
        ),mapOf("tipo" to "TEXTO","titulo" to existing?.titulo.orEmpty(),"contenidoTexto" to existing?.contenidoTexto.orEmpty()),submitLabel="Guardar y previsualizar") { values ->
            val body=json("tipo" to "TEXTO","titulo" to values["titulo"],"contenidoTexto" to values["contenidoTexto"])
            val material=if(existing==null) api.createMaterial("api/v1/content/preguntas/$question/materiales",body)
                else api.updateMaterial("api/v1/content/materiales/${existing.id}",body)
            mutable.update { it.copy(authoringPreview=material,focusedQuestionId=question) }
        })
    }
    fun renameMaterial(material: Material) = showForm(FormSpec("Cambiar título",listOf(FormField("titulo","Título")),mapOf("titulo" to material.titulo.orEmpty())) { values ->
        api.updateMaterial("api/v1/content/materiales/${material.id}",json("tipo" to material.tipo,"titulo" to values["titulo"],"contenidoUrl" to material.contenidoUrl,"contenidoTexto" to material.contenidoTexto))
    })

    fun dismissSubmitSuccess() = mutable.update { it.copy(submitSuccess = false) }

}
