@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.example.practika.ui.screens.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.data.model.*
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.DateTimeField
import com.example.practika.ui.forms.editEvaluation
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.*
import com.example.practika.ui.viewmodel.EvaluationViewModel

@Composable
fun EvaluationEditorScreen(screen: Screen.EvaluationDetail,ui: AppState,vm: EvaluationViewModel) {
    val creating=ui.screen is Screen.EvaluationDraft
    val questions=screen.item.preguntas
    var preview by remember {mutableStateOf<List<Question>?>(null)}
    val scroll=rememberScrollState()
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(scroll).padding(14.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Text(screen.unitTitle,color=Muted,style=MaterialTheme.typography.labelLarge)
        if(creating) EvaluationSetupCard(ui.evaluationSetup ?: EvaluationSetupState(),!ui.busy,vm)
        else AppCard(shape=RoundedCornerShape(18.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if(screen.test) "Prueba" else "Actividad",color=Blue,style=MaterialTheme.typography.labelLarge)
                    Text(screen.item.titulo,fontSize=23.sp,lineHeight=29.sp,fontWeight=FontWeight.Bold)
                    Text("${questions.size} preguntas · ${screen.item.cantidadIntentos} intentos",color=Muted,fontSize=12.sp)
                }
                val unit=ui.units.find {it.unidad.id==screen.unitId}?.unidad ?: UnitInfo(id=screen.unitId,titulo=screen.unitTitle)
                ActionsMenu("Datos de la evaluación",!ui.busy && ui.questionEditor==null && !ui.recordingAudio,listOf(
                    MenuAction("Editar datos") {vm.editEvaluation(unit,screen.test,screen.item)},
                    MenuAction(if(screen.item.estadoActivo) "Desactivar" else "Activar") {vm.changeState("${screen.item.authoringPath(screen.test)}/estado",!screen.item.estadoActivo)}
                ))
            }
        }
        questions.forEachIndexed {index,question->key(question.id) {
            ReferenceQuestionCard(question,index+1,screen,ui,vm)
        }}
        val pending=ui.questionEditor
        if(pending!=null && (pending.existing==null || questions.none {it.id==pending.existing.id})) key("pending-question") {
            ReferenceQuestionCard(pending.existing,questions.size+1,screen,ui,vm)
        }
        if(questions.isEmpty() && ui.questionEditor==null) EmptyCard("Agrega la primera pregunta","El material es opcional y se agrega dentro de cada pregunta.")
        OutlinedButton({
            val draft=ui.questionEditor
            val all=questions.map {question->if(draft!=null && draft.existing?.id==question.id)draft.toPreviewQuestion() else question}.toMutableList()
            if(draft!=null && (draft.existing==null || questions.none {it.id==draft.existing.id})) all.add(draft.toPreviewQuestion())
            preview=all.map {it.copy(opciones=it.opciones.map {option->option.copy(esCorrecta=null)})}
        },enabled=!ui.busy && !ui.recordingAudio,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) {
            Icon(Icons.Rounded.Visibility,null);Spacer(Modifier.width(8.dp));Text("Vista estudiante")
        }
        ActionButton("+ Agregar otra pregunta",!ui.busy && !ui.recordingAudio) {vm.addAnotherQuestion(screen)}
        Text("Al continuar se guarda la pregunta que estás preparando, incluido su material.",color=Muted,style=MaterialTheme.typography.bodySmall)
    }
    ui.authoringPreview?.let {MaterialPreviewDialog(it,vm.repository) {vm.previewMaterial(null)}}
    preview?.let {EvaluationStudentPreview(ui.evaluationSetup?.title ?: screen.item.titulo,
        ui.evaluationSetup?.test ?: screen.test,it,vm.repository) {preview=null}}
}

@Composable
private fun EvaluationSetupCard(setup: EvaluationSetupState,enabled: Boolean,vm: EvaluationViewModel) {
    AppCard(shape=RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().background(Paper,RoundedCornerShape(14.dp)).padding(3.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            listOf(false to "Actividad",true to "Prueba").forEach {(test,label)->
                TextButton({vm.updateEvaluationSetup {it.copy(test=test)}},enabled=enabled,modifier=Modifier.weight(1f),shape=RoundedCornerShape(12.dp),
                    colors=ButtonDefaults.textButtonColors(containerColor=if(setup.test==test)Color.White else Color.Transparent,contentColor=if(setup.test==test)Ink else Muted)) {
                    Icon(if(test) Icons.Rounded.Assignment else Icons.Rounded.EditNote,null,Modifier.size(19.dp));Spacer(Modifier.width(6.dp));Text(label,fontWeight=FontWeight.Bold)
                }
            }
        }
        OutlinedTextField(setup.title,{value->vm.updateEvaluationSetup {it.copy(title=value)}},label={Text(if(setup.test) "Título de la prueba" else "Título de la actividad")},
            placeholder={Text("Ej.: Jugamos con los personajes del cuento")},enabled=enabled,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp))
        OutlinedTextField(setup.attempts,{value->vm.updateEvaluationSetup {it.copy(attempts=value)}},label={Text("Intentos permitidos")},enabled=enabled,
            keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true,modifier=Modifier.fillMaxWidth())
        if(setup.test) DateTimeField("Fecha y hora",setup.date,enabled) {value->vm.updateEvaluationSetup {it.copy(date=value)}}
    }
}

@Composable
private fun ReferenceQuestionCard(question: Question?,number: Int,screen: Screen.EvaluationDetail,ui: AppState,vm: EvaluationViewModel) {
    val editing=ui.questionEditor!=null && ui.questionEditor.existing?.id==question?.id
    val draft=if(editing) requireNotNull(ui.questionEditor) else requireNotNull(question).toEditorState()
    val enabled=!ui.busy && (ui.questionEditor==null || editing)
    fun change(update: (QuestionEditorState)->QuestionEditorState) {
        if(!enabled) return
        if(!editing) vm.startQuestion(question)
        vm.updateQuestion(update)
    }
    val bring=remember {BringIntoViewRequester()}
    LaunchedEffect(question?.id) {if(question==null)bring.bringIntoView()}
    AppCard(shape=RoundedCornerShape(24.dp)) {
        Row(Modifier.fillMaxWidth().bringIntoViewRequester(bring),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Surface(color=Color(0xFF0F172A),shape=RoundedCornerShape(20.dp)) {Text("Pregunta $number",Modifier.padding(horizontal=10.dp,vertical=5.dp),color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)}
            Row(verticalAlignment=Alignment.CenterVertically) {
                TextButton({change {it.copy(score=((it.score.toDoubleOrNull() ?: 1.0)-1).coerceAtLeast(0.01).toString())}},enabled=enabled,contentPadding=PaddingValues(0.dp),modifier=Modifier.width(28.dp)) {Text("−")}
                OutlinedTextField(draft.score,{value->change {it.copy(score=value)}},enabled=enabled,modifier=Modifier.width(64.dp),singleLine=true,suffix={Text("pt",fontSize=9.sp)},textStyle=LocalTextStyle.current.copy(fontSize=12.sp),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
                TextButton({change {it.copy(score=((it.score.toDoubleOrNull() ?: 1.0)+1).coerceAtMost(999.99).toString())}},enabled=enabled,contentPadding=PaddingValues(0.dp),modifier=Modifier.width(28.dp)) {Text("+")}
            }
            Spacer(Modifier.weight(1f))
            IconButton({
                if(question==null)vm.cancelQuestion()
                else {if(editing)vm.cancelQuestion();vm.confirmDelete("esta pregunta","${screen.item.authoringPath(screen.test)}/preguntas/${question.id}")}
            },enabled=enabled && !ui.recordingAudio,modifier=Modifier.size(32.dp)) {Icon(Icons.Rounded.DeleteOutline,"Eliminar pregunta",tint=Color(0xFFEF4444))}
        }
        Text("TIPO DE PREGUNTA",color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
        listOf("DESARROLLO" to "Respuesta con texto","SELECCION_UNICA" to "Alternativa única","SELECCION_MULTIPLE" to "Selección múltiple","VERDADERO_FALSO" to "Verdadero / Falso").chunked(2).forEach {row->
            Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {row.forEach {(type,label)->
                FilterChip(draft.type==type,{
                    if(draft.type!=type)change {it.copy(type=type,correct=emptySet(),options=if(type=="VERDADERO_FALSO")listOf("Verdadero","Falso") else if(it.type=="VERDADERO_FALSO")List(3){""} else it.options)}
                },enabled=enabled,label={Text(label,fontSize=11.sp)},modifier=Modifier.weight(1f))
            }}
        }
        QuestionSupportPanel(draft,enabled,vm.repository,onChange={change(it)},
            onFile={uri,kind->if(!editing)vm.startQuestion(question);vm.stageQuestionFile(uri,kind)},
            onRemove={kind->if(!editing)vm.startQuestion(question);vm.removeQuestionMaterial(kind)},
            onPreview={vm.previewMaterial(it)},onRecording={vm.recordingAudio(it)},onError={vm.reportError(it)})
        Text("Enunciado de la pregunta",fontWeight=FontWeight.Bold,fontSize=13.sp)
        OutlinedTextField(draft.text,{value->change {it.copy(text=value)}},placeholder={Text("Escribe qué debe responder el estudiante")},enabled=enabled,
            minLines=2,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp))
        if(draft.type!="DESARROLLO") {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Text(if(draft.type=="SELECCION_MULTIPLE") "Opciones (marca las correctas)" else "Alternativas (marca una correcta)",Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=12.sp)
                if(draft.correct.isNotEmpty()) Surface(color=if(draft.type=="SELECCION_MULTIPLE")Color(0xFFF0E7FF) else Mint,shape=RoundedCornerShape(20.dp)) {
                    Text("${draft.correct.size} correcta${if(draft.correct.size==1) "" else "s"}",Modifier.padding(horizontal=7.dp,vertical=4.dp),fontSize=10.sp,color=Ink)
                }
            }
            draft.options.forEachIndexed {index,text->
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    val toggle={change {it.copy(correct=if(it.type=="SELECCION_MULTIPLE") {if(index in it.correct)it.correct-index else it.correct+index} else setOf(index))}}
                    if(draft.type=="SELECCION_MULTIPLE") Checkbox(index in draft.correct,{toggle()},enabled=enabled,modifier=Modifier.size(30.dp),colors=CheckboxDefaults.colors(checkedColor=Color(0xFF7C3AED)))
                    else RadioButton(index in draft.correct,toggle,enabled=enabled,modifier=Modifier.size(30.dp),colors=RadioButtonDefaults.colors(selectedColor=Color(0xFF059669)))
                    if(draft.type=="VERDADERO_FALSO") Text(text,Modifier.weight(1f))
                    else OutlinedTextField(text,{value->change {it.copy(options=it.options.mapIndexed {i,old->if(i==index)value else old})}},
                        placeholder={Text("Alternativa ${index+1}")},enabled=enabled,modifier=Modifier.weight(1f),shape=RoundedCornerShape(12.dp),textStyle=LocalTextStyle.current.copy(fontSize=13.sp),
                        colors=OutlinedTextFieldDefaults.colors(unfocusedContainerColor=if(index in draft.correct)Mint else Paper,focusedContainerColor=if(index in draft.correct)Mint else Paper))
                    if(draft.type!="VERDADERO_FALSO") IconButton({change {it.copy(options=it.options.filterIndexed {i,_->i!=index},correct=it.correct.filter {i->i!=index}.map {i->if(i>index)i-1 else i}.toSet())}},
                        enabled=enabled && draft.options.size>2,modifier=Modifier.size(26.dp)) {Icon(Icons.Rounded.Close,"Quitar alternativa",Modifier.size(16.dp),tint=Muted)}
                }
            }
            if(draft.type!="VERDADERO_FALSO" && draft.options.size<8) TextButton({change {it.copy(options=it.options+"")}},enabled=enabled) {Text("+ Agregar otra alternativa")}
        }
        if(editing) {
            Button({vm.saveQuestion(screen)},enabled=enabled && !ui.recordingAudio,modifier=Modifier.fillMaxWidth()) {Text(if(ui.busy) "Guardando…" else "Guardar pregunta")}
            if(question!=null) TextButton({vm.cancelQuestion()},enabled=enabled && !ui.recordingAudio) {Text("Cancelar cambios")}
        }
    }
}

private fun QuestionEditorState.toPreviewQuestion(): Question {
    val attachments=existing?.materiales.orEmpty().filter {it.activo && it.id !in removedMaterialIds && it.tipo!="TEXTO" && !(it.tipo=="IMAGEN" && imageUri!=null) && !(it.tipo=="AUDIO" && audioUri!=null)}.toMutableList()
    imageUri?.let {attachments.add(Material(tipo="IMAGEN",contenidoUrl=it))}
    audioUri?.let {attachments.add(Material(tipo="AUDIO",contenidoUrl=it))}
    if(readingText.isNotBlank())attachments.add(Material(tipo="TEXTO",titulo=readingTitle,contenidoTexto=readingText))
    return Question(id=existing?.id ?: -1,texto=text,tipo=type,
        opciones=if(type=="DESARROLLO")emptyList() else options.filter {it.isNotBlank()}.mapIndexed {i,text->Option(id=i,texto=text)},materiales=attachments)
}
